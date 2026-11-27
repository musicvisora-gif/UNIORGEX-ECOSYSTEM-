package com.example.data

import android.content.Context
import com.example.R
import com.example.model.CommerceOrder
import com.example.model.ListingReview
import com.example.model.MarketplaceListing
import com.example.model.ModuleStatusOverride
import com.example.model.OrderMessage
import com.example.model.OrgInvitation
import com.example.model.Organization
import com.example.model.SupportTicket
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class UniorgexExtendedRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Authentication required")

    private fun safeId(prefix: String): String =
        "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(12)}"

    private fun <T> Flow<T>.guardStream(uid: String, path: String): Flow<T> =
        this.catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val ex = fsError ?: (error as? Exception)
            if (ex != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(ex, OperationType.LIST, path)
            }
            throw error
        }

    // --- ORGANIZATIONS & WORKSPACES MANAGEMENT ---

    suspend fun updateOrganization(
        orgId: String,
        name: String,
        sector: String,
        currency: String,
        status: String
    ): Result<Unit> = runCatching {
        requireUserId()
        val cleanName = name.trim().take(80)
        val cleanSector = sector.trim().take(60)
        require(cleanName.length >= 2 && cleanSector.length >= 2) { "Invalid organization fields" }
        val safeStatus = if (status in listOf("ACTIVE", "ARCHIVED", "SUSPENDED")) status else "ACTIVE"
        db.collection("organizations").document(orgId).update(
            mapOf(
                "name" to cleanName,
                "sector" to cleanSector,
                "currency" to currency.trim().uppercase().take(3).ifBlank { "EUR" },
                "status" to safeStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }

    suspend fun deleteOrganization(orgId: String): Result<Unit> = runCatching {
        requireUserId()
        db.collection("organizations").document(orgId).delete().await()
        Unit
    }

    suspend fun updateWorkspace(
        workspaceId: String,
        name: String,
        division: String,
        status: String
    ): Result<Unit> = runCatching {
        requireUserId()
        val cleanName = name.trim().take(80)
        require(cleanName.length >= 2) { "Invalid workspace name" }
        val safeDiv = if (division in listOf("CORE", "BUSINESS", "COMMERCE", "CONTROL_CENTER")) division else "BUSINESS"
        val safeStatus = if (status in listOf("ACTIVE", "ARCHIVED")) status else "ACTIVE"
        db.collection("workspaces").document(workspaceId).update(
            mapOf(
                "name" to cleanName,
                "division" to safeDiv,
                "status" to safeStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }

    // --- RBAC TEAM INVITATIONS ---

    fun observeIncomingInvitations(uid: String, email: String?): Flow<List<OrgInvitation>> = flow {
        val cleanEmail = email?.trim()?.lowercase().orEmpty()
        if (cleanEmail.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "orgInvitations"
        emitAll(
            db.collection(path)
                .whereEqualTo("invitedEmail", cleanEmail)
                .snapshots()
                .map { snap ->
                    snap.toObjects(OrgInvitation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardStream(uid, path)
        )
    }

    fun observeSentInvitations(uid: String): Flow<List<OrgInvitation>> = flow {
        val path = "orgInvitations"
        emitAll(
            db.collection(path)
                .whereEqualTo("invitedByUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(OrgInvitation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardStream(uid, path)
        )
    }

    suspend fun inviteMemberToOrg(
        orgId: String,
        orgName: String,
        invitedEmail: String,
        role: String
    ): Result<Unit> = runCatching {
        val uid = requireUserId()
        val cleanEmail = invitedEmail.trim().lowercase().take(200)
        require(cleanEmail.contains("@") && cleanEmail.length >= 5) { "Adresse e-mail invalide" }
        val safeRole = if (role in listOf("ORG_ADMIN", "SELLER", "MEMBER")) role else "MEMBER"
        val inviteId = safeId("inv")

        db.collection("organizations").document(orgId).update(
            mapOf(
                "invitedEmails" to FieldValue.arrayUnion(cleanEmail),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        db.collection("orgInvitations").document(inviteId).set(
            mapOf(
                "orgId" to orgId,
                "orgName" to orgName.trim().take(80),
                "invitedEmail" to cleanEmail,
                "role" to safeRole,
                "invitedByUid" to uid,
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }

    suspend fun acceptOrgInvitation(invite: OrgInvitation): Result<Unit> = runCatching {
        val uid = requireUserId()
        db.collection("orgInvitations").document(invite.id).update(
            mapOf(
                "status" to "ACCEPTED",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        db.collection("organizations").document(invite.orgId).update(
            mapOf(
                "memberUids" to FieldValue.arrayUnion(uid),
                "invitedEmails" to FieldValue.arrayRemove(invite.invitedEmail.lowercase()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }

    suspend fun revokeOrgInvitation(invite: OrgInvitation): Result<Unit> = runCatching {
        requireUserId()
        db.collection("orgInvitations").document(invite.id).update(
            mapOf(
                "status" to "REVOKED",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        db.collection("organizations").document(invite.orgId).update(
            mapOf(
                "invitedEmails" to FieldValue.arrayRemove(invite.invitedEmail.lowercase()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }

    // --- BUSINESS ERP EDIT & DELETE ---

    suspend fun updateBusinessRecord(
        recordId: String,
        moduleCode: String,
        title: String,
        referenceCode: String,
        counterparty: String,
        amountCents: Long,
        currency: String,
        status: String,
        notes: String?
    ): Result<Unit> = runCatching {
        requireUserId()
        val cleanTitle = title.trim().take(120)
        require(cleanTitle.length >= 2) { "Titre trop court" }
        val safeStatus = if (status in listOf("DRAFT", "ACTIVE", "APPROVED", "COMPLETED", "ARCHIVED")) status else "ACTIVE"
        val cleanNotes = notes?.trim()?.take(1000).orEmpty()
        val updates = mutableMapOf<String, Any>(
            "moduleCode" to moduleCode.take(40),
            "title" to cleanTitle,
            "referenceCode" to referenceCode.trim().take(40).ifBlank { "REF" },
            "counterparty" to counterparty.trim().take(100),
            "amountCents" to amountCents.coerceAtLeast(0L),
            "currency" to currency.trim().uppercase().take(3).ifBlank { "EUR" },
            "status" to safeStatus,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (cleanNotes.isNotBlank()) {
            updates["notes"] = cleanNotes
        } else {
            updates["notes"] = FieldValue.delete()
        }
        db.collection("businessRecords").document(recordId).update(updates).await()
        Unit
    }

    suspend fun deleteBusinessRecord(recordId: String): Result<Unit> = runCatching {
        requireUserId()
        db.collection("businessRecords").document(recordId).delete().await()
        Unit
    }

    // --- MARKETPLACE LISTINGS EDIT / MODERATION / DELETE ---

    suspend fun updateListing(
        listingId: String,
        title: String,
        description: String,
        category: String,
        priceCents: Long,
        currency: String,
        licenseType: String,
        published: Boolean
    ): Result<Unit> = runCatching {
        requireUserId()
        val cleanTitle = title.trim().take(120)
        val cleanDesc = description.trim().take(1000)
        require(cleanTitle.length >= 2 && cleanDesc.length >= 2) { "Titre ou description invalide" }
        val safeCat = if (category in listOf("PHYSICAL", "DIGITAL", "SOFTWARE", "SERVICE", "CREATIVE", "AI_ASSET")) category else "DIGITAL"
        val safeLic = if (licenseType in listOf("STANDARD", "COMMERCIAL", "ENTERPRISE", "OPEN")) licenseType else "COMMERCIAL"
        db.collection("marketplaceListings").document(listingId).update(
            mapOf(
                "title" to cleanTitle,
                "description" to cleanDesc,
                "category" to safeCat,
                "priceCents" to priceCents.coerceAtLeast(0L),
                "currency" to currency.trim().uppercase().take(3).ifBlank { "EUR" },
                "licenseType" to safeLic,
                "published" to published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }

    suspend fun toggleListingPublished(listingId: String, published: Boolean): Result<Unit> = runCatching {
        requireUserId()
        db.collection("marketplaceListings").document(listingId).update(
            mapOf(
                "published" to published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }

    suspend fun deleteListing(listingId: String): Result<Unit> = runCatching {
        requireUserId()
        db.collection("marketplaceListings").document(listingId).delete().await()
        Unit
    }

    // --- LISTING REVIEWS & ORDER MESSAGES ---

    fun observeListingReviews(uid: String): Flow<List<ListingReview>> = flow {
        val path = "listingReviews"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ListingReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardStream(uid, path)
        )
    }

    suspend fun submitListingReview(listingId: String, rating: Long, comment: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        val user = auth.currentUser
        val buyerName = (user?.displayName ?: user?.email?.substringBefore("@") ?: "Client").take(80)
        val cleanComment = comment.trim().take(500)
        require(cleanComment.length >= 2) { "Commentaire trop court" }
        val reviewId = safeId("rev")
        db.collection("listingReviews").document(reviewId).set(
            mapOf(
                "listingId" to listingId,
                "buyerId" to uid,
                "buyerName" to buyerName,
                "rating" to rating.coerceIn(1L, 5L),
                "comment" to cleanComment,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }

    fun observeMyOrderMessages(uid: String): Flow<List<OrderMessage>> = flow {
        val path = "orderMessages"
        emitAll(
            db.collection(path)
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(OrderMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .guardStream(uid, path)
        )
    }

    suspend fun sendOrderMessage(order: CommerceOrder, text: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        val user = auth.currentUser
        val senderName = (user?.displayName ?: user?.email?.substringBefore("@") ?: "Member").take(80)
        val cleanText = text.trim().take(800)
        require(cleanText.isNotBlank()) { "Message vide" }
        val msgId = safeId("msg")
        db.collection("orderMessages").document(msgId).set(
            mapOf(
                "orderId" to order.id,
                "senderId" to uid,
                "senderName" to senderName,
                "text" to cleanText,
                "participantUids" to order.participantUids,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }

    // --- SUPPORT TICKETS & PLAN UPGRADES ---

    fun observeMyTickets(uid: String): Flow<List<SupportTicket>> = flow {
        val path = "supportTickets"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardStream(uid, path)
        )
    }

    fun observeAllTicketsForAdmin(uid: String): Flow<List<SupportTicket>> = flow {
        val path = "supportTickets"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardStream(uid, path)
        )
    }

    suspend fun createSupportTicket(
        orgId: String?,
        category: String,
        requestedPlan: String?,
        subject: String,
        description: String
    ): Result<Unit> = runCatching {
        val uid = requireUserId()
        val email = (auth.currentUser?.email ?: "$uid@uniorgex.local").take(200)
        val safeCat = if (category in listOf("SUPPORT", "PLAN_UPGRADE", "BILLING", "COMPLIANCE")) category else "SUPPORT"
        val cleanSubj = subject.trim().take(120)
        val cleanDesc = description.trim().take(1000)
        require(cleanSubj.length >= 2 && cleanDesc.length >= 2) { "Sujet ou description invalide" }
        val ticketId = safeId("tkt")
        val payload = mutableMapOf<String, Any?>(
            "userId" to uid,
            "userEmail" to email,
            "orgId" to orgId,
            "category" to safeCat,
            "requestedPlan" to requestedPlan?.takeIf { it in listOf("FREE", "PROFESSIONAL", "PREMIUM", "ENTERPRISE") },
            "subject" to cleanSubj,
            "description" to cleanDesc,
            "status" to "OPEN",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null } as Map<String, Any>
        db.collection("supportTickets").document(ticketId).set(payload).await()
        Unit
    }

    suspend fun resolveSupportTicket(
        ticket: SupportTicket,
        newStatus: String,
        adminNote: String?
    ): Result<Unit> = runCatching {
        requireUserId()
        val safeStatus = if (newStatus in listOf("IN_PROGRESS", "RESOLVED", "REJECTED")) newStatus else "RESOLVED"
        val updates = mutableMapOf<String, Any>(
            "status" to safeStatus,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        val cleanNote = adminNote?.trim()?.take(500).orEmpty()
        if (cleanNote.isNotBlank()) {
            updates["adminNote"] = cleanNote
        }
        db.collection("supportTickets").document(ticket.id).update(updates).await()

        if (safeStatus == "RESOLVED" && ticket.category == "PLAN_UPGRADE" && !ticket.requestedPlan.isNullOrBlank()) {
            db.collection("users").document(ticket.userId).update(
                mapOf(
                    "subscriptionPlan" to ticket.requestedPlan,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (!ticket.orgId.isNullOrBlank()) {
                db.collection("organizations").document(ticket.orgId).update(
                    mapOf(
                        "plan" to ticket.requestedPlan,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
        Unit
    }

    // --- CONTROL CENTER OVERSIGHT & LIVE 84M REGISTRY ---

    fun observeModuleStatuses(uid: String): Flow<Map<String, ModuleStatusOverride>> = flow {
        val path = "moduleStatuses"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ModuleStatusOverride::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .associateBy { it.moduleId }
                }
                .guardStream(uid, path)
        )
    }

    suspend fun updateModuleStatus(moduleId: String, status: String, builtScreens: Long): Result<Unit> = runCatching {
        requireUserId()
        val email = (auth.currentUser?.email ?: "owner@uniorgex.com").take(200)
        val safeStatus = if (status in listOf("VALIDATED", "IN_DEVELOPMENT", "DESIGN")) status else "VALIDATED"
        db.collection("moduleStatuses").document(moduleId).set(
            mapOf(
                "moduleId" to moduleId,
                "status" to safeStatus,
                "builtScreens" to builtScreens.coerceIn(0L, 50L),
                "updatedBy" to email,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }

    fun observeAllUsersForAdmin(uid: String): Flow<List<UserProfile>> = flow {
        val path = "users"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardStream(uid, path)
        )
    }

    fun observeAllOrganizationsForAdmin(uid: String): Flow<List<Organization>> = flow {
        val path = "organizations"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Organization::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardStream(uid, path)
        )
    }

    fun observeAllListingsForAdmin(uid: String): Flow<List<MarketplaceListing>> = flow {
        val path = "marketplaceListings"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MarketplaceListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardStream(uid, path)
        )
    }

    suspend fun adminSetUserPlan(targetUserId: String, plan: String): Result<Unit> = runCatching {
        requireUserId()
        val safePlan = if (plan in listOf("FREE", "PROFESSIONAL", "PREMIUM", "ENTERPRISE")) plan else "FREE"
        db.collection("users").document(targetUserId).update(
            mapOf(
                "subscriptionPlan" to safePlan,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }

    suspend fun deleteUserAccountProfile(): Result<Unit> = runCatching {
        val uid = requireUserId()
        db.collection("users").document(uid).delete().await()
        Unit
    }
}
