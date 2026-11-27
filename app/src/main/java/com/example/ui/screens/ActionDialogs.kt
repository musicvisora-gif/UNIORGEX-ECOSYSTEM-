package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.model.BusinessRecord
import com.example.model.EcosystemCatalog
import com.example.model.Organization
import com.example.model.Workspace

@Composable
fun CreateOrganizationDialog(
    defaultCurrency: String,
    onConfirm: (name: String, sector: String, currency: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val isFr = strings.language == AppLanguage.FR
    var name by remember { mutableStateOf("") }
    var sector by remember { mutableStateOf(if (isFr) "Technologie" else "Technology") }
    var currency by remember { mutableStateOf(defaultCurrency) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.createOrganization) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (isFr) "Nom de l'organisation" else "Organization Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = sector,
                    onValueChange = { sector = it },
                    label = { Text(if (isFr) "Secteur d'activité" else "Sector") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text(strings.currencyLabel, style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EcosystemCatalog.supportedCurrencies.forEach { code ->
                        FilterChip(
                            selected = currency == code,
                            onClick = { currency = code },
                            label = { Text(code) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, sector, currency) },
                enabled = name.trim().length >= 2 && sector.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(strings.create)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}

@Composable
fun EditOrganizationDialog(
    org: Organization,
    onConfirm: (name: String, sector: String, currency: String, status: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val isFr = strings.language == AppLanguage.FR
    var name by remember(org.id) { mutableStateOf(org.name) }
    var sector by remember(org.id) { mutableStateOf(org.sector) }
    var currency by remember(org.id) { mutableStateOf(org.currency) }
    var status by remember(org.id) { mutableStateOf(org.status) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.edit}: ${org.name}") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (isFr) "Nom" else "Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = sector,
                    onValueChange = { sector = it },
                    label = { Text(if (isFr) "Secteur" else "Sector") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text(strings.currencyLabel, style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EcosystemCatalog.supportedCurrencies.forEach { code ->
                        FilterChip(
                            selected = currency == code,
                            onClick = { currency = code },
                            label = { Text(code) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(if (isFr) "Statut" else "Status", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ACTIVE", "ARCHIVED").forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, sector, currency, status) },
                enabled = name.trim().length >= 2 && sector.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(strings.save)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}

@Composable
fun CreateWorkspaceDialog(
    onConfirm: (name: String, division: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val isFr = strings.language == AppLanguage.FR
    var name by remember { mutableStateOf("") }
    var division by remember { mutableStateOf("BUSINESS") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.createWorkspace) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (isFr) "Nom du workspace" else "Workspace Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text("Division", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("CORE", "BUSINESS", "COMMERCE").forEach { div ->
                        FilterChip(
                            selected = division == div,
                            onClick = { division = div },
                            label = { Text(div) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, division) },
                enabled = name.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(strings.create)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}

@Composable
fun EditWorkspaceDialog(
    workspace: Workspace,
    onConfirm: (name: String, division: String, status: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val isFr = strings.language == AppLanguage.FR
    var name by remember(workspace.id) { mutableStateOf(workspace.name) }
    var division by remember(workspace.id) { mutableStateOf(workspace.division) }
    var status by remember(workspace.id) { mutableStateOf(workspace.status) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.edit}: ${workspace.name}") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (isFr) "Nom" else "Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("CORE", "BUSINESS", "COMMERCE").forEach { div ->
                        FilterChip(selected = division == div, onClick = { division = div }, label = { Text(div) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ACTIVE", "ARCHIVED").forEach { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, division, status) },
                enabled = name.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(strings.save)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}

@Composable
fun InviteMemberDialog(
    org: Organization,
    onConfirm: (email: String, role: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val isFr = strings.language == AppLanguage.FR
    var email by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("MEMBER") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.inviteMember} • ${org.name}") },
        text = {
            Column {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(if (isFr) "E-mail Google du collaborateur" else "Collaborator Google Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text(if (isFr) "Rôle RBAC" else "RBAC Role", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("ORG_ADMIN", "SELLER", "MEMBER").forEach { r ->
                        FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(email, role) },
                enabled = email.trim().contains("@") && email.trim().length >= 5,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(strings.send)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}

@Composable
fun CreateBusinessRecordDialog(
    initialModuleCode: String,
    defaultCurrency: String,
    existingRecord: BusinessRecord? = null,
    onConfirm: (
        moduleCode: String,
        title: String,
        referenceCode: String,
        counterparty: String,
        amountCents: Long,
        currency: String,
        status: String,
        notes: String?
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val isFr = strings.language == AppLanguage.FR
    var moduleCode by remember(existingRecord?.id) {
        mutableStateOf(existingRecord?.moduleCode ?: initialModuleCode)
    }
    var title by remember(existingRecord?.id) { mutableStateOf(existingRecord?.title ?: "") }
    var referenceCode by remember(existingRecord?.id) {
        mutableStateOf(existingRecord?.referenceCode ?: "UGX-${(100..999).random()}")
    }
    var counterparty by remember(existingRecord?.id) { mutableStateOf(existingRecord?.counterparty ?: "") }
    var amountInput by remember(existingRecord?.id) {
        mutableStateOf(
            if (existingRecord != null) String.format(java.util.Locale.US, "%.2f", existingRecord.amountCents / 100.0)
            else "100.00"
        )
    }
    var currency by remember(existingRecord?.id) { mutableStateOf(existingRecord?.currency ?: defaultCurrency) }
    var status by remember(existingRecord?.id) { mutableStateOf(existingRecord?.status ?: "ACTIVE") }
    var notes by remember(existingRecord?.id) { mutableStateOf(existingRecord?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existingRecord == null) strings.newRecord else strings.edit) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = if (isFr) "Module ERP (24 modules)" else "ERP Module (24 modules)",
                    style = MaterialTheme.typography.labelMedium
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EcosystemCatalog.businessModuleCodes.forEach { (code, label) ->
                        FilterChip(
                            selected = moduleCode == code,
                            onClick = { moduleCode = code },
                            label = { Text("$code $label") }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isFr) "Titre de l'opération" else "Operation Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = referenceCode,
                    onValueChange = { referenceCode = it },
                    label = { Text(if (isFr) "Référence" else "Reference Code") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = counterparty,
                    onValueChange = { counterparty = it },
                    label = { Text(if (isFr) "Client / Fournisseur / Équipe" else "Counterparty / Team") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text(if (isFr) "Montant ($currency)" else "Amount ($currency)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EcosystemCatalog.supportedCurrencies.forEach { code ->
                        FilterChip(selected = currency == code, onClick = { currency = code }, label = { Text(code) })
                    }
                }
                if (existingRecord != null) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("DRAFT", "ACTIVE", "APPROVED", "COMPLETED", "ARCHIVED").forEach { st ->
                            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cents = ((amountInput.replace(",", ".").toDoubleOrNull() ?: 0.0) * 100.0).toLong().coerceAtLeast(0L)
                    onConfirm(moduleCode, title, referenceCode, counterparty, cents, currency, status, notes)
                },
                enabled = title.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(if (existingRecord == null) strings.create else strings.save)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}

@Composable
fun CreateSupportTicketDialog(
    initialCategory: String = "SUPPORT",
    initialRequestedPlan: String? = null,
    onConfirm: (category: String, requestedPlan: String?, subject: String, description: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val isFr = strings.language == AppLanguage.FR
    var category by remember(initialCategory) { mutableStateOf(initialCategory) }
    var requestedPlan by remember(initialRequestedPlan) { mutableStateOf(initialRequestedPlan ?: "PROFESSIONAL") }
    var subject by remember(initialCategory, initialRequestedPlan) {
        mutableStateOf(
            if (initialCategory == "PLAN_UPGRADE" && initialRequestedPlan != null) {
                if (isFr) "Activation formule $initialRequestedPlan" else "Activate $initialRequestedPlan plan"
            } else ""
        )
    }
    var description by remember(initialCategory, initialRequestedPlan) {
        mutableStateOf(
            if (initialCategory == "PLAN_UPGRADE" && initialRequestedPlan != null) {
                if (isFr) "Demande d'activation réelle du plan $initialRequestedPlan pour mon espace UNIORGEX."
                else "Request to activate $initialRequestedPlan plan for my UNIORGEX workspace."
            } else ""
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.newTicket) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("SUPPORT", "PLAN_UPGRADE", "BILLING", "COMPLIANCE").forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
                if (category == "PLAN_UPGRADE") {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("FREE", "PROFESSIONAL", "PREMIUM", "ENTERPRISE").forEach { p ->
                            FilterChip(selected = requestedPlan == p, onClick = { requestedPlan = p }, label = { Text(p) })
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text(if (isFr) "Objet" else "Subject") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(if (isFr) "Détails de la demande" else "Request details") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        category,
                        if (category == "PLAN_UPGRADE") requestedPlan else null,
                        subject,
                        description
                    )
                },
                enabled = subject.trim().length >= 2 && description.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(strings.send)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}
