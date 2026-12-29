package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

data class FeatureHighlight(
    val title: String,
    val subtitle: String
)

data class SpecRow(
    val label: String,
    val minimum: String,
    val recommended: String
)

data class BlogChapter(
    val indexLabel: String,
    val eyebrow: String,
    val title: String,
    val bodyParagraphs: List<String>,
    val tags: List<String>
)

object GameCatalog {
    const val GAME_SLUG = "lost-half-moon-of-shiv"
    const val GAME_TITLE = "Lost Half Moon of Shiv"
    const val STUDIO_NAME = "Code Verse Studios"
    const val FOUNDER_NAME = "Ansh Kumar Rai"
    const val OFFICIAL_SITE_URL =
        "https://sites.google.com/view/losthalfmoonofshiv-officialgam/full-page-embed"

    // Exact payee info verified from the uploaded UPI QR screenshots
    const val OFFICIAL_PAYEE_NAME = "Ansh Kumar Rai"
    const val OFFICIAL_BANK_LABEL = "Punjab National Bank 3475"
    const val OFFICIAL_UPI_ID = "anshkumarrair-1@okaxis"

    @DrawableRes
    fun qrDrawableFor(edition: GameEdition): Int = when (edition) {
        GameEdition.STANDARD -> R.drawable.img_qr_standard
        GameEdition.DELUXE -> R.drawable.img_qr_deluxe
    }

    val gameTags = listOf(
        "Mythological Action",
        "Atmospheric Adventure",
        "Single-Player",
        "Indie Crafted",
        "Rich Lore"
    )

    val chapters = listOf(
        BlogChapter(
            indexLabel = "01",
            eyebrow = "ABOUT THE CREATOR",
            title = "Ansh Kumar Rai",
            bodyParagraphs = listOf(
                "Namaste — I am Ansh Kumar Rai, an independent game creator, programmer, and storyteller driven by a simple goal: to build worlds inspired by timeless Indian heritage with the polish and immersion of modern desktop launchers.",
                "Every line of code, atmospheric shadow, and progression system in this launcher starts from a passion for crafting memorable player-first experiences where art and engineering move together."
            ),
            tags = listOf("Founder", "Game Design", "Systems Dev", "Storytelling")
        ),
        BlogChapter(
            indexLabel = "02",
            eyebrow = "THE STUDIO",
            title = "Code Verse Studios",
            bodyParagraphs = listOf(
                "Code Verse Studios is an independent game studio founded to turn original mythological concepts into atmospheric interactive software — backed by a dedicated launcher, player library, and direct-to-creator pre-order ecosystem.",
                "Instead of rushing generic templates, Code Verse focuses on distinctive visual atmosphere, crisp responsive UI, transparent community updates, and lasting ownership inside your personal cloud-synced library."
            ),
            tags = listOf("Independent Studio", "Player-First", "Direct Support")
        ),
        BlogChapter(
            indexLabel = "03",
            eyebrow = "FLAGSHIP RELEASE",
            title = "Lost Half Moon of Shiv",
            bodyParagraphs = listOf(
                "Set across mist-draped Himalayan peaks and ancient carved sanctums beneath a fading crescent sky, Lost Half Moon of Shiv invites players on an evocative journey shaped by devotion, mystery, and relic discovery.",
                "Visit the official website linked below for the full embedded game showcase, media announcements, and release updates straight from Code Verse Studios. Lock your preferred edition right here using our verified UPI pre-order mandate."
            ),
            tags = listOf("Official Showcase", "Pre-Orders Open", "Direct UPI")
        )
    )

    val features = listOf(
        FeatureHighlight(
            title = "Sacred Himalayan Environments",
            subtitle = "Explore cliffside sanctuaries, torch-lit stone bridges, and moonlit valleys steeped in atmosphere."
        ),
        FeatureHighlight(
            title = "Crescent Mythos & Lore",
            subtitle = "Unravel fragments of the lost half moon through environmental storytelling and ancient relics."
        ),
        FeatureHighlight(
            title = "Unified Code Verse Library",
            subtitle = "Track your wishlist, edition tier, pre-order mandate reference, and launch status in one hub."
        ),
        FeatureHighlight(
            title = "Direct Verified UPI Pre-Orders",
            subtitle = "Scan the official edition-specific QR code directly from Ansh Kumar Rai (PNB 3475) and submit your UTR."
        )
    )

    val systemSpecs = listOf(
        SpecRow("Platform", "PC / Web Official Build", "Dedicated Launcher + Desktop"),
        SpecRow("Memory", "8 GB RAM", "16 GB RAM"),
        SpecRow("Graphics", "Integrated DX11 / OpenGL", "Dedicated GPU 4 GB+"),
        SpecRow("Network", "Required for Cloud Sync", "Broadband for Updates")
    )
}
