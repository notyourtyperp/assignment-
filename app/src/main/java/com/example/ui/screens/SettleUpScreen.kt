package com.example.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.formatRupees
import com.example.model.RecurringBill
import com.example.model.SettlementItem
import com.example.ui.components.AvatarImage
import com.example.ui.components.SplitTreatCard
import com.example.ui.theme.SplitTreatThemeTokens
import com.example.viewmodel.SplitTreatUiState

@Composable
fun SettleUpScreen(
    uiState: SplitTreatUiState,
    onSettleItem: (settlementId: String, methodLabel: String) -> Unit,
    onAddRecurringBill: (title: String, totalAmount: Int, dueDay: String) -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = SplitTreatThemeTokens.colors
    var selectedUpiApp by remember { mutableStateOf("GPay") }
    var showAddRecurringDialog by remember { mutableStateOf(false) }

    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Context Badge & Subtitle
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoFixHigh,
                        contentDescription = null,
                        tint = tokens.positiveGreen,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "CALCULATED USING SMART DEBT SIMPLIFICATION",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.positiveGreen,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${uiState.flatName} • ${uiState.flatmates.size} Active Flatmates",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.mutedText,
                    )
                    Surface(
                        shape = CircleShape,
                        color = tokens.positiveGreenBg,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(tokens.positiveGreen),
                            )
                            Text(
                                text = "Zero Hassle Mode",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.positiveGreenText,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        // Card 1: Smart Debt Simplification Summary Hero
        item {
            SplitTreatCard(cornerRadius = 22.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (tokens.isDark) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
                        } else {
                            tokens.primaryFixed
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "2 Transfers settle the entire flat",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (tokens.isDark) MaterialTheme.colorScheme.primary else tokens.onPrimaryFixed,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.Insights,
                        contentDescription = null,
                        tint = tokens.mutedText.copy(alpha = 0.7f),
                        modifier = Modifier.size(22.dp),
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "Save 4 Transactions",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Instead of 6 messy round-robin transfers, SplitTreat algorithm optimized flat debts into just 2 instant payouts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.mutedText,
                )

                Spacer(Modifier.height(14.dp))

                // Micro Visualization Route
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = tokens.surfaceContainerLow,
                    border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RouteTransferPair(
                            fromLabel = "You",
                            toLabel = "Priya",
                            fromIsYou = true,
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(18.dp)
                                .background(tokens.cardBorder),
                        )
                        RouteTransferPair(
                            fromLabel = "Ananya",
                            toLabel = "You",
                            fromIsYou = false,
                        )
                    }
                }
            }
        }

        // Section 2: Pending Settlements
        item {
            val netReceive = uiState.settlements.filter { !it.isSettled }.sumOf {
                if (it.isYouOwe) -it.amount else it.amount
            }
            val netLabel = if (netReceive >= 0) "NET: +${formatRupees(netReceive)}" else "NET: -${formatRupees(-netReceive)}"

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Pending Settlements",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = netLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        uiState.settlements.forEach { settlement ->
            item(key = settlement.id) {
                if (settlement.isYouOwe) {
                    YouOweSettlementCard(
                        item = settlement,
                        selectedUpiApp = selectedUpiApp,
                        onSelectUpiApp = { selectedUpiApp = it },
                        onPayViaUpi = { onSettleItem(settlement.id, selectedUpiApp) },
                        onMarkCashPaid = { onSettleItem(settlement.id, "Cash") },
                    )
                } else {
                    OwedToYouSettlementCard(
                        item = settlement,
                        onSendWhatsAppNudge = {
                            onSettleItem(settlement.id, "WhatsApp Nudge")
                        },
                        onCopyLink = {
                            clipboardManager.setText(
                                AnnotatedString("upi://pay?pa=rohan@okaxis&pn=Rohan%20Verma&am=${settlement.amount}&cu=INR")
                            )
                            onShowToast("Payment link copied to clipboard!")
                        },
                    )
                }
            }
        }

        // Card 3: Active Recurring Bills
        item {
            SplitTreatCard(cornerRadius = 22.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Autorenew,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Active Recurring Bills",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = "Auto-Split",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.mutedText,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Spacer(Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.recurringBills.forEach { bill ->
                        RecurringBillRow(bill = bill)
                    }
                }

                Spacer(Modifier.height(14.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showAddRecurringDialog = true }
                        .testTag("add_recurring_bill_button"),
                    shape = RoundedCornerShape(14.dp),
                    color = tokens.surfaceContainerLow,
                    border = BorderStroke(
                        1.dp,
                        if (tokens.isDark) tokens.cardBorder else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Add New Recurring Bill",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }

    if (showAddRecurringDialog) {
        AddRecurringBillDialog(
            onDismiss = { showAddRecurringDialog = false },
            onAdd = { title, total, dueDay ->
                onAddRecurringBill(title, total, dueDay)
                showAddRecurringDialog = false
            },
        )
    }
}

@Composable
private fun RouteTransferPair(
    fromLabel: String,
    toLabel: String,
    fromIsYou: Boolean,
) {
    val tokens = SplitTreatThemeTokens.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        RouteChip(label = fromLabel, isYou = fromIsYou)
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = tokens.mutedText,
            modifier = Modifier.size(16.dp),
        )
        RouteChip(label = toLabel, isYou = !fromIsYou)
    }
}

