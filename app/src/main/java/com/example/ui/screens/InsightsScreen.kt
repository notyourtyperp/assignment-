package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Commute
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.formatRupees
import com.example.data.formatShortK
import com.example.model.BudgetHealthItem
import com.example.model.InsightsFilter
import com.example.model.InsightsViewTab
import com.example.model.MonthlyTrendPoint
import com.example.ui.components.SplitTreatCard
import com.example.ui.theme.Amber500
import com.example.ui.theme.SplitTreatThemeTokens
import com.example.viewmodel.SplitTreatUiState

@Composable
fun InsightsScreen(
    uiState: SplitTreatUiState,
    onStepMonth: (forward: Boolean) -> Unit,
    onSelectFilter: (InsightsFilter) -> Unit,
    onSelectTab: (InsightsViewTab) -> Unit,
    onUpdateBudgetCaps: (Map<String, Int>) -> Unit,
    onRecordDirectPayment: (
        recipientId: String,
        recipientName: String,
        recipientAvatarUrl: String,
        title: String,
        amount: Int,
        method: String,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = SplitTreatThemeTokens.colors
    var selectedBarIndex by remember { mutableIntStateOf(uiState.monthlyTrends.lastIndex) }
    var showEditCapsDialog by remember { mutableStateOf(false) }

    val filterScale = when (uiState.insightsFilter) {
        InsightsFilter.ALL -> 1.0f
        InsightsFilter.PERSONAL -> uiState.personalSpend.toFloat() / uiState.totalMonthlySpend.coerceAtLeast(1)
        InsightsFilter.FLAT_SHARE -> uiState.flatShareSpend.toFloat() / uiState.totalMonthlySpend.coerceAtLeast(1)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Header + Month Stepper + Filter Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Spending Insights",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Where your money went this cycle",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.mutedText,
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = tokens.surfaceContainer,
                        border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                        shadowElevation = 2.dp,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        ) {
                            IconButton(
                                onClick = { onStepMonth(false) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("insights_prev_month"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Previous Month",
                                    tint = tokens.mutedText,
                                )
                            }
                            Text(
                                text = uiState.selectedMonth,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                            IconButton(
                                onClick = { onStepMonth(true) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("insights_next_month"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Next Month",
                                    tint = tokens.mutedText,
                                )
                            }
                        }
                    }
                }

                // View Mode Switcher: Trends | Pie Chart | Paid History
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
                        InsightsViewTab.entries.forEach { tab ->
                            val selected = uiState.selectedInsightsTab == tab
                            val tabIcon = when (tab) {
                                InsightsViewTab.TRENDS -> Icons.Filled.BarChart
                                InsightsViewTab.PIE_CHART -> Icons.Filled.PieChart
                                InsightsViewTab.PAID_HISTORY -> Icons.Filled.Payments
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable { onSelectTab(tab) }
                                    .testTag("insights_view_${tab.name.lowercase()}"),
                                shape = CircleShape,
                                color = if (selected) tokens.cardSurface else Color.Transparent,
                                shadowElevation = if (selected) 2.dp else 0.dp,
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = tabIcon,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.primary else tokens.mutedText,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) MaterialTheme.colorScheme.primary else tokens.mutedText,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                // Filter Chips (shown for Trends & Pie Chart)
                if (uiState.selectedInsightsTab != InsightsViewTab.PAID_HISTORY) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val chips = listOf(
                            InsightsFilter.ALL to uiState.totalMonthlySpend,
                            InsightsFilter.PERSONAL to uiState.personalSpend,
                            InsightsFilter.FLAT_SHARE to uiState.flatShareSpend,
                        )
                        chips.forEach { (filter, amount) ->
                            val active = uiState.insightsFilter == filter
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable { onSelectFilter(filter) }
                                    .testTag("insights_filter_${filter.name.lowercase()}"),
                                shape = CircleShape,
                                color = if (active) MaterialTheme.colorScheme.primaryContainer else tokens.surfaceContainerLow,
                                border = if (!active && tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                                shadowElevation = if (active) 4.dp else 0.dp,
                            ) {
                                Text(
                                    text = "${filter.label} (${formatRupees(amount)})",
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else tokens.mutedText,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (uiState.selectedInsightsTab == InsightsViewTab.PIE_CHART) {
            item {
                CategoryPieChartCard(
                    uiState = uiState,
                    filterScale = filterScale,
                )
            }
        } else if (uiState.selectedInsightsTab == InsightsViewTab.PAID_HISTORY) {
            item {
                PaidPeopleHistorySection(
                    uiState = uiState,
                    onRecordDirectPayment = onRecordDirectPayment,
                )
            }
        } else {
        // Monthly Spend Trends Bar Chart Card
        item {
            val averageLabel = when (uiState.insightsFilter) {
                InsightsFilter.ALL -> "Average: ₹22,400/mo"
                InsightsFilter.PERSONAL -> "Average: ₹16,500/mo"
                InsightsFilter.FLAT_SHARE -> "Average: ₹5,900/mo"
            }

            SplitTreatCard(cornerRadius = 22.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column {
                        Text(
                            text = "Monthly Spend Trends",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = averageLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.mutedText,
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = tokens.positiveGreenBg,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                tint = tokens.positiveGreenText,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "-6.1% vs Oct",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.positiveGreenText,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                MonthlyTrendsBarChart(
                    trends = uiState.monthlyTrends,
                    selectedIndex = selectedBarIndex,
                    scaleFactor = filterScale,
                    onSelectBar = { selectedBarIndex = it },
                )
            }
        }

        // SplitTreat Smart Alert Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = if (tokens.isDark) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.16f)
                } else {
                    tokens.primaryFixed.copy(alpha = 0.45f)
                },
                border = if (tokens.isDark) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                } else {
                    null
                },
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "SplitTreat Smart Alert",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(tokens.positiveGreen),
                            )
                        }
                        Text(
                            text = buildAnnotatedString {
                                append("You spent ")
                                withStyle(SpanStyle(color = tokens.positiveGreen, fontWeight = FontWeight.Bold)) {
                                    append("18% less")
                                }
                                append(" on food delivery this month compared to October thanks to cooking 3 flat dinners—nice! Approx. ")
                                withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)) {
                                    append("₹1,200")
                                }
                                append(" saved.")
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // Category Breakdown & Budget Health Card
        item {
            SplitTreatCard(cornerRadius = 22.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Category Breakdown & Budget Health",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${uiState.budgetHealth.size} categories tracked",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.mutedText,
                        )
                    }
                    TextButton(
                        onClick = { showEditCapsDialog = true },
                        modifier = Modifier.testTag("edit_caps_button"),
                    ) {
                        Text(
                            text = "Edit Caps",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    uiState.budgetHealth.forEach { item ->
                        val scaledSpent = (item.spent * filterScale).toInt()
                        BudgetHealthRow(
                            item = item.copy(spent = scaledSpent),
                        )
                    }
                }
            }
        }

        // Treat Reward Fund Card
        item {
            SplitTreatCard(cornerRadius = 22.dp) {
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
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(tokens.secondaryFixed),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Savings,
                                contentDescription = null,
                                tint = tokens.onSecondaryFixed,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "Treat Reward Fund",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Flat pool for under-budget months",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.mutedText,
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = formatRupees(uiState.treatRewardFund),
                            style = MaterialTheme.typography.headlineSmall,
                            color = tokens.positiveGreen,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "Available",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.mutedText,
                        )
                    }
                }
            }
        }
        }
    }

    if (showEditCapsDialog) {
        EditBudgetCapsDialog(
            items = uiState.budgetHealth,
            onDismiss = { showEditCapsDialog = false },
            onSave = { updated ->
                onUpdateBudgetCaps(updated)
                showEditCapsDialog = false
            },
        )
    }
}

