package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DirectionsSubway
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.formatRupees
import com.example.data.formatShortK
import com.example.model.DonutSlice
import com.example.model.ExpenseCategory
import com.example.model.TransactionItem
import com.example.ui.components.SplitTreatCard
import com.example.ui.theme.SplitTreatThemeTokens
import com.example.viewmodel.SplitTreatUiState
import kotlin.math.atan2
import kotlin.math.hypot

@Composable
fun HomeScreen(
    uiState: SplitTreatUiState,
    onCycleMonth: () -> Unit,
    onSelectDonutSlice: (String) -> Unit,
    onOpenAnalysis: () -> Unit,
    onToggleSeeAll: () -> Unit,
    onClaimTreat: () -> Unit,
    onShowInfoToast: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = SplitTreatThemeTokens.colors
    val visibleTransactions = if (uiState.showAllTransactions) {
        uiState.transactions
    } else {
        uiState.transactions.take(4)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Greeting & Month Selector Pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Hey Rohan",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(text = "👋", fontSize = 20.sp)
                    }
                    Text(
                        text = "Here's your monthly money flow",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.mutedText,
                    )
                }

                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onCycleMonth)
                        .testTag("month_picker_btn"),
                    shape = CircleShape,
                    color = tokens.surfaceContainerHigh,
                    border = if (tokens.isDark) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                    shadowElevation = 1.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarToday,
                            contentDescription = "Select month",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = uiState.selectedMonth,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // Hero Spend Summary Card
        item {
            HeroSpendSummaryCard(uiState = uiState)
        }

        // Where Your Money Went Donut Card
        item {
            WhereMoneyWentCard(
                uiState = uiState,
                onSelectSlice = onSelectDonutSlice,
                onOpenAnalysis = onOpenAnalysis,
                onInfoClick = {
                    onShowInfoToast("Includes your personal spend + your 1/4th share of Flat 402B bills.")
                },
            )
        }

        // Recent Transactions Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (uiState.showAllTransactions) "Show Less" else "See All",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleSeeAll)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("see_all_transactions"),
                )
            }
        }

        // Transaction List
        items(visibleTransactions, key = { it.id }) { tx ->
            TransactionRowCard(tx = tx)
        }

        // Weekend Flat Treat Banner
        item {
            WeekendTreatBanner(
                isClaimed = uiState.treatBannerClaimed,
                onClaimClick = onClaimTreat,
            )
        }
    }
}

