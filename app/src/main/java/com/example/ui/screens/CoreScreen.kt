package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.model.AuditLog
import com.example.model.EcosystemCatalog
import com.example.model.OrgInvitation
import com.example.model.Organization
import com.example.model.SupportTicket
import com.example.model.UserProfile
import com.example.model.Workspace
import com.example.ui.UiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MonochromeCard
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone

@Composable
fun CoreScreen(
    currentUserId: String,
    userProfileState: UiState<UserProfile?>,
    organizationsState: UiState<List<Organization>>,
    workspacesState: UiState<List<Workspace>>,
    incomingInvitationsState: UiState<List<OrgInvitation>>,
    sentInvitationsState: UiState<List<OrgInvitation>>,
    myTicketsState: UiState<List<SupportTicket>>,
    auditLogsState: UiState<List<AuditLog>>,
    activeOrgId: String?,
    activeWorkspaceId: String?,
    currentLanguage: AppLanguage,
    currentThemeMode: String,
    currentCurrency: String,
    onSelectOrgAndWorkspace: (String, String?) -> Unit,
    onOpenCreateOrg: () -> Unit,
    onEditOrg: (Organization) -> Unit,
    onDeleteOrg: (Organization) -> Unit,
    onOpenCreateWorkspace: (String) -> Unit,
    onEditWorkspace: (Workspace) -> Unit,
    onOpenInviteMember: (Organization) -> Unit,
    onAcceptInvitation: (OrgInvitation) -> Unit,
    onRevokeInvitation: (OrgInvitation) -> Unit,
    onOpenSupportTicket: () -> Unit,
    onExportAuditJson: (String) -> Unit,
    onSavePreferences: (
        displayName: String,
        jobTitle: String?,
        language: String,
        themeMode: String,
        currency: String,
        mfaEnforced: Boolean
    ) -> Unit,
    onDeleteAccount: () -> Unit,
    onSignOut: () -> Unit
) {
    val strings = LocalStrings.current
    val isFr = strings.language == AppLanguage.FR
    val clipboard = LocalClipboardManager.current
    var selectedTab by remember { mutableStateOf(0) }
    var pendingDeleteOrg by remember { mutableStateOf<Organization?>(null) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    val profile = (userProfileState as? UiState.Success)?.data
    val orgs = (organizationsState as? UiState.Success)?.data.orEmpty()
    val workspaces = (workspacesState as? UiState.Success)?.data.orEmpty()
    val incoming = (incomingInvitationsState as? UiState.Success)?.data.orEmpty()
        .filter { it.status == "PENDING" }
    val sent = (sentInvitationsState as? UiState.Success)?.data.orEmpty()
    val tickets = (myTicketsState as? UiState.Success)?.data.orEmpty()
    val audits = (auditLogsState as? UiState.Success)?.data.orEmpty()

    val tabs = listOf(
        strings.coreOrgsTab,
        strings.coreIdentityTab,
        strings.coreSecurityTab,
        strings.coreSettingsTab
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
                // TAB 0: Organizations, Workspaces & RBAC Invitations (M05 & M06)
                0 -> {
                    if (incoming.isNotEmpty()) {
                        item {
                            Text(
                                text = if (isFr) "INVITATIONS REÇUES (${incoming.size})" else "INCOMING INVITATIONS (${incoming.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(incoming, key = { it.id }) { invite ->
                            MonochromeCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(invite.orgName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${if (isFr) "Rôle RBAC" else "RBAC Role"}: ${invite.role}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Button(
                                        onClick = { onAcceptInvitation(invite) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    ) {
                                        Text(if (isFr) "Rejoindre" else "Join")
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "M05 • ${if (isFr) "ORGANISATIONS" else "ORGANIZATIONS"} (${orgs.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onOpenCreateOrg,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("core_create_org_button")
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.createOrganization, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    if (orgs.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                title = strings.noOrganizationSelected,
                                subtitle = if (isFr) {
                                    "Chaque organisation dispose d'une isolation stricte de ses espaces et opérations."
                                } else {
                                    "Each organization enforces strict multi-tenant data isolation."
                                }
                            )
                        }
                    } else {
                        items(orgs, key = { it.id }) { org ->
                            val isSelected = org.id == activeOrgId
                            val isOrgOwner = org.ownerId == currentUserId
                            val orgWorkspaces = workspaces.filter { it.orgId == org.id }
                            MonochromeCard(
                                onClick = {
                                    onSelectOrgAndWorkspace(org.id, orgWorkspaces.firstOrNull()?.id)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Outlined.Business, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = org.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${org.sector} • ${org.currency} • ${org.plan} • ${org.memberUids.size} ${if (isFr) "membres" else "members"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (isSelected) {
                                            StatusPill(text = if (isFr) "Active" else "Active", tone = StatusTone.SUCCESS)
                                        }
                                        if (isOrgOwner) {
                                            IconButton(onClick = { onEditOrg(org) }) {
                                                Icon(Icons.Outlined.Edit, contentDescription = strings.edit, modifier = Modifier.size(18.dp))
                                            }
                                            IconButton(onClick = { pendingDeleteOrg = org }) {
                                                Icon(Icons.Outlined.Delete, contentDescription = strings.delete, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = { onOpenCreateWorkspace(org.id) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("+ ${strings.createWorkspace}", style = MaterialTheme.typography.labelSmall)
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenInviteMember(org) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.inviteMember, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                if (orgWorkspaces.isNotEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "M06 • ${orgWorkspaces.size} ${if (isFr) "espaces" else "workspaces"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    orgWorkspaces.forEach { ws ->
                                        val wsSelected = ws.id == activeWorkspaceId
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (wsSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp)
                                                .clickable { onSelectOrgAndWorkspace(org.id, ws.id) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${ws.name} (${ws.division}) • ${ws.status}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = if (wsSelected) FontWeight.Bold else FontWeight.Normal,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    if (wsSelected) {
                                                        Icon(
                                                            Icons.Outlined.CheckCircle,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                    if (ws.ownerId == currentUserId) {
                                                        IconButton(
                                                            onClick = { onEditWorkspace(ws) },
                                                            modifier = Modifier.size(28.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Outlined.Edit,
                                                                contentDescription = strings.edit,
                                                                modifier = Modifier.size(15.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (sent.isNotEmpty()) {
                        item {
                            Text(
                                text = if (isFr) "INVITATIONS ENVOYÉES (${sent.size})" else "SENT INVITATIONS (${sent.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(sent, key = { it.id }) { invite ->
                            MonochromeCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(invite.invitedEmail, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            text = "${invite.orgName} • ${invite.role} • ${invite.status}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (invite.status == "PENDING") {
                                        OutlinedButton(
                                            onClick = { onRevokeInvitation(invite) },
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(if (isFr) "Révoquer" else "Revoke", style = MaterialTheme.typography.labelSmall)
                                        }
                                    } else {
                                        StatusPill(
                                            text = invite.status,
                                            tone = if (invite.status == "ACCEPTED") StatusTone.SUCCESS else StatusTone.NEUTRAL
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 1: Identity & Account (M02 - M04)
                1 -> {
                    item {
                        var editName by remember(profile?.displayName) {
                            mutableStateOf(profile?.displayName ?: "")
                        }
                        var editJob by remember(profile?.jobTitle) {
                            mutableStateOf(profile?.jobTitle ?: "")
                        }
                        MonochromeCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Person, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "M02–M04 • ${if (isFr) "Identité Universelle & Compte" else "Universal Identity & Account"}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Email: ${profile?.email ?: "—"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Plan: ${profile?.subscriptionPlan ?: "FREE"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = editName,
                                onValueChange = { editName = it },
                                label = { Text(if (isFr) "Nom complet" else "Display Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = editJob,
                                onValueChange = { editJob = it },
                                label = { Text(if (isFr) "Fonction / Titre professionnel" else "Job Title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = {
                                    onSavePreferences(
                                        editName,
                                        editJob,
                                        currentLanguage.code,
                                        currentThemeMode,
                                        currentCurrency,
                                        profile?.mfaEnforced ?: true
                                    )
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(strings.save)
                            }
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { showDeleteAccountDialog = true },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Outlined.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isFr) "Supprimer le profil utilisateur" else "Delete User Profile")
                            }
                        }
                    }
                }

                // TAB 2: Roles, RBAC, Security, Support Tickets & Audit (M07 - M09)
                2 -> {
                    item {
                        MonochromeCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Lock, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "M07–M08 • ${if (isFr) "Matrice RBAC & Sécurité Zero-Trust" else "RBAC Matrix & Zero-Trust Security"}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            val roles = listOf(
                                "OWNER" to if (isFr) "Contrôle complet + Administration Control Center" else "Full control + Control Center governance",
                                "ORG_ADMIN" to if (isFr) "Gestion organisation, workspaces et 24 modules BUSINESS" else "Organization, workspaces & 24 BUSINESS modules",
                                "SELLER" to if (isFr) "Publication offres, licences & Centre Revenus Vendeur" else "Listings, licenses & Seller Revenue Center",
                                "MEMBER" to if (isFr) "Lecture/écriture isolée dans ses workspaces assignés" else "Scoped read/write inside assigned workspaces"
                            )
                            roles.forEach { (role, desc) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(text = role, tone = StatusTone.SUCCESS)
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${strings.supportTicketsTitle.uppercase()} (${tickets.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(
                                onClick = onOpenSupportTicket,
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("+ ${strings.newTicket}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    if (tickets.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                title = strings.supportTicketsTitle,
                                subtitle = if (isFr) {
                                    "Aucune demande active. Créez un ticket support, facturation ou changement de formule."
                                } else {
                                    "No open requests. Create a support, billing, or plan upgrade ticket."
                                }
                            )
                        }
                    } else {
                        items(tickets, key = { it.id }) { ticket ->
                            MonochromeCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(text = ticket.category)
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
                                    text = ticket.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                ticket.adminNote?.takeIf { it.isNotBlank() }?.let { note ->
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "${if (isFr) "Réponse Control Center" else "Control Center Note"}: $note",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "M09 • ${strings.recentAuditActivity.uppercase()} (${audits.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (audits.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = {
                                        val json = audits.joinToString(prefix = "[\n", postfix = "\n]", separator = ",\n") { log ->
                                            "  {\"id\":\"${log.id}\",\"action\":\"${log.action}\",\"division\":\"${log.division}\",\"severity\":\"${log.severity}\",\"details\":\"${log.details.replace("\"", "'")}\"}"
                                        }
                                        clipboard.setText(AnnotatedString(json))
                                        onExportAuditJson(json)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Export JSON", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    if (audits.isEmpty()) {
                        item {
                            EmptyStatePanel(title = "M09 Audit", subtitle = strings.emptyStateMessage)
                        }
                    } else {
                        items(audits, key = { it.id }) { log ->
                            MonochromeCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(log.action, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    StatusPill(text = log.severity)
                                }
                                Text(log.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                // TAB 3: Preferences & Settings (M10)
                3 -> {
                    item {
                        MonochromeCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Settings, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "M10 • ${strings.coreSettingsTab}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(14.dp))

                            Text(strings.languageLabel, style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AppLanguage.entries.forEach { lang ->
                                    FilterChip(
                                        selected = currentLanguage == lang,
                                        onClick = {
                                            onSavePreferences(
                                                profile?.displayName ?: "Member",
                                                profile?.jobTitle,
                                                lang.code,
                                                currentThemeMode,
                                                currentCurrency,
                                                profile?.mfaEnforced ?: true
                                            )
                                        },
                                        label = { Text(if (lang == AppLanguage.FR) "Français" else "English") }
                                    )
                                }
                            }

                            Spacer(Modifier.height(14.dp))
                            Text("Theme", style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                    "dark" to strings.darkThemeLabel,
                                    "light" to strings.lightThemeLabel,
                                    "system" to strings.systemThemeLabel
                                ).forEach { (mode, label) ->
                                    FilterChip(
                                        selected = currentThemeMode == mode,
                                        onClick = {
                                            onSavePreferences(
                                                profile?.displayName ?: "Member",
                                                profile?.jobTitle,
                                                currentLanguage.code,
                                                mode,
                                                currentCurrency,
                                                profile?.mfaEnforced ?: true
                                            )
                                        },
                                        label = { Text(label) }
                                    )
                                }
                            }

                            Spacer(Modifier.height(14.dp))
                            Text(strings.currencyLabel, style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                EcosystemCatalog.supportedCurrencies.forEach { code ->
                                    FilterChip(
                                        selected = currentCurrency == code,
                                        onClick = {
                                            onSavePreferences(
                                                profile?.displayName ?: "Member",
                                                profile?.jobTitle,
                                                currentLanguage.code,
                                                currentThemeMode,
                                                code,
                                                profile?.mfaEnforced ?: true
                                            )
                                        },
                                        label = { Text(code) }
                                    )
                                }
                            }

                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.mfaProtectionLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = profile?.mfaEnforced ?: true,
                                    onCheckedChange = { checked ->
                                        onSavePreferences(
                                            profile?.displayName ?: "Member",
                                            profile?.jobTitle,
                                            currentLanguage.code,
                                            currentThemeMode,
                                            currentCurrency,
                                            checked
                                        )
                                    }
                                )
                            }

                            Spacer(Modifier.height(18.dp))
                            OutlinedButton(
                                onClick = onSignOut,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sign_out_button")
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(strings.signOut)
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDeleteOrg?.let { org ->
        AlertDialog(
            onDismissRequest = { pendingDeleteOrg = null },
            title = { Text("${strings.delete}: ${org.name}") },
            text = {
                Text(
                    if (isFr) {
                        "Cette action supprime l'organisation ${org.name} dans Firestore. Confirmez-vous la suppression ?"
                    } else {
                        "This permanently deletes organization ${org.name} in Firestore. Confirm deletion?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteOrg(org)
                        pendingDeleteOrg = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteOrg = null }) { Text(strings.cancel) }
            }
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            title = { Text(if (isFr) "Supprimer le profil" else "Delete Profile") },
            text = {
                Text(
                    if (isFr) {
                        "Votre fiche profil Firestore sera supprimée et votre session fermée."
                    } else {
                        "Your Firestore profile record will be deleted and your session signed out."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}