@Composable
private fun MonthlyTrendsBarChart(
    trends: List<MonthlyTrendPoint>,
    selectedIndex: Int,
    scaleFactor: Float,
    onSelectBar: (Int) -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors
    val dashColor = tokens.cardBorder

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp),
    ) {
        // Dashed reference gridlines
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 30.dp, bottom = 28.dp),
        ) {
            val effect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            val y1 = size.height * 0.28f
            val y2 = size.height * 0.65f
            drawLine(
                color = dashColor,
                start = Offset(0f, y1),
                end = Offset(size.width, y1),
                strokeWidth = 2f,
                pathEffect = effect,
            )
            drawLine(
                color = dashColor.copy(alpha = 0.7f),
                start = Offset(0f, y2),
                end = Offset(size.width, y2),
                strokeWidth = 2f,
                pathEffect = effect,
            )
        }

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            trends.forEachIndexed { index, point ->
                val isHighlighted = index == selectedIndex
                val animatedFraction by animateFloatAsState(
                    targetValue = (point.fraction * (0.35f + 0.65f * scaleFactor)).coerceIn(0.18f, 0.96f),
                    animationSpec = tween(420),
                    label = "trend_bar_$index",
                )
                val baseRupees = when (point.monthShort) {
                    "Jun" -> 20500
                    "Jul" -> 23000
                    "Aug" -> 21000
                    "Sep" -> 25000
                    "Oct" -> 26200
                    else -> 24680
                }
                val scaledLabel = formatShortK((baseRupees * scaleFactor).toInt())

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectBar(index) }
                        .testTag("trend_bar_${point.monthShort.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            if (isHighlighted) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    shadowElevation = 4.dp,
                                    modifier = Modifier.padding(bottom = 6.dp),
                                ) {
                                    Text(
                                        text = scaledLabel,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = if (tokens.isDark) MaterialTheme.colorScheme.onPrimary else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                }
                            } else {
                                Text(
                                    text = scaledLabel.removePrefix("₹"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = tokens.mutedText,
                                    modifier = Modifier.padding(bottom = 4.dp),
                                    maxLines = 1,
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(34.dp)
                                    .fillMaxHeight(animatedFraction * 0.78f)
                                    .then(
                                        if (isHighlighted) {
                                            Modifier.shadow(
                                                elevation = 8.dp,
                                                shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp),
                                                spotColor = MaterialTheme.colorScheme.primaryContainer,
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                                    .background(
                                        if (isHighlighted) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            tokens.surfaceContainerHighest.copy(alpha = 0.85f)
                                        },
                                    ),
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = point.monthShort,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isHighlighted) MaterialTheme.colorScheme.primary else tokens.mutedText,
                        fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
private fun BudgetHealthRow(item: BudgetHealthItem) {
    val tokens = SplitTreatThemeTokens.colors
    val pct = ((item.spent * 100f) / item.cap.coerceAtLeast(1)).toInt()
    val isOver = pct > 100
    val animatedFill by animateFloatAsState(
        targetValue = (item.spent.toFloat() / item.cap.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(500),
        label = "budget_${item.id}",
    )

    val icon = when (item.iconKey) {
        "restaurant" -> Icons.Filled.Restaurant
        "apartment" -> Icons.Filled.Apartment
        "commute" -> Icons.Filled.Commute
        else -> Icons.Filled.Celebration
    }

    val badgeBg: Color
    val badgeFg: Color
    val barBrush: Brush

    when {
        isOver -> {
            badgeBg = MaterialTheme.colorScheme.errorContainer
            badgeFg = MaterialTheme.colorScheme.onErrorContainer
            barBrush = Brush.horizontalGradient(
                listOf(MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.tertiaryContainer),
            )
        }
        item.id == "food_groceries" -> {
            badgeBg = tokens.surfaceContainerHigh
            badgeFg = MaterialTheme.colorScheme.onSurface
            barBrush = Brush.horizontalGradient(listOf(Color(0xFFFBBF24), Amber500))
        }
        item.id == "rent_maint" -> {
            badgeBg = if (tokens.isDark) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else tokens.primaryFixed
            badgeFg = if (tokens.isDark) MaterialTheme.colorScheme.primary else tokens.onPrimaryFixed
            barBrush = Brush.horizontalGradient(
                listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primaryContainer),
            )
        }
        else -> {
            badgeBg = tokens.secondaryFixed
            badgeFg = tokens.onSecondaryFixed
            barBrush = Brush.horizontalGradient(listOf(tokens.positiveGreen, tokens.positiveGreen))
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (isOver) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                            else tokens.surfaceContainer,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isOver) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp),
                    )
                }

                Column {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${formatRupees(item.spent)} / ${formatRupees(item.cap)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isOver) MaterialTheme.colorScheme.error else tokens.mutedText,
                        fontWeight = if (isOver) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = badgeBg,
            ) {
                Text(
                    text = if (isOver) "$pct% Over" else "$pct%",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeFg,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(tokens.surfaceContainer),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFill)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(barBrush),
            )
        }
    }
}

@Composable
private fun EditBudgetCapsDialog(
    items: List<BudgetHealthItem>,
    onDismiss: () -> Unit,
    onSave: (Map<String, Int>) -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors
    val capValues = remember(items) {
        mutableStateMapOf<String, String>().apply {
            items.forEach { put(it.id, it.cap.toString()) }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.cardSurface,
        title = {
            Text(
                text = "Edit Monthly Budget Caps",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items.forEach { item ->
                    OutlinedTextField(
                        value = capValues[item.id] ?: item.cap.toString(),
                        onValueChange = { input ->
                            capValues[item.id] = input.filter { it.isDigit() }
                        },
                        label = { Text("${item.title} Cap (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val result = items.associate { item ->
                        val parsed = capValues[item.id]?.toIntOrNull() ?: item.cap
                        item.id to parsed.coerceAtLeast(500)
                    }
                    onSave(result)
                },
            ) {
                Text("Save Caps")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
