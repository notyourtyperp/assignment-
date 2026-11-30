package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Roofing
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SplitTreatUrls
import com.example.data.formatRupees
import com.example.model.ApprovalStatus
import com.example.model.Flatmate
import com.example.model.PendingApproval
import com.example.model.SharedBill
import com.example.ui.components.AvatarImage
import com.example.ui.components.SplitTreatCard
import com.example.ui.theme.Amber500
import com.example.ui.theme.Pink500
import com.example.ui.theme.Rose500
import com.example.ui.theme.SplitTreatThemeTokens
import com.example.viewmodel.SplitTreatUiState

@Composable
fun MyFlatScreen(
    uiState: SplitTreatUiState,
    onSettleUpClick: () -> Unit,
    onNudgeVikram: () -> Unit,
    onApproveExpense: () -> Unit,
    onRejectExpenseClick: () -> Unit,
    onToggleViewAllBills: () -> Unit,
    onFlatSwitcherClick: () -> Unit,
    onOpenInviteSheet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = SplitTreatThemeTokens.colors
    var showRulebookDialog by remember { mutableStateOf(false) }

    val visibleBills = if (uiState.showAllSharedBills) {
        uiState.sharedBills
    } else {
        uiState.sharedBills.take(4)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Top Flat Switcher & Settle Up Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onFlatSwitcherClick)
                        .testTag("flat_switcher_btn"),
                    shape = CircleShape,
                    color = tokens.surfaceContainerHigh,
                    border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                    shadowElevation = 1.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Apartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = uiState.flatName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "• ${uiState.flatmates.size} members",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.mutedText,
                        )
                        Icon(
                            imageVector = Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = tokens.mutedText,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .shadow(
                            elevation = 6.dp,
                            shape = CircleShape,
                            spotColor = MaterialTheme.colorScheme.secondary,
                        )
                        .clip(CircleShape)
                        .clickable(onClick = onSettleUpClick)
                        .testTag("quick_settle_btn"),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        val settleContentColor = if (tokens.isDark) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = settleContentColor,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Settle Up",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = settleContentColor,
                        )
                        Icon(
                            imageVector = Icons.Filled.AccountBalance,
                            contentDescription = null,
                            tint = settleContentColor,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }

        // Net Flat Standing Hero Card + Roommates Carousel
        item {
            NetFlatStandingCard(
                netAmount = uiState.netFlatStanding,
                flatmates = uiState.flatmates,
                onInviteClick = onOpenInviteSheet,
            )
        }

        // Funny "Party Wall of Shame" Alert Banner
        item {
            PartyWallOfShameBanner(
                onNudgeVikram = onNudgeVikram,
                onRulebookClick = { showRulebookDialog = true },
            )
        }

        // Priority Pending Approval Card
        item {
            PendingApprovalCard(
                pending = uiState.pendingApproval,
                onApprove = onApproveExpense,
                onReject = onRejectExpenseClick,
            )
        }

        // Approved Shared Bills Section Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Approved Shared Bills",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Surface(
                        shape = CircleShape,
                        color = tokens.surfaceContainerHigh,
                        border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                    ) {
                        Text(
                            text = "November",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.mutedText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
                Text(
                    text = if (uiState.showAllSharedBills) "Show Less" else "View All",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleViewAllBills)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        // Shared Bills List
        items(visibleBills, key = { it.id }) { bill ->
            SharedBillRowCard(bill = bill)
        }
    }

    if (showRulebookDialog) {
        AlertDialog(
            onDismissRequest = { showRulebookDialog = false },
            containerColor = tokens.cardSurface,
            title = {
                Text(
                    text = "Flat 402B Party Tax Rulebook 📜",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "1. Rejecting any legitimate shared flat bill puts you into Party Jail immediately.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "2. To clear your mark, treat the flat to Chai & Samosas (₹250+), Pizza Night, or Biryani.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "3. Hosting a Biryani feast wipes up to 2 rejection strikes instantly!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showRulebookDialog = false }) {
                    Text("Got It!")
                }
            },
        )
    }
}

