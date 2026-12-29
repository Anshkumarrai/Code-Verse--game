package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameCatalog
import com.example.data.GameEdition
import com.example.ui.components.CrescentDivider
import com.example.ui.components.EyebrowHeader
import com.example.ui.components.LauncherAsyncImage
import com.example.ui.components.StatusPill
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.CrescentCyan
import com.example.ui.theme.CrescentCyanContainer
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.MysticVioletContainer
import com.example.ui.theme.TempleGold
import com.example.ui.theme.TempleGoldContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlogScreen(
    onNavigateToStore: () -> Unit,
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                EyebrowHeader(
                    eyebrow = "DEVELOPER CHRONICLE · OFFICIAL BLOG",
                    title = "From Vision to Realm",
                    accent = CrescentCyan
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Meet the creator, explore Code Verse Studios, and dive into the story behind Lost Half Moon of Shiv.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Chapter 1: About Me (Ansh Kumar Rai)
            item {
                val chapter = GameCatalog.chapters[0]
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LauncherAsyncImage(
                                resId = R.drawable.img_dev_avatar,
                                contentDescription = "Ansh Kumar Rai creator badge",
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(Modifier.width(14.dp))
                            EyebrowHeader(
                                eyebrow = "CHAPTER ${chapter.indexLabel} · ${chapter.eyebrow}",
                                title = chapter.title,
                                accent = CrescentCyan
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        chapter.bodyParagraphs.forEach { p ->
                            Text(
                                text = p,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            chapter.tags.forEach { tag ->
                                StatusPill(
                                    text = tag,
                                    accentColor = CrescentCyan,
                                    containerColor = CrescentCyanContainer
                                )
                            }
                        }
                    }
                }
            }

            // Chapter 2: Code Verse Studios
            item {
                val chapter = GameCatalog.chapters[1]
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column {
                        LauncherAsyncImage(
                            resId = R.drawable.img_studio_codeverse,
                            contentDescription = "Code Verse Studios visual banner",
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 8f)
                        )
                        Column(modifier = Modifier.padding(20.dp)) {
                            EyebrowHeader(
                                eyebrow = "CHAPTER ${chapter.indexLabel} · ${chapter.eyebrow}",
                                title = chapter.title,
                                accent = TempleGold
                            )
                            Spacer(Modifier.height(12.dp))
                            chapter.bodyParagraphs.forEach { p ->
                                Text(
                                    text = p,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(10.dp))
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                chapter.tags.forEach { tag ->
                                    StatusPill(
                                        text = tag,
                                        accentColor = TempleGold,
                                        containerColor = TempleGoldContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Chapter 3: Lost Half Moon of Shiv
            item {
                val chapter = GameCatalog.chapters[2]
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column {
                        LauncherAsyncImage(
                            resId = R.drawable.img_hero_lhms,
                            contentDescription = "Lost Half Moon of Shiv key art",
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        )
                        Column(modifier = Modifier.padding(20.dp)) {
                            EyebrowHeader(
                                eyebrow = "CHAPTER ${chapter.indexLabel} · ${chapter.eyebrow}",
                                title = chapter.title,
                                accent = MysticViolet
                            )
                            Spacer(Modifier.height(12.dp))
                            chapter.bodyParagraphs.forEach { p ->
                                Text(
                                    text = p,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(10.dp))
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                chapter.tags.forEach { tag ->
                                    StatusPill(
                                        text = tag,
                                        accentColor = MysticViolet,
                                        containerColor = MysticVioletContainer
                                    )
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            CrescentDivider()
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "OFFICIAL WEBSITE REFERENCE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = GameCatalog.OFFICIAL_SITE_URL,
                                style = MaterialTheme.typography.labelMedium,
                                color = CrescentCyan
                            )
                            Spacer(Modifier.height(14.dp))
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
                                    .testTag("blog_open_site_button"),
                                border = BorderStroke(1.dp, CrescentCyan.copy(alpha = 0.6f))
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = CrescentCyan
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.open_official_site),
                                    color = CrescentCyan
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onNavigateToStore,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("blog_to_store_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Storefront,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("View Store")
                                }
                                Button(
                                    onClick = { onOpenPreorder(GameEdition.STANDARD) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("blog_preorder_button"),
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
                                    Spacer(Modifier.width(6.dp))
                                    Text("Pre-Order")
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
