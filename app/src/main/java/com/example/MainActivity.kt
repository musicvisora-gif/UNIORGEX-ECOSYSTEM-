package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.AiGatewayRepository
import com.example.data.PreferencesRepository
import com.example.data.UniorgexExtendedRepository
import com.example.data.UniorgexRepository
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.stringsFor
import com.example.model.AiAssistantRole
import com.example.model.BusinessRecord
import com.example.model.CommerceOrder
import com.example.model.EcosystemCatalog
import com.example.model.MarketplaceListing
import com.example.model.Organization
import com.example.model.UniorgexDivision
import com.example.model.UniorgexModuleSpec
import com.example.model.Workspace
import com.example.security.AuthManager
import com.example.security.configureAppCheck
import com.example.ui.UiState
import com.example.ui.UniorgexViewModel
import com.example.ui.components.UniorgexTopBar
import com.example.ui.screens.AiGatewayModal
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BusinessScreen
import com.example.ui.screens.CartCheckoutDialog
import com.example.ui.screens.CatalogHomeScreen
import com.example.ui.screens.CommerceScreen
import com.example.ui.screens.ControlCenterScreen
import com.example.ui.screens.CoreScreen
import com.example.ui.screens.CreateBusinessRecordDialog
import com.example.ui.screens.CreateOrEditListingDialog
import com.example.ui.screens.CreateOrganizationDialog
import com.example.ui.screens.CreateSupportTicketDialog
import com.example.ui.screens.CreateWorkspaceDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EditOrganizationDialog
import com.example.ui.screens.EditWorkspaceDialog
import com.example.ui.screens.InviteMemberDialog
import com.example.ui.screens.ModuleDetailDialog
import com.example.ui.screens.OrderMessagesDialog
import com.example.ui.screens.SubmitReviewDialog
import com.example.ui.theme.UniorgexTheme
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

