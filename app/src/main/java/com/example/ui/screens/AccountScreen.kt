package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameCatalog
import com.example.data.GameEdition
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.EyebrowHeader
import com.example.ui.components.LauncherAsyncImage
import com.example.ui.components.StatusPill
import com.example.ui.components.copyToClipboard
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.CrescentCyan
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ReadyEmerald
import com.example.ui.theme.TempleGold
import com.example.ui.theme.VoidObsidian

@Composable
fun AccountScreen(
    profileState: UiState<UserProfile?>,
    fallbackName: String,
    fallbackEmail: String?,
    isBusy: Boolean,
    onSaveProfile: (String, String, GameEdition) -> Unit,
    onSignOut: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val loadedProfile = (profileState as? UiState.Success)?.data

    var displayName by remember(loadedProfile?.displayName, fallbackName) {
        mutableStateOf(loadedProfile?.displayName?.ifBlank { fallbackName } ?: fallbackName)
    }
    var gamerTag by remember(loadedProfile?.gamerTag) {
        mutableStateOf(loadedProfile?.gamerTag.orEmpty().ifBlank { "MoonSeeker" })
    }
    var preferredEdition by remember(loadedProfile?.preferredEdition) {
        mutableStateOf(GameEdition.fromRaw(loadedProfile?.preferredEdition))
    }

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
                    eyebrow = "PLAYER IDENTITY & SETTINGS",
                    title = "Account",
                    accent = CrescentCyan
                )
            }

            // Player Identity Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LauncherAsyncImage(
                            resId = R.drawable.img_dev_avatar,
                            contentDescription = "Player avatar",
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayName.ifBlank { "Code Verse Player" },
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = loadedProfile?.email?.ifBlank { fallbackEmail.orEmpty() }
                                    ?: fallbackEmail.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            StatusPill(
                                text = "CLOUD SYNCED",
                                accentColor = ReadyEmerald,
                                containerColor = ReadyEmerald.copy(alpha = 0.16f),
                                icon = Icons.Default.CloudDone
                            )
                        }
                    }
                }
            }

            // Editable Profile Settings
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "LAUNCHER PROFILE",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrescentCyan
                        )
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { if (it.length <= 80) displayName = it },
                            label = { Text("Display Name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("account_display_name_input")
                        )
                        OutlinedTextField(
                            value = gamerTag,
                            onValueChange = { if (it.length <= 32) gamerTag = it },
                            label = { Text("Gamer Tag") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("account_gamer_tag_input")
                        )
                        Text(
                            text = "Preferred Pre-Order Edition",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GameEdition.entries.forEach { edition ->
                                FilterChip(
                                    selected = preferredEdition == edition,
                                    onClick = { preferredEdition = edition },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("account_pref_${edition.code.lowercase()}"),
                                    label = {
                                        Text(
                                            text = "${edition.displayName.substringBefore(" ")} · ${edition.formattedPrice}",
                                            maxLines = 1
                                        )
                                    }
                                )
                            }
                        }
                        Button(
                            onClick = {
                                if (displayName.isBlank() || gamerTag.isBlank()) {
                                    onShowMessage("Display name and gamer tag cannot be empty.")
                                } else {
                                    onSaveProfile(displayName, gamerTag, preferredEdition)
                                }
                            },
                            enabled = !isBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("account_save_profile_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CrescentCyan,
                                contentColor = VoidObsidian
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Save Changes",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            // Official Studio Payee Verification Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, TempleGold.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccountBalance,
                                contentDescription = null,
                                tint = TempleGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "VERIFIED PRE-ORDER PAYEE",
                                style = MaterialTheme.typography.labelSmall,
                                color = TempleGold
                            )
                        }
                        Text(
                            text = "${GameCatalog.OFFICIAL_PAYEE_NAME} · ${GameCatalog.OFFICIAL_BANK_LABEL}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = GameCatalog.OFFICIAL_UPI_ID,
                                style = MaterialTheme.typography.labelMedium,
                                color = CrescentCyan
                            )
                            IconButton(
                                onClick = {
                                    copyToClipboard(
                                        context,
                                        "Official UPI ID",
                                        GameCatalog.OFFICIAL_UPI_ID
                                    ) {
                                        onShowMessage("Copied UPI ID: ${GameCatalog.OFFICIAL_UPI_ID}")
                                    }
                                },
                                modifier = Modifier.testTag("account_copy_upi_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy official UPI ID",
                                    tint = CrescentCyan
                                )
                            }
                        }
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
                                .testTag("account_official_site_button"),
                            border = BorderStroke(1.dp, TempleGold.copy(alpha = 0.6f))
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

            // Sign Out
            item {
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("account_sign_out_button"),
                    border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = ErrorCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.sign_out), color = ErrorCrimson)
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
