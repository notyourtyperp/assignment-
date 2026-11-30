package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.data.SplitTreatUrls
import com.example.model.Flatmate
import com.example.model.PartyConfirmation
import com.example.model.PartyHistoryItem
import com.example.model.PartyTreatOption
import com.example.ui.components.AvatarImage
import com.example.ui.components.SplitTreatCard
import com.example.ui.theme.Amber500
import com.example.ui.theme.Pink500
import com.example.ui.theme.SplitTreatThemeTokens
import com.example.viewmodel.SplitTreatUiState

@Composable
fun PartyZoneScreen(
    uiState: SplitTreatUiState,
    onSelectTreat: (String) -> Unit,
    onCheekyNoteChange: (String) -> Unit,
    onAttachPhoto: (String?) -> Unit,
    onSendPartyRequest: () -> Unit,
    onConfirmVikramParty: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = SplitTreatThemeTokens.colors
    var showHistoryTab by remember { mutableStateOf(false) }
    var showFullStatsDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onAttachPhoto(uri.toString())
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "party_live_pulse")
    val liveAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "live_alpha",
    )
    val bounceOffset by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "emoji_bounce",
    )

    val activeDebtsCount = (if (uiState.userIsMarkedForParty) 1 else 0) +
        (if (!uiState.partyConfirmation.isConfirmedByUser) 1 else 0)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Header Banner & Context
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Party Zone",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "🎉",
                            fontSize = 24.sp,
                            modifier = Modifier.offset(y = bounceOffset.dp),
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = tokens.secondaryFixed,
                        shadowElevation = 2.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .alpha(liveAlpha)
                                    .clip(CircleShape)
                                    .background(tokens.positiveGreen),
                            )
                            Text(
                                text = "${uiState.flatName} Live",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.onSecondaryFixed,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Text(
                    text = "Turn flat friction into weekend treats & laughs",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.mutedText,
                )
            }
        }

        // Segmented Tab Navigation
        item {
            Surface(
                shape = CircleShape,
                color = tokens.surfaceContainer,
                border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                shadowElevation = 2.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable { showHistoryTab = false }
                            .testTag("party_tab_active"),
                        shape = CircleShape,
                        color = if (!showHistoryTab) tokens.cardSurface else Color.Transparent,
                        shadowElevation = if (!showHistoryTab) 2.dp else 0.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Active Party Debts",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (!showHistoryTab) MaterialTheme.colorScheme.primary else tokens.mutedText,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .padding(horizontal = 6.dp, vertical = 1.dp),
                            ) {
                                Text(
                                    text = activeDebtsCount.coerceAtLeast(1).toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = if (tokens.isDark) MaterialTheme.colorScheme.onPrimary else Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable { showHistoryTab = true }
                            .testTag("party_tab_history"),
                        shape = CircleShape,
                        color = if (showHistoryTab) tokens.cardSurface else Color.Transparent,
                        shadowElevation = if (showHistoryTab) 2.dp else 0.dp,
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Party History",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (showHistoryTab) MaterialTheme.colorScheme.primary else tokens.mutedText,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        if (!showHistoryTab) {
            // CARD 1: Clear Your Mark Action Card
            item {
                ClearYourMarkCard(
                    isMarked = uiState.userIsMarkedForParty,
                    treatOptions = uiState.treatOptions,
                    selectedTreatId = uiState.selectedTreatId,
                    attachedPhotoUri = uiState.attachedPhotoUri,
                    cheekyNote = uiState.cheekyNote,
                    pulseAlpha = liveAlpha,
                    onSelectTreat = onSelectTreat,
                    onPickPhoto = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    onClearPhoto = { onAttachPhoto(null) },
                    onCheekyNoteChange = onCheekyNoteChange,
                    onSendRequest = onSendPartyRequest,
                )
            }

            // CARD 2: Awaiting Flat Approval (Live Proof Feed)
            item {
                LiveProofApprovalCard(
                    confirmation = uiState.partyConfirmation,
                    onConfirmParty = onConfirmVikramParty,
                )
            }

            // CARD 3: Flat 402B Hall of Fame Leaderboard
            item {
                HallOfFameLeaderboardCard(
                    flatName = uiState.flatName,
                    flatmates = uiState.flatmates,
                    pulseAlpha = liveAlpha,
                    onOpenFullStats = { showFullStatsDialog = true },
                )
            }
        } else {
            // Party History Feed
            items(uiState.partyHistory, key = { it.id }) { historyItem ->
                PartyHistoryCard(item = historyItem)
            }

            item {
                HallOfFameLeaderboardCard(
                    flatName = uiState.flatName,
                    flatmates = uiState.flatmates,
                    pulseAlpha = liveAlpha,
                    onOpenFullStats = { showFullStatsDialog = true },
                )
            }
        }
    }

    if (showFullStatsDialog) {
        PartyStatsDialog(
            flatName = uiState.flatName,
            flatmates = uiState.flatmates,
            historyCount = uiState.partyHistory.size,
            onDismiss = { showFullStatsDialog = false },
        )
    }
}

