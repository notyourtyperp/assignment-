package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.formatRupees
import com.example.model.CategoryPieSlice
import com.example.model.ExpenseCategory
import com.example.model.Flatmate
import com.example.model.InsightsFilter
import com.example.model.PaymentHistoryRecord
import com.example.ui.components.AvatarImage
import com.example.ui.components.SplitTreatCard
import com.example.ui.theme.Amber500
import com.example.ui.theme.Pink500
import com.example.ui.theme.SplitTreatThemeTokens
import com.example.viewmodel.SplitTreatUiState
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private data class RecipientPaymentSummary(
    val recipientId: String,
    val recipientName: String,
    val avatarUrl: String,
    val count: Int,
    val totalAmount: Int,
    val lastDateLabel: String,
)

@Composable
fun CategoryPieChartCard(
    uiState: SplitTreatUiState,
    filterScale: Float,
) {
    val tokens = SplitTreatThemeTokens.colors
    var selectedSliceId by remember { mutableStateOf<String?>(null) }

    val pieSlices = remember(uiState.budgetHealth, filterScale) {
        val foodGroceries = ((uiState.budgetHealth.find { it.id == "food_groceries" }?.spent ?: 8638) * filterScale).toInt()
        val rentMaint = ((uiState.budgetHealth.find { it.id == "rent_maint" }?.spent ?: 6910) * filterScale).toInt()
        val commute = ((uiState.budgetHealth.find { it.id == "commute_transit" }?.spent ?: 4442) * filterScale).toInt()
        val shopping = ((uiState.budgetHealth.find { it.id == "shopping_parties" }?.spent ?: 4690) * filterScale).toInt()

        val groceries = (foodGroceries * 0.55f).toInt()
        val foodDining = (foodGroceries - groceries).coerceAtLeast(0)
        val rent = (rentMaint * 0.78f).toInt()
        val utilities = (rentMaint - rent).coerceAtLeast(0)

        val raw = listOf(
            Triple("groceries", "Groceries" to "🛒", groceries),
            Triple("rent", "Rent & Flat" to "🏠", rent),
            Triple("food", "Food & Dining" to "🍕", foodDining),
            Triple("shopping", "Shopping & Parties" to "🛍️", shopping),
            Triple("commute", "Commute & Transit" to "🚕", commute),
            Triple("utilities", "Utilities & Wi-Fi" to "💡", utilities),
        )
        val total = raw.sumOf { it.third }.coerceAtLeast(1)
        raw.map { (id, titleEmoji, amount) ->
            CategoryPieSlice(
                id = id,
                label = titleEmoji.first,
                emoji = titleEmoji.second,
                amount = amount,
                percentage = ((amount * 100f) / total).toInt().coerceAtLeast(1),
            )
        }
    }

    val sliceColors = mapOf(
        "groceries" to tokens.donutFood,
        "rent" to tokens.donutRent,
        "food" to Amber500,
        "shopping" to tokens.donutFun,
        "commute" to Pink500,
        "utilities" to MaterialTheme.colorScheme.primary,
    )

    val totalPieAmount = pieSlices.sumOf { it.amount }.coerceAtLeast(1)
    val selectedSlice = pieSlices.find { it.id == selectedSliceId }

    val matchingTransactions = remember(uiState.transactions, selectedSliceId, uiState.insightsFilter) {
        val byFilter = when (uiState.insightsFilter) {
            InsightsFilter.ALL -> uiState.transactions
            InsightsFilter.PERSONAL -> uiState.transactions.filter { !it.isShared }
            InsightsFilter.FLAT_SHARE -> uiState.transactions.filter { it.isShared }
        }
        if (selectedSliceId == null) {
            byFilter
        } else {
            byFilter.filter { tx ->
                when (selectedSliceId) {
                    "groceries" -> tx.category == ExpenseCategory.GROCERIES
                    "rent" -> tx.category == ExpenseCategory.RENT_FLAT
                    "food" -> tx.category == ExpenseCategory.FOOD_DINING
                    "utilities" -> tx.category == ExpenseCategory.UTILITIES
                    "commute" -> tx.category == ExpenseCategory.COMMUTE
                    else -> tx.category == ExpenseCategory.SHOPPING || tx.category == ExpenseCategory.PARTY_FUN
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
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
                            imageVector = Icons.Filled.PieChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "Where Money Is Spent",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Tap any slice to inspect category",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.mutedText,
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = tokens.surfaceContainer,
                ) {
                    Text(
                        text = formatRupees(totalPieAmount),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Interactive Filled Pie Chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center,
            ) {
                val dividerColor = tokens.cardSurface
                Canvas(
                    modifier = Modifier
                        .size(206.dp)
                        .pointerInput(pieSlices) {
                            detectTapGestures { offset ->
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val dx = offset.x - cx
                                val dy = offset.y - cy
                                val radius = size.width / 2f
                                if (hypot(dx, dy) <= radius) {
                                    var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                                    if (angle < 0f) angle += 360f
                                    var acc = 0f
                                    for (slice in pieSlices) {
                                        val sweep = (slice.amount.toFloat() / totalPieAmount) * 360f
                                        if (angle in acc..(acc + sweep)) {
                                            selectedSliceId = if (selectedSliceId == slice.id) null else slice.id
                                            break
                                        }
                                        acc += sweep
                                    }
                                } else {
                                    selectedSliceId = null
                                }
                            }
                        }
                        .testTag("insights_pie_chart_canvas"),
                ) {
                    val baseDiameter = size.minDimension * 0.88f
                    val baseTopLeft = Offset(
                        (size.width - baseDiameter) / 2f,
                        (size.height - baseDiameter) / 2f,
                    )
                    var startAngle = -90f
                    pieSlices.forEach { slice ->
                        val sweep = (slice.amount.toFloat() / totalPieAmount) * 360f
                        val isSelected = slice.id == selectedSliceId
                        val color = sliceColors[slice.id] ?: Color.Gray
                        val midAngleRad = Math.toRadians((startAngle + sweep / 2f).toDouble())
                        val popOffset = if (isSelected) 10.dp.toPx() else 0f
                        val offset = Offset(
                            (cos(midAngleRad) * popOffset).toFloat(),
                            (sin(midAngleRad) * popOffset).toFloat(),
                        )

                        drawArc(
                            color = color,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = true,
                            topLeft = baseTopLeft + offset,
                            size = Size(baseDiameter, baseDiameter),
                        )
                        drawArc(
                            color = dividerColor,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = true,
                            topLeft = baseTopLeft + offset,
                            size = Size(baseDiameter, baseDiameter),
                            style = Stroke(width = 2.5.dp.toPx()),
                        )
                        startAngle += sweep
                    }
                }
            }

            if (selectedSlice != null) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (tokens.isDark) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
                    } else {
                        tokens.primaryFixed.copy(alpha = 0.65f)
                    },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${selectedSlice.emoji} ${selectedSlice.label}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${formatRupees(selectedSlice.amount)} (${selectedSlice.percentage}%)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Interactive Category Legend
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                pieSlices.forEach { slice ->
                    val isSelected = slice.id == selectedSliceId
                    val sliceColor = sliceColors[slice.id] ?: MaterialTheme.colorScheme.primary
                    val animatedRatio by animateFloatAsState(
                        targetValue = (slice.amount.toFloat() / totalPieAmount).coerceIn(0.03f, 1f),
                        animationSpec = tween(420),
                        label = "pie_legend_${slice.id}",
                    )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                selectedSliceId = if (isSelected) null else slice.id
                            }
                            .testTag("pie_legend_${slice.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            sliceColor.copy(alpha = if (tokens.isDark) 0.18f else 0.12f)
                        } else {
                            tokens.surfaceContainerLow
                        },
                        border = when {
                            isSelected -> BorderStroke(1.5.dp, sliceColor)
                            tokens.isDark -> BorderStroke(1.dp, tokens.cardBorder)
                            else -> null
                        },
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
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
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(sliceColor),
                                    )
                                    Text(text = slice.emoji, fontSize = 15.sp)
                                    Text(
                                        text = slice.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = formatRupees(slice.amount),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = sliceColor.copy(alpha = 0.16f),
                                    ) {
                                        Text(
                                            text = "${slice.percentage}%",
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = sliceColor,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(tokens.surfaceContainerHighest),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedRatio)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(sliceColor),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Category Transactions Breakdown Card
        SplitTreatCard(cornerRadius = 22.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (selectedSlice != null) {
                        "${selectedSlice.label} Expenses"
                    } else {
                        "Recent Category Expenses"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                if (selectedSlice != null) {
                    TextButton(onClick = { selectedSliceId = null }) {
                        Text("Show All")
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (matchingTransactions.isEmpty()) {
                Text(
                    text = "No individual items logged in this filter yet — check overall cycle totals above.",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.mutedText,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    matchingTransactions.forEach { tx ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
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
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(text = tx.category.emoji, fontSize = 18.sp)
                                    Column {
                                        Text(
                                            text = tx.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${tx.timestampLabel} • ${tx.tagLabel}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = tokens.mutedText,
                                        )
                                    }
                                }
                                Text(
                                    text = formatRupees(tx.amount),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PaidPeopleHistorySection(
    uiState: SplitTreatUiState,
    onRecordDirectPayment: (
        recipientId: String,
        recipientName: String,
        recipientAvatarUrl: String,
        title: String,
        amount: Int,
        method: String,
    ) -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors
    var selectedRecipientId by remember { mutableStateOf<String?>(null) }
    var showLogPaymentDialog by remember { mutableStateOf(false) }

    val summaries = remember(uiState.paymentHistory) {
        uiState.paymentHistory
            .groupBy { it.recipientId }
            .map { (recipientId, records) ->
                val first = records.first()
                RecipientPaymentSummary(
                    recipientId = recipientId,
                    recipientName = first.recipientName,
                    avatarUrl = first.recipientAvatarUrl,
                    count = records.size,
                    totalAmount = records.sumOf { it.amount },
                    lastDateLabel = first.dateLabel,
                )
            }
            .sortedWith(compareByDescending<RecipientPaymentSummary> { it.count }.thenByDescending { it.totalAmount })
    }

    val totalPaidOut = remember(uiState.paymentHistory) {
        uiState.paymentHistory.sumOf { it.amount }
    }

    val filteredHistory = remember(uiState.paymentHistory, selectedRecipientId) {
        if (selectedRecipientId == null) {
            uiState.paymentHistory
        } else {
            uiState.paymentHistory.filter { it.recipientId == selectedRecipientId }
        }
    }

    val selectedPersonName = summaries.find { it.recipientId == selectedRecipientId }?.recipientName

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Summary Hero Card
        SplitTreatCard(cornerRadius = 22.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(tokens.positiveGreenBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Payments,
                            contentDescription = null,
                            tint = tokens.positiveGreen,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "Payments Sent Summary",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Track how many times you've paid anyone",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.mutedText,
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { showLogPaymentDialog = true }
                        .testTag("log_payment_button"),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "Log Paid",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PaymentStatTile(
                    label = "Total Paid",
                    value = formatRupees(totalPaidOut),
                    modifier = Modifier.weight(1f),
                )
                PaymentStatTile(
                    label = "Payments",
                    value = "${uiState.paymentHistory.size} times",
                    modifier = Modifier.weight(1f),
                )
                PaymentStatTile(
                    label = "People",
                    value = "${summaries.size}",
                    modifier = Modifier.weight(0.8f),
                )
            }
        }

        // How Many Times You Paid Each Person
        SplitTreatCard(cornerRadius = 22.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Times Paid Per Person",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Tap a person to filter all their payments",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.mutedText,
                    )
                }
                if (selectedRecipientId != null) {
                    TextButton(onClick = { selectedRecipientId = null }) {
                        Text("All (${uiState.paymentHistory.size})")
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                summaries.forEach { person ->
                    val isSelected = person.recipientId == selectedRecipientId
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                selectedRecipientId = if (isSelected) null else person.recipientId
                            }
                            .testTag("paid_person_${person.recipientId}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) {
                            if (tokens.isDark) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.24f)
                            else tokens.primaryFixed.copy(alpha = 0.7f)
                        } else {
                            tokens.surfaceContainerLow
                        },
                        border = when {
                            isSelected -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                            tokens.isDark -> BorderStroke(1.dp, tokens.cardBorder)
                            else -> null
                        },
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
                                AvatarImage(
                                    url = person.avatarUrl,
                                    fallbackInitial = person.recipientName.take(2),
                                    contentDescription = person.recipientName,
                                    size = 44.dp,
                                )
                                Column {
                                    Text(
                                        text = person.recipientName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Last paid: ${person.lastDateLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.mutedText,
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Surface(
                                    shape = CircleShape,
                                    color = tokens.secondaryFixed,
                                ) {
                                    Text(
                                        text = "Paid ${person.count} ${if (person.count == 1) "time" else "times"}",
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.onSecondaryFixed,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = formatRupees(person.totalAmount),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Complete Payment History List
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
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Column {
                        Text(
                            text = if (selectedPersonName != null) {
                                "History with $selectedPersonName"
                            } else {
                                "All Payment History"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${filteredHistory.size} completed payments",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.mutedText,
                        )
                    }
                }

                if (selectedRecipientId != null) {
                    TextButton(onClick = { selectedRecipientId = null }) {
                        Text("Clear")
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filteredHistory.forEachIndexed { idx, record ->
                    PaymentHistoryItemRow(record = record)
                    if (idx < filteredHistory.lastIndex) {
                        HorizontalDivider(color = tokens.cardBorder.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }

    if (showLogPaymentDialog) {
        LogDirectPaymentDialog(
            flatmates = uiState.flatmates.filter { !it.isOwner },
            onDismiss = { showLogPaymentDialog = false },
            onLog = { recId, recName, avatar, title, amount, method ->
                onRecordDirectPayment(recId, recName, avatar, title, amount, method)
                showLogPaymentDialog = false
            },
        )
    }
}

@Composable
private fun PaymentStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val tokens = SplitTreatThemeTokens.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = tokens.surfaceContainerLow,
        border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tokens.mutedText,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PaymentHistoryItemRow(record: PaymentHistoryRecord) {
    val tokens = SplitTreatThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AvatarImage(
                url = record.recipientAvatarUrl,
                fallbackInitial = record.recipientName.take(2),
                contentDescription = record.recipientName,
                size = 38.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.recipientName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = record.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = record.dateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = tokens.mutedText,
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatRupees(record.amount),
                style = MaterialTheme.typography.titleMedium,
                color = tokens.positiveGreen,
                fontWeight = FontWeight.Bold,
            )
            Surface(
                shape = CircleShape,
                color = tokens.surfaceContainerHigh,
                modifier = Modifier.padding(top = 3.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = tokens.positiveGreen,
                        modifier = Modifier.size(11.dp),
                    )
                    Text(
                        text = record.method,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun LogDirectPaymentDialog(
    flatmates: List<Flatmate>,
    onDismiss: () -> Unit,
    onLog: (
        recipientId: String,
        recipientName: String,
        recipientAvatarUrl: String,
        title: String,
        amount: Int,
        method: String,
    ) -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors
    var selectedMate by remember { mutableStateOf(flatmates.firstOrNull()) }
    var customName by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf("GPay") }
    val methods = listOf("GPay", "PhonePe", "Paytm", "UPI", "Cash")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.cardSurface,
        title = {
            Text(
                text = "Log Payment Sent",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Who did you pay?",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.mutedText,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    flatmates.forEach { mate ->
                        val active = selectedMate?.id == mate.id && customName.isBlank()
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    selectedMate = mate
                                    customName = ""
                                },
                            shape = CircleShape,
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else tokens.surfaceContainerLow,
                        ) {
                            Text(
                                text = mate.name,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    label = { Text("Or enter someone else's name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input -> amountText = input.filter { it.isDigit() } },
                    label = { Text("Amount Paid (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("For what? (e.g. Groceries, Rent)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    methods.forEach { method ->
                        val active = selectedMethod == method
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { selectedMethod = method },
                            shape = CircleShape,
                            color = if (active) tokens.secondaryFixed else tokens.surfaceContainerLow,
                        ) {
                            Text(
                                text = method,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) tokens.onSecondaryFixed else tokens.mutedText,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            val amount = amountText.toIntOrNull() ?: 0
            val finalName = customName.trim().ifEmpty { selectedMate?.fullName ?: "" }
            Button(
                onClick = {
                    val recId = if (customName.isNotBlank()) {
                        "custom_${customName.trim().lowercase().replace(" ", "_")}"
                    } else {
                        selectedMate?.id ?: "person"
                    }
                    val avatar = if (customName.isNotBlank()) "" else (selectedMate?.avatarUrl ?: "")
                    onLog(recId, finalName, avatar, title, amount, selectedMethod)
                },
                enabled = finalName.isNotBlank() && amount > 0,
            ) {
                Text("Save Payment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
