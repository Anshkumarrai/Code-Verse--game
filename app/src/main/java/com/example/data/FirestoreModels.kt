package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class GameEdition(
    val code: String,
    val displayName: String,
    val priceInr: Double,
    val formattedPrice: String,
    val tagline: String,
    val perks: List<String>
) {
    STANDARD(
        code = "STANDARD",
        displayName = "Standard Edition",
        priceInr = 676.94,
        formattedPrice = "₹676.94",
        tagline = "Core myth-action campaign with Day-One launcher access.",
        perks = listOf(
            "Full Digital Copy — Lost Half Moon of Shiv",
            "Day-One Code Verse Launcher Pre-Load",
            "Official Crescent Wallpaper Pack",
            "Cloud Library Sync & Achievement Badge"
        )
    ),
    DELUXE(
        code = "DELUXE",
        displayName = "Deluxe Edition",
        priceInr = 1206.24,
        formattedPrice = "₹1,206.24",
        tagline = "Complete collector's bundle supporting indie development.",
        perks = listOf(
            "Everything in Standard Edition",
            "Original Atmospheric Soundtrack (OST)",
            "Digital Artbook & Himalayan Lore Codex",
            "Early Beta Build Access & Founder's Emblem"
        )
    );

    companion object {
        fun fromRaw(raw: String?): GameEdition =
            entries.firstOrNull { it.code == raw } ?: STANDARD
    }
}

enum class LibraryStatus(val code: String, val label: String) {
    WISHLISTED("WISHLISTED", "Wishlisted"),
    PREORDER_PENDING("PREORDER_PENDING", "Pre-Order Pending"),
    PREORDERED("PREORDERED", "Pre-Ordered"),
    READY_TO_PRELOAD("READY_TO_PRELOAD", "Ready to Pre-Load");

    companion object {
        fun fromRaw(raw: String?): LibraryStatus =
            entries.firstOrNull { it.code == raw } ?: WISHLISTED
    }
}

enum class MandateFrequency(val code: String, val label: String, val description: String) {
    ONE_TIME(
        "ONE_TIME",
        "One-Time Pre-Order",
        "Single exact-amount UPI transfer locked to your edition QR."
    ),
    RELEASE_RESERVATION(
        "RELEASE_RESERVATION",
        "Release Reservation Mandate",
        "Reserve your key now with priority launch verification."
    );

    companion object {
        fun fromRaw(raw: String?): MandateFrequency =
            entries.firstOrNull { it.code == raw } ?: ONE_TIME
    }
}

enum class PreorderStatus(val code: String, val label: String) {
    AWAITING_PAYMENT("AWAITING_PAYMENT", "Awaiting Payment"),
    VERIFICATION_SUBMITTED("VERIFICATION_SUBMITTED", "Under Verification"),
    CONFIRMED("CONFIRMED", "Confirmed"),
    CANCELLED("CANCELLED", "Cancelled");

    companion object {
        fun fromRaw(raw: String?): PreorderStatus =
            entries.firstOrNull { it.code == raw } ?: AWAITING_PAYMENT
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val gamerTag: String = "MoonSeeker",
    val wishlistActive: Boolean = false,
    val preferredEdition: String = GameEdition.STANDARD.code,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LibraryItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gameSlug: String = GameCatalog.GAME_SLUG,
    val title: String = GameCatalog.GAME_TITLE,
    val edition: String = GameEdition.STANDARD.code,
    val status: String = LibraryStatus.WISHLISTED.code,
    val favoriteFlag: Boolean = false,
    val hoursPlayed: Long = 0L,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PreorderMandate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gameSlug: String = GameCatalog.GAME_SLUG,
    val edition: String = GameEdition.STANDARD.code,
    val amountInr: Double = GameEdition.STANDARD.priceInr,
    val upiId: String = GameCatalog.OFFICIAL_UPI_ID,
    val mandateRef: String = "",
    val utrReference: String = "",
    val mandateFrequency: String = MandateFrequency.ONE_TIME.code,
    val status: String = PreorderStatus.AWAITING_PAYMENT.code,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
