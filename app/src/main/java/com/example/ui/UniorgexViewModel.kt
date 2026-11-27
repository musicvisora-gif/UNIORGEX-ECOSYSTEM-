package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiGatewayRepository
import com.example.data.UniorgexExtendedRepository
import com.example.data.UniorgexRepository
import com.example.model.AiAssistantRole
import com.example.model.AiInteraction
import com.example.model.AuditLog
import com.example.model.BusinessRecord
import com.example.model.CartItem
import com.example.model.CommerceOrder
import com.example.model.ListingReview
import com.example.model.MarketplaceListing
import com.example.model.ModuleStatusOverride
import com.example.model.OrderMessage
import com.example.model.OrgInvitation
import com.example.model.Organization
import com.example.model.PlatformConfig
import com.example.model.SupportTicket
import com.example.model.UserProfile
import com.example.model.Workspace
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

class UniorgexViewModel(
    private val repository: UniorgexRepository,
    private val extendedRepo: UniorgexExtendedRepository,
    private val aiGateway: AiGatewayRepository,
    val currentUserId: String,
    val currentUserEmail: String?,
    val isVerifiedOwner: Boolean
) : ViewModel() {

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private var activeAiJob: Job? = null

    private fun <T> Flow<T>.toUiState(defaultError: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(UiState.Error(rootError.localizedMessage ?: defaultError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiState("Failed to load profile")

    val organizations: StateFlow<UiState<List<Organization>>> =
        repository.observeOrganizations(currentUserId).toUiState("Failed to load organizations")

    val workspaces: StateFlow<UiState<List<Workspace>>> =
        repository.observeWorkspaces(currentUserId).toUiState("Failed to load workspaces")

    val businessRecords: StateFlow<UiState<List<BusinessRecord>>> =
        repository.observeBusinessRecords(currentUserId).toUiState("Failed to load business records")

    val publishedListings: StateFlow<UiState<List<MarketplaceListing>>> =
        repository.observePublishedListings(currentUserId).toUiState("Failed to load marketplace")

    val myListings: StateFlow<UiState<List<MarketplaceListing>>> =
        repository.observeMyListings(currentUserId).toUiState("Failed to load seller listings")

    val myOrders: StateFlow<UiState<List<CommerceOrder>>> =
        repository.observeMyOrders(currentUserId).toUiState("Failed to load orders")

    val listingReviews: StateFlow<UiState<List<ListingReview>>> =
        extendedRepo.observeListingReviews(currentUserId).toUiState("Failed to load reviews")

    val orderMessages: StateFlow<UiState<List<OrderMessage>>> =
        extendedRepo.observeMyOrderMessages(currentUserId).toUiState("Failed to load order messages")

    val incomingInvitations: StateFlow<UiState<List<OrgInvitation>>> =
        extendedRepo.observeIncomingInvitations(currentUserId, currentUserEmail)
            .toUiState("Failed to load incoming invitations")

    val sentInvitations: StateFlow<UiState<List<OrgInvitation>>> =
        extendedRepo.observeSentInvitations(currentUserId)
            .toUiState("Failed to load sent invitations")

    val myTickets: StateFlow<UiState<List<SupportTicket>>> =
        extendedRepo.observeMyTickets(currentUserId).toUiState("Failed to load support tickets")

    val moduleStatuses: StateFlow<UiState<Map<String, ModuleStatusOverride>>> =
        extendedRepo.observeModuleStatuses(currentUserId).toUiState("Failed to load module registry")

    val adminOrders: StateFlow<UiState<List<CommerceOrder>>> =
        if (isVerifiedOwner) {
            repository.observeAllOrdersForAdmin(currentUserId).toUiState("Failed to load global orders")
        } else {
            MutableStateFlow<UiState<List<CommerceOrder>>>(UiState.Success(emptyList())).asStateFlow()
        }

    val adminUsers: StateFlow<UiState<List<UserProfile>>> =
        if (isVerifiedOwner) {
            extendedRepo.observeAllUsersForAdmin(currentUserId).toUiState("Failed to load global users")
        } else {
            MutableStateFlow<UiState<List<UserProfile>>>(UiState.Success(emptyList())).asStateFlow()
        }

    val adminOrganizations: StateFlow<UiState<List<Organization>>> =
        if (isVerifiedOwner) {
            extendedRepo.observeAllOrganizationsForAdmin(currentUserId).toUiState("Failed to load all organizations")
        } else {
            MutableStateFlow<UiState<List<Organization>>>(UiState.Success(emptyList())).asStateFlow()
        }

    val adminListings: StateFlow<UiState<List<MarketplaceListing>>> =
        if (isVerifiedOwner) {
            extendedRepo.observeAllListingsForAdmin(currentUserId).toUiState("Failed to load all listings")
        } else {
            MutableStateFlow<UiState<List<MarketplaceListing>>>(UiState.Success(emptyList())).asStateFlow()
        }

    val adminTickets: StateFlow<UiState<List<SupportTicket>>> =
        if (isVerifiedOwner) {
            extendedRepo.observeAllTicketsForAdmin(currentUserId).toUiState("Failed to load support tickets")
        } else {
            MutableStateFlow<UiState<List<SupportTicket>>>(UiState.Success(emptyList())).asStateFlow()
        }

    val auditLogs: StateFlow<UiState<List<AuditLog>>> =
        repository.observeAuditLogs(currentUserId).toUiState("Failed to load audit logs")

    val aiInteractions: StateFlow<UiState<List<AiInteraction>>> =
        repository.observeAiInteractions(currentUserId).toUiState("Failed to load AI logs")

    val platformConfig: StateFlow<UiState<PlatformConfig?>> =
        repository.observePlatformConfig(currentUserId).toUiState("Failed to load platform config")

    fun bootstrapProfile(language: String, themeMode: String, currency: String) {
        viewModelScope.launch {
            repository.ensureUserProfile(language, themeMode, currency)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Profile sync failed" }
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun notifyMessage(msg: String) {
        _statusBanner.value = msg
    }

    // --- CART & COMMERCE CHECKOUT ---

    fun addToCart(listing: MarketplaceListing) {
        _cartItems.update { current ->
            val idx = current.indexOfFirst { it.listing.id == listing.id }
            if (idx >= 0) {
                current.toMutableList().apply {
                    this[idx] = this[idx].copy(quantity = this[idx].quantity + 1)
                }
            } else {
                current + CartItem(listing = listing, quantity = 1)
            }
        }
        _statusBanner.value = "${listing.title} ajouté au panier."
    }

    fun removeFromCart(listingId: String) {
        _cartItems.update { current -> current.filterNot { it.listing.id == listingId } }
    }

    fun updateCartQuantity(listingId: String, delta: Int) {
        _cartItems.update { current ->
            current.mapNotNull { item ->
                if (item.listing.id != listingId) item
                else {
                    val next = item.quantity + delta
                    if (next <= 0) null else item.copy(quantity = next)
                }
            }
        }
    }

    fun checkoutCart(commissionRateBps: Long) {
        val items = _cartItems.value
        if (items.isEmpty()) return
        viewModelScope.launch {
            var successCount = 0
            items.forEach { cartItem ->
                repeat(cartItem.quantity) {
                    val res = repository.placeOrderWithCommission(cartItem.listing, commissionRateBps)
                    if (res.isSuccess) successCount++
                }
            }
            if (successCount > 0) {
                _cartItems.value = emptyList()
                _statusBanner.value = "$successCount commande(s) confirmée(s) avec clé de licence et commission ${commissionRateBps / 100.0}%."
            } else {
                _statusBanner.value = "Échec de validation du panier."
            }
        }
    }

    fun placeOrder(listing: MarketplaceListing, commissionRateBps: Long) {
        viewModelScope.launch {
            repository.placeOrderWithCommission(listing, commissionRateBps)
                .onSuccess { _statusBanner.value = "Commande confirmée (commission ${commissionRateBps / 100.0}%)." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur commande" }
        }
    }

    fun updateOrderStatus(orderId: String, status: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status)
                .onSuccess { _statusBanner.value = "Statut commande mis à jour: $status" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Action refusée par les règles" }
        }
    }

    fun sendOrderMessage(order: CommerceOrder, text: String) {
        viewModelScope.launch {
            extendedRepo.sendOrderMessage(order, text)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur envoi message" }
        }
    }

    fun submitListingReview(listingId: String, rating: Long, comment: String) {
        viewModelScope.launch {
            extendedRepo.submitListingReview(listingId, rating, comment)
                .onSuccess { _statusBanner.value = "Avis publié sur le catalogue." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur publication avis" }
        }
    }

    // --- ORGANIZATIONS, WORKSPACES & RBAC INVITATIONS ---

    fun selectOrgAndWorkspace(orgId: String, workspaceId: String?) {
        viewModelScope.launch {
            repository.setActiveOrgAndWorkspace(orgId, workspaceId)
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun createOrganization(name: String, sector: String, currency: String) {
        viewModelScope.launch {
            repository.createOrganization(name, sector, currency)
                .onSuccess { _statusBanner.value = "Organisation créée avec isolation dédiée." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur création organisation" }
        }
    }

    fun updateOrganization(orgId: String, name: String, sector: String, currency: String, status: String) {
        viewModelScope.launch {
            extendedRepo.updateOrganization(orgId, name, sector, currency, status)
                .onSuccess { _statusBanner.value = "Organisation mise à jour." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur mise à jour" }
        }
    }

    fun deleteOrganization(orgId: String) {
        viewModelScope.launch {
            extendedRepo.deleteOrganization(orgId)
                .onSuccess { _statusBanner.value = "Organisation supprimée." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Suppression refusée" }
        }
    }

    fun createWorkspace(orgId: String, name: String, division: String) {
        viewModelScope.launch {
            repository.createWorkspace(orgId, name, division)
                .onSuccess { _statusBanner.value = "Workspace créé." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur création workspace" }
        }
    }

    fun updateWorkspace(workspaceId: String, name: String, division: String, status: String) {
        viewModelScope.launch {
            extendedRepo.updateWorkspace(workspaceId, name, division, status)
                .onSuccess { _statusBanner.value = "Workspace mis à jour." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur mise à jour workspace" }
        }
    }

    fun inviteMemberToOrg(orgId: String, orgName: String, invitedEmail: String, role: String) {
        viewModelScope.launch {
            extendedRepo.inviteMemberToOrg(orgId, orgName, invitedEmail, role)
                .onSuccess { _statusBanner.value = "Invitation RBAC ($role) envoyée à $invitedEmail." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur invitation" }
        }
    }

    fun acceptInvitation(invite: OrgInvitation) {
        viewModelScope.launch {
            extendedRepo.acceptOrgInvitation(invite)
                .onSuccess { _statusBanner.value = "Vous avez rejoint ${invite.orgName} (${invite.role})." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur acceptation invitation" }
        }
    }

    fun revokeInvitation(invite: OrgInvitation) {
        viewModelScope.launch {
            extendedRepo.revokeOrgInvitation(invite)
                .onSuccess { _statusBanner.value = "Invitation révoquée." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur révocation" }
        }
    }

    // --- BUSINESS ERP RECORDS ---

    fun createBusinessRecord(
        orgId: String,
        workspaceId: String,
        moduleCode: String,
        title: String,
        referenceCode: String,
        counterparty: String,
        amountCents: Long,
        currency: String,
        notes: String?
    ) {
        viewModelScope.launch {
            repository.createBusinessRecord(
                orgId = orgId,
                workspaceId = workspaceId,
                moduleCode = moduleCode,
                title = title,
                referenceCode = referenceCode,
                counterparty = counterparty,
                amountCents = amountCents,
                currency = currency,
                notes = notes
            )
                .onSuccess { _statusBanner.value = "Enregistrement ERP sauvegardé." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur enregistrement ERP" }
        }
    }

    fun updateBusinessRecord(
        recordId: String,
        moduleCode: String,
        title: String,
        referenceCode: String,
        counterparty: String,
        amountCents: Long,
        currency: String,
        status: String,
        notes: String?
    ) {
        viewModelScope.launch {
            extendedRepo.updateBusinessRecord(
                recordId, moduleCode, title, referenceCode, counterparty, amountCents, currency, status, notes
            )
                .onSuccess { _statusBanner.value = "Enregistrement ERP mis à jour." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur mise à jour ERP" }
        }
    }

    fun deleteBusinessRecord(recordId: String) {
        viewModelScope.launch {
            extendedRepo.deleteBusinessRecord(recordId)
                .onSuccess { _statusBanner.value = "Enregistrement ERP supprimé." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur suppression" }
        }
    }

    fun advanceBusinessRecordStatus(recordId: String, nextStatus: String) {
        viewModelScope.launch {
            repository.advanceBusinessRecordStatus(recordId, nextStatus)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur mise à jour statut" }
        }
    }

    // --- LISTINGS ---

    fun createListing(
        orgId: String?,
        title: String,
        description: String,
        category: String,
        priceCents: Long,
        currency: String,
        licenseType: String
    ) {
        viewModelScope.launch {
            repository.createListing(orgId, title, description, category, priceCents, currency, licenseType)
                .onSuccess { _statusBanner.value = "Offre publiée sur UNIORGEX Commerce." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur publication offre" }
        }
    }

    fun updateListing(
        listingId: String,
        title: String,
        description: String,
        category: String,
        priceCents: Long,
        currency: String,
        licenseType: String,
        published: Boolean
    ) {
        viewModelScope.launch {
            extendedRepo.updateListing(listingId, title, description, category, priceCents, currency, licenseType, published)
                .onSuccess { _statusBanner.value = "Offre mise à jour." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur mise à jour offre" }
        }
    }

    fun toggleListingPublished(listingId: String, published: Boolean) {
        viewModelScope.launch {
            extendedRepo.toggleListingPublished(listingId, published)
                .onSuccess { _statusBanner.value = if (published) "Offre publiée." else "Offre mise en pause." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Action refusée" }
        }
    }

    fun deleteListing(listingId: String) {
        viewModelScope.launch {
            extendedRepo.deleteListing(listingId)
                .onSuccess { _statusBanner.value = "Offre supprimée." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur suppression offre" }
        }
    }

    // --- SUPPORT, PLANS & ACCOUNT ---

    fun createSupportTicket(
        orgId: String?,
        category: String,
        requestedPlan: String?,
        subject: String,
        description: String
    ) {
        viewModelScope.launch {
            extendedRepo.createSupportTicket(orgId, category, requestedPlan, subject, description)
                .onSuccess { _statusBanner.value = "Demande transmise au Support / Control Center." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur création ticket" }
        }
    }

    fun resolveSupportTicket(ticket: SupportTicket, newStatus: String, adminNote: String?) {
        viewModelScope.launch {
            extendedRepo.resolveSupportTicket(ticket, newStatus, adminNote)
                .onSuccess { _statusBanner.value = "Ticket mis à jour ($newStatus)." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Action refusée" }
        }
    }

    fun updateProfilePreferences(
        displayName: String,
        jobTitle: String?,
        language: String,
        themeMode: String,
        currency: String,
        mfaEnforced: Boolean,
        activeOrgId: String?,
        activeWorkspaceId: String?
    ) {
        viewModelScope.launch {
            repository.updateUserProfile(
                displayName = displayName,
                jobTitle = jobTitle,
                language = language,
                themeMode = themeMode,
                preferredCurrency = currency,
                mfaEnforced = mfaEnforced,
                activeOrgId = activeOrgId,
                activeWorkspaceId = activeWorkspaceId
            )
                .onSuccess { _statusBanner.value = "Préférences enregistrées." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur sauvegarde profil" }
        }
    }

    fun deleteAccountAndSignOut(onAfterDelete: () -> Unit) {
        viewModelScope.launch {
            extendedRepo.deleteUserAccountProfile()
                .onSuccess { onAfterDelete() }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Erreur suppression profil" }
        }
    }

    // --- CONTROL CENTER ADMIN ---

    fun updatePlatformConfig(
        commissionRateBps: Long,
        baseCurrency: String,
        maintenanceMode: Boolean,
        aiGatewayEnabled: Boolean
    ) {
        viewModelScope.launch {
            repository.upsertPlatformConfig(commissionRateBps, baseCurrency, maintenanceMode, aiGatewayEnabled)
                .onSuccess { _statusBanner.value = "Configuration globale mise à jour." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Accès refusé" }
        }
    }

    fun updateModuleStatus(moduleId: String, status: String, builtScreens: Long) {
        viewModelScope.launch {
            extendedRepo.updateModuleStatus(moduleId, status, builtScreens)
                .onSuccess { _statusBanner.value = "Statut $moduleId mis à jour ($status)." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Accès refusé" }
        }
    }

    fun adminSetUserPlan(targetUserId: String, plan: String) {
        viewModelScope.launch {
            extendedRepo.adminSetUserPlan(targetUserId, plan)
                .onSuccess { _statusBanner.value = "Formule utilisateur mise à jour: $plan" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Accès refusé" }
        }
    }

    // --- AI GATEWAY ---

    fun askAiGateway(
        role: AiAssistantRole,
        prompt: String,
        languageCode: String,
        activeOrgId: String?,
        contextSummary: String
    ) {
        if (prompt.isBlank()) return
        activeAiJob?.cancel()
        activeAiJob = viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            var finalOutput = ""
            try {
                aiGateway.streamAssistantResponse(role, prompt, contextSummary, languageCode)
                    .collect { partial ->
                        finalOutput = partial
                        _aiState.value = AiUiState.Streaming(partial)
                    }
                _aiState.value = AiUiState.Success(finalOutput)
                repository.recordAiInteraction(
                    orgId = activeOrgId,
                    assistantRole = role.code,
                    modelName = AiGatewayRepository.DEFAULT_MODEL_NAME,
                    promptPreview = prompt,
                    responsePreview = finalOutput
                )
            } catch (e: TimeoutCancellationException) {
                _aiState.value = AiUiState.Error("Timeout (60s) dépassé. Veuillez réessayer.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiState.value = AiUiState.Error(e.localizedMessage ?: "Erreur Passerelle IA")
            }
        }
    }

    fun resetAiState() {
        _aiState.value = AiUiState.Idle
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
