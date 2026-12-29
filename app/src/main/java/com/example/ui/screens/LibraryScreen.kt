package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import com.example.R
import com.example.data.GameEdition
import com.example.data.LibraryItem
import com.example.data.LibraryStatus
import com.example.data.MandateFrequency
import com.example.data.PreorderMandate
import com.example.data.PreorderStatus
import com.example.data.UiState
import com.example.ui.components.CrescentDivider
import com.example.ui.components.EyebrowHeader
import com.example.ui.components.LauncherAsyncImage
import com.example.ui.components.StatusPill
import com.example.ui.theme.CrescentCyan
import com.example.ui.theme.CrescentCyanContainer
import com.example.ui.theme.ErrorContainerDark
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.MysticVioletContainer
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.ReadyEmerald
import com.example.ui.theme.TempleGold
import com.example.ui.theme.TempleGoldContainer
import com.example.ui.theme.VoidObsidian

@Composable
fun LibraryScreen(
    libraryState: UiState<List<LibraryItem>>,
    preordersState: UiState<List<PreorderMandate>>,
    isBusy: Boolean,
    onNavigateToStore: () -> Unit,
    onToggleFavorite: (LibraryItem) -> Unit,
    onSaveNotes: (LibraryItem, String) -> Unit,
    onOpenOrderQr: (PreorderMandate) -> Unit,
    onNewPreorder: (GameEdition) -> Unit,
    onCancelOrder: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingItem by remember { mutableStateOf<LibraryItem?>(null) }

    val libraryItems = (libraryState as? UiState.Success)?.data.orEmpty()
    val preorders = (preordersState as? UiState.Success)?.data.orEmpty()

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                EyebrowHeader(
                    eyebrow = "PERSONAL LAUNCHER VAULT",
                    title = "My Library",
                    accent = CrescentCyan
                )
            }

            // Summary Stat Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LibraryMetricTile(
                        label = "TITLES",
                        value = libraryItems.size.toString(),
                        accent = CrescentCyan,
                        modifier = Modifier.weight(1f)
                    )
                    LibraryMetricTile(
                        label = "FAVORITES",
                        value = libraryItems.count { it.favoriteFlag }.toString(),
                        accent = TempleGold,
                        modifier = Modifier.weight(1f)
                    )
                    LibraryMetricTile(
                        label = "MANDATES",
                        value = preorders.size.toString(),
                        accent = MysticViolet,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Library Items State Handling
            when (libraryState) {
                UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = CrescentCyan)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        ErrorBannerCard(message = libraryState.message)
                    }
                }
                is UiState.Success -> {
                    if (libraryItems.isEmpty()) {
                        item {
                            EmptyLibraryCard(onNavigateToStore = onNavigateToStore)
                        }
                    } else {
                        items(libraryItems, key = { it.id }) { item ->
                            LibraryGameCard(
                                item = item,
                                onToggleFavorite = { onToggleFavorite(item) },
                                onEditNotes = { editingItem = item },
                                onOpenPreorder = { onNewPreorder(GameEdition.fromRaw(item.edition)) }
                            )
                        }
                    }
                }
            }

            // UPI Pre-Order Mandates Section
            item {
                Spacer(Modifier.height(6.dp))
                CrescentDivider()
                Spacer(Modifier.height(14.dp))
                EyebrowHeader(
                    eyebrow = "UPI RESERVATION HISTORY",
                    title = "Pre-Order Mandates",
                    accent = TempleGold
                )
            }

            when (preordersState) {
                UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = TempleGold)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        ErrorBannerCard(message = preordersState.message)
                    }
                }
                is UiState.Success -> {
                    if (preorders.isEmpty()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QrCode2,
                                        contentDescription = null,
                                        tint = TempleGold,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "No UPI pre-order mandates yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Lock Standard (₹676.94) or Deluxe (₹1,206.24) to access your edition QR code and reserve your key.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Button(
                                        onClick = { onNewPreorder(GameEdition.STANDARD) },
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("library_start_preorder_button"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = TempleGold,
                                            contentColor = GoldOnDark
                                        )
                                    ) {
                                        Text("Start UPI Pre-Order")
                                    }
                                }
                            }
                        }
                    } else {
                        items(preorders, key = { it.id }) { order ->
                            PreorderMandateCard(
                                order = order,
                                isBusy = isBusy,
                                onViewQrOrSubmitUtr = { onOpenOrderQr(order) },
                                onCancel = { onCancelOrder(order.id) }
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    val currentEdit = editingItem
    if (currentEdit != null) {
        var draftNotes by remember(currentEdit) { mutableStateOf(currentEdit.notes) }
        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text("Launcher Notes") },
            text = {
                OutlinedTextField(
                    value = draftNotes,
                    onValueChange = { if (it.length <= 400) draftNotes = it },
                    label = { Text("Personal note for ${currentEdit.title}") },
                    minLines = 3,
                    maxLines = 5,
                    supportingText = { Text("${draftNotes.length}/400") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_notes_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveNotes(currentEdit, draftNotes)
                        editingItem = null
                    },
                    modifier = Modifier.testTag("library_notes_save_button")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun LibraryMetricTile(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
        }
    }
}

@Composable
private fun LibraryGameCard(
    item: LibraryItem,
    onToggleFavorite: () -> Unit,
    onEditNotes: () -> Unit,
    onOpenPreorder: () -> Unit
) {
    val edition = GameEdition.fromRaw(item.edition)
    val status = LibraryStatus.fromRaw(item.status)
    val statusColor = when (status) {
        LibraryStatus.WISHLISTED -> CrescentCyan
        LibraryStatus.PREORDER_PENDING -> PendingAmber
        LibraryStatus.PREORDERED, LibraryStatus.READY_TO_PRELOAD -> ReadyEmerald
    }
    val statusContainer = when (status) {
        LibraryStatus.WISHLISTED -> CrescentCyanContainer
        LibraryStatus.PREORDER_PENDING -> TempleGoldContainer
        LibraryStatus.PREORDERED, LibraryStatus.READY_TO_PRELOAD -> ReadyEmerald.copy(alpha = 0.16f)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column {
            LauncherAsyncImage(
                resId = R.drawable.img_hero_lhms,
                contentDescription = item.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 7.5f)
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusPill(
                        text = status.label.uppercase(),
                        accentColor = statusColor,
                        containerColor = statusContainer
                    )
                    Row {
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.testTag("library_fav_button")
                        ) {
                            Icon(
                                imageVector = if (item.favoriteFlag) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (item.favoriteFlag) "Remove favorite" else "Mark favorite",
                                tint = if (item.favoriteFlag) TempleGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onEditNotes,
                            modifier = Modifier.testTag("library_edit_notes_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit game notes",
                                tint = CrescentCyan
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${edition.displayName} · ${edition.formattedPrice} · ${item.hoursPlayed} hrs logged",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (item.notes.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = item.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onOpenPreorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("library_card_preorder_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (status == LibraryStatus.WISHLISTED) TempleGold else CrescentCyan,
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
                        text = if (status == LibraryStatus.WISHLISTED) "Complete Pre-Order via UPI"
                        else "Manage UPI Mandate",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun PreorderMandateCard(
    order: PreorderMandate,
    isBusy: Boolean,
    onViewQrOrSubmitUtr: () -> Unit,
    onCancel: () -> Unit
) {
    val edition = GameEdition.fromRaw(order.edition)
    val status = PreorderStatus.fromRaw(order.status)
    val freq = MandateFrequency.fromRaw(order.mandateFrequency)

    val (accent, container, icon) = when (status) {
        PreorderStatus.AWAITING_PAYMENT -> Triple(PendingAmber, TempleGoldContainer, Icons.Default.HourglassTop)
        PreorderStatus.VERIFICATION_SUBMITTED -> Triple(CrescentCyan, CrescentCyanContainer, Icons.Default.HourglassTop)
        PreorderStatus.CONFIRMED -> Triple(ReadyEmerald, ReadyEmerald.copy(alpha = 0.16f), Icons.Default.CheckCircle)
        PreorderStatus.CANCELLED -> Triple(ErrorCrimson, ErrorContainerDark, Icons.Default.Cancel)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.mandateRef,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                StatusPill(
                    text = status.label.uppercase(),
                    accentColor = accent,
                    containerColor = container,
                    icon = icon
                )
            }
            Text(
                text = "${edition.displayName} · ${edition.formattedPrice}",
                style = MaterialTheme.typography.titleMedium,
                color = if (edition == GameEdition.DELUXE) MysticViolet else CrescentCyan
            )
            Text(
                text = "${freq.label} · Payee: ${order.upiId}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (order.utrReference.isNotBlank()) {
                Text(
                    text = "UTR Ref: ${order.utrReference}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ReadyEmerald
                )
            }
            if (status == PreorderStatus.AWAITING_PAYMENT || status == PreorderStatus.VERIFICATION_SUBMITTED) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onViewQrOrSubmitUtr,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("order_view_qr_button"),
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
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (status == PreorderStatus.AWAITING_PAYMENT) "Pay QR / Submit UTR"
                            else "Update UTR",
                            maxLines = 1
                        )
                    }
                    if (status == PreorderStatus.AWAITING_PAYMENT) {
                        OutlinedButton(
                            onClick = onCancel,
                            enabled = !isBusy,
                            modifier = Modifier
                                .weight(0.8f)
                                .height(48.dp)
                                .testTag("order_cancel_button"),
                            border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.6f))
                        ) {
                            Text("Cancel", color = ErrorCrimson)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyLibraryCard(onNavigateToStore: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.SportsEsports,
                contentDescription = null,
                tint = CrescentCyan,
                modifier = Modifier.size(44.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Your Library is Empty",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Wishlist or pre-order Lost Half Moon of Shiv from the Store to track it inside your Code Verse vault.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onNavigateToStore,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("empty_library_to_store_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrescentCyan,
                    contentColor = VoidObsidian
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Storefront,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Browse Store")
            }
        }
    }
}

@Composable
private fun ErrorBannerCard(message: String) {
    Surface(
        color = ErrorContainerDark,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = ErrorCrimson,
            modifier = Modifier.padding(14.dp)
        )
    }
}
