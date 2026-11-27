package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.model.CartItem
import com.example.model.CommerceOrder
import com.example.model.EcosystemCatalog
import com.example.model.MarketplaceListing
import com.example.model.OrderMessage
import com.example.model.UniorgexDivision
import com.example.model.UniorgexModuleSpec
import com.example.ui.components.MonochromeCard
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.components.formatCurrencyCents
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun CreateOrEditListingDialog(
    defaultCurrency: String,
    existingListing: MarketplaceListing? = null,
    onConfirm: (
        title: String,
        description: String,
        category: String,
        priceCents: Long,
        currency: String,
        licenseType: String,
        published: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val isFr = strings.language == AppLanguage.FR
    var title by remember(existingListing?.id) { mutableStateOf(existingListing?.title ?: "") }
    var description by remember(existingListing?.id) { mutableStateOf(existingListing?.description ?: "") }
    var category by remember(existingListing?.id) { mutableStateOf(existingListing?.category ?: "DIGITAL") }
    var priceInput by remember(existingListing?.id) {
        mutableStateOf(
            if (existingListing != null) String.format(java.util.Locale.US, "%.2f", existingListing.priceCents / 100.0)
            else "49.00"
        )
    }
    var currency by remember(existingListing?.id) { mutableStateOf(existingListing?.currency ?: defaultCurrency) }
    var licenseType by remember(existingListing?.id) { mutableStateOf(existingListing?.licenseType ?: "COMMERCIAL") }
    var published by remember(existingListing?.id) { mutableStateOf(existingListing?.published ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existingListing == null) strings.publishListing else strings.edit) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isFr) "Nom du produit / service" else "Product / Service Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text(if (isFr) "Catégorie" else "Category", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("DIGITAL", "SOFTWARE", "CREATIVE", "SERVICE", "PHYSICAL", "AI_ASSET").forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = priceInput,
                    onValueChange = { priceInput = it },
                    label = { Text(if (isFr) "Prix ($currency)" else "Price ($currency)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text(if (isFr) "Licence & Devise" else "License & Currency", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("STANDARD", "COMMERCIAL", "ENTERPRISE", "OPEN").forEach { lic ->
                        FilterChip(selected = licenseType == lic, onClick = { licenseType = lic }, label = { Text(lic) })
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EcosystemCatalog.supportedCurrencies.forEach { code ->
                        FilterChip(selected = currency == code, onClick = { currency = code }, label = { Text(code) })
                    }
                }
                if (existingListing != null) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (isFr) "Publié sur le catalogue" else "Published on catalog")
                        Switch(checked = published, onCheckedChange = { published = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cents = ((priceInput.replace(",", ".").toDoubleOrNull() ?: 0.0) * 100.0).toLong().coerceAtLeast(0L)
                    onConfirm(title, description, category, cents, currency, licenseType, published)
                },
                enabled = title.trim().length >= 2 && description.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(if (existingListing == null) strings.create else strings.save)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}

@Composable
fun CartCheckoutDialog(
    cartItems: List<CartItem>,
    commissionRateBps: Long,
    onUpdateQuantity: (listingId: String, delta: Int) -> Unit,
    onRemoveItem: (listingId: String) -> Unit,
    onCheckout: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val isFr = strings.language == AppLanguage.FR
    val totalsByCurrency = cartItems.groupBy { it.listing.currency }
        .mapValues { (_, items) -> items.sumOf { it.listing.priceCents * it.quantity } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.cartTitle} (${cartItems.sumOf { it.quantity }})") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (cartItems.isEmpty()) {
                    Text(strings.emptyStateMessage, style = MaterialTheme.typography.bodySmall)
                } else {
                    cartItems.forEach { item ->
                        MonochromeCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.listing.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = formatCurrencyCents(item.listing.priceCents, item.listing.currency),
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily)
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onUpdateQuantity(item.listing.id, -1) }) {
                                        Icon(Icons.Outlined.Remove, contentDescription = "-")
                                    }
                                    Text("${item.quantity}", style = MaterialTheme.typography.labelLarge)
                                    IconButton(onClick = { onUpdateQuantity(item.listing.id, 1) }) {
                                        Icon(Icons.Outlined.Add, contentDescription = "+")
                                    }
                                    IconButton(onClick = { onRemoveItem(item.listing.id) }) {
                                        Icon(Icons.Outlined.Delete, contentDescription = strings.delete)
                                    }
                                }
                            }
                        }
                    }
                    totalsByCurrency.forEach { (curr, totalCents) ->
                        val commCents = (totalCents * commissionRateBps) / 10_000L
                        Text(
                            text = "Total $curr: ${formatCurrencyCents(totalCents, curr)} (incl. ${commissionRateBps / 100.0}% = ${formatCurrencyCents(commCents, curr)})",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onCheckout,
                enabled = cartItems.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(strings.checkoutNow)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}

@Composable
fun OrderMessagesDialog(
    order: CommerceOrder,
    messages: List<OrderMessage>,
    currentUserId: String,
    onSendMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val isFr = strings.language == AppLanguage.FR
    var draft by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.orderMessages} • ${order.listingTitle}") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 100.dp, max = 260.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (messages.isEmpty()) {
                        Text(
                            text = if (isFr) "Aucun message pour cette commande. Démarrez la conversation." else "No messages on this order yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        messages.forEach { msg ->
                            val isMe = msg.senderId == currentUserId
                            MonochromeCard {
                                Text(
                                    text = if (isMe) (if (isFr) "Vous" else "You") else msg.senderName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(msg.text, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(if (isFr) "Écrire au vendeur / acheteur…" else "Write to seller / buyer…") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (draft.isNotBlank()) {
                        onSendMessage(draft)
                        draft = ""
                    }
                },
                enabled = draft.isNotBlank(),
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
fun SubmitReviewDialog(
    listingTitle: String,
    onConfirm: (rating: Long, comment: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val isFr = strings.language == AppLanguage.FR
    var rating by remember { mutableLongStateOf(5L) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.leaveReview} • $listingTitle") },
        text = {
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1L..5L).forEach { star ->
                        IconButton(onClick = { rating = star }) {
                            Icon(
                                imageVector = if (star <= rating) Icons.Outlined.Star else Icons.Outlined.StarBorder,
                                contentDescription = "$star"
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text(if (isFr) "Votre avis client" else "Your review") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(rating, comment) },
                enabled = comment.trim().length >= 2,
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
fun ModuleDetailDialog(
    module: UniorgexModuleSpec,
    onOpenDivision: (UniorgexDivision, String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val isFr = strings.language == AppLanguage.FR
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${module.id} • ${if (isFr) module.titleFr else module.titleEn}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(
                    text = "${if (isFr) module.status.labelFr else module.status.labelEn} • ${module.builtScreens}/${module.plannedScreens}",
                    tone = StatusTone.SUCCESS
                )
                Text(
                    text = if (isFr) module.descriptionFr else module.descriptionEn,
                    style = MaterialTheme.typography.bodySmall
                )
                (if (isFr) module.keyCapabilitiesFr else module.keyCapabilitiesEn).forEach { cap ->
                    Text("• $cap", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onOpenDivision(module.division, module.id) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(if (isFr) "Ouvrir le module" else "Open Module")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}
