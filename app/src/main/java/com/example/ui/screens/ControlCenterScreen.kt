package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.model.AiAssistantRole
import com.example.model.AiInteraction
import com.example.model.CommerceOrder
import com.example.model.EcosystemCatalog
import com.example.model.MarketplaceListing
import com.example.model.ModuleProgressStatus
import com.example.model.Organization
import com.example.model.PlatformConfig
import com.example.model.SupportTicket
import com.example.model.UniorgexDivision
import com.example.model.UniorgexModuleSpec
import com.example.model.UserProfile
import com.example.ui.AiUiState
import com.example.ui.UiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MetricTile
import com.example.ui.components.MonochromeCard
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.components.formatCurrencyCents
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun ControlCenterScreen(
    isVerifiedOwner: Boolean,
    platformConfigState: UiState<PlatformConfig?>,
    adminOrdersState: UiState<List<CommerceOrder>>,
    adminUsersState: UiState<List<UserProfile>>,
    adminOrganizationsState: UiState<List<Organization>>,
    adminListingsState: UiState<List<MarketplaceListing>>,
    adminTicketsState: UiState<List<SupportTicket>>,
    resolvedModules: List<UniorgexModuleSpec>,
    aiInteractionsState: UiState<List<AiInteraction>>,
    aiState: AiUiState,
    onSavePlatformConfig: (
        commissionRateBps: Long,
        baseCurrency: String,
        maintenanceMode: Boolean,
        aiGatewayEnabled: Boolean
    ) -> Unit,
    onResolveOrderDispute: (orderId: String, status: String) -> Unit,
    onResolveTicket: (SupportTicket, newStatus: String, adminNote: String?) -> Unit,
    onSetUserPlan: (userId: String, plan: String) -> Unit,
    onToggleListingPublished: (listingId: String, published: Boolean) -> Unit,
    onDeleteListing: (String) -> Unit,
    onUpdateModuleStatus: (moduleId: String, status: String, builtScreens: Long) -> Unit,
    onSendAiPrompt: (AiAssistantRole, String) -> Unit
) {
    val strings = LocalStrings.current
    val isFr = strings.language == AppLanguage.FR
    var selectedTab by remember { mutableStateOf(0) }

    val config = (platformConfigState as? UiState.Success)?.data
    val adminOrders = (adminOrdersState as? UiState.Success)?.data.orEmpty()
    val adminUsers = (adminUsersState as? UiState.Success)?.data.orEmpty()
    val adminOrgs = (adminOrganizationsState as? UiState.Success)?.data.orEmpty()
    val adminListings = (adminListingsState as? UiState.Success)?.data.orEmpty()
    val adminTickets = (adminTicketsState as? UiState.Success)?.data.orEmpty()
    val aiLogs = (aiInteractionsState as? UiState.Success)?.data.orEmpty()

    val tabs = listOf(
        strings.controlOverviewTab,
        strings.controlGlobalRevenueTab,
        strings.controlOversightTab,
        strings.controlRegistryTab,
        strings.controlAiTab
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                FilterChip(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                // TAB 0: Owner Governance & Global Platform Config
                0 -> {
                    item {
                        MonochromeCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = strings.controlCenterTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                StatusPill(
                                    text = if (isVerifiedOwner) strings.ownerVerified else strings.ownerRestricted,
                                    tone = if (isVerifiedOwner) StatusTone.SUCCESS else StatusTone.WARNING
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = if (isVerifiedOwner) {
                                    if (isFr) {
                                        "Autorisation vérifiée côté serveur via Firestore Rules. Gérez la commission globale (5% = 500 bps), la modération, les plans et le registre live des 84 modules."
                                    } else {
                                        "Server-side owner verification active via Firestore Rules. Manage global commission rate (5% = 500 bps), oversight, plans, and the live 84-module registry."
                                    }
                                } else {
                                    if (isFr) {
                                        "Ce centre est protégé côté serveur (firestore.rules). Seul le propriétaire vérifié de UNIORGEX peut modifier la configuration globale ou consulter les revenus globaux."
                                    } else {
                                        "Protected server-side by firestore.rules. Only the verified UNIORGEX owner can edit global config or view global platform revenue."
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (isVerifiedOwner) {
                        item {
                            var bpsInput by remember(config?.commissionRateBps) {
                                mutableStateOf((config?.commissionRateBps ?: 500L).toString())
                            }
                            var baseCurrency by remember(config?.baseCurrency) {
                                mutableStateOf(config?.baseCurrency ?: "EUR")
                            }
                            var maintenanceMode by remember(config?.maintenanceMode) {
                                mutableStateOf(config?.maintenanceMode ?: false)
                            }
                            var aiEnabled by remember(config?.aiGatewayEnabled) {
                                mutableStateOf(config?.aiGatewayEnabled ?: true)
                            }

                            MonochromeCard {
                                Text(
                                    text = "CTL-08 & CTL-24 • ${if (isFr) "Configuration Globale" else "Global Platform Config"}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = bpsInput,
                                    onValueChange = { bpsInput = it.filter { ch -> ch.isDigit() } },
                                    label = { Text(if (isFr) "Commission (bps : 500 = 5%)" else "Commission (bps: 500 = 5%)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    EcosystemCatalog.supportedCurrencies.forEach { code ->
                                        FilterChip(
                                            selected = baseCurrency == code,
                                            onClick = { baseCurrency = code },
                                            label = { Text(code) }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("AI Gateway (Gemini 3.8 Flash)", style = MaterialTheme.typography.bodyMedium)
                                    Switch(checked = aiEnabled, onCheckedChange = { aiEnabled = it })
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(if (isFr) "Mode maintenance" else "Maintenance mode", style = MaterialTheme.typography.bodyMedium)
                                    Switch(checked = maintenanceMode, onCheckedChange = { maintenanceMode = it })
                                }
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        val bps = bpsInput.toLongOrNull()?.coerceIn(0L, 3000L) ?: 500L
                                        onSavePlatformConfig(bps, baseCurrency, maintenanceMode, aiEnabled)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("save_platform_config_button")
                                ) {
                                    Text(strings.save)
                                }
                            }
                        }
                    }
                }

                // TAB 1: Global Revenue Center & Dispute Arbitration (CTL-07)
                1 -> {
                    if (!isVerifiedOwner) {
                        item {
                            EmptyStatePanel(
                                title = strings.ownerRestricted,
                                subtitle = strings.standaloneRevenueHint
                            )
                        }
                    } else {
                        val activeOrders = adminOrders.filter { it.status != "REFUNDED" }
                        val byCurrency = activeOrders.groupBy { it.currency }
                        val baseCurr = config?.baseCurrency ?: "EUR"

                        item {
                            MonochromeCard {
                                StatusPill(text = "CTL-07 • OWNER ONLY", tone = StatusTone.SUCCESS)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = strings.globalRevenueCenter,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.standaloneRevenueHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (byCurrency.isEmpty()) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MetricTile(
                                        label = strings.kpiGrossVolume,
                                        value = formatCurrencyCents(0L, baseCurr),
                                        caption = "0 tx",
                                        icon = Icons.Outlined.Receipt,
                                        modifier = Modifier.weight(1f)
                                    )
                                    MetricTile(
                                        label = strings.platformCommission,
                                        value = formatCurrencyCents(0L, baseCurr),
                                        caption = "${(config?.commissionRateBps ?: 500L) / 100.0}%",
                                        icon = Icons.Outlined.Percent,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        } else {
                            byCurrency.forEach { (curr, currOrders) ->
                                val gross = currOrders.sumOf { it.grossAmountCents }
                                val commissions = currOrders.sumOf { it.commissionAmountCents }
                                item(key = "glob_hdr_$curr") {
                                    Text(
                                        text = "$curr • ${currOrders.size} transaction(s)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                item(key = "glob_row_$curr") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        MetricTile(
                                            label = "${strings.kpiGrossVolume} ($curr)",
                                            value = formatCurrencyCents(gross, curr),
                                            caption = "${currOrders.size} tx",
                                            icon = Icons.Outlined.Receipt,
                                            modifier = Modifier.weight(1f)
                                        )
                                        MetricTile(
                                            label = "${strings.platformCommission} ($curr)",
                                            value = formatCurrencyCents(commissions, curr),
                                            caption = "${(config?.commissionRateBps ?: 500L) / 100.0}%",
                                            icon = Icons.Outlined.Percent,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                item(key = "glob_net_$curr") {
                                    MetricTile(
                                        label = "UNIORGEX NET PLATFORM LEDGER ($curr)",
                                        value = formatCurrencyCents(commissions, curr),
                                        caption = if (isFr) "Commissions plateforme isolées" else "Isolated platform commissions",
                                        icon = Icons.Outlined.AccountBalance,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        if (adminOrders.isNotEmpty()) {
                            item {
                                Text(
                                    text = if (isFr) "TRANSACTIONS & ARBITRAGE LITIGES (${adminOrders.size})" else "TRANSACTIONS & DISPUTE ARBITRATION (${adminOrders.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            items(adminOrders, key = { it.id }) { order ->
                                MonochromeCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(order.listingTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        StatusPill(
                                            text = order.status,
                                            tone = when (order.status) {
                                                "FULFILLED" -> StatusTone.SUCCESS
                                                "DISPUTED", "REFUNDED" -> StatusTone.WARNING
                                                else -> StatusTone.NEUTRAL
                                            }
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "${formatCurrencyCents(order.grossAmountCents, order.currency)} • Comm: ${formatCurrencyCents(order.commissionAmountCents, order.currency)}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily)
                                    )
                                    if (order.status == "DISPUTED" || order.status == "CONFIRMED") {
                                        Spacer(Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { onResolveOrderDispute(order.id, "FULFILLED") },
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.primary,
                                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                                )
                                            ) {
                                                Text(if (isFr) "Valider" else "Fulfill", style = MaterialTheme.typography.labelSmall)
                                            }
                                            OutlinedButton(
                                                onClick = { onResolveOrderDispute(order.id, "REFUNDED") },
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(if (isFr) "Rembourser" else "Refund", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 2: Owner Oversight (Users, Orgs, Tickets/Plan Upgrades & Marketplace Moderation)
                2 -> {
                    if (!isVerifiedOwner) {
                        item {
                            EmptyStatePanel(
                                title = strings.ownerRestricted,
                                subtitle = if (isFr) {
                                    "La supervision globale des utilisateurs, organisations, plans et modération est réservée au propriétaire vérifié."
                                } else {
                                    "Global user, organization, plan, and marketplace moderation oversight is restricted to the verified owner."
                                }
                            )
                        }
                    } else {
                        item {
                            Text(
                                text = "CTL-18 • ${strings.supportTicketsTitle.uppercase()} (${adminTickets.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (adminTickets.isEmpty()) {
                            item {
                                EmptyStatePanel(title = strings.supportTicketsTitle, subtitle = strings.emptyStateMessage)
                            }
                        } else {
                            items(adminTickets, key = { it.id }) { ticket ->
                                MonochromeCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusPill(text = "${ticket.category}${ticket.requestedPlan?.let { " • $it" } ?: ""}")
                                        StatusPill(
                                            text = ticket.status,
                                            tone = when (ticket.status) {
                                                "RESOLVED" -> StatusTone.SUCCESS
                                                "REJECTED" -> StatusTone.WARNING
                                                else -> StatusTone.NEUTRAL
                                            }
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(ticket.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${ticket.userEmail} • ${ticket.description}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (ticket.status == "OPEN") {
                                        Spacer(Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = {
                                                    onResolveTicket(
                                                        ticket,
                                                        "RESOLVED",
                                                        if (ticket.category == "PLAN_UPGRADE" && ticket.requestedPlan != null) {
                                                            "Formule ${ticket.requestedPlan} activée par Control Center"
                                                        } else {
                                                            "Traité par Control Center"
                                                        }
                                                    )
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.primary,
                                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                                )
                                            ) {
                                                Text(
                                                    text = if (ticket.category == "PLAN_UPGRADE") (if (isFr) "Approuver plan" else "Approve Plan") else (if (isFr) "Résoudre" else "Resolve"),
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = { onResolveTicket(ticket, "REJECTED", "Refusé par Control Center") },
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(if (isFr) "Refuser" else "Reject", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "CTL-03 • ${if (isFr) "UTILISATEURS & PLANS" else "USERS & PLANS"} (${adminUsers.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(adminUsers, key = { it.id }) { u ->
                            MonochromeCard {
                                Text(u.displayName.ifBlank { u.email }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${u.email} • ${u.subscriptionPlan}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("FREE", "PROFESSIONAL", "PREMIUM", "ENTERPRISE").forEach { plan ->
                                        FilterChip(
                                            selected = u.subscriptionPlan == plan,
                                            onClick = { onSetUserPlan(u.userId.ifBlank { u.id }, plan) },
                                            label = { Text(plan) }
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "CTL-04 • ${if (isFr) "ORGANISATIONS" else "ORGANIZATIONS"} (${adminOrgs.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(adminOrgs, key = { it.id }) { org ->
                            MonochromeCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(org.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${org.sector} • ${org.currency} • ${org.memberUids.size} membres",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    StatusPill(text = org.plan, tone = StatusTone.SUCCESS)
                                }
                            }
                        }

                        item {
                            Text(
                                text = "CTL-09 • ${if (isFr) "MODÉRATION MARKETPLACE" else "MARKETPLACE MODERATION"} (${adminListings.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(adminListings, key = { it.id }) { listing ->
                            MonochromeCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(listing.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${listing.sellerName} • ${formatCurrencyCents(listing.priceCents, listing.currency)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Switch(
                                            checked = listing.published,
                                            onCheckedChange = { onToggleListingPublished(listing.id, it) }
                                        )
                                        IconButton(onClick = { onDeleteListing(listing.id) }) {
                                            Icon(Icons.Outlined.Delete, contentDescription = strings.delete, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 3: Live 84-Module Progress Registry
                3 -> {
                    item {
                        MonochromeCard {
                            Text(
                                text = strings.progressRegistryTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            UniorgexDivision.entries.forEach { div ->
                                val mods = resolvedModules.filter { it.division == div }
                                val planned = mods.sumOf { it.plannedScreens }
                                val built = mods.sumOf { it.builtScreens }
                                val ratio = if (planned == 0) 0f else built.toFloat() / planned.toFloat()
                                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${div.code} (${mods.size} mod)",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                        Text(
                                            text = "$built/$planned (${(ratio * 100).toInt()}%)",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily)
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { ratio },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                    items(resolvedModules, key = { it.id }) { mod ->
                        MonochromeCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${mod.id} • ${if (isFr) mod.titleFr else mod.titleEn}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusPill(
                                    text = "${if (isFr) mod.status.labelFr else mod.status.labelEn} (${mod.completionPercent}%)",
                                    tone = when (mod.status) {
                                        ModuleProgressStatus.VALIDATED -> StatusTone.SUCCESS
                                        ModuleProgressStatus.IN_DEVELOPMENT -> StatusTone.WARNING
                                        ModuleProgressStatus.DESIGN -> StatusTone.NEUTRAL
                                    }
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${mod.builtScreens}/${mod.plannedScreens} ${if (isFr) "écrans" else "screens"} • ${mod.division.code}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isVerifiedOwner) {
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "VALIDATED" to mod.plannedScreens.toLong(),
                                        "IN_DEVELOPMENT" to (mod.plannedScreens / 2L).coerceAtLeast(1L),
                                        "DESIGN" to 1L
                                    ).forEach { (st, screens) ->
                                        FilterChip(
                                            selected = mod.status.name == st,
                                            onClick = { onUpdateModuleStatus(mod.id, st, screens) },
                                            label = { Text(st) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 4: UNIORGEX AI Gateway (Gemini 3.8 Flash)
                4 -> {
                    item {
                        var selectedRole by remember { mutableStateOf(AiAssistantRole.EXECUTIVE) }
                        var prompt by remember { mutableStateOf("") }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(MaterialTheme.shapes.large)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_ai_gateway),
                                contentDescription = strings.aiGatewayTitle,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD09090B))))
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp)
                            ) {
                                StatusPill(text = "App Check + Gemini 3.8 Flash", tone = StatusTone.SUCCESS)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = strings.aiGatewayTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AiAssistantRole.entries.forEach { role ->
                                FilterChip(
                                    selected = selectedRole == role,
                                    onClick = { selectedRole = role },
                                    label = { Text(if (isFr) role.titleFr else role.titleEn) }
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = prompt,
                            onValueChange = { prompt = it },
                            placeholder = { Text(strings.askAiPromptPlaceholder) },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { onSendAiPrompt(selectedRole, prompt) },
                            enabled = prompt.isNotBlank() && aiState !is AiUiState.Loading,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.send)
                        }

                        Spacer(Modifier.height(10.dp))
                        when (aiState) {
                            is AiUiState.Idle -> {}
                            is AiUiState.Loading -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text(strings.generating)
                                }
                            }
                            is AiUiState.Streaming -> {
                                MonochromeCard {
                                    Text(aiState.text, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            is AiUiState.Success -> {
                                MonochromeCard {
                                    Text(aiState.text, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            is AiUiState.Error -> {
                                MonochromeCard {
                                    Text(
                                        text = aiState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }

                    if (aiLogs.isNotEmpty()) {
                        item {
                            Text(
                                text = if (isFr) "HISTORIQUE PASSERELLE IA" else "AI GATEWAY HISTORY",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(aiLogs, key = { it.id }) { log ->
                            MonochromeCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    StatusPill(text = log.assistantRole)
                                    Text(
                                        text = "~${log.estimatedTokens} tok",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(log.promptPreview, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(log.responsePreview, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