@Composable
private fun NetFlatStandingCard(
    netAmount: Int,
    flatmates: List<Flatmate>,
    onInviteClick: () -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors
    val secondaryOrb = MaterialTheme.colorScheme.secondary.copy(alpha = if (tokens.isDark) 0.12f else 0.22f)
    val primaryOrb = MaterialTheme.colorScheme.primary.copy(alpha = if (tokens.isDark) 0.14f else 0.22f)
    SplitTreatCard(cornerRadius = 18.dp, contentPadding = PaddingValues(0.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        color = secondaryOrb,
                        radius = 100.dp.toPx(),
                        center = Offset(size.width - 10.dp.toPx(), 10.dp.toPx()),
                    )
                    drawCircle(
                        color = primaryOrb,
                        radius = 85.dp.toPx(),
                        center = Offset(10.dp.toPx(), size.height - 10.dp.toPx()),
                    )
                }
                .padding(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "NET FLAT STANDING",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.mutedText,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onInviteClick)
                                .testTag("invite_flatmate_pill"),
                            shape = CircleShape,
                            color = if (tokens.isDark) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
                            } else {
                                tokens.primaryFixed
                            },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PersonAdd,
                                    contentDescription = "Add flatmate",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "Add Person",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (tokens.isDark) MaterialTheme.colorScheme.primary else tokens.onPrimaryFixed,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = if (tokens.isDark) Color(0xFF005236).copy(alpha = 0.7f) else tokens.secondaryFixed,
                            border = if (tokens.isDark) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)) else null,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondary),
                                )
                                Text(
                                    text = "All Active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (tokens.isDark) MaterialTheme.colorScheme.secondary else tokens.onSecondaryFixed,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                Column {
                    Text(
                        text = "Overall, you are owed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.mutedText,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = formatRupees(netAmount),
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (tokens.isDark) Color(0xFF005236).copy(alpha = 0.6f) else tokens.secondaryFixed.copy(alpha = 0.4f),
                            border = if (tokens.isDark) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)) else null,
                        ) {
                            Text(
                                text = "Net Credit",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                // Roommates Mini Ledger Carousel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    flatmates.forEach { mate ->
                        RoommateMiniCard(mate = mate)
                    }
                    InviteMiniCard(onClick = onInviteClick)
                }
            }
        }
    }
}

