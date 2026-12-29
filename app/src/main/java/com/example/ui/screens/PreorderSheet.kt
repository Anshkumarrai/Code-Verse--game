package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.data.GameEdition
import com.example.data.MandateFrequency
import com.example.data.PreorderMandate
import com.example.data.PreorderStatus
import com.example.ui.components.CrescentDivider
import com.example.ui.components.LauncherAsyncImage
import com.example.ui.components.StatusPill
import com.example.ui.components.copyToClipboard
import com.example.ui.components.launchUpiIntent
import com.example.ui.theme.CrescentCyan
import com.example.ui.theme.CrescentCyanContainer
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.MysticVioletContainer
import com.example.ui.theme.ReadyEmerald
import com.example.ui.theme.TempleGold
import com.example.ui.theme.TempleGoldContainer
import com.example.ui.theme.VoidObsidian

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreorderMandateSheet(
    initialEdition: GameEdition,
    activeOrder: PreorderMandate?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onCreateMandate: (GameEdition, MandateFrequency) -> Unit,
    onSubmitUtr: (String, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedEdition by remember(activeOrder, initialEdition) {
        mutableStateOf(
            if (activeOrder != null) GameEdition.fromRaw(activeOrder.edition) else initialEdition
        )
    }
    var selectedFrequency by remember(activeOrder) {
        mutableStateOf(
            if (activeOrder != null) MandateFrequency.fromRaw(activeOrder.mandateFrequency)
            else MandateFrequency.ONE_TIME
        )
    }
    var utrInput by remember(activeOrder) {
        mutableStateOf(activeOrder?.utrReference.orEmpty())
    }
    var utrError by remember { mutableStateOf<String?>(null) }

    val editionAccent = if (selectedEdition == GameEdition.DELUXE) MysticViolet else CrescentCyan
    val editionContainer = if (selectedEdition == GameEdition.DELUXE) MysticVioletContainer else CrescentCyanContainer

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "UPI MANDATE · PRE-ORDER",
                        style = MaterialTheme.typography.labelSmall,
                        color = TempleGold
                    )
                    Text(
                        text = GameCatalog.GAME_TITLE,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("preorder_sheet_close")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close pre-order sheet"
                    )
                }
            }

            // Edition Switcher (disabled when viewing an already locked order)
            if (activeOrder == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameEdition.entries.forEach { edition ->
                        val isSelected = selectedEdition == edition
                        val accent = if (edition == GameEdition.DELUXE) MysticViolet else CrescentCyan
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedEdition = edition },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("chip_edition_${edition.code.lowercase()}"),
                            label = {
                                Text(
                                    text = "${edition.displayName.substringBefore(" ")} · ${edition.formattedPrice}",
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent.copy(alpha = 0.22f),
                                selectedLabelColor = accent
                            )
                        )
                    }
                }
            } else {
                Surface(
                    color = TempleGoldContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TempleGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "LOCKED MANDATE REF",
                                style = MaterialTheme.typography.labelSmall,
                                color = TempleGold
                            )
                            Text(
                                text = activeOrder.mandateRef,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        StatusPill(
                            text = PreorderStatus.fromRaw(activeOrder.status).label.uppercase(),
                            accentColor = TempleGold,
                            containerColor = VoidObsidian.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // Exact Edition QR Code Display (uses user's exact uploaded QR screenshots!)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, editionAccent.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = selectedEdition.displayName.uppercase(),
                            accentColor = editionAccent,
                            containerColor = editionContainer,
                            icon = Icons.Default.QrCode2
                        )
                        Text(
                            text = selectedEdition.formattedPrice,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Spacer(Modifier.height(12.dp))

                    // Cropped QR image rendered cleanly with ContentScale.Fit so zero quiet-zone pixels are lost
                    LauncherAsyncImage(
                        resId = GameCatalog.qrDrawableFor(selectedEdition),
                        contentDescription = "Official UPI QR code for ${selectedEdition.displayName} ${selectedEdition.formattedPrice}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .aspectRatio(624f / 1080f)
                            .clip(RoundedCornerShape(14.dp))
                    )

                    Spacer(Modifier.height(12.dp))
                    CrescentDivider()
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.AccountBalance,
                                contentDescription = null,
                                tint = editionAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "${GameCatalog.OFFICIAL_PAYEE_NAME} · ${GameCatalog.OFFICIAL_BANK_LABEL}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = GameCatalog.OFFICIAL_UPI_ID,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                copyToClipboard(
                                    context,
                                    "Code Verse UPI ID",
                                    GameCatalog.OFFICIAL_UPI_ID
                                ) {
                                    onShowMessage("Copied UPI ID: ${GameCatalog.OFFICIAL_UPI_ID}")
                                }
                            },
                            modifier = Modifier.testTag("copy_upi_id_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy UPI ID",
                                tint = CrescentCyan
                            )
                        }
                    }
                }
            }

            // Mandate Type Selector (when creating new mandate)
            if (activeOrder == null) {
                Text(
                    text = "STEP 1 · SELECT MANDATE TYPE",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrescentCyan
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MandateFrequency.entries.forEach { freq ->
                        val isSelected = selectedFrequency == freq
                        Surface(
                            onClick = { selectedFrequency = freq },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) CrescentCyanContainer else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) CrescentCyan else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mandate_freq_${freq.code.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = if (isSelected) CrescentCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = freq.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = freq.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = { onCreateMandate(selectedEdition, selectedFrequency) },
                    enabled = !isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("lock_mandate_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TempleGold,
                        contentColor = GoldOnDark
                    )
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = GoldOnDark,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Lock Mandate · ${selectedEdition.formattedPrice}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // Direct UPI App Launch Button
            OutlinedButton(
                onClick = {
                    val ref = activeOrder?.mandateRef ?: "LHMS-${if (selectedEdition == GameEdition.DELUXE) "DLX" else "STD"}"
                    launchUpiIntent(
                        context = context,
                        edition = selectedEdition,
                        mandateRef = ref,
                        onNoApp = onShowMessage
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_upi_app_button"),
                border = BorderStroke(1.dp, CrescentCyan.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.OpenInBrowser,
                    contentDescription = null,
                    tint = CrescentCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Open Installed UPI App (${selectedEdition.formattedPrice})",
                    color = CrescentCyan
                )
            }

            // Step 3: Submit UTR Reference after paying (visible once a mandate exists and isn't terminal)
            if (activeOrder != null &&
                PreorderStatus.fromRaw(activeOrder.status) in listOf(
                    PreorderStatus.AWAITING_PAYMENT,
                    PreorderStatus.VERIFICATION_SUBMITTED
                )
            ) {
                CrescentDivider()
                Text(
                    text = "STEP 2 · VERIFY YOUR PAYMENT",
                    style = MaterialTheme.typography.labelSmall,
                    color = ReadyEmerald
                )
                Text(
                    text = "After scanning the QR code above and completing the ${selectedEdition.formattedPrice} transfer, enter your 12-digit UPI UTR / Transaction Reference ID below so Code Verse Studios can verify your key.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = utrInput,
                    onValueChange = {
                        utrInput = it
                        utrError = null
                    },
                    label = { Text("UPI UTR / Transaction Ref ID") },
                    placeholder = { Text("e.g. 436198204512") },
                    singleLine = true,
                    isError = utrError != null,
                    supportingText = utrError?.let { msg -> { Text(msg) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("utr_reference_input")
                )
                Button(
                    onClick = {
                        val trimmed = utrInput.trim()
                        if (trimmed.length !in 6..40) {
                            utrError = "Enter 6 to 40 characters from your UPI receipt."
                        } else {
                            onSubmitUtr(activeOrder.id, trimmed)
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_utr_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ReadyEmerald,
                        contentColor = VoidObsidian
                    )
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = VoidObsidian,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Submit Payment Reference",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}
