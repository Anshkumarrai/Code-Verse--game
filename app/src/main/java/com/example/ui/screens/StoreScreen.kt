package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameCatalog
import com.example.data.GameEdition
import com.example.ui.components.EyebrowHeader
import com.example.ui.components.LauncherAsyncImage
import com.example.ui.components.StatusPill
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.CrescentCyan
import com.example.ui.theme.CrescentCyanContainer
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.MysticVioletContainer
import com.example.ui.theme.ReadyEmerald
import com.example.ui.theme.TempleGold
import com.example.ui.theme.TempleGoldContainer
import com.example.ui.theme.VoidObsidian

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoreScreen(
    isWishlisted: Boolean,
    isBusy: Boolean,
    onToggleWishlist: (Boolean) -> Unit,
    onOpenPreorder: (GameEdition) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Steam-Style Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10.5f)
                ) {
                    LauncherAsyncImage(
                        resId = R.drawable.img_hero_lhms,
                        contentDescription = GameCatalog.GAME_TITLE,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        VoidObsidian.copy(alpha = 0.25f),
                                        Color.Transparent,
                                        MidnightCanvas.copy(alpha = 0.90f),
                                        MidnightCanvas
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        StatusPill(
                            text = "PRE-ORDERS OPEN · UPI MANDATE",
                            accentColor = TempleGold,
                            containerColor = VoidObsidian.copy(alpha = 0.80f),
                            icon = Icons.Default.Verified
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = GameCatalog.GAME_TITLE,
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${GameCatalog.STUDIO_NAME} · Directed by ${GameCatalog.FOUNDER_NAME}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrescentCyan
                        )
                    }
                }
            }

            // Tags + Primary Actions
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GameCatalog.gameTags.forEach { tag ->
                            StatusPill(
                                text = tag,
                                accentColor = CrescentCyan,
                                containerColor = CrescentCyanContainer
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onOpenPreorder(GameEdition.STANDARD) },
                            modifier = Modifier
                                .weight(1.4f)
                                .height(50.dp)
                                .testTag("store_preorder_cta"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TempleGold,
                                contentColor = GoldOnDark
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCode2,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.preorder_now),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        OutlinedButton(
                            onClick = { onToggleWishlist(!isWishlisted) },
                            enabled = !isBusy,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("store_wishlist_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isWishlisted) ReadyEmerald else CrescentCyan.copy(alpha = 0.6f)
                            )
                        ) {
                            Icon(
                                imageVector = if (isWishlisted) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = null,
                                tint = if (isWishlisted) ReadyEmerald else CrescentCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isWishlisted) "Wishlisted" else "Wishlist",
                                color = if (isWishlisted) ReadyEmerald else CrescentCyan,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Editions Comparison (Standard ₹676.94 & Deluxe ₹1,206.24)
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EyebrowHeader(
                        eyebrow = "CHOOSE YOUR EDITION",
                        title = "Pre-Order Tiers",
                        accent = TempleGold
                    )
                    EditionPurchaseCard(
                        edition = GameEdition.STANDARD,
                        accent = CrescentCyan,
                        container = CrescentCyanContainer,
                        badgeLabel = "STANDARD QR",
                        testTag = "edition_card_standard",
                        onSelect = { onOpenPreorder(GameEdition.STANDARD) }
                    )
                    EditionPurchaseCard(
                        edition = GameEdition.DELUXE,
                        accent = MysticViolet,
                        container = MysticVioletContainer,
                        badgeLabel = "COLLECTOR'S QR",
                        testTag = "edition_card_deluxe",
                        onSelect = { onOpenPreorder(GameEdition.DELUXE) }
                    )
                }
            }

            // World Art & Feature Highlights
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EyebrowHeader(
                        eyebrow = "WORLD & FEATURES",
                        title = "Inside the Sanctum",
                        accent = CrescentCyan
                    )
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column {
                            LauncherAsyncImage(
                                resId = R.drawable.img_world_temple,
                                contentDescription = "Moonlit temple bridge environment",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 2.6f)
                            )
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                GameCatalog.features.forEach { feature ->
                                    Row(verticalAlignment = Alignment.Top) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = CrescentCyan,
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .size(18.dp)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = feature.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = feature.subtitle,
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
            }

            // System Specifications Table
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EyebrowHeader(
                        eyebrow = "TECHNICAL GUIDE",
                        title = "System Specifications",
                        accent = CrescentCyan
                    )
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "SPEC",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(0.9f)
                                )
                                Text(
                                    text = "MINIMUM",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrescentCyan,
                                    modifier = Modifier.weight(1.1f)
                                )
                                Text(
                                    text = "RECOMMENDED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TempleGold,
                                    modifier = Modifier.weight(1.1f)
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            GameCatalog.systemSpecs.forEachIndexed { idx, spec ->
                                if (idx > 0) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = spec.label,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(0.9f)
                                    )
                                    Text(
                                        text = spec.minimum,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1.1f)
                                    )
                                    Text(
                                        text = spec.recommended,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1.1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Official Website Reference Footer Card
            item {
                Card(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = TempleGoldContainer.copy(alpha = 0.45f)),
                    border = BorderStroke(1.dp, TempleGold.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "OFFICIAL GAME WEBSITE",
                            style = MaterialTheme.typography.labelSmall,
                            color = TempleGold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "View the full official page published by Code Verse Studios for announcements and embedded previews.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                openExternalUrl(
                                    context,
                                    GameCatalog.OFFICIAL_SITE_URL,
                                    onError = onShowMessage
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("store_official_site_button"),
                            border = BorderStroke(1.dp, TempleGold.copy(alpha = 0.7f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                tint = TempleGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.open_official_site), color = TempleGold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditionPurchaseCard(
    edition: GameEdition,
    accent: Color,
    container: Color,
    badgeLabel: String,
    testTag: String,
    onSelect: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = badgeLabel,
                    accentColor = accent,
                    containerColor = container
                )
                Text(
                    text = edition.formattedPrice,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = edition.displayName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = edition.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            edition.perks.forEach { perk ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = perk,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onSelect,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(testTag),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = VoidObsidian
                )
            ) {
                Icon(
                    imageVector = Icons.Default.QrCode2,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Pre-Order ${edition.displayName} · ${edition.formattedPrice}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
