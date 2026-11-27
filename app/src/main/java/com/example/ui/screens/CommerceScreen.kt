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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.model.AiAssistantRole
import com.example.model.CommerceOrder
import com.example.model.EcosystemCatalog
import com.example.model.ListingReview
import com.example.model.MarketplaceListing
import com.example.ui.UiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MetricTile
import com.example.ui.components.MonochromeCard
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.components.formatCurrencyCents
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.util.Locale

@Composable
fun CommerceScreen(
    currentUserId: String,
    publishedListingsState: UiState<List<MarketplaceListing>>,
    myListingsState: UiState<List<MarketplaceListing>>,
    myOrdersState: UiState<List<CommerceOrder>>,
    reviewsState: UiState<List<ListingReview>>,
    cartCount: Int,
    commissionRateBps: Long,
    preferredCurrency: String,
    onOpenPublishListing: () -> Unit,
    onEditListing: (MarketplaceListing) -> Unit,
    onToggleListingPublished: (listingId: String, published: Boolean) -> Unit,
    onDeleteListing: (String) -> Unit,
    onAddToCart: (MarketplaceListing) -> Unit,
    onOpenCart: () -> Unit,
    onOrderListing: (MarketplaceListing) -> Unit,
    onUpdateOrderStatus: (orderId: String, status: String) -> Unit,
    onOpenOrderMessages: (CommerceOrder) -> Unit,
    onOpenReviewOrder: (CommerceOrder) -> Unit,
    onLaunchAiStudio: (AiAssistantRole) -> Unit
) {
    val strings = LocalStrings.current
    val isFr = strings.language == AppLanguage.FR
    var selectedTab by remember { mutableStateOf(0) }
    var selectedCategory by remember { mutableStateOf("ALL") }
    var pendingDeleteListing by remember { mutableStateOf<MarketplaceListing?>(null) }

    val published = (publishedListingsState as? UiState.Success)?.data.orEmpty()
        .filter { selectedCategory == "ALL" || it.category == selectedCategory }
    val myListings = (myListingsState as? UiState.Success)?.data.orEmpty()
    val myOrders = (myOrdersState as? UiState.Success)?.data.orEmpty()
    val reviewsByListing = (reviewsState as? UiState.Success)?.data.orEmpty()
        .groupBy { it.listingId }

    val sellerOrders = myOrders.filter { it.sellerId == currentUserId && it.status != "REFUNDED" }
    val sellerByCurrency = sellerOrders.groupBy { it.currency }

    val tabs = listOf(
        strings.commerceMarketTab,
        strings.commerceSellerTab,
        strings.commerceOrdersTab,
        strings.commerceRevenueTab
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

        if (cartCount > 0) {
            MonochromeCard(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${strings.cartTitle} ($cartCount)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = onOpenCart,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(strings.checkoutNow, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                // TAB 0: Global Marketplace Catalog
                0 -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EcosystemCatalog.marketplaceCategories.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat) }
                                )
                            }
                        }
                    }
                    if (published.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                title = if (isFr) "Marketplace prête" else "Marketplace Ready",
                                subtitle = if (isFr) {
                                    "Publiez votre première offre numérique, physique, logicielle ou service."
                                } else {
                                    "Publish your first digital, physical, software, or service listing."
                                }
                            )
                        }
                    } else {
                        items(published, key = { it.id }) { listing ->
                            val itemReviews = reviewsByListing[listing.id].orEmpty()
                            val avgRating = if (itemReviews.isNotEmpty()) {
                                String.format(Locale.US, "%.1f", itemReviews.map { it.rating }.average())
                            } else {
                                null
                            }
                            MonochromeCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        StatusPill(text = "${listing.category} • ${listing.licenseType}")
                                        Spacer(Modifier.height(6.dp))
                                        Text(listing.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = listing.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = formatCurrencyCents(listing.priceCents, listing.currency),
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (avgRating != null) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "★ $avgRating (${itemReviews.size}) • \"${itemReviews.first().comment}\"",
                                        style = MaterialTheme.typography.labelSmall,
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
                                        text = "${listing.sellerName} • ${listing.salesCount} ${if (isFr) "ventes" else "sales"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = { onAddToCart(listing) },
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Icon(Icons.Outlined.AddShoppingCart, contentDescription = strings.addToCart, modifier = Modifier.size(16.dp))
                                        }
                                        Button(
                                            onClick = { onOrderListing(listing) },
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            )
                                        ) {
                                            Text(strings.buyNow, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 1: Seller Publishing Studio
                1 -> {
                    item {
                        MonochromeCard {
                            Text(
                                text = if (isFr) "Studio Vendeur & Création" else "Seller & Creation Studio",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = strings.commissionNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onOpenPublishListing,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.testTag("commerce_publish_button")
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.publishListing)
                                }
                                OutlinedButton(
                                    onClick = { onLaunchAiStudio(AiAssistantRole.COMMERCE_STUDIO) },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("IA Studio")
                                }
                            }
                        }
                    }
                    items(myListings, key = { it.id }) { item ->
                        MonochromeCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${item.category} • ${formatCurrencyCents(item.priceCents, item.currency)} • ${item.salesCount} ${if (isFr) "ventes" else "sales"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(
                                    text = if (item.published) "PUBLISHED" else "PAUSED",
                                    tone = if (item.published) StatusTone.SUCCESS else StatusTone.NEUTRAL
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(
                                        checked = item.published,
                                        onCheckedChange = { checked -> onToggleListingPublished(item.id, checked) }
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (item.published) (if (isFr) "En ligne" else "Live") else (if (isFr) "En pause" else "Paused"),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                Row {
                                    IconButton(onClick = { onEditListing(item) }) {
                                        Icon(Icons.Outlined.Edit, contentDescription = strings.edit, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { pendingDeleteListing = item }) {
                                        Icon(Icons.Outlined.Delete, contentDescription = strings.delete, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 2: Orders, Digital Licenses, Messaging, Disputes & Reviews
                2 -> {
                    if (myOrders.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                title = strings.commerceOrdersTab,
                                subtitle = strings.emptyStateMessage
                            )
                        }
                    } else {
                        items(myOrders, key = { it.id }) { order ->
                            val isSeller = order.sellerId == currentUserId
                            val isBuyer = order.buyerId == currentUserId
                            MonochromeCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(
                                        text = if (isSeller) (if (isFr) "VENTE" else "SALE") else (if (isFr) "ACHAT" else "PURCHASE"),
                                        tone = if (isSeller) StatusTone.SUCCESS else StatusTone.NEUTRAL
                                    )
                                    StatusPill(
                                        text = order.status,
                                        tone = when (order.status) {
                                            "FULFILLED" -> StatusTone.SUCCESS
                                            "DISPUTED", "REFUNDED" -> StatusTone.WARNING
                                            else -> StatusTone.NEUTRAL
                                        }
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(order.listingTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "License: ${order.licenseKey}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${formatCurrencyCents(order.grossAmountCents, order.currency)} • Comm (${order.commissionRateBps / 100.0}%): ${formatCurrencyCents(order.commissionAmountCents, order.currency)} • Net: ${formatCurrencyCents(order.netSellerAmountCents, order.currency)}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily)
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onOpenOrderMessages(order) },
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.orderMessages, style = MaterialTheme.typography.labelSmall)
                                    }

                                    if (isSeller && (order.status == "CONFIRMED" || order.status == "DISPUTED")) {
                                        Button(
                                            onClick = { onUpdateOrderStatus(order.id, "FULFILLED") },
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            )
                                        ) {
                                            Text(if (isFr) "Valider livraison" else "Fulfill Order", style = MaterialTheme.typography.labelSmall)
                                        }
                                        OutlinedButton(
                                            onClick = { onUpdateOrderStatus(order.id, "REFUNDED") },
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(if (isFr) "Rembourser" else "Refund", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }

                                    if (isBuyer && order.status != "REFUNDED") {
                                        OutlinedButton(
                                            onClick = { onOpenReviewOrder(order) },
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Outlined.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.leaveReview, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }

                                    if (isBuyer && (order.status == "CONFIRMED" || order.status == "FULFILLED")) {
                                        OutlinedButton(
                                            onClick = { onUpdateOrderStatus(order.id, "DISPUTED") },
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Outlined.ReportProblem, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.disputeOrder, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 3: Seller Revenue Center (Isolated strictly per currency & per seller)
                3 -> {
                    item {
                        MonochromeCard {
                            StatusPill(
                                text = if (isFr) "CENTRE FINANCIER VENDEUR ISOLÉ" else "ISOLATED SELLER REVENUE CENTER",
                                tone = StatusTone.SUCCESS
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = strings.sellerRevenueCenter,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isFr) {
                                    "Vos ventes brutes, commissions (${commissionRateBps / 100.0}%) et soldes nets sont calculés par devise d'origine."
                                } else {
                                    "Your gross sales, platform commissions (${commissionRateBps / 100.0}%), and net payout balance are computed per original currency."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (sellerByCurrency.isEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MetricTile(
                                    label = strings.grossSales,
                                    value = formatCurrencyCents(0L, preferredCurrency),
                                    caption = "0 ${if (isFr) "ventes" else "sales"}",
                                    icon = Icons.Outlined.ReceiptLong,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricTile(
                                    label = strings.platformCommission,
                                    value = formatCurrencyCents(0L, preferredCurrency),
                                    caption = "${commissionRateBps / 100.0}%",
                                    icon = Icons.Outlined.Percent,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        item {
                            MetricTile(
                                label = strings.netSellerBalance,
                                value = formatCurrencyCents(0L, preferredCurrency),
                                caption = preferredCurrency,
                                icon = Icons.Outlined.AccountBalanceWallet,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        sellerByCurrency.forEach { (curr, currOrders) ->
                            val gross = currOrders.sumOf { it.grossAmountCents }
                            val comm = currOrders.sumOf { it.commissionAmountCents }
                            val net = currOrders.sumOf { it.netSellerAmountCents }
                            item(key = "rev_hdr_$curr") {
                                Text(
                                    text = "$curr • ${currOrders.size} ${if (isFr) "vente(s)" else "sale(s)"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            item(key = "rev_tiles_$curr") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MetricTile(
                                        label = "${strings.grossSales} ($curr)",
                                        value = formatCurrencyCents(gross, curr),
                                        caption = "${currOrders.size} tx",
                                        icon = Icons.Outlined.ReceiptLong,
                                        modifier = Modifier.weight(1f)
                                    )
                                    MetricTile(
                                        label = "${strings.platformCommission} ($curr)",
                                        value = formatCurrencyCents(comm, curr),
                                        caption = "${commissionRateBps / 100.0}%",
                                        icon = Icons.Outlined.Percent,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            item(key = "rev_net_$curr") {
                                MetricTile(
                                    label = "${strings.netSellerBalance} ($curr)",
                                    value = formatCurrencyCents(net, curr),
                                    caption = if (isFr) "Devise d'origine préservée" else "Original currency preserved",
                                    icon = Icons.Outlined.AccountBalanceWallet,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    item {
                        MonochromeCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isFr) {
                                        "Séparation financière garantie : un vendeur ne voit jamais les revenus globaux de la plateforme."
                                    } else {
                                        "Financial separation enforced: sellers never access global platform revenue."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDeleteListing?.let { listing ->
        AlertDialog(
            onDismissRequest = { pendingDeleteListing = null },
            title = { Text("${strings.delete}: ${listing.title}") },
            text = {
                Text(
                    if (isFr) "Supprimer définitivement cette offre de la marketplace ?"
                    else "Permanently delete this marketplace listing?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteListing(listing.id)
                        pendingDeleteListing = null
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
                TextButton(onClick = { pendingDeleteListing = null }) { Text(strings.cancel) }
            }
        )
    }
}
