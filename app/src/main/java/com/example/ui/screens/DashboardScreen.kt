package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.model.AuditLog
import com.example.model.BusinessRecord
import com.example.model.CommerceOrder
import com.example.model.ModuleProgressStatus
import com.example.model.Organization
import com.example.model.UniorgexDivision
import com.example.model.UniorgexModuleSpec
import com.example.model.Workspace
import com.example.ui.AiUiState
import com.example.ui.UiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MetricTile
import com.example.ui.components.MonochromeCard
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.components.formatCurrencyCents

@Composable
fun DashboardScreen(
    organizationsState: UiState<List<Organization>>,
    workspacesState: UiState<List<Workspace>>,
    businessRecordsState: UiState<List<BusinessRecord>>,
    ordersState: UiState<List<CommerceOrder>>,
    auditLogsState: UiState<List<AuditLog>>,
    resolvedModules: List<UniorgexModuleSpec>,
    activeOrg: Organization?,
    activeWorkspace: Workspace?,
    commissionRateBps: Long,
    preferredCurrency: String,
    cartCount: Int,
    aiState: AiUiState,
    onGenerateAiBrief: () -> Unit,
    onCreateOrganization: () -> Unit,
    onCreateBusinessRecord: () -> Unit,
    onCreateListing: () -> Unit,
    onOpenSupportTicket: () -> Unit,
    onOpenCart: () -> Unit,
    onNavigateDivision: (UniorgexDivision) -> Unit
) {
    val strings = LocalStrings.current
    val isFr = strings.language == AppLanguage.FR
    val orgs = (organizationsState as? UiState.Success)?.data.orEmpty()
    val workspaces = (workspacesState as? UiState.Success)?.data.orEmpty()
    val records = (businessRecordsState as? UiState.Success)?.data.orEmpty()
    val orders = (ordersState as? UiState.Success)?.data.orEmpty().filter { it.status != "REFUNDED" }
    val audits = (auditLogsState as? UiState.Success)?.data.orEmpty()

    val displayCurrency = activeOrg?.currency ?: preferredCurrency
    val volumeByCurrency = orders.groupBy { it.currency }
        .mapValues { (_, list) -> list.sumOf { it.grossAmountCents } }
    val primaryVolumeCents = volumeByCurrency[displayCurrency]
        ?: volumeByCurrency.values.firstOrNull()
        ?: 0L
    val primaryVolumeCurrency = if (volumeByCurrency.containsKey(displayCurrency)) {
        displayCurrency
    } else {
        volumeByCurrency.keys.firstOrNull() ?: displayCurrency
    }

    val activeModulesReady = resolvedModules.count {
        it.status == ModuleProgressStatus.VALIDATED
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Active Org & Workspace Banner
        item {
            MonochromeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.activeOrganization.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = activeOrg?.name ?: strings.noOrganizationSelected,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (activeWorkspace != null) {
                            Text(
                                text = "${strings.activeWorkspace}: ${activeWorkspace.name} (${activeWorkspace.division})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onCreateOrganization,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("dashboard_new_org_button")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Org")
                    }
                }
            }
        }

        // 4 KPI Metric Tiles (2 rows x 2 cols)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val currencyCaption = if (volumeByCurrency.size > 1) {
                        "${orders.size} tx • ${volumeByCurrency.size} ${if (isFr) "devises" else "currencies"}"
                    } else {
                        "${orders.size} ${if (isFr) "commandes" else "orders"}"
                    }
                    MetricTile(
                        label = strings.kpiGrossVolume,
                        value = formatCurrencyCents(primaryVolumeCents, primaryVolumeCurrency),
                        caption = currencyCaption,
                        icon = Icons.Outlined.AccountBalanceWallet,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = strings.kpiCommissionRate,
                        value = "${commissionRateBps / 100.0}%",
                        caption = if (isFr) "Standard global" else "Global standard",
                        icon = Icons.Outlined.Percent,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        label = strings.kpiBusinessRecords,
                        value = records.size.toString(),
                        caption = "${orgs.size} org • ${workspaces.size} ws",
                        icon = Icons.Outlined.BusinessCenter,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = strings.kpiActiveModules,
                        value = "$activeModulesReady/84",
                        caption = if (isFr) "4 divisions actives" else "4 divisions active",
                        icon = Icons.Outlined.GridView,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Actions Row
        item {
            Text(
                text = strings.quickActions.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onCreateOrganization,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("+ ${strings.createOrganization}")
                }
                OutlinedButton(onClick = onCreateBusinessRecord, shape = RoundedCornerShape(8.dp)) {
                    Text("+ ${strings.newRecord}")
                }
                OutlinedButton(onClick = onCreateListing, shape = RoundedCornerShape(8.dp)) {
                    Text("+ ${strings.publishListing}")
                }
                OutlinedButton(onClick = onOpenSupportTicket, shape = RoundedCornerShape(8.dp)) {
                    Text("+ ${strings.newTicket}")
                }
                if (cartCount > 0) {
                    OutlinedButton(onClick = onOpenCart, shape = RoundedCornerShape(8.dp)) {
                        Text("${strings.addToCart} ($cartCount)")
                    }
                }
            }
        }

        // AI Smart Executive Summary (Gemini 3.8 Flash)
        item {
            MonochromeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.aiExecutiveBrief,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    StatusPill(text = "Gemini 3.8 Flash", tone = StatusTone.SUCCESS)
                }
                Spacer(Modifier.height(10.dp))
                when (aiState) {
                    is AiUiState.Idle -> {
                        Text(
                            text = if (isFr) {
                                "Générez une synthèse intelligente de vos organisations, opérations ERP et flux Commerce en un clic."
                            } else {
                                "Generate a live AI executive brief across your organizations, ERP operations, and Commerce flow."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    is AiUiState.Loading -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.generating, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    is AiUiState.Streaming -> {
                        Text(text = aiState.text, style = MaterialTheme.typography.bodyMedium)
                    }
                    is AiUiState.Success -> {
                        Text(text = aiState.text, style = MaterialTheme.typography.bodyMedium)
                    }
                    is AiUiState.Error -> {
                        Text(
                            text = aiState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onGenerateAiBrief,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("dashboard_ai_brief_button")
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.generateAiBrief)
                }
            }
        }

        // Infrastructure Health
        item {
            MonochromeCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.serviceHealth,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusPill(text = "Firestore", tone = StatusTone.SUCCESS)
                    StatusPill(text = "App Check", tone = StatusTone.SUCCESS)
                    StatusPill(text = "RBAC Rules", tone = StatusTone.SUCCESS)
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UniorgexDivision.entries.forEach { div ->
                        Surface(
                            onClick = { onNavigateDivision(div) },
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = div.code.take(4),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Recent Activity & Audit Trail
        item {
            Text(
                text = strings.recentAuditActivity.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (audits.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = strings.recentAuditActivity,
                    subtitle = strings.emptyStateMessage
                )
            }
        } else {
            items(audits.take(6), key = { it.id }) { log ->
                MonochromeCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = log.action,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        StatusPill(
                            text = "${log.division} • ${log.module}",
                            tone = when (log.severity) {
                                "CRITICAL" -> StatusTone.ERROR
                                "WARNING" -> StatusTone.WARNING
                                else -> StatusTone.NEUTRAL
                            }
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = log.details,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
