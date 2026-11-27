package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val jobTitle: String? = null,
    val language: String = "fr",
    val themeMode: String = "dark",
    val preferredCurrency: String = "EUR",
    val activeOrgId: String? = null,
    val activeWorkspaceId: String? = null,
    val mfaEnforced: Boolean = true,
    val subscriptionPlan: String = "FREE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Organization(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val sector: String = "",
    val currency: String = "EUR",
    val plan: String = "FREE",
    val status: String = "ACTIVE",
    val memberUids: List<String> = emptyList(),
    val invitedEmails: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Workspace(
    @DocumentId val id: String = "",
    val orgId: String = "",
    val ownerId: String = "",
    val name: String = "",
    val division: String = "BUSINESS",
    val status: String = "ACTIVE",
    val memberUids: List<String> = emptyList(),
    val enabledModules: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BusinessRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orgId: String = "",
    val workspaceId: String = "",
    val moduleCode: String = "SALES",
    val title: String = "",
    val referenceCode: String = "",
    val counterparty: String = "",
    val amountCents: Long = 0L,
    val currency: String = "EUR",
    val status: String = "ACTIVE",
    val notes: String? = null,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MarketplaceListing(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val orgId: String? = null,
    val title: String = "",
    val description: String = "",
    val category: String = "DIGITAL",
    val priceCents: Long = 0L,
    val currency: String = "EUR",
    val licenseType: String = "COMMERCIAL",
    val published: Boolean = true,
    val salesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommerceOrder(
    @DocumentId val id: String = "",
    val buyerId: String = "",
    val sellerId: String = "",
    val listingId: String = "",
    val listingTitle: String = "",
    val grossAmountCents: Long = 0L,
    val currency: String = "EUR",
    val commissionRateBps: Long = 500L,
    val commissionAmountCents: Long = 0L,
    val netSellerAmountCents: Long = 0L,
    val status: String = "CONFIRMED",
    val licenseKey: String = "",
    val participantUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orgId: String? = null,
    val actorEmail: String = "",
    val action: String = "",
    val division: String = "CORE",
    val module: String = "",
    val severity: String = "INFO",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiInteraction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orgId: String? = null,
    val assistantRole: String = "",
    val modelName: String = "gemini-3.8-flash",
    val promptPreview: String = "",
    val responsePreview: String = "",
    val estimatedTokens: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlatformConfig(
    @DocumentId val id: String = "",
    val commissionRateBps: Long = 500L,
    val baseCurrency: String = "EUR",
    val maintenanceMode: Boolean = false,
    val aiGatewayEnabled: Boolean = true,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrgInvitation(
    @DocumentId val id: String = "",
    val orgId: String = "",
    val orgName: String = "",
    val invitedEmail: String = "",
    val role: String = "MEMBER",
    val invitedByUid: String = "",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ListingReview(
    @DocumentId val id: String = "",
    val listingId: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrderMessage(
    @DocumentId val id: String = "",
    val orderId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val participantUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val orgId: String? = null,
    val category: String = "SUPPORT",
    val requestedPlan: String? = null,
    val subject: String = "",
    val description: String = "",
    val status: String = "OPEN",
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ModuleStatusOverride(
    @DocumentId val id: String = "",
    val moduleId: String = "",
    val status: String = "VALIDATED",
    val builtScreens: Long = 20L,
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CartItem(
    val listing: MarketplaceListing,
    val quantity: Int = 1
)

