package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.model.AiAssistantRole
import com.example.model.BusinessRecord
import com.example.model.EcosystemCatalog
import com.example.model.Organization
import com.example.model.UniorgexDivision
import com.example.model.Workspace
import com.example.ui.UiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MonochromeCard
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.components.formatCurrencyCents
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun BusinessScreen(
    businessRecordsState: UiState<List<BusinessRecord>>,
    activeOrg: Organization?,
    activeWorkspace: Workspace?,
    initialSelectedModuleCode: String? = null,
    onCreateOrganization: () -> Unit,
    onCreateBusinessRecord: (defaultModuleCode: String) -> Unit,
    onEditBusinessRecord: (BusinessRecord) -> Unit,
    onDeleteBusinessRecord: (String) -> Unit,
    onAdvanceStatus: (recordId: String, nextStatus: String) -> Unit,
    onLaunchAiAdvisor: (AiAssistantRole) -> Unit
) {
    val strings = LocalStrings.current
    val isFr = strings.language == AppLanguage.FR
    var selectedModuleCode by remember { mutableStateOf(initialSelectedModuleCode) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(initialSelectedModuleCode) {
        if (initialSelectedModuleCode != null) {
            selectedModuleCode = initialSelectedModuleCode
        }
    }

    val businessModules = remember {
        EcosystemCatalog.allModules.filter { it.division == UniorgexDivision.BUSINESS }
    }
    val allRecords = (businessRecordsState as? UiState.Success)?.data.orEmpty()
    val orgScopedRecords = allRecords.filter { rec ->
        (activeOrg == null || rec.orgId == activeOrg.id) &&
            (selectedModuleCode == null || rec.moduleCode == selectedModuleCode) &&
            (searchQuery.isBlank() ||
                rec.title.lowercase().contains(searchQuery.trim().lowercase()) ||
                rec.referenceCode.lowercase().contains(searchQuery.trim().lowercase()) ||
                rec.counterparty.lowercase().contains(searchQuery.trim().lowercase()))
    }
    val totalsByCurrency = orgScopedRecords.groupBy { it.currency }
        .mapValues { (_, list) -> list.sumOf { it.amountCents } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MonochromeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.businessTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (activeOrg != null) {
                                "${if (isFr) "Isolé sur" else "Isolated on"}: ${activeOrg.name} (${activeOrg.currency})"
                            } else {
                                strings.noOrganizationSelected
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (activeOrg == null || activeWorkspace == null) {
                        Button(
                            onClick = onCreateOrganization,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text(strings.createOrganization, style = MaterialTheme.typography.labelMedium)
                        }
                    } else {
                        Button(
                            onClick = { onCreateBusinessRecord(selectedModuleCode ?: "BIZ-03") },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("business_new_record_button")
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.newRecord, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                if (totalsByCurrency.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        totalsByCurrency.forEach { (curr, total) ->
                            StatusPill(
                                text = "${orgScopedRecords.count { it.currency == curr }} op • ${formatCurrencyCents(total, curr)}",
                                tone = StatusTone.SUCCESS
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onLaunchAiAdvisor(AiAssistantRole.BUSINESS_ERP) },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isFr) "Conseiller ERP Gemini" else "Gemini ERP Advisor")
                }
            }
        }

        // 24 Modules Horizontal Picker
        item {
            Text(
                text = strings.allModules.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedModuleCode == null,
                    onClick = { selectedModuleCode = null },
                    label = { Text(if (isFr) "Tous (24)" else "All (24)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
                businessModules.forEach { mod ->
                    FilterChip(
                        selected = selectedModuleCode == mod.id,
                        onClick = { selectedModuleCode = mod.id },
                        label = { Text("${mod.id} ${if (isFr) mod.titleFr else mod.titleEn}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (orgScopedRecords.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = if (isFr) "Aucun enregistrement ERP" else "No ERP Records",
                    subtitle = if (isFr) {
                        "Créez un devis, facture, bon de commande, projet, écriture comptable ou ticket."
                    } else {
                        "Create a quote, invoice, purchase order, project, journal entry, or support ticket."
                    }
                )
            }
        } else {
            items(orgScopedRecords, key = { it.id }) { rec ->
                val nextStatus = when (rec.status) {
                    "DRAFT" -> "ACTIVE"
                    "ACTIVE" -> "APPROVED"
                    "APPROVED" -> "COMPLETED"
                    else -> null
                }
                MonochromeCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = "${rec.moduleCode} • ${rec.referenceCode}",
                            tone = StatusTone.NEUTRAL
                        )
                        StatusPill(
                            text = rec.status,
                            tone = when (rec.status) {
                                "COMPLETED", "APPROVED" -> StatusTone.SUCCESS
                                "ACTIVE" -> StatusTone.WARNING
                                else -> StatusTone.NEUTRAL
                            }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = rec.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (rec.counterparty.isNotBlank()) {
                        Text(
                            text = rec.counterparty,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (!rec.notes.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = rec.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatCurrencyCents(rec.amountCents, rec.currency),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onEditBusinessRecord(rec) }) {
                                Icon(Icons.Outlined.Edit, contentDescription = strings.edit, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onDeleteBusinessRecord(rec.id) }) {
                                Icon(Icons.Outlined.Delete, contentDescription = strings.delete, modifier = Modifier.size(18.dp))
                            }
                            if (nextStatus != null) {
                                OutlinedButton(
                                    onClick = { onAdvanceStatus(rec.id, nextStatus) },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(nextStatus, style = MaterialTheme.typography.labelSmall)
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
