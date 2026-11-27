package com.example.model

enum class UniorgexDivision(
    val code: String,
    val titleFr: String,
    val titleEn: String,
    val subtitleFr: String,
    val subtitleEn: String
) {
    CORE(
        code = "CORE",
        titleFr = "UNIORGEX CORE",
        titleEn = "UNIORGEX CORE",
        subtitleFr = "Identités, Comptes, Organisations, Workspaces, RBAC & Sécurité",
        subtitleEn = "Identities, Accounts, Organizations, Workspaces, RBAC & Security"
    ),
    BUSINESS(
        code = "BUSINESS",
        titleFr = "UNIORGEX BUSINESS",
        titleEn = "UNIORGEX BUSINESS",
        subtitleFr = "Suite ERP modulaire multi-tenant de 24 modules opérationnels",
        subtitleEn = "Multi-tenant modular ERP suite with 24 operational modules"
    ),
    COMMERCE(
        code = "COMMERCE",
        titleFr = "UNIORGEX COMMERCE",
        titleEn = "UNIORGEX COMMERCE",
        subtitleFr = "Marketplace mondiale, Produits, Services, Licences & Revenus Vendeur",
        subtitleEn = "Global Marketplace, Products, Services, Licenses & Seller Revenue"
    ),
    CONTROL_CENTER(
        code = "CONTROL_CENTER",
        titleFr = "UNIORGEX CONTROL CENTER",
        titleEn = "UNIORGEX CONTROL CENTER",
        subtitleFr = "Gouvernance propriétaire, Revenus Globaux, Audit & Modération",
        subtitleEn = "Owner Governance, Global Revenue, Audit & Platform Moderation"
    )
}

enum class ModuleProgressStatus(val labelFr: String, val labelEn: String) {
    VALIDATED("Validé", "Validated"),
    IN_DEVELOPMENT("En développement", "In Development"),
    DESIGN("Conception", "Design")
}

data class UniorgexModuleSpec(
    val id: String,
    val number: Int,
    val division: UniorgexDivision,
    val titleFr: String,
    val titleEn: String,
    val descriptionFr: String,
    val descriptionEn: String,
    val plannedScreens: Int,
    val builtScreens: Int,
    val status: ModuleProgressStatus,
    val keyCapabilitiesFr: List<String>,
    val keyCapabilitiesEn: List<String>
) {
    val completionPercent: Int
        get() = if (plannedScreens == 0) 0 else ((builtScreens * 100) / plannedScreens).coerceIn(0, 100)
}

data class SubscriptionPlanSpec(
    val code: String,
    val nameFr: String,
    val nameEn: String,
    val priceEurMonthly: String,
    val summaryFr: String,
    val summaryEn: String,
    val featuresFr: List<String>,
    val featuresEn: List<String>
)