@Composable
private fun RouteChip(label: String, isYou: Boolean) {
    val tokens = SplitTreatThemeTokens.colors
    Box(
        modifier = Modifier
            .height(28.dp)
            .clip(CircleShape)
            .background(
                if (isYou) MaterialTheme.colorScheme.primaryContainer
                else tokens.surfaceContainerHighest,
            )
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isYou) Color.White else MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun YouOweSettlementCard(
    item: SettlementItem,
    selectedUpiApp: String,
    onSelectUpiApp: (String) -> Unit,
    onPayViaUpi: () -> Unit,
    onMarkCashPaid: () -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors
    val upiApps = listOf("GPay", "PhonePe", "Paytm")

    SplitTreatCard(cornerRadius = 22.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box {
                    AvatarImage(
                        url = item.avatarUrl,
                        fallbackInitial = "P",
                        contentDescription = item.personName,
                        size = 48.dp,
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 2.dp, y = 2.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(
                                if (item.isSettled) tokens.positiveGreen
                                else MaterialTheme.colorScheme.tertiaryContainer,
                            )
                            .border(1.5.dp, tokens.cardSurface, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (item.isSettled) Icons.Filled.Check else Icons.Filled.ArrowUpward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }

                Column {
                    Text(
                        text = item.personName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.mutedText,
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatRupees(item.amount),
                    style = MaterialTheme.typography.headlineSmall,
                    color = if (item.isSettled) tokens.positiveGreen else MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = if (item.isSettled) "Paid (${item.settledMethod ?: "UPI"})" else "To pay",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (item.isSettled) tokens.positiveGreen else MaterialTheme.colorScheme.tertiary,
                )
            }
        }

        if (!item.isSettled) {
            Spacer(Modifier.height(14.dp))

            // Quick UPI App Selector Row
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = tokens.surfaceContainerLow,
                border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "SplitTreat Express UPI:",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.mutedText,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        upiApps.forEach { app ->
                            val isSelected = selectedUpiApp == app
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSelectUpiApp(app) }
                                    .testTag("upi_chip_${app.lowercase()}"),
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else tokens.cardSurface,
                                border = if (!isSelected && tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                                shadowElevation = 1.dp,
                            ) {
                                Text(
                                    text = app,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onPayViaUpi,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = CircleShape,
                        spotColor = MaterialTheme.colorScheme.primaryContainer,
                    )
                    .testTag("pay_upi_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (tokens.isDark) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Pay ${formatRupees(item.amount)} via $selectedUpiApp",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(Modifier.height(8.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onMarkCashPaid)
                    .testTag("mark_cash_paid_button"),
                shape = CircleShape,
                color = tokens.surfaceContainerHigh,
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Payments,
                        contentDescription = null,
                        tint = tokens.mutedText,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Mark as Paid Cash",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (tokens.isDark) MaterialTheme.colorScheme.onSurface else tokens.mutedText,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        } else {
            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = tokens.positiveGreenBg,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = tokens.positiveGreenText,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Settled via ${item.settledMethod ?: "UPI"}",
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.positiveGreenText,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun OwedToYouSettlementCard(
    item: SettlementItem,
    onSendWhatsAppNudge: () -> Unit,
    onCopyLink: () -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors

    SplitTreatCard(cornerRadius = 22.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box {
                    AvatarImage(
                        url = item.avatarUrl,
                        fallbackInitial = "A",
                        contentDescription = item.personName,
                        size = 48.dp,
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 2.dp, y = 2.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(tokens.positiveGreen)
                            .border(1.5.dp, tokens.cardSurface, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }

                Column {
                    Text(
                        text = item.personName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.mutedText,
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatRupees(item.amount),
                    style = MaterialTheme.typography.headlineSmall,
                    color = tokens.positiveGreen,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = if (item.isSettled) "Nudge sent" else "To receive",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.positiveGreen,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(CircleShape)
                    .clickable(enabled = !item.isSettled, onClick = onSendWhatsAppNudge)
                    .testTag("whatsapp_nudge_button"),
                shape = CircleShape,
                color = if (item.isSettled) tokens.positiveGreenBg else tokens.surfaceContainer,
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (item.isSettled) Icons.Filled.CheckCircle else Icons.Filled.Chat,
                        contentDescription = null,
                        tint = tokens.positiveGreen,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (item.isSettled) "WhatsApp Nudge Sent" else "Send WhatsApp Nudge",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.positiveGreen,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onCopyLink)
                    .testTag("copy_upi_link_button"),
                shape = CircleShape,
                color = tokens.surfaceContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Link,
                        contentDescription = "Copy UPI Link",
                        tint = tokens.mutedText,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun RecurringBillRow(bill: RecurringBill) {
    val tokens = SplitTreatThemeTokens.colors
    val icon = when (bill.iconKey) {
        "home" -> Icons.Filled.Home
        "wifi" -> Icons.Filled.Wifi
        else -> Icons.Filled.CleaningServices
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = tokens.surfaceContainerLow,
        border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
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
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(tokens.surfaceContainerHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = bill.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (bill.isAuto) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = tokens.secondaryFixed,
                            ) {
                                Text(
                                    text = "Auto",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = tokens.onSecondaryFixed,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                    Text(
                        text = bill.scheduleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatRupees(bill.totalAmount),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = bill.frequencyLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (bill.isAuto) tokens.positiveGreen else tokens.mutedText,
                )
            }
        }
    }
}

@Composable
private fun AddRecurringBillDialog(
    onDismiss: () -> Unit,
    onAdd: (String, Int, String) -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var dueDay by remember { mutableStateOf("10th of month") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.cardSurface,
        title = {
            Text(
                text = "New Recurring Flat Bill",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Bill Name (e.g. Drinking Water)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input -> amountText = input.filter { it.isDigit() } },
                    label = { Text("Monthly Total (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = dueDay,
                    onValueChange = { dueDay = it },
                    label = { Text("Schedule (e.g. 10th of month)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toIntOrNull() ?: 0
                    if (title.isNotBlank() && amount > 0) {
                        onAdd(title, amount, dueDay.ifBlank { "1st of month" })
                    }
                },
                enabled = title.isNotBlank() && (amountText.toIntOrNull() ?: 0) > 0,
            ) {
                Text("Add Auto-Split")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