private enum class MainTab(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    CATALOGS("catalogs", Icons.Filled.Apps, Icons.Outlined.Apps),
    DASHBOARD("dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    CORE("core", Icons.Filled.Hub, Icons.Outlined.Hub),
    BUSINESS("business", Icons.Filled.BusinessCenter, Icons.Outlined.BusinessCenter),
    COMMERCE("commerce", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    CONTROL_CENTER("control_center", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        val prefsRepo = PreferencesRepository(applicationContext)

        setContent {
            val languageCode by prefsRepo.languageFlow.collectAsState(initial = "fr")
            val themeMode by prefsRepo.themeModeFlow.collectAsState(initial = "dark")
            val preferredCurrency by prefsRepo.currencyFlow.collectAsState(initial = "EUR")
            val currentUser by AuthManager.authStateFlow().collectAsState(initial = null)
            val scope = rememberCoroutineScope()

            val currentLanguage = AppLanguage.fromCode(languageCode)
            val strings = remember(currentLanguage) { stringsFor(currentLanguage) }

            CompositionLocalProvider(LocalStrings provides strings) {
                UniorgexTheme(themeMode = themeMode) {
                    val user = currentUser
                    if (user == null) {
                        AuthScreen(
                            currentLanguage = currentLanguage,
                            onToggleLanguage = {
                                val next = if (currentLanguage == AppLanguage.FR) "en" else "fr"
                                scope.launch { prefsRepo.setLanguage(next) }
                            },
                            onAuthSuccess = {}
                        )
                    } else {
                        AuthenticatedUniorgexApp(
                            user = user,
                            currentLanguage = currentLanguage,
                            themeMode = themeMode,
                            preferredCurrency = preferredCurrency,
                            onLanguageChanged = { code -> scope.launch { prefsRepo.setLanguage(code) } },
                            onThemeModeChanged = { mode -> scope.launch { prefsRepo.setThemeMode(mode) } },
                            onCurrencyChanged = { code -> scope.launch { prefsRepo.setPreferredCurrency(code) } }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedUniorgexApp(
    user: FirebaseUser,
    currentLanguage: AppLanguage,
    themeMode: String,
    preferredCurrency: String,
    onLanguageChanged: (String) -> Unit,
    onThemeModeChanged: (String) -> Unit,
    onCurrencyChanged: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val isVerifiedOwner = AuthManager.isVerifiedOwner(user)

    val viewModel = remember(user.uid, isVerifiedOwner) {
        UniorgexViewModel(
            repository = UniorgexRepository(context.applicationContext),
            extendedRepo = UniorgexExtendedRepository(context.applicationContext),
            aiGateway = AiGatewayRepository(),
            currentUserId = user.uid,
            currentUserEmail = user.email,
            isVerifiedOwner = isVerifiedOwner
        )
    }

    LaunchedEffect(user.uid) {
        viewModel.bootstrapProfile(currentLanguage.code, themeMode, preferredCurrency)
    }

    val userProfileState by viewModel.userProfile.collectAsState()
    val organizationsState by viewModel.organizations.collectAsState()
    val workspacesState by viewModel.workspaces.collectAsState()
    val businessRecordsState by viewModel.businessRecords.collectAsState()
    val publishedListingsState by viewModel.publishedListings.collectAsState()
    val myListingsState by viewModel.myListings.collectAsState()
    val myOrdersState by viewModel.myOrders.collectAsState()
    val listingReviewsState by viewModel.listingReviews.collectAsState()
    val orderMessagesState by viewModel.orderMessages.collectAsState()
    val incomingInvitationsState by viewModel.incomingInvitations.collectAsState()
    val sentInvitationsState by viewModel.sentInvitations.collectAsState()
    val myTicketsState by viewModel.myTickets.collectAsState()
    val moduleStatusesState by viewModel.moduleStatuses.collectAsState()
    val adminOrdersState by viewModel.adminOrders.collectAsState()
    val adminUsersState by viewModel.adminUsers.collectAsState()
    val adminOrganizationsState by viewModel.adminOrganizations.collectAsState()
    val adminListingsState by viewModel.adminListings.collectAsState()
    val adminTicketsState by viewModel.adminTickets.collectAsState()
    val auditLogsState by viewModel.auditLogs.collectAsState()
    val aiInteractionsState by viewModel.aiInteractions.collectAsState()
    val platformConfigState by viewModel.platformConfig.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val statusBanner by viewModel.statusBanner.collectAsState()
    val aiState by viewModel.aiState.collectAsState()

    val resolvedModules = remember(moduleStatusesState) {
        val overrides = (moduleStatusesState as? UiState.Success)?.data.orEmpty()
        EcosystemCatalog.resolveModules(overrides)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val message = statusBanner
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearBanner()
        }
    }

    val profile = (userProfileState as? UiState.Success)?.data
    val orgs = (organizationsState as? UiState.Success)?.data.orEmpty()
    val workspaces = (workspacesState as? UiState.Success)?.data.orEmpty()
    val activeOrg = orgs.firstOrNull { it.id == profile?.activeOrgId } ?: orgs.firstOrNull()
    val activeWorkspace = workspaces.firstOrNull { it.id == profile?.activeWorkspaceId && (activeOrg == null || it.orgId == activeOrg.id) }
        ?: workspaces.firstOrNull { activeOrg == null || it.orgId == activeOrg.id }

    val config = (platformConfigState as? UiState.Success)?.data
    val commissionRateBps = config?.commissionRateBps ?: 500L
    val cartCount = cartItems.sumOf { it.quantity }

    var activeTab by rememberSaveable { mutableStateOf(MainTab.CATALOGS) }
    var businessDeepLinkModuleCode by rememberSaveable { mutableStateOf<String?>(null) }

    var aiModalRole by remember { mutableStateOf<AiAssistantRole?>(null) }
    var showCreateOrgDialog by remember { mutableStateOf(false) }
    var editOrgDialog by remember { mutableStateOf<Organization?>(null) }
    var createWorkspaceForOrgId by remember { mutableStateOf<String?>(null) }
    var editWorkspaceDialog by remember { mutableStateOf<Workspace?>(null) }
    var inviteMemberOrg by remember { mutableStateOf<Organization?>(null) }

    var createRecordModuleCode by remember { mutableStateOf<String?>(null) }
    var editBusinessRecord by remember { mutableStateOf<BusinessRecord?>(null) }

    var showCreateListingDialog by remember { mutableStateOf(false) }
    var editListingDialog by remember { mutableStateOf<MarketplaceListing?>(null) }
    var showCartDialog by remember { mutableStateOf(false) }
    var activeOrderForMessages by remember { mutableStateOf<CommerceOrder?>(null) }
    var reviewOrderDialog by remember { mutableStateOf<CommerceOrder?>(null) }

    var selectedModuleForDetail by remember { mutableStateOf<UniorgexModuleSpec?>(null) }
    var showSupportTicketDialog by remember { mutableStateOf(false) }
    var ticketInitialCategory by remember { mutableStateOf("SUPPORT") }
    var ticketRequestedPlan by remember { mutableStateOf<String?>(null) }

    if (activeTab != MainTab.CATALOGS) {
        BackHandler { activeTab = MainTab.CATALOGS }
    }

    val navigateToDivision: (UniorgexDivision) -> Unit = { division ->
        activeTab = when (division) {
            UniorgexDivision.CORE -> MainTab.CORE
            UniorgexDivision.BUSINESS -> MainTab.BUSINESS
            UniorgexDivision.COMMERCE -> MainTab.COMMERCE
            UniorgexDivision.CONTROL_CENTER -> MainTab.CONTROL_CENTER
        }
    }

    val tabLabel: (MainTab) -> String = { tab ->
        when (tab) {
            MainTab.CATALOGS -> strings.navCatalogs
            MainTab.DASHBOARD -> strings.navDashboard
            MainTab.CORE -> strings.navCore
            MainTab.BUSINESS -> strings.navBusiness
            MainTab.COMMERCE -> strings.navCommerce
            MainTab.CONTROL_CENTER -> strings.navControlCenter
        }
    }

    val ecosystemContextSummary = remember(
        activeOrg?.name,
        activeWorkspace?.name,
        orgs.size,
        commissionRateBps
    ) {
        "ActiveOrg=${activeOrg?.name ?: "None"}, ActiveWorkspace=${activeWorkspace?.name ?: "None"}, Orgs=${orgs.size}, CommissionBps=$commissionRateBps"
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useNavigationRail = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                UniorgexTopBar(
                    activeOrgName = activeOrg?.name,
                    currentLanguage = currentLanguage,
                    onToggleLanguage = {
                        val next = if (currentLanguage == AppLanguage.FR) "en" else "fr"
                        onLanguageChanged(next)
                    },
                    onOpenAiGateway = { aiModalRole = AiAssistantRole.EXECUTIVE },
                    onOpenOrganizationPicker = { activeTab = MainTab.CORE }
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel(tab)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tabLabel(tab),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel(tab)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tabLabel(tab),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("rail_tab_${tab.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 960.dp)
                            .fillMaxSize()
                    ) {
                        when (activeTab) {
                            MainTab.CATALOGS -> CatalogHomeScreen(
                                listingsState = publishedListingsState,
                                reviewsState = listingReviewsState,
                                resolvedModules = resolvedModules,
                                currentPlan = profile?.subscriptionPlan ?: "FREE",
                                cartCount = cartCount,
                                commissionRateBps = commissionRateBps,
                                onNavigateDivision = navigateToDivision,
                                onSelectModule = { mod -> selectedModuleForDetail = mod },
                                onAddToCart = { listing -> viewModel.addToCart(listing) },
                                onOpenCart = { showCartDialog = true },
                                onOrderListing = { listing -> viewModel.placeOrder(listing, commissionRateBps) },
                                onLaunchAiRole = { role -> aiModalRole = role },
                                onOpenPublishListing = { showCreateListingDialog = true },
                                onRequestPlanUpgrade = { planCode ->
                                    ticketInitialCategory = "PLAN_UPGRADE"
                                    ticketRequestedPlan = planCode
                                    showSupportTicketDialog = true
                                }
                            )

                            MainTab.DASHBOARD -> DashboardScreen(
                                organizationsState = organizationsState,
                                workspacesState = workspacesState,
                                businessRecordsState = businessRecordsState,
                                ordersState = myOrdersState,
                                auditLogsState = auditLogsState,
                                resolvedModules = resolvedModules,
                                activeOrg = activeOrg,
                                activeWorkspace = activeWorkspace,
                                commissionRateBps = commissionRateBps,
                                preferredCurrency = preferredCurrency,
                                cartCount = cartCount,
                                aiState = aiState,
                                onGenerateAiBrief = {
                                    viewModel.askAiGateway(
                                        role = AiAssistantRole.EXECUTIVE,
                                        prompt = if (currentLanguage == AppLanguage.FR) {
                                            "Génère un briefing exécutif synthétique sur la santé des divisions Core, Business et Commerce."
                                        } else {
                                            "Generate an executive summary across Core, Business, and Commerce divisions."
                                        },
                                        languageCode = currentLanguage.code,
                                        activeOrgId = activeOrg?.id,
                                        contextSummary = ecosystemContextSummary
                                    )
                                },
                                onCreateOrganization = { showCreateOrgDialog = true },
                                onCreateBusinessRecord = { createRecordModuleCode = "BIZ-01" },
                                onCreateListing = { showCreateListingDialog = true },
                                onOpenSupportTicket = {
                                    ticketInitialCategory = "SUPPORT"
                                    ticketRequestedPlan = null
                                    showSupportTicketDialog = true
                                },
                                onOpenCart = { showCartDialog = true },
                                onNavigateDivision = navigateToDivision
                            )

                            MainTab.CORE -> CoreScreen(
                                currentUserId = user.uid,
                                userProfileState = userProfileState,
                                organizationsState = organizationsState,
                                workspacesState = workspacesState,
                                incomingInvitationsState = incomingInvitationsState,
                                sentInvitationsState = sentInvitationsState,
                                myTicketsState = myTicketsState,
                                auditLogsState = auditLogsState,
                                activeOrgId = activeOrg?.id,
                                activeWorkspaceId = activeWorkspace?.id,
                                currentLanguage = currentLanguage,
                                currentThemeMode = themeMode,
                                currentCurrency = preferredCurrency,
                                onSelectOrgAndWorkspace = { orgId, wsId ->
                                    viewModel.selectOrgAndWorkspace(orgId, wsId)
                                },
                                onOpenCreateOrg = { showCreateOrgDialog = true },
                                onEditOrg = { org -> editOrgDialog = org },
                                onDeleteOrg = { org -> viewModel.deleteOrganization(org.id) },
                                onOpenCreateWorkspace = { orgId -> createWorkspaceForOrgId = orgId },
                                onEditWorkspace = { ws -> editWorkspaceDialog = ws },
                                onOpenInviteMember = { org -> inviteMemberOrg = org },
                                onAcceptInvitation = { inv -> viewModel.acceptInvitation(inv) },
                                onRevokeInvitation = { inv -> viewModel.revokeInvitation(inv) },
                                onOpenSupportTicket = {
                                    ticketInitialCategory = "SUPPORT"
                                    ticketRequestedPlan = null
                                    showSupportTicketDialog = true
                                },
                                onExportAuditJson = { _ ->
                                    viewModel.notifyMessage(
                                        if (currentLanguage == AppLanguage.FR) "Journal d'audit JSON copié dans le presse-papiers."
                                        else "Audit log JSON copied to clipboard."
                                    )
                                },
                                onSavePreferences = { displayName, jobTitle, lang, theme, curr, mfa ->
                                    onLanguageChanged(lang)
                                    onThemeModeChanged(theme)
                                    onCurrencyChanged(curr)
                                    viewModel.updateProfilePreferences(
                                        displayName = displayName,
                                        jobTitle = jobTitle,
                                        language = lang,
                                        themeMode = theme,
                                        currency = curr,
                                        mfaEnforced = mfa,
                                        activeOrgId = activeOrg?.id,
                                        activeWorkspaceId = activeWorkspace?.id
                                    )
                                },
                                onDeleteAccount = {
                                    viewModel.deleteAccountAndSignOut {
                                        AuthManager.signOut(credentialManager, scope)
                                    }
                                },
                                onSignOut = {
                                    AuthManager.signOut(credentialManager, scope)
                                }
                            )

                            MainTab.BUSINESS -> BusinessScreen(
                                businessRecordsState = businessRecordsState,
                                activeOrg = activeOrg,
                                activeWorkspace = activeWorkspace,
                                initialSelectedModuleCode = businessDeepLinkModuleCode,
                                onCreateOrganization = { showCreateOrgDialog = true },
                                onCreateBusinessRecord = { defaultModule -> createRecordModuleCode = defaultModule },
                                onEditBusinessRecord = { record -> editBusinessRecord = record },
                                onDeleteBusinessRecord = { recordId -> viewModel.deleteBusinessRecord(recordId) },
                                onAdvanceStatus = { recordId, nextStatus ->
                                    viewModel.advanceBusinessRecordStatus(recordId, nextStatus)
                                },
                                onLaunchAiAdvisor = { role -> aiModalRole = role }
                            )

                            MainTab.COMMERCE -> CommerceScreen(
                                currentUserId = user.uid,
                                publishedListingsState = publishedListingsState,
                                myListingsState = myListingsState,
                                myOrdersState = myOrdersState,
                                reviewsState = listingReviewsState,
                                cartCount = cartCount,
                                commissionRateBps = commissionRateBps,
                                preferredCurrency = preferredCurrency,
                                onOpenPublishListing = { showCreateListingDialog = true },
                                onEditListing = { listing -> editListingDialog = listing },
                                onToggleListingPublished = { listingId, pub ->
                                    viewModel.toggleListingPublished(listingId, pub)
                                },
                                onDeleteListing = { listingId -> viewModel.deleteListing(listingId) },
                                onAddToCart = { listing -> viewModel.addToCart(listing) },
                                onOpenCart = { showCartDialog = true },
                                onOrderListing = { listing -> viewModel.placeOrder(listing, commissionRateBps) },
                                onUpdateOrderStatus = { orderId, status ->
                                    viewModel.updateOrderStatus(orderId, status)
                                },
                                onOpenOrderMessages = { order -> activeOrderForMessages = order },
                                onOpenReviewOrder = { order -> reviewOrderDialog = order },
                                onLaunchAiStudio = { role -> aiModalRole = role }
                            )

                            MainTab.CONTROL_CENTER -> ControlCenterScreen(
                                isVerifiedOwner = isVerifiedOwner,
                                platformConfigState = platformConfigState,
                                adminOrdersState = adminOrdersState,
                                adminUsersState = adminUsersState,
                                adminOrganizationsState = adminOrganizationsState,
                                adminListingsState = adminListingsState,
                                adminTicketsState = adminTicketsState,
                                resolvedModules = resolvedModules,
                                aiInteractionsState = aiInteractionsState,
                                aiState = aiState,
                                onSavePlatformConfig = { bps, baseCurr, maintenance, aiEnabled ->
                                    viewModel.updatePlatformConfig(bps, baseCurr, maintenance, aiEnabled)
                                },
                                onResolveOrderDispute = { orderId, status ->
                                    viewModel.updateOrderStatus(orderId, status)
                                },
                                onResolveTicket = { ticket, newStatus, note ->
                                    viewModel.resolveSupportTicket(ticket, newStatus, note)
                                },
                                onSetUserPlan = { uid, plan ->
                                    viewModel.adminSetUserPlan(uid, plan)
                                },
                                onToggleListingPublished = { listingId, pub ->
                                    viewModel.toggleListingPublished(listingId, pub)
                                },
                                onDeleteListing = { listingId -> viewModel.deleteListing(listingId) },
                                onUpdateModuleStatus = { modId, st, screens ->
                                    viewModel.updateModuleStatus(modId, st, screens)
                                },
                                onSendAiPrompt = { role, promptText ->
                                    viewModel.askAiGateway(
                                        role = role,
                                        prompt = promptText,
                                        languageCode = currentLanguage.code,
                                        activeOrgId = activeOrg?.id,
                                        contextSummary = ecosystemContextSummary
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    aiModalRole?.let { initialRole ->
        AiGatewayModal(
            initialRole = initialRole,
            aiState = aiState,
            onSendPrompt = { role, prompt ->
                viewModel.askAiGateway(
                    role = role,
                    prompt = prompt,
                    languageCode = currentLanguage.code,
                    activeOrgId = activeOrg?.id,
                    contextSummary = ecosystemContextSummary
                )
            },
            onDismiss = {
                viewModel.resetAiState()
                aiModalRole = null
            }
        )
    }

    if (showCreateOrgDialog) {
        CreateOrganizationDialog(
            defaultCurrency = preferredCurrency,
            onConfirm = { name, sector, currency ->
                viewModel.createOrganization(name, sector, currency)
                showCreateOrgDialog = false
            },
            onDismiss = { showCreateOrgDialog = false }
        )
    }

    editOrgDialog?.let { org ->
        EditOrganizationDialog(
            org = org,
            onConfirm = { name, sector, currency, status ->
                viewModel.updateOrganization(org.id, name, sector, currency, status)
                editOrgDialog = null
            },
            onDismiss = { editOrgDialog = null }
        )
    }

    createWorkspaceForOrgId?.let { orgId ->
        CreateWorkspaceDialog(
            onConfirm = { name, division ->
                viewModel.createWorkspace(orgId, name, division)
                createWorkspaceForOrgId = null
            },
            onDismiss = { createWorkspaceForOrgId = null }
        )
    }

    editWorkspaceDialog?.let { ws ->
        EditWorkspaceDialog(
            workspace = ws,
            onConfirm = { name, division, status ->
                viewModel.updateWorkspace(ws.id, name, division, status)
                editWorkspaceDialog = null
            },
            onDismiss = { editWorkspaceDialog = null }
        )
    }

    inviteMemberOrg?.let { org ->
        InviteMemberDialog(
            org = org,
            onConfirm = { email, role ->
                viewModel.inviteMemberToOrg(org.id, org.name, email, role)
                inviteMemberOrg = null
            },
            onDismiss = { inviteMemberOrg = null }
        )
    }

    createRecordModuleCode?.let { moduleCode ->
        val org = activeOrg
        val ws = activeWorkspace
        if (org != null && ws != null) {
            CreateBusinessRecordDialog(
                initialModuleCode = moduleCode,
                defaultCurrency = org.currency,
                onConfirm = { code, title, ref, counterparty, cents, curr, _, notes ->
                    viewModel.createBusinessRecord(
                        orgId = org.id,
                        workspaceId = ws.id,
                        moduleCode = code,
                        title = title,
                        referenceCode = ref,
                        counterparty = counterparty,
                        amountCents = cents,
                        currency = curr,
                        notes = notes
                    )
                    createRecordModuleCode = null
                },
                onDismiss = { createRecordModuleCode = null }
            )
        } else {
            createRecordModuleCode = null
            showCreateOrgDialog = true
        }
    }

    editBusinessRecord?.let { rec ->
        CreateBusinessRecordDialog(
            initialModuleCode = rec.moduleCode,
            defaultCurrency = rec.currency,
            existingRecord = rec,
            onConfirm = { code, title, ref, counterparty, cents, curr, status, notes ->
                viewModel.updateBusinessRecord(
                    recordId = rec.id,
                    moduleCode = code,
                    title = title,
                    referenceCode = ref,
                    counterparty = counterparty,
                    amountCents = cents,
                    currency = curr,
                    status = status,
                    notes = notes
                )
                editBusinessRecord = null
            },
            onDismiss = { editBusinessRecord = null }
        )
    }

    if (showCreateListingDialog) {
        CreateOrEditListingDialog(
            defaultCurrency = preferredCurrency,
            onConfirm = { title, desc, category, cents, curr, license, _ ->
                viewModel.createListing(
                    orgId = activeOrg?.id,
                    title = title,
                    description = desc,
                    category = category,
                    priceCents = cents,
                    currency = curr,
                    licenseType = license
                )
                showCreateListingDialog = false
            },
            onDismiss = { showCreateListingDialog = false }
        )
    }

    editListingDialog?.let { listing ->
        CreateOrEditListingDialog(
            defaultCurrency = listing.currency,
            existingListing = listing,
            onConfirm = { title, desc, category, cents, curr, license, published ->
                viewModel.updateListing(
                    listingId = listing.id,
                    title = title,
                    description = desc,
                    category = category,
                    priceCents = cents,
                    currency = curr,
                    licenseType = license,
                    published = published
                )
                editListingDialog = null
            },
            onDismiss = { editListingDialog = null }
        )
    }

    if (showCartDialog) {
        CartCheckoutDialog(
            cartItems = cartItems,
            commissionRateBps = commissionRateBps,
            onUpdateQuantity = { id, delta -> viewModel.updateCartQuantity(id, delta) },
            onRemoveItem = { id -> viewModel.removeFromCart(id) },
            onCheckout = {
                viewModel.checkoutCart(commissionRateBps)
                showCartDialog = false
            },
            onDismiss = { showCartDialog = false }
        )
    }

    activeOrderForMessages?.let { order ->
        val allMsgs = (orderMessagesState as? UiState.Success)?.data.orEmpty()
        val msgs = allMsgs.filter { it.orderId == order.id }
        OrderMessagesDialog(
            order = order,
            messages = msgs,
            currentUserId = user.uid,
            onSendMessage = { txt -> viewModel.sendOrderMessage(order, txt) },
            onDismiss = { activeOrderForMessages = null }
        )
    }

    reviewOrderDialog?.let { order ->
        SubmitReviewDialog(
            listingTitle = order.listingTitle,
            onConfirm = { rating, comment ->
                viewModel.submitListingReview(order.listingId, rating, comment)
                reviewOrderDialog = null
            },
            onDismiss = { reviewOrderDialog = null }
        )
    }

    selectedModuleForDetail?.let { mod ->
        ModuleDetailDialog(
            module = mod,
            onOpenDivision = { division, moduleId ->
                selectedModuleForDetail = null
                if (division == UniorgexDivision.BUSINESS) {
                    businessDeepLinkModuleCode = moduleId
                }
                navigateToDivision(division)
            },
            onDismiss = { selectedModuleForDetail = null }
        )
    }

    if (showSupportTicketDialog) {
        CreateSupportTicketDialog(
            initialCategory = ticketInitialCategory,
            initialRequestedPlan = ticketRequestedPlan,
            onConfirm = { category, requestedPlan, subject, description ->
                viewModel.createSupportTicket(activeOrg?.id, category, requestedPlan, subject, description)
                showSupportTicketDialog = false
            },
            onDismiss = { showSupportTicketDialog = false }
        )
    }
}