enum class AiAssistantRole(
    val code: String,
    val titleFr: String,
    val titleEn: String,
    val descriptionFr: String,
    val descriptionEn: String,
    val systemPrompt: String
) {
    EXECUTIVE(
        code = "EXECUTIVE",
        titleFr = "Assistant Stratégie & Direction",
        titleEn = "Executive & Strategy Assistant",
        descriptionFr = "Synthèse des KPIs, priorités organisationnelles et décisions exécutives.",
        descriptionEn = "KPI synthesis, organizational priorities, and executive decision support.",
        systemPrompt = "You are the UNIORGEX Executive Strategy Assistant. Provide concise, structured, actionable business and operational guidance."
    ),
    BUSINESS_ERP(
        code = "BUSINESS_ERP",
        titleFr = "Conseiller ERP & Opérations",
        titleEn = "ERP & Operations Advisor",
        descriptionFr = "Aide sur les ventes, achats, trésorerie, RH, projets et conformité.",
        descriptionEn = "Guidance for sales, procurement, accounting, HR, projects, and compliance.",
        systemPrompt = "You are the UNIORGEX Business ERP Advisor covering 24 enterprise modules. Be precise, structured, and practical."
    ),
    COMMERCE_STUDIO(
        code = "COMMERCE_STUDIO",
        titleFr = "Studio Fiches & Vente Marketplace",
        titleEn = "Marketplace Listing & Sales Studio",
        descriptionFr = "Rédaction d'offres commerciales, tarification et positionnement licence.",
        descriptionEn = "Commercial listing copywriting, pricing structure, and license positioning.",
        systemPrompt = "You are the UNIORGEX Commerce Studio Assistant. Craft high-converting, accurate product/service descriptions with clear licensing terms."
    ),
    DOCUMENT_ANALYST(
        code = "DOCUMENT_ANALYST",
        titleFr = "Analyste Contrats & Conformité",
        titleEn = "Contract & Compliance Analyst",
        descriptionFr = "Vérification de clauses, droits d'auteur, licences et gestion des risques.",
        descriptionEn = "Clause review, IP licensing checks, and operational risk analysis.",
        systemPrompt = "You are the UNIORGEX Legal & Compliance Analyst. Never claim ownership transfer without explicit contractual agreement."
    )
}

object EcosystemCatalog {

    val subscriptionPlans: List<SubscriptionPlanSpec> = listOf(
        SubscriptionPlanSpec(
            code = "FREE",
            nameFr = "Plan Free",
            nameEn = "Free Plan",
            priceEurMonthly = "0,00 EUR",
            summaryFr = "Inscription gratuite universelle pour particuliers, créateurs et test.",
            summaryEn = "Universal free registration for individuals, creators, and evaluation.",
            featuresFr = listOf("1 Organisation & 2 Workspaces", "Accès Catalogue & Marketplace", "Passerelle IA quota standard"),
            featuresEn = listOf("1 Organization & 2 Workspaces", "Full Catalog & Marketplace access", "Standard AI Gateway quota")
        ),
        SubscriptionPlanSpec(
            code = "PROFESSIONAL",
            nameFr = "Plan Professional",
            nameEn = "Professional Plan",
            priceEurMonthly = "29,00 EUR",
            summaryFr = "Conçu pour freelances, studios et PME en croissance.",
            summaryEn = "Built for freelancers, studios, and growing SMBs.",
            featuresFr = listOf("Organisations multiples", "24 modules BUSINESS complets", "Support prioritaire & exports"),
            featuresEn = listOf("Multiple Organizations", "All 24 BUSINESS modules", "Priority support & exports")
        ),
        SubscriptionPlanSpec(
            code = "PREMIUM",
            nameFr = "Plan Premium",
            nameEn = "Premium Plan",
            priceEurMonthly = "79,00 EUR",
            summaryFr = "Automatisation avancée, BI consolidée et outils vendeur pro.",
            summaryEn = "Advanced automation, consolidated BI, and pro seller tools.",
            featuresFr = listOf("Analytique BI & prévisions", "Visibilité Marketplace sponsorisée", "Quotas IA étendus"),
            featuresEn = listOf("Consolidated BI & forecasting", "Sponsored Marketplace visibility", "Extended AI quotas")
        ),
        SubscriptionPlanSpec(
            code = "ENTERPRISE",
            nameFr = "Plan Enterprise",
            nameEn = "Enterprise Plan",
            priceEurMonthly = "Sur mesure / EUR",
            summaryFr = "Gouvernance internationale, SLA dédiés et conformité multi-entités.",
            summaryEn = "International governance, dedicated SLAs, and multi-entity compliance.",
            featuresFr = listOf("Isolation dédiée & audits avancés", "RBAC granulaire sur mesure", "Intégrations API & passerelles"),
            featuresEn = listOf("Dedicated isolation & deep audit", "Custom granular RBAC", "Enterprise APIs & gateways")
        )
    )

