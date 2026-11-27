package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.model.AiAssistantRole
import com.example.model.EcosystemCatalog
import com.example.model.ListingReview
import com.example.model.MarketplaceListing
import com.example.model.ModuleProgressStatus
import com.example.model.UniorgexDivision
import com.example.model.UniorgexModuleSpec
import com.example.ui.UiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MonochromeCard
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.components.formatCurrencyCents
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.util.Locale

@Composable
fun CatalogHomeScreen(
    listingsState: UiState<List<MarketplaceListing>>,
    reviewsState: UiState<List<ListingReview>>,
    resolvedModules: List<UniorgexModuleSpec>,
    currentPlan: String,
    cartCount: Int,
    commissionRateBps: Long,
    onNavigateDivision: (UniorgexDivision) -> Unit,
    onSelectModule: (UniorgexModuleSpec) -> Unit,
    onAddToCart: (MarketplaceListing) -> Unit,
    onOpenCart: () -> Unit,
    onOrderListing: (MarketplaceListing) -> Unit,
    onLaunchAiRole: (AiAssistantRole) -> Unit,
    onOpenPublishListing: () -> Unit,
    onRequestPlanUpgrade: (planCode: String) -> Unit
) {
    val strings = LocalStrings.current
    val isFr = strings.language == AppLanguage.FR
    var searchQuery by remember { mutableStateOf("") }
    var selectedShelf by remember { mutableStateOf("ALL") }
    var selectedDivisionFilter by remember { mutableStateOf<UniorgexDivision?>(null) }

    val query = searchQuery.trim().lowercase()
    val listings = (listingsState as? UiState.Success)?.data.orEmpty()
        .filter {
            query.isBlank() ||
                it.title.lowercase().contains(query) ||
                it.description.lowercase().contains(query) ||
                it.category.lowercase().contains(query)
        }
    val reviewsByListing = (reviewsState as? UiState.Success)?.data.orEmpty()
        .groupBy { it.listingId }

    val filteredModules = remember(query, selectedDivisionFilter, resolvedModules) {
        resolvedModules.filter { mod ->
            val divMatch = selectedDivisionFilter == null || mod.division == selectedDivisionFilter
            val textMatch = query.isBlank() ||
                mod.titleFr.lowercase().contains(query) ||
                mod.titleEn.lowercase().contains(query) ||
                mod.id.lowercase().contains(query)
            divMatch && textMatch
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (cartCount > 0) {
            item {
                MonochromeCard(onClick = onOpenCart) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.ShoppingCart, contentDescription = strings.cartTitle)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${strings.cartTitle} ($cartCount)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        StatusPill(text = strings.checkoutNow, tone = StatusTone.SUCCESS)
                    }
                }
            }
        }

        // Universal Catalog Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .clip(MaterialTheme.shapes.large)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_catalog_banner),
                    contentDescription = strings.catalogsHeroTitle,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x4409090B), Color(0xE609090B))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    StatusPill(
                        text = if (isFr) "PORTAIL UNIFIÉ DES CATALOGUES" else "UNIFIED CATALOG PORTAL",
                        tone = StatusTone.SUCCESS
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = strings.catalogsHeroTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = strings.catalogsHeroSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD4D4D8),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Global Catalog Search
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("catalog_search_input")
            )
        }

        // Shelf Selector Chips
        item {
            val shelves = listOf(
                "ALL" to strings.allCatalogsTab,
                "MARKET" to strings.marketplaceCatalogTab,
                "MODULES" to strings.modulesCatalogTab,
                "AI" to strings.aiCatalogTab,
                "PLANS" to strings.plansCatalogTab
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                shelves.forEach { (code, label) ->
                    FilterChip(
                        selected = selectedShelf == code,
                        onClick = { selectedShelf = code },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        // 1. DIVISIONS SUMMARY GRID
        if (selectedShelf == "ALL") {
            item {
                Text(
                    text = if (isFr) "CATALOGUE DES 4 DIVISIONS OFFICIELLES" else "4 OFFICIAL DIVISIONS CATALOG",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(UniorgexDivision.entries, key = { it.code }) { div ->
                val count = resolvedModules.count { it.division == div }
                val screens = resolvedModules.filter { it.division == div }.sumOf { it.plannedScreens }
                MonochromeCard(onClick = { onNavigateDivision(div) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isFr) div.titleFr else div.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isFr) div.subtitleFr else div.subtitleEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "$count MOD",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$screens ${if (isFr) "écrans" else "screens"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 2. MARKETPLACE CATALOG
        if (selectedShelf == "ALL" || selectedShelf == "MARKET") {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isFr) "CATALOGUE MARKETPLACE MONDIAL" else "GLOBAL MARKETPLACE CATALOG",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "+ ${strings.publishListing}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onOpenPublishListing() }
                            .padding(4.dp)
                    )
                }
            }

            if (listings.isEmpty()) {
                item {
                    EmptyStatePanel(
                        title = if (isFr) "Catalogue Marketplace prêt" else "Marketplace Catalog Ready",
                        subtitle = if (isFr) {
                            "Publiez un produit physique, logiciel, création ou service dans l'onglet Commerce."
                        } else {
                            "Publish a physical product, software, design, or service from the Commerce tab."
                        }
                    )
                }
            } else {
                items(listings, key = { it.id }) { listing ->
                    val itemReviews = reviewsByListing[listing.id].orEmpty()
                    val avgRating = if (itemReviews.isEmpty()) null else itemReviews.map { it.rating }.average()
                    MonochromeCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                StatusPill(text = "${listing.category} • ${listing.licenseType}")
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = listing.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = listing.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = formatCurrencyCents(listing.priceCents, listing.currency),
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val ratingTxt = if (avgRating != null) {
                                " • ★ ${String.format(Locale.US, "%.1f", avgRating)} (${itemReviews.size})"
                            } else ""
                            Text(
                                text = "${listing.sellerName} • ${listing.salesCount} ${if (isFr) "ventes" else "sales"}$ratingTxt",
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
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(strings.buyNow, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. AI SERVICES CATALOG
        if (selectedShelf == "ALL" || selectedShelf == "AI") {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isFr) "CATALOGUE SERVICES IA (GEMINI 3.8 FLASH)" else "AI SERVICES CATALOG (GEMINI 3.8 FLASH)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(AiAssistantRole.entries, key = { it.code }) { role ->
                MonochromeCard(onClick = { onLaunchAiRole(role) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isFr) role.titleFr else role.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isFr) role.descriptionFr else role.descriptionEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        StatusPill(text = "AI", tone = StatusTone.SUCCESS)
                    }
                }
            }
        }

        // 4. 84 MODULES CATALOG
        if (selectedShelf == "MODULES") {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedDivisionFilter == null,
                        onClick = { selectedDivisionFilter = null },
                        label = { Text(if (isFr) "Tous (84)" else "All (84)") }
                    )
                    UniorgexDivision.entries.forEach { div ->
                        FilterChip(
                            selected = selectedDivisionFilter == div,
                            onClick = { selectedDivisionFilter = div },
                            label = { Text(div.code.replace("_", " ")) }
                        )
                    }
                }
            }
            items(filteredModules, key = { it.id }) { mod ->
                MonochromeCard(onClick = { onSelectModule(mod) }) {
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
                            text = "${mod.builtScreens}/${mod.plannedScreens}",
                            tone = when (mod.status) {
                                ModuleProgressStatus.VALIDATED -> StatusTone.SUCCESS
                                ModuleProgressStatus.IN_DEVELOPMENT -> StatusTone.WARNING
                                ModuleProgressStatus.DESIGN -> StatusTone.NEUTRAL
                            }
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isFr) mod.descriptionFr else mod.descriptionEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 5. SUBSCRIPTION PLANS CATALOG
        if (selectedShelf == "ALL" || selectedShelf == "PLANS") {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isFr) "CATALOGUE FORMULES & ABONNEMENTS (EUR)" else "PLANS & SUBSCRIPTIONS CATALOG (EUR)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(EcosystemCatalog.subscriptionPlans, key = { it.code }) { plan ->
                val isCurrent = currentPlan.equals(plan.code, ignoreCase = true)
                MonochromeCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isFr) plan.nameFr else plan.nameEn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (isCurrent) {
                                Spacer(Modifier.width(8.dp))
                                StatusPill(text = if (isFr) "ACTIF" else "ACTIVE", tone = StatusTone.SUCCESS)
                            }
                        }
                        Text(
                            text = plan.priceEurMonthly,
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isFr) plan.summaryFr else plan.summaryEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    (if (isFr) plan.featuresFr else plan.featuresEn).forEach { feat ->
                        Text(
                            text = "• $feat",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (!isCurrent) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { onRequestPlanUpgrade(plan.code) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.requestPlan)
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Business, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${strings.commissionNotice} (${commissionRateBps / 100.0}%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