@Composable
private fun ClearYourMarkCard(
    isMarked: Boolean,
    treatOptions: List<PartyTreatOption>,
    selectedTreatId: String,
    attachedPhotoUri: String?,
    cheekyNote: String,
    pulseAlpha: Float,
    onSelectTreat: (String) -> Unit,
    onPickPhoto: () -> Unit,
    onClearPhoto: () -> Unit,
    onCheekyNoteChange: (String) -> Unit,
    onSendRequest: () -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors

    SplitTreatCard(cornerRadius = 20.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Redeem,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Clear Your Mark",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "Pick a treat to settle your skipped turn",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.mutedText,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }

            if (isMarked) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.alpha(0.75f + 0.25f * pulseAlpha),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Marked",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = tokens.secondaryFixed,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = tokens.onSecondaryFixed,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Cleared",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.onSecondaryFixed,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // 2x2 Selectable Treat Grid
        val rows = treatOptions.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowItems.forEach { option ->
                        val selected = option.id == selectedTreatId
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectTreat(option.id) }
                                .testTag("treat_option_${option.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) {
                                if (tokens.isDark) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                                else tokens.primaryFixed
                            } else {
                                tokens.surfaceContainerLow
                            },
                            border = when {
                                selected && tokens.isDark -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                tokens.isDark -> BorderStroke(1.dp, tokens.cardBorder)
                                else -> null
                            },
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(text = option.emoji, fontSize = 24.sp)
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (selected) MaterialTheme.colorScheme.primary
                                                else tokens.surfaceContainerHigh,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = "Selected",
                                                tint = if (tokens.isDark) MaterialTheme.colorScheme.onPrimary else Color.White,
                                                modifier = Modifier.size(13.dp),
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = option.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected && !tokens.isDark) tokens.onPrimaryFixed else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = option.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected && !tokens.isDark) tokens.onPrimaryFixedVariant else tokens.mutedText,
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Photo Upload / Proof Picker Area (Zero-Permission Photo Picker)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onPickPhoto)
                .testTag("party_photo_picker_box"),
            shape = RoundedCornerShape(16.dp),
            color = tokens.surfaceContainerLow,
            border = BorderStroke(1.dp, tokens.cardBorder),
        ) {
            if (attachedPhotoUri != null) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    ) {
                        SubcomposeAsyncImage(
                            model = attachedPhotoUri,
                            contentDescription = "Attached party proof",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Party proof attached! 📸",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.positiveGreen,
                            fontWeight = FontWeight.Bold,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = onPickPhoto) { Text("Change") }
                            TextButton(onClick = onClearPhoto) { Text("Remove") }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(tokens.surfaceContainerHighest),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoCamera,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Text(
                        text = "Add Party Photo or Bill Proof 📸",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Snap the steaming samosas or box to verify!",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.mutedText,
                    )
                    Surface(
                        shape = CircleShape,
                        color = if (tokens.isDark) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else tokens.primaryFixed,
                    ) {
                        Text(
                            text = "OPTIONAL",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = "Cheeky Note to Flatmates",
            style = MaterialTheme.typography.labelMedium,
            color = tokens.mutedText,
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = cheekyNote,
            onValueChange = onCheekyNoteChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("party_cheeky_note_input"),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.ChatBubbleOutline,
                    contentDescription = null,
                    tint = tokens.mutedText,
                    modifier = Modifier.size(18.dp),
                )
            },
            placeholder = { Text("Samosas waiting on dining table guys!") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = tokens.surfaceContainerLow,
                unfocusedContainerColor = tokens.surfaceContainerLow,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.Transparent,
            ),
        )

        Spacer(Modifier.height(14.dp))

        // Amber-to-Pink Gradient CTA Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    spotColor = Pink500,
                )
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(Amber500, Pink500)))
                .clickable(onClick = onSendRequest)
                .testTag("send_party_delivered_button"),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Send 'Party Delivered!' Request",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
                Text(text = "🚀", fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun LiveProofApprovalCard(
    confirmation: PartyConfirmation,
    onConfirmParty: () -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors

    SplitTreatCard(cornerRadius = 20.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(tokens.secondaryFixed),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Celebration,
                        contentDescription = null,
                        tint = tokens.onSecondaryFixed,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = "AWAITING FLAT APPROVAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.positiveGreen,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = confirmation.timeAgo,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.mutedText,
            )
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = "${confirmation.hostName} says he threw a ${confirmation.treatName}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = confirmation.quote,
            style = MaterialTheme.typography.bodySmall,
            color = tokens.mutedText,
        )

        Spacer(Modifier.height(12.dp))

        // Hotlinked Photo Preview with Overlay Caption
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(tokens.surfaceContainer),
        ) {
            SubcomposeAsyncImage(
                model = confirmation.photoUrl,
                contentDescription = confirmation.photoCaption,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(tokens.surfaceContainerHigh),
                    )
                },
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)),
                        ),
                    )
                    .padding(10.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Photo,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = confirmation.photoCaption,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = tokens.cardSurface.copy(alpha = 0.92f),
                    ) {
                        Text(
                            text = confirmation.priceLabel,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Verification Progress Indicator
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = tokens.surfaceContainerLow,
            border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            tint = tokens.positiveGreen,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "${confirmation.confirmedCount} of ${confirmation.totalRequired} Flatmates Confirmed",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = if (confirmation.isConfirmedByUser) tokens.secondaryFixed else tokens.tertiaryFixed,
                    ) {
                        Text(
                            text = if (confirmation.isConfirmedByUser) "Unlocked!" else "Need 1 more",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (confirmation.isConfirmedByUser) tokens.onSecondaryFixed else tokens.onTertiaryFixedVariant,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                        AvatarImage(
                            url = SplitTreatUrls.AVATAR_PRIYA,
                            fallbackInitial = "P",
                            contentDescription = "Priya confirmed",
                            size = 28.dp,
                            modifier = Modifier.border(1.5.dp, tokens.positiveGreen, CircleShape),
                        )
                        AvatarImage(
                            url = SplitTreatUrls.AVATAR_ROHAN,
                            fallbackInitial = "R",
                            contentDescription = "Rohan confirmed",
                            size = 28.dp,
                            modifier = Modifier.border(1.5.dp, tokens.positiveGreen, CircleShape),
                        )
                        if (confirmation.isConfirmedByUser) {
                            AvatarImage(
                                url = SplitTreatUrls.AVATAR_ANANYA,
                                fallbackInitial = "A",
                                contentDescription = "Ananya confirmed",
                                size = 28.dp,
                                modifier = Modifier.border(1.5.dp, tokens.positiveGreen, CircleShape),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(tokens.surfaceContainerHighest)
                                    .border(1.5.dp, tokens.cardSurface, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "?",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.mutedText,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    Text(
                        text = confirmation.approversSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.mutedText,
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = onConfirmParty,
            enabled = !confirmation.isConfirmedByUser,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("confirm_party_received_button"),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = tokens.positiveGreen,
                contentColor = if (tokens.isDark) tokens.onSecondaryFixed else Color.White,
                disabledContainerColor = tokens.secondaryFixed,
                disabledContentColor = tokens.onSecondaryFixed,
            ),
        ) {
            Icon(
                imageVector = if (confirmation.isConfirmedByUser) Icons.Filled.CheckCircle else Icons.Filled.TaskAlt,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (confirmation.isConfirmedByUser) {
                    "Party Settled & Unlocked! 🎉"
                } else {
                    "Confirm Party Received ☕ ✓"
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun HallOfFameLeaderboardCard(
    flatName: String,
    flatmates: List<Flatmate>,
    pulseAlpha: Float,
    onOpenFullStats: () -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors
    val ranked = remember(flatmates) {
        val order = listOf("priya", "rohan", "ananya", "vikram")
        flatmates.sortedBy { order.indexOf(it.id).let { idx -> if (idx == -1) 99 else idx } }
    }

    SplitTreatCard(cornerRadius = 20.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (tokens.isDark) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                            else tokens.primaryFixed,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.MilitaryTech,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column {
                    Text(
                        text = "$flatName Hall of Fame",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Gamified karma for house harmony",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.mutedText,
                    )
                }
            }

            TextButton(
                onClick = onOpenFullStats,
                modifier = Modifier.testTag("full_stats_button"),
            ) {
                Text(
                    text = "Full Stats",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ranked.forEachIndexed { index, mate ->
                val rankEmoji = when (index) {
                    0 -> "🥇"
                    1 -> "🥈"
                    2 -> "🥉"
                    else -> "🍕"
                }
                val isJailAlert = mate.isInPartyJail
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isJailAlert) {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                    } else {
                        tokens.surfaceContainerLow
                    },
                    border = if (tokens.isDark && !isJailAlert) BorderStroke(1.dp, tokens.cardBorder) else null,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(text = rankEmoji, fontSize = 18.sp)
                            AvatarImage(
                                url = mate.avatarUrl,
                                fallbackInitial = mate.fullName.take(1),
                                contentDescription = mate.fullName,
                                size = 40.dp,
                                modifier = if (isJailAlert) {
                                    Modifier.border(2.dp, MaterialTheme.colorScheme.error, CircleShape)
                                } else {
                                    Modifier
                                },
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = mate.fullName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (index == 0) Text("😇", fontSize = 12.sp)
                                    if (mate.id == "vikram") Text("👑", fontSize = 12.sp)
                                }
                                Text(
                                    text = if (isJailAlert) {
                                        "Party Jail King 🚨"
                                    } else {
                                        "${mate.partiesHosted} Parties Hosted 🏆"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        isJailAlert -> MaterialTheme.colorScheme.error
                                        index == 0 -> tokens.positiveGreen
                                        else -> tokens.mutedText
                                    },
                                    fontWeight = if (isJailAlert || index == 0) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Surface(
                                shape = CircleShape,
                                color = when {
                                    isJailAlert -> MaterialTheme.colorScheme.error
                                    mate.rejectionsCount == 0 -> tokens.secondaryFixed
                                    else -> tokens.surfaceContainerHighest
                                },
                                modifier = if (isJailAlert) Modifier.alpha(0.75f + 0.25f * pulseAlpha) else Modifier,
                            ) {
                                Text(
                                    text = when {
                                        mate.rejectionsCount == 0 -> "0 Rejections"
                                        mate.rejectionsCount == 1 -> "1 Rejected"
                                        else -> "${mate.rejectionsCount} Rejections"
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        isJailAlert -> MaterialTheme.colorScheme.onError
                                        mate.rejectionsCount == 0 -> tokens.onSecondaryFixed
                                        else -> tokens.mutedText
                                    },
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Text(
                                text = if (isJailAlert) "${mate.partiesHosted} Hosted" else mate.badgeTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.mutedText,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = tokens.surfaceContainer,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                            append("Pro-tip: ")
                        }
                        append("Hosting a Biryani party wipes out up to 2 rejected expense strikes instantly!")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.mutedText,
                )
            }
        }
    }
}

@Composable
private fun PartyHistoryCard(item: PartyHistoryItem) {
    val tokens = SplitTreatThemeTokens.colors
    SplitTreatCard(cornerRadius = 18.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(tokens.surfaceContainerLow),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = item.emoji, fontSize = 22.sp)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${item.hostName} • ${item.dateLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.mutedText,
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = item.amountLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Surface(
                    shape = CircleShape,
                    color = tokens.secondaryFixed,
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    Text(
                        text = item.statusLabel,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = tokens.onSecondaryFixed,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun PartyStatsDialog(
    flatName: String,
    flatmates: List<Flatmate>,
    historyCount: Int,
    onDismiss: () -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.cardSurface,
        title = {
            Text(
                text = "$flatName Party Karma Stats",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Total treats logged: $historyCount • Active streak: 4 weeks",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.mutedText,
                )
                flatmates.forEach { mate ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = mate.fullName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "${mate.partiesHosted} hosted • ${mate.rejectionsCount} rejected",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.mutedText,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}
