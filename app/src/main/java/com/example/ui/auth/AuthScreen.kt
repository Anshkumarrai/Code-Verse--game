package com.example.ui.auth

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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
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
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.MysticVioletContainer
import com.example.ui.theme.TempleGold
import com.example.ui.theme.TempleGoldContainer
import com.example.ui.theme.VoidObsidian

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {}
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightCanvas)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 168.dp)
        ) {
            // Full-bleed Hero Showcase
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 11f)
                ) {
                    LauncherAsyncImage(
                        resId = R.drawable.img_hero_lhms,
                        contentDescription = stringResource(R.string.game_title),
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        VoidObsidian.copy(alpha = 0.55f),
                                        Color.Transparent,
                                        MidnightCanvas.copy(alpha = 0.92f),
                                        MidnightCanvas
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        StatusPill(
                            text = "CODE VERSE LAUNCHER",
                            accentColor = CrescentCyan,
                            containerColor = VoidObsidian.copy(alpha = 0.72f),
                            icon = Icons.Default.AutoAwesome
                        )
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = GameCatalog.STUDIO_NAME.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = TempleGold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = GameCatalog.GAME_TITLE,
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Read the creator's story, explore Code Verse Studios, and sign in to unlock your personal library and UPI pre-order mandate.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Chapter 1: About Me (Ansh Kumar Rai)
            item {
                val chapter = GameCatalog.chapters[0]
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LauncherAsyncImage(
                                    resId = R.drawable.img_dev_avatar,
                                    contentDescription = "Ansh Kumar Rai avatar",
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(Modifier.width(14.dp))
                                EyebrowHeader(
                                    eyebrow = "${chapter.indexLabel} · ${chapter.eyebrow}",
                                    title = chapter.title,
                                    accent = CrescentCyan
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            chapter.bodyParagraphs.forEach { para ->
                                Text(
                                    text = para,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
            }

            // Chapter 2: Code Verse Studios
            item {
                val chapter = GameCatalog.chapters[1]
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column {
                            LauncherAsyncImage(
                                resId = R.drawable.img_studio_codeverse,
                                contentDescription = "Code Verse Studios artwork",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 8f)
                            )
                            Column(modifier = Modifier.padding(18.dp)) {
                                EyebrowHeader(
                                    eyebrow = "${chapter.indexLabel} · ${chapter.eyebrow}",
                                    title = chapter.title,
                                    accent = TempleGold
                                )
                                Spacer(Modifier.height(10.dp))
                                chapter.bodyParagraphs.forEach { para ->
                                    Text(
                                        text = para,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(10.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Chapter 3: Lost Half Moon of Shiv + Official Website Link
            item {
                val chapter = GameCatalog.chapters[2]
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column {
                            LauncherAsyncImage(
                                resId = R.drawable.img_world_temple,
                                contentDescription = "Lost Half Moon of Shiv sanctum concept art",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 2.6f)
                            )
                            Column(modifier = Modifier.padding(18.dp)) {
                                EyebrowHeader(
                                    eyebrow = "${chapter.indexLabel} · ${chapter.eyebrow}",
                                    title = chapter.title,
                                    accent = MysticViolet
                                )
                                Spacer(Modifier.height(10.dp))
                                chapter.bodyParagraphs.forEach { para ->
                                    Text(
                                        text = para,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(10.dp))
                                }
                                OutlinedButton(
                                    onClick = {
                                        openExternalUrl(
                                            context,
                                            GameCatalog.OFFICIAL_SITE_URL,
                                            onError = { msg -> errorMessage = msg }
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("auth_official_site_button"),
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
                            }
                        }
                    }
                }
            }

            // Edition Preview Strip
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                    CrescentDivider()
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "PRE-ORDER EDITIONS",
                        style = MaterialTheme.typography.labelSmall,
                        color = TempleGold
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EditionPreviewPill(
                            edition = GameEdition.STANDARD,
                            accent = CrescentCyan,
                            container = CrescentCyanContainer,
                            modifier = Modifier.weight(1f)
                        )
                        EditionPreviewPill(
                            edition = GameEdition.DELUXE,
                            accent = MysticViolet,
                            container = MysticVioletContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Persistent Bottom Sign-In Dock
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = VoidObsidian.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Sign in to sync your Library, Wishlist & UPI Pre-Orders",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("google_sign_in_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrescentCyan,
                        contentColor = VoidObsidian
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = VoidObsidian,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.sign_in_google),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditionPreviewPill(
    edition: GameEdition,
    accent: Color,
    container: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = container.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.QrCode2,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = edition.displayName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    maxLines = 1
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = edition.formattedPrice,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Verified UPI QR",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