@Composable
private fun HeroSpendSummaryCard(uiState: SplitTreatUiState) {
    val tokens = SplitTreatThemeTokens.colors
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )
    val animatedProgress by animateFloatAsState(
        targetValue = (uiState.budgetPercent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(700),
        label = "budget_progress",
    )

    val glowTopRight = if (tokens.isDark) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.14f)
    } else {
        tokens.primaryFixed.copy(alpha = 0.45f)
    }
    val glowBottomLeft = if (tokens.isDark) {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.10f)
    } else {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)
    }

    SplitTreatCard(cornerRadius = 24.dp, contentPadding = PaddingValues(0.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        color = glowTopRight,
                        radius = 120.dp.toPx(),
                        center = Offset(size.width - 10.dp.toPx(), 10.dp.toPx()),
                    )
                    drawCircle(
                        color = glowBottomLeft,
                        radius = 90.dp.toPx(),
                        center = Offset(10.dp.toPx(), size.height - 10.dp.toPx()),
                    )
                }
                .padding(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "TOTAL MONTHLY SPEND",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.mutedText,
                        fontWeight = FontWeight.Bold,
                    )
                    Surface(
                        shape = CircleShape,
                        color = tokens.positiveGreenBg,
                        border = if (tokens.isDark) {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                        } else null,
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
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = pulseAlpha)),
                            )
                            Text(
                                text = "${uiState.budgetPercent}% of Cap",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.positiveGreenText,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = formatRupees(uiState.totalMonthlySpend),
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = ".00",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.mutedText,
                        modifier = Modifier.padding(bottom = 6.dp, start = 2.dp),
                    )
                }

                // Split Breakdown Pills
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (tokens.isDark) Color(0xFF0C1322) else tokens.surfaceContainerLow,
                    border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                ) {
                    Row(
                        modifier = Modifier.padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BreakdownPill(
                            dotColor = MaterialTheme.colorScheme.primaryContainer,
                            label = "Personal:",
                            amount = formatRupees(uiState.personalSpend),
                        )
                        BreakdownPill(
                            dotColor = MaterialTheme.colorScheme.secondary,
                            label = "Flat Share:",
                            amount = formatRupees(uiState.flatShareSpend),
                        )
                    }
                }

                // Budget Progress Bar
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${formatRupees(uiState.budgetRemaining)} left",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${formatRupees(uiState.monthlyBudgetCap)} budget",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.mutedText,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(tokens.surfaceContainerHighest),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedProgress)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primaryContainer,
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary,
                                        )
                                    )
                                ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BreakdownPill(
    dotColor: Color,
    label: String,
    amount: String,
) {
    val tokens = SplitTreatThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (tokens.isDark) tokens.surfaceContainer else tokens.surfaceContainerLowest,
        border = if (tokens.isDark) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)) else null,
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tokens.mutedText,
            )
            Text(
                text = amount,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

@Composable
private fun WhereMoneyWentCard(
    uiState: SplitTreatUiState,
    onSelectSlice: (String) -> Unit,
    onOpenAnalysis: () -> Unit,
    onInfoClick: () -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors
    val sliceColors = mapOf(
        "food" to tokens.donutFood,
        "rent" to tokens.donutRent,
        "fun" to tokens.donutFun,
        "commute" to tokens.donutCommute,
    )
    val selectedSlice = uiState.donutSlices.find { it.id == uiState.selectedDonutId }

    SplitTreatCard(cornerRadius = 24.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Where Your Money Went",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                IconButton(
                    onClick = onInfoClick,
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = "Spend info",
                        tint = tokens.mutedText,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
            Text(
                text = "Analysis",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenAnalysis)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("home_analysis_link"),
            )
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Donut Chart
            Box(
                modifier = Modifier.size(132.dp),
                contentAlignment = Alignment.Center,
            ) {
                val trackColor = if (tokens.isDark) tokens.surfaceContainer else Color(0xFFEAEDFF)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(uiState.donutSlices) {
                            detectTapGestures { offset ->
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val dx = offset.x - cx
                                val dy = offset.y - cy
                                val dist = hypot(dx, dy)
                                if (dist in 25f..(size.width / 2f)) {
                                    var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                                    if (angle < 0f) angle += 360f
                                    var acc = 0f
                                    for (slice in uiState.donutSlices) {
                                        val sweep = 360f * (slice.percentage / 100f)
                                        if (angle in acc..(acc + sweep)) {
                                            onSelectSlice(slice.id)
                                            break
                                        }
                                        acc += sweep
                                    }
                                }
                            }
                        },
                ) {
                    val strokeWidth = 18.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                    val arcSize = Size(diameter, diameter)

                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth),
                    )

                    var startAngle = -90f
                    uiState.donutSlices.forEach { slice ->
                        val sweep = 360f * (slice.percentage / 100f)
                        val isHighlighted = uiState.selectedDonutId == null || uiState.selectedDonutId == slice.id
                        val baseColor = sliceColors[slice.id] ?: Color.Gray
                        drawArc(
                            color = if (isHighlighted) baseColor else baseColor.copy(alpha = 0.28f),
                            startAngle = startAngle,
                            sweepAngle = sweep - 2f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(
                                width = if (uiState.selectedDonutId == slice.id) strokeWidth + 3.dp.toPx() else strokeWidth,
                                cap = StrokeCap.Butt,
                            ),
                        )
                        startAngle += sweep
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = selectedSlice?.label?.split(" ")?.firstOrNull() ?: "Total",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.mutedText,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = formatShortK(selectedSlice?.amount ?: uiState.totalMonthlySpend),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Legend List
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                uiState.donutSlices.forEach { slice ->
                    val isSelected = uiState.selectedDonutId == slice.id
                    val dotColor = sliceColors[slice.id] ?: MaterialTheme.colorScheme.primary
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) tokens.surfaceContainerHigh else Color.Transparent
                            )
                            .clickable { onSelectSlice(slice.id) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(dotColor),
                            )
                            Text(
                                text = slice.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Text(
                                text = "${slice.percentage}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.mutedText,
                            )
                            Text(
                                text = formatRupees(slice.amount),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionRowCard(tx: TransactionItem) {
    val tokens = SplitTreatThemeTokens.colors
    val (icon, iconBg, iconTint) = when (tx.category) {
        ExpenseCategory.GROCERIES -> Triple(
            Icons.Filled.ShoppingBag,
            if (tokens.isDark) Color(0xFFF97316).copy(alpha = 0.2f) else Color(0xFFFFEDD5),
            if (tokens.isDark) Color(0xFFFB923C) else Color(0xFFEA580C),
        )
        ExpenseCategory.UTILITIES -> Triple(
            if (tx.title.contains("Wi-Fi", ignoreCase = true)) Icons.Filled.Wifi else Icons.Filled.ElectricBolt,
            if (tokens.isDark) Color(0xFF8083FF).copy(alpha = 0.2f) else tokens.primaryFixed,
            MaterialTheme.colorScheme.primary,
        )
        ExpenseCategory.COMMUTE -> Triple(
            Icons.Filled.DirectionsSubway,
            if (tokens.isDark) Color(0xFFA855F7).copy(alpha = 0.2f) else Color(0xFFF3E8FF),
            if (tokens.isDark) Color(0xFFD8B4FE) else Color(0xFF7E22CE),
        )
        ExpenseCategory.RENT_FLAT -> Triple(
            Icons.Filled.Home,
            if (tokens.isDark) Color(0xFF8083FF).copy(alpha = 0.2f) else tokens.primaryFixed,
            MaterialTheme.colorScheme.primary,
        )
        else -> Triple(
            Icons.Filled.Fastfood,
            if (tokens.isDark) Color(0xFF00A572).copy(alpha = 0.2f) else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
            MaterialTheme.colorScheme.secondary,
        )
    }

    SplitTreatCard(cornerRadius = 20.dp, contentPadding = PaddingValues(14.dp)) {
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
                    shape = RoundedCornerShape(14.dp),
                    color = iconBg,
                    border = if (tokens.isDark) BorderStroke(1.dp, iconTint.copy(alpha = 0.3f)) else null,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tx.category.label,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tx.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = tx.timestampLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.mutedText,
                            maxLines = 1,
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (tx.isShared) {
                                if (tokens.isDark) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else tokens.primaryFixed
                            } else {
                                if (tokens.isDark) tokens.surfaceContainer else tokens.surfaceContainerHigh
                            },
                            border = if (tokens.isDark) {
                                BorderStroke(
                                    1.dp,
                                    if (tx.isShared) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                    else tokens.surfaceContainerHighest,
                                )
                            } else null,
                        ) {
                            Text(
                                text = tx.tagLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (tx.isShared) MaterialTheme.colorScheme.primary else tokens.mutedText,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.width(8.dp))
            Text(
                text = "-${formatRupees(tx.amount)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun WeekendTreatBanner(
    isClaimed: Boolean,
    onClaimClick: () -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors
    val gradient = if (tokens.isDark) {
        Brush.horizontalGradient(listOf(Color(0xFF2F2EBE), Color(0xFF494BD6)))
    } else {
        Brush.horizontalGradient(
            listOf(
                MaterialTheme.colorScheme.primaryContainer,
                MaterialTheme.colorScheme.primary,
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(gradient)
            .padding(16.dp),
    ) {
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
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column {
                    Text(
                        text = "Weekend Flat Treat",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = "Tanmay owes chai & samosas!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFDAD7FF),
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(enabled = !isClaimed, onClick = onClaimClick)
                    .testTag("claim_treat_button"),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 2.dp,
            ) {
                Text(
                    text = if (isClaimed) "Claimed ✓" else "Claim",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF3525CD),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }
    }
}