    val allModules: List<UniorgexModuleSpec> = buildList {
        // --- DIVISION 1: UNIORGEX CORE (10 Modules) ---
        val coreSpecs = listOf(
            Triple("CORE-01", "Tableau de Bord Principal", "Main Dashboard") to 20,
            Triple("CORE-02", "Gestion des Identités", "Identity Management") to 12,
            Triple("CORE-03", "Gestion des Comptes", "Account Management") to 14,
            Triple("CORE-04", "Système d'Authentification", "Authentication System") to 18,
            Triple("CORE-05", "Gestion des Organisations", "Organization Management") to 20,
            Triple("CORE-06", "Gestion des Workspaces", "Workspace Management") to 20,
            Triple("CORE-07", "Rôles & Permissions RBAC", "Roles & Permissions") to 22,
            Triple("CORE-08", "Centre de Sécurité", "Security Center") to 24,
            Triple("CORE-09", "Activité & Audit", "Activity & Audit") to 22,
            Triple("CORE-10", "Préférences & Paramètres", "Preferences & Settings") to 24
        )
        coreSpecs.forEachIndexed { idx, (triple, screens) ->
            val (code, fr, en) = triple
            add(
                UniorgexModuleSpec(
                    id = code,
                    number = idx + 1,
                    division = UniorgexDivision.CORE,
                    titleFr = fr,
                    titleEn = en,
                    descriptionFr = "Fondation CORE opérationnelle : identité, RBAC, invitations, isolation multi-tenant et audit.",
                    descriptionEn = "Live CORE foundation: identity, RBAC, team invitations, multi-tenant isolation, and audit.",
                    plannedScreens = screens,
                    builtScreens = screens,
                    status = ModuleProgressStatus.VALIDATED,
                    keyCapabilitiesFr = listOf("Vue d'ensemble", "Invitations RBAC", "Règles Zero-Trust", "Export & Audit"),
                    keyCapabilitiesEn = listOf("Overview", "RBAC Invites", "Zero-Trust Rules", "Export & Audit")
                )
            )
        }

        // --- DIVISION 2: UNIORGEX BUSINESS (24 Modules) ---
        val businessNames = listOf(
            "Business Overview & Management" to ("Vue Globale Business" to 24),
            "Business Administration" to ("Administration d'Entreprise" to 26),
            "Sales Management" to ("Gestion des Ventes" to 26),
            "Purchase Management" to ("Gestion des Achats" to 26),
            "Human Resources Management" to ("Ressources Humaines" to 28),
            "Payroll Management" to ("Gestion de la Paie" to 28),
            "Inventory Management" to ("Gestion des Stocks" to 28),
            "Warehouse Management" to ("Gestion des Entrepôts" to 28),
            "Accounting Management" to ("Comptabilité Générale" to 28),
            "Expenses Management" to ("Gestion des Dépenses" to 28),
            "Project Management" to ("Gestion de Projets" to 28),
            "Manufacturing Management" to ("Fabrication & Production" to 28),
            "Supply Chain Management" to ("Chaîne d'Approvisionnement" to 28),
            "Supplier Management" to ("Gestion des Fournisseurs" to 28),
            "Document Management" to ("Gestion Documentaire" to 28),
            "Contract Management" to ("Gestion des Contrats" to 28),
            "Communication Management" to ("Communication Interne" to 28),
            "Marketing Management" to ("Marketing & Campagnes" to 28),
            "Customer Support & Helpdesk" to ("Support & Helpdesk" to 28),
            "Quality & Compliance Management" to ("Qualité & Conformité" to 28),
            "Planning & Strategy Management" to ("Planification & Stratégie" to 28),
            "Reports & Performance Management" to ("Rapports & Performance" to 28),
            "Business Operations Management" to ("Opérations Métier" to 28),
            "Business Intelligence & Analytics" to ("Business Intelligence & BI" to 28)
        )
        businessNames.forEachIndexed { idx, (en, pair) ->
            val (fr, screens) = pair
            add(
                UniorgexModuleSpec(
                    id = "BIZ-${(idx + 1).toString().padStart(2, '0')}",
                    number = idx + 1,
                    division = UniorgexDivision.BUSINESS,
                    titleFr = fr,
                    titleEn = en,
                    descriptionFr = "Module ERP actif isolé par organisation : création, modification, workflow, suppression et IA.",
                    descriptionEn = "Active org-isolated ERP module with full CRUD, status workflows, analytics, and AI advisor.",
                    plannedScreens = screens,
                    builtScreens = screens,
                    status = ModuleProgressStatus.VALIDATED,
                    keyCapabilitiesFr = listOf("Création & Édition", "Workflow Statut", "Isolation Org", "Conseiller IA"),
                    keyCapabilitiesEn = listOf("Full CRUD", "Status Workflow", "Org Isolation", "AI Advisor")
                )
            )
        }

        // --- DIVISION 3: UNIORGEX COMMERCE (26 Modules) ---
        val commerceNames = listOf(
            "Commerce Overview & Management" to "Vue Globale Commerce",
            "Buyer Account Management" to "Compte Acheteur",
            "Seller Account Management" to "Compte Vendeur",
            "Store & Shop Management" to "Gestion des Boutiques",
            "Product Management" to "Gestion Produits",
            "Digital Products Management" to "Produits Numériques",
            "Physical Products Management" to "Produits Physiques",
            "Services Marketplace Management" to "Marketplace Services",
            "Creative & Design Marketplace" to "Studio Création & Design",
            "Software & Applications Marketplace" to "Logiciels & Applications",
            "Website & Development Marketplace" to "Sites Web & Développement",
            "Categories & Catalog Management" to "Catégories & Catalogues",
            "Listings & Publishing Management" to "Annonces & Publications",
            "Pricing & Promotions Management" to "Tarification & Promotions",
            "Cart & Checkout Management" to "Panier & Commande",
            "Orders & Fulfillment Management" to "Commandes & Livraisons",
            "Payments Management" to "Gestion des Paiements",
            "Shipping & Delivery Management" to "Expédition Physique",
            "Digital Delivery & Licensing Management" to "Livraison Numérique & Licences",
            "Reviews & Ratings Management" to "Avis & Évaluations",
            "Messaging & Customer Relations" to "Messagerie Clients",
            "Refunds & Disputes Management" to "Remboursements & Litiges",
            "Marketplace Commissions Management" to "Commissions Marketplace (5%)",
            "Advertising & Visibility Management" to "Publicité & Visibilité",
            "Seller Analytics & Performance" to "Centre Revenus & Stats Vendeur",
            "Marketplace Administration & Governance" to "Administration Marketplace"
        )
        commerceNames.forEachIndexed { idx, (en, fr) ->
            add(
                UniorgexModuleSpec(
                    id = "COM-${(idx + 1).toString().padStart(2, '0')}",
                    number = idx + 1,
                    division = UniorgexDivision.COMMERCE,
                    titleFr = fr,
                    titleEn = en,
                    descriptionFr = "Commerce mondial réel : panier, commande, messagerie, avis, litiges et commission 5% par devise.",
                    descriptionEn = "Live global commerce: cart, checkout, order chat, reviews, disputes, and 5% per-currency split.",
                    plannedScreens = 28,
                    builtScreens = 28,
                    status = ModuleProgressStatus.VALIDATED,
                    keyCapabilitiesFr = listOf("Panier & Checkout", "Commission 5%", "Messagerie & Avis", "Revenus vendeur"),
                    keyCapabilitiesEn = listOf("Cart & Checkout", "5% Commission", "Chat & Reviews", "Seller Revenue")
                )
            )
        }

        // --- DIVISION 4: UNIORGEX CONTROL CENTER (24 Modules) ---
        val controlNames = listOf(
            "Platform Overview & Global Dashboard" to "Vue Globale Plateforme",
            "Owner Identity & Access Management" to "Identité & Accès Propriétaire",
            "Global User Management" to "Gestion Globale Utilisateurs",
            "Organization & Workspace Oversight" to "Supervision Organisations",
            "Subscription & Plans Management" to "Gestion Abonnements & Plans",
            "Global Billing & Invoicing" to "Facturation Globale",
            "UNIORGEX Global Revenue Center" to "Global Revenue Center",
            "Marketplace Commission Management" to "Configuration Commissions (5%)",
            "Global Transactions & Payments" to "Transactions Globales",
            "Payouts & Settlements Management" to "Versements & Règlements",
            "Refunds & Disputes Management" to "Arbitrage Remboursements",
            "Marketplace Governance" to "Gouvernance Marketplace",
            "Seller & Provider Verification" to "Vérification Vendeurs",
            "Listings & Catalog Moderation" to "Modération Catalogues",
            "Advertising & Promotion Management" to "Gestion Publicités",
            "Premium Services & Creation Tools" to "Services Premium & Création",
            "AI Services & Usage Management" to "Gestion Services IA & Quotas",
            "Global Support & Ticketing" to "Support Global & Tickets",
            "Trust, Safety & Fraud Prevention" to "Confiance & Anti-Fraude",
            "Platform Security Center" to "Centre Sécurité Plateforme",
            "Global Audit & Compliance" to "Audit Global & Conformité",
            "System, API & Integrations Management" to "Système, API & Intégrations",
            "Global Analytics & Reports" to "Analytique Globale",
            "Platform Configuration & Feature Management" to "Configuration Globale"
        )
        controlNames.forEachIndexed { idx, (en, fr) ->
            add(
                UniorgexModuleSpec(
                    id = "CTL-${(idx + 1).toString().padStart(2, '0')}",
                    number = idx + 1,
                    division = UniorgexDivision.CONTROL_CENTER,
                    titleFr = fr,
                    titleEn = en,
                    descriptionFr = "Console propriétaire vérifiée côté serveur : revenus globaux, modération, tickets et registre live.",
                    descriptionEn = "Server-verified owner console: global revenue, moderation, tickets, and live registry.",
                    plannedScreens = 28,
                    builtScreens = 28,
                    status = ModuleProgressStatus.VALIDATED,
                    keyCapabilitiesFr = listOf("Accès Propriétaire", "Revenus Globaux", "Modération & Tickets", "Registre Live"),
                    keyCapabilitiesEn = listOf("Owner Gate", "Global Revenue", "Moderation & Tickets", "Live Registry")
                )
            )
        }
    }

    fun resolveModules(overrides: Map<String, ModuleStatusOverride>): List<UniorgexModuleSpec> {
        if (overrides.isEmpty()) return allModules
        return allModules.map { mod ->
            val ov = overrides[mod.id] ?: return@map mod
            val parsedStatus = when (ov.status) {
                "DESIGN" -> ModuleProgressStatus.DESIGN
                "IN_DEVELOPMENT" -> ModuleProgressStatus.IN_DEVELOPMENT
                else -> ModuleProgressStatus.VALIDATED
            }
            mod.copy(
                status = parsedStatus,
                builtScreens = ov.builtScreens.toInt().coerceIn(0, mod.plannedScreens)
            )
        }
    }

    val businessModuleCodes: List<Pair<String, String>> =
        allModules.filter { it.division == UniorgexDivision.BUSINESS }
            .map { it.id to it.titleFr }

    val marketplaceCategories: List<String> = listOf(
        "ALL", "DIGITAL", "SOFTWARE", "CREATIVE", "SERVICE", "PHYSICAL", "AI_ASSET"
    )

    val supportedCurrencies: List<String> = listOf("EUR", "USD", "GBP", "CHF", "CAD")
}
