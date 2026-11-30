package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.formatRupees
import com.example.model.ExpenseCategory
import com.example.model.Flatmate
import com.example.ui.components.AddFlatmateSheet
import com.example.ui.components.AvatarImage
import com.example.ui.components.SplitTreatCard
import com.example.ui.theme.SplitTreatThemeTokens
import com.example.viewmodel.SplitTreatUiState
import java.text.NumberFormat
import java.util.Locale

@Composable
fun QuickAddExpenseScreen(
    uiState: SplitTreatUiState,
    onCancel: () -> Unit,
    onSubmitExpense: (
        title: String,
        amount: Int,
        isShared: Boolean,
        category: ExpenseCategory,
        isRecurring: Boolean,
        selectedMemberIds: Set<String>,
    ) -> Unit,
    onAddFlatmate: (fullName: String, phoneNumber: String?, sourceLabel: String) -> String?,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = SplitTreatThemeTokens.colors
    var isShared by remember { mutableStateOf(true) }
    var currentTotal by remember { mutableIntStateOf(1200) }
    var description by remember { mutableStateOf("Zepto late night groceries & munchies") }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.GROCERIES) }
    var repeatMonthly by remember { mutableStateOf(false) }
    var selectedMembers by remember { mutableStateOf(uiState.flatmates.map { it.id }.toSet()) }
    var showInviteSheet by remember { mutableStateOf(false) }

    val activeCount = selectedMembers.size
    val perPersonShare = if (isShared && activeCount > 0) currentTotal / activeCount else currentTotal
    val formattedTotal = NumberFormat.getNumberInstance(Locale("en", "IN")).format(currentTotal)

    val cursorTransition = rememberInfiniteTransition(label = "cursor")
    val cursorAlpha by cursorTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "cursor_alpha",
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Top Context Header Bar
        item {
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
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onCancel)
                            .testTag("quick_add_close_btn"),
                        shape = CircleShape,
                        color = tokens.surfaceContainer,
                        border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Cancel",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Add New Expense",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary),
                            )
                            Text(
                                text = "Draft auto-saved",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.mutedText,
                            )
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = tokens.surfaceContainerHigh,
                    border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                ) {
                    Text(
                        text = uiState.flatName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }

        // Segmented Toggle Pill (Personal vs Flat Shared)
        item {
            Surface(
                shape = CircleShape,
                color = if (tokens.isDark) tokens.surfaceContainerLow else tokens.surfaceContainerHigh,
                border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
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
                            .clickable { isShared = false }
                            .testTag("toggle_personal_expense"),
                        shape = CircleShape,
                        color = if (!isShared) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Personal Expense",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (!isShared) Color.White else tokens.mutedText,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1.1f)
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable { isShared = true }
                            .testTag("toggle_shared_expense"),
                        shape = CircleShape,
                        color = if (isShared) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Group,
                                contentDescription = null,
                                tint = if (isShared) Color.White else tokens.mutedText,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Flat Shared Expense",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isShared) Color.White else tokens.mutedText,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Amount Entry Hero Card
        item {
            val heroOrbColor = MaterialTheme.colorScheme.primary.copy(alpha = if (tokens.isDark) 0.12f else 0.06f)
            SplitTreatCard(cornerRadius = 18.dp, contentPadding = PaddingValues(0.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            drawCircle(
                                color = heroOrbColor,
                                radius = 64.dp.toPx(),
                                center = Offset(size.width - 12.dp.toPx(), 12.dp.toPx()),
                            )
                        }
                        .padding(18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "TOTAL BILL AMOUNT",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.mutedText,
                            fontWeight = FontWeight.Bold,
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = "₹",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = formattedTotal,
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.testTag("amount_display_text"),
                            )
                            Spacer(Modifier.width(5.dp))
                            Box(
                                modifier = Modifier
                                    .width(2.5.dp)
                                    .height(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = cursorAlpha)),
                            )
                        }

                        // Quick Add Helper Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            listOf(100, 500, 1000, 2000).forEach { increment ->
                                val label = "+${formatRupees(increment)}"
                                Surface(
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            currentTotal = (currentTotal + increment).coerceAtMost(999999)
                                        }
                                        .testTag("quick_add_$increment"),
                                    shape = CircleShape,
                                    color = tokens.surfaceContainer,
                                    border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Expense Details Card
        item {
            SplitTreatCard(cornerRadius = 18.dp, contentPadding = PaddingValues(18.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "What was this for?",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.mutedText,
                        )
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            placeholder = {
                                Text("e.g. Zepto groceries, ACT Wi-Fi, Swiggy dinner")
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.ReceiptLong,
                                    contentDescription = null,
                                    tint = tokens.mutedText,
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = if (tokens.isDark) tokens.surfaceContainer else tokens.surfaceContainerLow,
                                unfocusedContainerColor = if (tokens.isDark) tokens.surfaceContainer else tokens.surfaceContainerLow,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = if (tokens.isDark) tokens.cardBorder else Color.Transparent,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("expense_description_input"),
                        )
                    }

                    // Select Category Scrollable Chips
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "SELECT CATEGORY",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.mutedText,
                            )
                            Text(
                                text = "View all",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ExpenseCategory.entries.forEach { cat ->
                                val isSelected = selectedCategory == cat
                                Surface(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { selectedCategory = cat }
                                        .testTag("category_chip_${cat.id}"),
                                    shape = CircleShape,
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else tokens.surfaceContainer,
                                    border = if (!isSelected && tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(cat.emoji, fontSize = 14.sp)
                                        Text(
                                            text = cat.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = tokens.cardBorder.copy(alpha = 0.4f))

                    // Repeat Monthly Row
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
                                modifier = Modifier.size(34.dp),
                                shape = CircleShape,
                                color = tokens.surfaceContainer,
                                border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Update,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "Repeat Monthly",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    text = "Recurring household bill",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.mutedText,
                                )
                            }
                        }
                        Switch(
                            checked = repeatMonthly,
                            onCheckedChange = { repeatMonthly = it },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                                checkedThumbColor = Color.White,
                            ),
                            modifier = Modifier.testTag("repeat_monthly_switch"),
                        )
                    }
                }
            }
        }

        // Split Equally Card (shown for Flat Shared Expense)
        item {
            AnimatedVisibility(visible = isShared) {
                SplitTreatCard(cornerRadius = 18.dp, contentPadding = PaddingValues(18.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Split Equally",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${uiState.flatName} • ${uiState.flatmates.size} Active roommates",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.mutedText,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "+ Add",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { showInviteSheet = true }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                        .testTag("quick_add_invite_person_btn"),
                                )
                                Text(
                                    text = "Select All",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            selectedMembers = uiState.flatmates.map { it.id }.toSet()
                                        }
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            uiState.flatmates.forEach { mate ->
                                val isIncluded = mate.id in selectedMembers
                                SelectableMemberCard(
                                    mate = mate,
                                    isSelected = isIncluded,
                                    shareAmount = if (isIncluded) perPersonShare else 0,
                                    onClick = {
                                        selectedMembers = if (isIncluded) {
                                            selectedMembers - mate.id
                                        } else {
                                            selectedMembers + mate.id
                                        }
                                    },
                                    modifier = Modifier.width(84.dp),
                                )
                            }

                            // Inline Add Person Card
                            Surface(
                                modifier = Modifier
                                    .width(84.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { showInviteSheet = true }
                                    .testTag("quick_add_member_invite_card"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (tokens.isDark) tokens.surfaceContainer else tokens.surfaceContainerLow,
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                ),
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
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
                                        text = "Add New",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = "Link/Contact",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (tokens.isDark) Color(0xFF0C1322) else tokens.surfaceContainer,
                            border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = if (activeCount > 0) {
                                        "Splitting among $activeCount flatmates (${formatRupees(perPersonShare)} per person)."
                                    } else {
                                        "Please select flatmates to share the bill."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.mutedText,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Numeric Quick Keypad Module
        item {
            SplitTreatCard(cornerRadius = 18.dp, contentPadding = PaddingValues(12.dp)) {
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("00", "0", "DEL"),
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            row.forEach { key ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            currentTotal = when (key) {
                                                "DEL" -> {
                                                    val s = currentTotal.toString()
                                                    if (s.length > 1) s.dropLast(1).toIntOrNull() ?: 0 else 0
                                                }
                                                else -> {
                                                    val s = (if (currentTotal == 0) "" else currentTotal.toString()) + key
                                                    s.take(6).toIntOrNull() ?: currentTotal
                                                }
                                            }
                                        }
                                        .testTag("keypad_$key"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (tokens.isDark) tokens.surfaceContainer else Color.Transparent,
                                    border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder.copy(alpha = 0.6f)) else null,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (key == "DEL") {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                                contentDescription = "Backspace",
                                                tint = tokens.mutedText,
                                                modifier = Modifier.size(21.dp),
                                            )
                                        } else {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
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

        // Primary Sticky Bottom CTA Action
        item {
            val canSubmit = currentTotal > 0 && (!isShared || activeCount > 0)
            val ctaLabel = when {
                currentTotal <= 0 -> "Enter bill amount"
                isShared && activeCount == 0 -> "Select at least 1 person"
                isShared -> "Add Expense & Notify (${formatRupees(perPersonShare)} each)"
                else -> "Add Personal Expense (${formatRupees(currentTotal)})"
            }

            Button(
                onClick = {
                    onSubmitExpense(
                        description,
                        currentTotal,
                        isShared,
                        selectedCategory,
                        repeatMonthly,
                        selectedMembers,
                    )
                },
                enabled = canSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = CircleShape,
                        spotColor = MaterialTheme.colorScheme.primaryContainer,
                    )
                    .testTag("submit_expense_btn"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 22.dp),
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
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = ctaLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }

    if (showInviteSheet) {
        AddFlatmateSheet(
            flatName = uiState.flatName,
            inviteCode = uiState.flatInviteCode,
            inviteLink = uiState.flatInviteLink,
            onAddFlatmate = { fullName, phone, source ->
                val newId = onAddFlatmate(fullName, phone, source)
                if (newId != null) {
                    selectedMembers = selectedMembers + newId
                }
            },
            onShowToast = onShowToast,
            onDismiss = { showInviteSheet = false },
        )
    }
}

@Composable
private fun SelectableMemberCard(
    mate: Flatmate,
    isSelected: Boolean,
    shareAmount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = SplitTreatThemeTokens.colors
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("member_select_${mate.id}"),
        shape = RoundedCornerShape(14.dp),
        color = if (tokens.isDark) tokens.surfaceContainer else tokens.surfaceContainerLow,
        border = if (tokens.isDark) {
            BorderStroke(
                1.dp,
                if (isSelected) MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f) else tokens.cardBorder,
            )
        } else null,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                AvatarImage(
                    url = mate.avatarUrl,
                    fallbackInitial = mate.name,
                    contentDescription = mate.fullName,
                    size = 46.dp,
                    modifier = Modifier
                        .alpha(if (isSelected) 1f else 0.35f)
                        .then(
                            if (isSelected && tokens.isDark) {
                                Modifier.border(2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f), CircleShape)
                            } else {
                                Modifier
                            }
                        ),
                )
                Box(
                    modifier = Modifier
                        .offset(x = 2.dp, y = 2.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isSelected) Icons.Filled.Check else Icons.Filled.Remove,
                        contentDescription = null,
                        tint = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.surface,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
            Text(
                text = mate.name,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = formatRupees(shareAmount),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.alpha(if (isSelected) 1f else 0.35f),
            )
        }
    }
}
