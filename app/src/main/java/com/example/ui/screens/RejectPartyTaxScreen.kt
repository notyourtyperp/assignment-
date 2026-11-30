package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SplitTreatUrls
import com.example.data.formatRupees
import com.example.model.ApprovalStatus
import com.example.ui.components.AvatarImage
import com.example.ui.components.SplitTreatCard
import com.example.ui.theme.Amber500
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Pink500
import com.example.ui.theme.Pink600
import com.example.ui.theme.Rose500
import com.example.ui.theme.SplitTreatThemeTokens
import com.example.ui.theme.Teal600
import com.example.viewmodel.SplitTreatUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RejectPartyTaxScreen(
    uiState: SplitTreatUiState,
    onConfirmReject: (String) -> Unit,
    onCancel: () -> Unit,
    onGoToPartyZone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = SplitTreatThemeTokens.colors
    val pending = uiState.pendingApproval
    val isAlreadyRejected = pending.status == ApprovalStatus.REJECTED

    val reasonOptions = remember {
        listOf(
            "Wasn’t even home bro" to "✈️",
            "Way too overpriced" to "💸",
            "I only took 1 bite!" to "🍕",
            "Who ordered this?!" to "🤔",
            "Custom reason..." to "✍️",
        )
    }
    var selectedReasonIndex by remember { mutableStateOf(0) }
    var customReasonText by remember { mutableStateOf("") }

    val pulseTransition = rememberInfiniteTransition(label = "party_tax_glow")
    val glowElev by pulseTransition.animateFloat(
        initialValue = 8f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "glow_elev",
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Backdrop Context: Dimmed Flat Hub Preview
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(0.8f),
                shape = RoundedCornerShape(18.dp),
                color = tokens.surfaceContainer,
                border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = tokens.surfaceContainerHighest,
                            ) {
                                Box(
                                    modifier = Modifier.padding(8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Apartment,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "${uiState.flatName} - Indiranagar",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Pending resolution",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.mutedText,
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.errorContainer,
                        ) {
                            Text(
                                text = "1 Disputed",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = tokens.cardSurface,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    modifier = Modifier.size(40.dp),
                                    shape = CircleShape,
                                    color = tokens.surfaceContainerHigh,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.ShoppingBasket,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = pending.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = "Paid by ${pending.addedBy} • Split ${pending.splitCount} ways",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.mutedText,
                                    )
                                }
                            }
                            Text(
                                text = formatRupees(pending.totalAmount),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        // Interactive Modal Card (Bottom Sheet Look)
        item {
            SplitTreatCard(
                cornerRadius = 28.dp,
                contentPadding = PaddingValues(20.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Drag handle
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    )

                    Spacer(Modifier.height(18.dp))

                    // Glowing Party Disc + Lock Badge
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .shadow(
                                    elevation = glowElev.dp,
                                    shape = RoundedCornerShape(18.dp),
                                    ambientColor = Amber500,
                                    spotColor = Pink500,
                                )
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Amber500,
                                            Rose500,
                                            MaterialTheme.colorScheme.primaryContainer,
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Celebration,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .offset(x = 4.dp, y = 4.dp)
                                .size(24.dp),
                            shape = CircleShape,
                            color = tokens.cardSurface,
                            shadowElevation = 3.dp,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Protocol Pill
                    Surface(
                        shape = CircleShape,
                        color = tokens.tertiaryFixed,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalPolice,
                                contentDescription = null,
                                tint = tokens.onTertiaryFixed,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "PARTY TAX PROTOCOL INITIATED",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.onTertiaryFixed,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "Whoa! Rejecting marks you as ‘Owes a Party’ 🎉",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = buildAnnotatedString {
                            append("Rejecting ${pending.addedBy}’s ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)) {
                                append("“${pending.title} (${formatRupees(pending.totalAmount)})”")
                            }
                            append(" puts you in ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)) {
                                append("Party Jail")
                            }
                            append(" until you treat ${uiState.flatName}!")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = tokens.mutedText,
                    )

                    Spacer(Modifier.height(18.dp))

                    // Reason Selection
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Select your reason",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "(Honesty is optional 😉)",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.mutedText,
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        reasonOptions.forEachIndexed { idx, (label, emoji) ->
                            val selected = selectedReasonIndex == idx
                            Surface(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { selectedReasonIndex = idx }
                                    .testTag("reason_chip_$idx"),
                                shape = CircleShape,
                                color = if (selected) MaterialTheme.colorScheme.primary else tokens.surfaceContainerHigh,
                                shadowElevation = if (selected) 2.dp else 0.dp,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else tokens.mutedText,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(text = emoji, fontSize = 15.sp)
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = selectedReasonIndex == 4) {
                        OutlinedTextField(
                            value = customReasonText,
                            onValueChange = { customReasonText = it },
                            placeholder = { Text("Type your cheeky excuse...") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    // Primary Reject CTA
                    val ctaBrush = if (isAlreadyRejected) {
                        Brush.horizontalGradient(listOf(Emerald500, Teal600))
                    } else {
                        Brush.horizontalGradient(listOf(Amber500, Pink600))
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .shadow(
                                elevation = glowElev.dp,
                                shape = CircleShape,
                                ambientColor = Amber500,
                                spotColor = Pink500,
                            )
                            .clip(CircleShape)
                            .background(ctaBrush)
                            .clickable(enabled = !isAlreadyRejected) {
                                val reason = if (selectedReasonIndex == 4 && customReasonText.isNotBlank()) {
                                    customReasonText.trim()
                                } else {
                                    reasonOptions[selectedReasonIndex].first
                                }
                                onConfirmReject(reason)
                            }
                            .testTag("confirm_reject_btn"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = if (isAlreadyRejected) Icons.Filled.CheckCircle else Icons.Filled.Gavel,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = if (isAlreadyRejected) {
                                    "Welcome to Party Jail! 🥳"
                                } else {
                                    "Reject & Accept Party Debt 🎉"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Button(
                        onClick = onCancel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("cancel_reject_btn"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.surfaceContainer,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    ) {
                        Text(
                            text = if (isAlreadyRejected) "Back to My Flat" else "Nevermind, Cancel",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        // Part B: Live Profile Penalty State Preview Card
        item {
            SplitTreatCard(cornerRadius = 20.dp, contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "PREVIEW: YOUR FLATMATE STATUS",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.mutedText,
                        )
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFFEF3C7),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Amber500),
                                )
                                Text(
                                    text = "Active Penalty",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF92400E),
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    // Elevated Amber-Pink Frame
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.horizontalGradient(listOf(Amber500, Rose500, Pink500)))
                            .padding(2.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(tokens.cardSurface)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box {
                                        AvatarImage(
                                            url = SplitTreatUrls.AVATAR_REJECT_PREVIEW,
                                            fallbackInitial = "R",
                                            contentDescription = "Your penalty avatar",
                                            size = 48.dp,
                                        )
                                        Text(
                                            text = "🥳",
                                            fontSize = 19.sp,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = 6.dp, y = (-8).dp)
                                                .rotate(12f),
                                        )
                                    }
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = "You (Rohan)",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = Color(0xFFFFE4E6),
                                            ) {
                                                Text(
                                                    text = "OWES PARTY 🎉",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color(0xFFBE123C),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${uiState.flatName} Social Ledger",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = tokens.mutedText,
                                        )
                                    }
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = tokens.tertiaryFixed,
                                ) {
                                    Text(
                                        text = "Level 1 Debt",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.onTertiaryFixed,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = tokens.surfaceContainerLow,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SentimentVeryDissatisfied,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Column {
                                        Text(
                                            text = "You’re in Party Jail!",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = "Throw a treat (cutting chai, sourdough pizza, or late night biryani) to clear this dispute mark.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = tokens.mutedText,
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .clip(CircleShape)
                                    .background(Brush.horizontalGradient(listOf(Amber500, Rose500, Pink600)))
                                    .clickable(onClick = onGoToPartyZone)
                                    .testTag("go_to_party_zone_btn"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "Give a Party to Clear Mark",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text("🍕", fontSize = 15.sp)
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