@Composable
private fun InviteMiniCard(onClick: () -> Unit) {
    val tokens = SplitTreatThemeTokens.colors
    Surface(
        modifier = Modifier
            .width(82.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("carousel_invite_flatmate_card"),
        shape = RoundedCornerShape(12.dp),
        color = if (tokens.isDark) Color(0xFF111827) else tokens.surfaceContainerLow,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (tokens.isDark) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                        else tokens.primaryFixed,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PersonAdd,
                    contentDescription = "Add flatmate",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = "Invite",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Link / Contact",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun RoommateMiniCard(mate: Flatmate) {
    val tokens = SplitTreatThemeTokens.colors
    val infiniteTransition = rememberInfiniteTransition(label = "party_ring")
    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(850),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ring_alpha",
    )

    val cardBg = if (tokens.isDark) Color(0xFF111827) else tokens.surfaceContainerLow
    val cardBorder = when {
        mate.isInPartyJail && tokens.isDark -> BorderStroke(1.dp, MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f))
        tokens.isDark -> BorderStroke(1.dp, tokens.cardBorder)
        else -> null
    }

    Surface(
        modifier = Modifier.width(82.dp),
        shape = RoundedCornerShape(12.dp),
        color = cardBg,
        border = cardBorder,
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                AvatarImage(
                    url = mate.avatarUrl,
                    fallbackInitial = mate.name,
                    contentDescription = mate.fullName,
                    size = 44.dp,
                    modifier = if (mate.isInPartyJail) {
                        Modifier.border(
                            2.dp,
                            Brush.linearGradient(
                                listOf(
                                    Amber500.copy(alpha = ringAlpha),
                                    Pink500.copy(alpha = ringAlpha),
                                )
                            ),
                            CircleShape,
                        )
                    } else if (mate.isOwner) {
                        Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), CircleShape)
                    } else {
                        Modifier
                    },
                )
                if (mate.isOwner) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 2.dp, y = 2.dp)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("★", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                if (mate.isInPartyJail) {
                    Text(
                        text = "🥳",
                        fontSize = 15.sp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 4.dp, y = (-6).dp),
                    )
                }
            }

            Text(
                text = mate.name,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            val (badgeBg, badgeTextColor, badgeLabel) = when {
                mate.isOwner -> Triple(
                    if (tokens.isDark) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else tokens.primaryFixed,
                    if (tokens.isDark) MaterialTheme.colorScheme.primary else tokens.onPrimaryFixed,
                    "Owner",
                )
                mate.netAmount < 0 -> Triple(
                    if (tokens.isDark) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f) else tokens.tertiaryFixed,
                    if (tokens.isDark) MaterialTheme.colorScheme.tertiary else tokens.onTertiaryFixed,
                    "-${formatRupees(-mate.netAmount)}",
                )
                else -> Triple(
                    if (tokens.isDark) Color(0xFF005236).copy(alpha = 0.8f) else MaterialTheme.colorScheme.secondaryContainer,
                    if (tokens.isDark) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSecondaryContainer,
                    "+${formatRupees(mate.netAmount)}",
                )
            }

            Surface(
                shape = CircleShape,
                color = badgeBg,
            ) {
                Text(
                    text = badgeLabel,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeTextColor,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun PartyWallOfShameBanner(
    onNudgeVikram: () -> Unit,
    onRulebookClick: () -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shame_glow")
    val glowElevation by infiniteTransition.animateFloat(
        initialValue = 8f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_elev",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = glowElevation.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = Pink500,
                spotColor = Amber500,
            )
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Amber500, Rose500, Pink500)
                )
            )
            .padding(16.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.Celebration,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.14f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 12.dp, y = 18.dp)
                .size(100.dp),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(modifier = Modifier.padding(top = 4.dp)) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.35f))
                        .padding(2.dp),
                ) {
                    AvatarImage(
                        url = SplitTreatUrls.AVATAR_VIKRAM_PARTY_SHAME,
                        fallbackInitial = "V",
                        contentDescription = "Vikram party shame avatar",
                        size = 48.dp,
                    )
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-6).dp)
                        .size(24.dp),
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 3.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("🎉", fontSize = 12.sp)
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.22f),
                    ) {
                        Text(
                            text = "FLAT PENALTY ZONE",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        text = "2d ago",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }

                Text(
                    text = "Vikram rejected an expense — Owes a Party! 🍕",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )

                Text(
                    text = buildAnnotatedString {
                        append("Rejected: ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)) {
                            append("Zomato Midnight Craving (₹960)")
                        }
                        append(". Flat rules dictate: Party Duty is locked!")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.94f),
                )

                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onNudgeVikram)
                            .testTag("nudge_vikram_btn"),
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 3.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = Color(0xFFBF0F3C),
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "Nudge Vikram 🔔",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF131B2E),
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onRulebookClick)
                            .testTag("rulebook_btn"),
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    ) {
                        Text(
                            text = "Rulebook",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PendingApprovalCard(
    pending: PendingApproval,
    onApprove: () -> Unit,
    onReject: () -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors
    SplitTreatCard(cornerRadius = 18.dp, contentPadding = PaddingValues(16.dp)) {
        when (pending.status) {
            ApprovalStatus.APPROVED -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TaskAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp),
                        )
                        Text(
                            text = "${pending.title} Approved!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (tokens.isDark) Color(0xFF005236) else tokens.secondaryFixed,
                    ) {
                        Text(
                            text = "Split applied",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (tokens.isDark) MaterialTheme.colorScheme.secondary else tokens.onSecondaryFixed,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            ApprovalStatus.REJECTED -> {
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
                        Icon(
                            imageVector = Icons.Filled.Celebration,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.size(24.dp),
                        )
                        Text(
                            text = "Expense Rejected! Party Tax logged! 🍕",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (tokens.isDark) MaterialTheme.colorScheme.errorContainer else tokens.tertiaryFixed,
                    ) {
                        Text(
                            text = "+1 Penalty",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (tokens.isDark) MaterialTheme.colorScheme.tertiary else tokens.onTertiaryFixed,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            ApprovalStatus.PENDING -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (tokens.isDark) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else tokens.primaryFixed,
                        border = if (tokens.isDark) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)) else null,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.HourglassTop,
                                contentDescription = null,
                                tint = if (tokens.isDark) MaterialTheme.colorScheme.primary else tokens.onPrimaryFixed,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "Needs Your Approval",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (tokens.isDark) MaterialTheme.colorScheme.primary else tokens.onPrimaryFixed,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Text(
                        text = "Added by ${pending.addedBy}",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.mutedText,
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = if (tokens.isDark) Color(0xFF111827) else tokens.surfaceContainerHigh,
                            border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.LocalGroceryStore,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(25.dp),
                                )
                            }
                        }
                        Column {
                            Text(
                                text = pending.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = pending.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.mutedText,
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = formatRupees(pending.totalAmount),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${formatRupees(pending.yourShare)} your share",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Participants Avatar Pill Stack
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (tokens.isDark) Color(0xFF111827) else tokens.surfaceContainerLow,
                    border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Split equally (${pending.splitCount} ways):",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.mutedText,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                            MiniInitialBadge("You", MaterialTheme.colorScheme.primaryContainer)
                            MiniInitialBadge("P", MaterialTheme.colorScheme.secondary)
                            MiniInitialBadge("V", MaterialTheme.colorScheme.tertiaryContainer)
                            MiniInitialBadge("A", MaterialTheme.colorScheme.outline)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onApprove,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("approve_expense_btn"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (tokens.isDark) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.secondary,
                            contentColor = Color.White,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Approve ✓",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }

                    Button(
                        onClick = onReject,
                        modifier = Modifier
                            .weight(1.15f)
                            .height(48.dp)
                            .shadow(
                                elevation = 10.dp,
                                shape = CircleShape,
                                spotColor = Rose500,
                                ambientColor = Rose500,
                            )
                            .testTag("reject_expense_btn"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = Color.White,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Celebration,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Reject (Party Tax!)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniInitialBadge(text: String, bg: Color) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
    }
}

@Composable
private fun SharedBillRowCard(bill: SharedBill) {
    val tokens = SplitTreatThemeTokens.colors
    val icon = when (bill.iconKey) {
        "roofing" -> Icons.Filled.Roofing
        "wifi" -> Icons.Filled.Wifi
        "cleaning" -> Icons.Filled.CleaningServices
        "bolt" -> Icons.Filled.ElectricBolt
        "grocery" -> Icons.Filled.LocalGroceryStore
        else -> Icons.Filled.ReceiptLong
    }

    SplitTreatCard(cornerRadius = 16.dp, contentPadding = PaddingValues(14.dp)) {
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
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = CircleShape,
                    color = if (bill.iconKey == "roofing") {
                        if (tokens.isDark) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else tokens.primaryFixed
                    } else {
                        if (tokens.isDark) Color(0xFF111827) else tokens.surfaceContainerHigh
                    },
                    border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (bill.iconKey == "roofing" && !tokens.isDark) tokens.onPrimaryFixed else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = bill.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (bill.badgeText != null) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (bill.isAutoSplit) {
                                    if (tokens.isDark) Color(0xFF005236).copy(alpha = 0.65f) else tokens.secondaryFixed
                                } else {
                                    tokens.surfaceContainerHigh
                                },
                            ) {
                                Text(
                                    text = bill.badgeText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (bill.isAutoSplit) {
                                        if (tokens.isDark) MaterialTheme.colorScheme.secondary else tokens.onSecondaryFixed
                                    } else {
                                        tokens.mutedText
                                    },
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = bill.paidByText,
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatRupees(bill.totalAmount),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = bill.statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (bill.isSettled || bill.statusText == "Active" || bill.statusText == "Approved") {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        tokens.mutedText
                    },
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
