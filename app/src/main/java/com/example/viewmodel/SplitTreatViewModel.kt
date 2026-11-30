package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SplitTreatInitialData
import com.example.data.formatRupees
import com.example.model.AppNotification
import com.example.model.ApprovalStatus
import com.example.model.BudgetHealthItem
import com.example.model.DonutSlice
import com.example.model.ExpenseCategory
import com.example.model.Flatmate
import com.example.model.InsightsFilter
import com.example.model.InsightsViewTab
import com.example.model.MonthlyTrendPoint
import com.example.model.PartyConfirmation
import com.example.model.PartyHistoryItem
import com.example.model.PartyTreatOption
import com.example.model.PaymentHistoryRecord
import com.example.model.PendingApproval
import com.example.model.RecurringBill
import com.example.model.SettlementItem
import com.example.model.SharedBill
import com.example.model.ThemeMode
import com.example.model.TransactionItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val Context.splitTreatPrefs by preferencesDataStore(name = "splittreat_prefs")
private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")

data class SplitTreatUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val selectedMonth: String = "Nov 2026",
    val personalSpend: Int = 18200,
    val flatShareSpend: Int = 6480,
    val monthlyBudgetCap: Int = 30000,
    val donutSlices: List<DonutSlice> = SplitTreatInitialData.initialDonutSlices,
    val selectedDonutId: String? = null,
    val transactions: List<TransactionItem> = SplitTreatInitialData.initialTransactions,
    val showAllTransactions: Boolean = false,
    val treatBannerClaimed: Boolean = false,
    val flatName: String = "Flat 402B",
    val flatInviteCode: String = "FLAT-402B-79",
    val flatInviteLink: String = "https://splittreat.app/join/FLAT-402B-79",
    val flatmates: List<Flatmate> = SplitTreatInitialData.flatmates,
    val netFlatStanding: Int = 1850,
    val pendingApproval: PendingApproval = SplitTreatInitialData.initialPendingApproval,
    val sharedBills: List<SharedBill> = SplitTreatInitialData.initialSharedBills,
    val showAllSharedBills: Boolean = false,
    val settlements: List<SettlementItem> = SplitTreatInitialData.initialSettlements,
    val recurringBills: List<RecurringBill> = SplitTreatInitialData.initialRecurringBills,
    val treatOptions: List<PartyTreatOption> = SplitTreatInitialData.treatOptions,
    val selectedTreatId: String = "chai",
    val cheekyNote: String = "Samosas waiting on the dining table guys!",
    val attachedPhotoUri: String? = null,
    val partyConfirmation: PartyConfirmation = SplitTreatInitialData.initialPartyConfirmation,
    val partyHistory: List<PartyHistoryItem> = SplitTreatInitialData.initialPartyHistory,
    val insightsFilter: InsightsFilter = InsightsFilter.ALL,
    val selectedInsightsTab: InsightsViewTab = InsightsViewTab.TRENDS,
    val monthlyTrends: List<MonthlyTrendPoint> = SplitTreatInitialData.monthlyTrends,
    val budgetHealth: List<BudgetHealthItem> = SplitTreatInitialData.initialBudgetHealth,
    val paymentHistory: List<PaymentHistoryRecord> = SplitTreatInitialData.initialPaymentHistory,
    val treatRewardFund: Int = 3450,
    val notifications: List<AppNotification> = SplitTreatInitialData.initialNotifications,
    val toastMessage: String? = null,
    val userIsMarkedForParty: Boolean = true,
) {
    val totalMonthlySpend: Int get() = personalSpend + flatShareSpend
    val budgetRemaining: Int get() = (monthlyBudgetCap - totalMonthlySpend).coerceAtLeast(0)
    val budgetPercent: Int get() = ((totalMonthlySpend * 100f) / monthlyBudgetCap.coerceAtLeast(1)).toInt()
    val unreadNotificationCount: Int get() = notifications.count { it.isUnread }
}

class SplitTreatViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(SplitTreatUiState())
    val uiState: StateFlow<SplitTreatUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getApplication<Application>().splitTreatPrefs.data.collect { prefs ->
                val saved = prefs[KEY_THEME_MODE]
                val mode = ThemeMode.entries.find { it.name == saved } ?: ThemeMode.SYSTEM
                _uiState.update { it.copy(themeMode = mode) }
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
        viewModelScope.launch {
            getApplication<Application>().splitTreatPrefs.edit { prefs ->
                prefs[KEY_THEME_MODE] = mode.name
            }
        }
    }

    fun cycleMonthHome() {
        val cycle = listOf("Nov 2026", "Dec 2026", "Oct 2026")
        _uiState.update { state ->
            val nextIdx = (cycle.indexOf(state.selectedMonth) + 1) % cycle.size
            val nextMonth = cycle[nextIdx]
            when (nextMonth) {
                "Oct 2026" -> state.copy(
                    selectedMonth = nextMonth,
                    personalSpend = 19400,
                    flatShareSpend = 6800,
                )
                "Dec 2026" -> state.copy(
                    selectedMonth = nextMonth,
                    personalSpend = 4120,
                    flatShareSpend = 2100,
                )
                else -> state.copy(
                    selectedMonth = "Nov 2026",
                    personalSpend = 18200,
                    flatShareSpend = 6480,
                )
            }
        }
    }

    fun stepInsightsMonth(forward: Boolean) {
        val months = SplitTreatInitialData.months
        _uiState.update { state ->
            val currentIdx = months.indexOf(state.selectedMonth).let { if (it == -1) 2 else it }
            val nextIdx = if (forward) (currentIdx + 1).coerceAtMost(months.lastIndex)
            else (currentIdx - 1).coerceAtLeast(0)
            state.copy(selectedMonth = months[nextIdx])
        }
    }

    fun selectDonutSlice(id: String) {
        _uiState.update { state ->
            state.copy(selectedDonutId = if (state.selectedDonutId == id) null else id)
        }
    }

    fun toggleShowAllTransactions() {
        _uiState.update { it.copy(showAllTransactions = !it.showAllTransactions) }
    }

    fun toggleShowAllSharedBills() {
        _uiState.update { it.copy(showAllSharedBills = !it.showAllSharedBills) }
    }

    fun claimWeekendTreat() {
        _uiState.update {
            it.copy(
                treatBannerClaimed = true,
                toastMessage = "Claimed! Tanmay got a chai & samosa reminder ☕",
            )
        }
    }

    fun nudgeVikram() {
        _uiState.update {
            it.copy(toastMessage = "Nudge sent to Vikram! He now owes weekend biryani 🍗")
        }
    }

    fun approvePendingExpense() {
        _uiState.update { state ->
            val pending = state.pendingApproval
            if (pending.status != ApprovalStatus.PENDING) return@update state
            val newBill = SharedBill(
                id = "bill_${System.currentTimeMillis()}",
                title = pending.title,
                paidByText = "Paid by ${pending.addedBy} • Split ${formatRupees(pending.yourShare)} each",
                totalAmount = pending.totalAmount,
                statusText = "Approved",
                badgeText = "Just now",
                isSettled = false,
                isAutoSplit = true,
                iconKey = "grocery",
            )
            val updatedHealth = state.budgetHealth.map { item ->
                if (item.id == "food_groceries") item.copy(spent = item.spent + pending.yourShare) else item
            }
            state.copy(
                pendingApproval = pending.copy(status = ApprovalStatus.APPROVED),
                flatShareSpend = state.flatShareSpend + pending.yourShare,
                sharedBills = listOf(newBill) + state.sharedBills,
                budgetHealth = updatedHealth,
                toastMessage = "Approved! ${formatRupees(pending.yourShare)} added to your flat share.",
            )
        }
    }

    fun rejectPendingExpense(reason: String) {
        _uiState.update { state ->
            val pending = state.pendingApproval
            val updatedFlatmates = state.flatmates.map { mate ->
                if (mate.id == "rohan") {
                    mate.copy(
                        isInPartyJail = true,
                        rejectionsCount = mate.rejectionsCount + 1,
                    )
                } else {
                    mate
                }
            }
            state.copy(
                pendingApproval = pending.copy(
                    status = ApprovalStatus.REJECTED,
                    rejectionReason = reason,
                ),
                flatmates = updatedFlatmates,
                userIsMarkedForParty = true,
                toastMessage = "Welcome to Party Jail! Reason logged: $reason 🎉",
            )
        }
    }

    fun addExpense(
        title: String,
        amount: Int,
        isShared: Boolean,
        category: ExpenseCategory,
        isRecurring: Boolean,
        selectedMemberIds: Set<String>,
    ) {
        if (amount <= 0) {
            showToast("Enter an amount greater than ₹0")
            return
        }
        val cleanTitle = title.trim().ifEmpty { "${category.label} Expense" }
        _uiState.update { state ->
            val count = selectedMemberIds.size.coerceAtLeast(1)
            val perPerson = if (isShared) (amount / count) else amount
            val includesYou = "rohan" in selectedMemberIds
            val yourPortion = if (isShared) (if (includesYou) perPerson else 0) else amount

            val newTx = TransactionItem(
                id = "tx_${System.currentTimeMillis()}",
                title = cleanTitle,
                timestampLabel = "Just now",
                amount = yourPortion.coerceAtLeast(perPerson),
                isShared = isShared,
                tagLabel = if (isShared) "${state.flatName} Share" else "Personal",
                category = category,
                month = state.selectedMonth,
            )

            val updatedBills = if (isShared) {
                val newBill = SharedBill(
                    id = "bill_${System.currentTimeMillis()}",
                    title = cleanTitle,
                    paidByText = "Paid by Rohan • Split ${formatRupees(perPerson)} each",
                    totalAmount = amount,
                    statusText = if (isRecurring) "Recurring" else "Active",
                    badgeText = if (isRecurring) "Monthly" else "Split $count ways",
                    isAutoSplit = isRecurring,
                    iconKey = when (category) {
                        ExpenseCategory.RENT_FLAT -> "roofing"
                        ExpenseCategory.UTILITIES -> "bolt"
                        ExpenseCategory.GROCERIES -> "grocery"
                        else -> "receipt"
                    },
                )
                listOf(newBill) + state.sharedBills
            } else {
                state.sharedBills
            }

            val updatedRecurring = if (isRecurring) {
                val rec = RecurringBill(
                    id = "rec_${System.currentTimeMillis()}",
                    title = cleanTitle,
                    scheduleText = "Monthly • ${formatRupees(perPerson)}/person",
                    totalAmount = amount,
                    frequencyLabel = "Monthly",
                    isAuto = true,
                    iconKey = "home",
                )
                listOf(rec) + state.recurringBills
            } else {
                state.recurringBills
            }

            val targetHealthId = when (category) {
                ExpenseCategory.GROCERIES, ExpenseCategory.FOOD_DINING -> "food_groceries"
                ExpenseCategory.RENT_FLAT, ExpenseCategory.UTILITIES -> "rent_maint"
                ExpenseCategory.COMMUTE -> "commute_transit"
                ExpenseCategory.SHOPPING, ExpenseCategory.PARTY_FUN -> "shopping_parties"
            }
            val addedToPersonalOrShare = if (isShared) yourPortion else amount
            val updatedHealth = state.budgetHealth.map { item ->
                if (item.id == targetHealthId) item.copy(spent = item.spent + addedToPersonalOrShare) else item
            }

            state.copy(
                personalSpend = if (!isShared) state.personalSpend + amount else state.personalSpend,
                flatShareSpend = if (isShared) state.flatShareSpend + yourPortion else state.flatShareSpend,
                transactions = listOf(newTx) + state.transactions,
                sharedBills = updatedBills,
                recurringBills = updatedRecurring,
                budgetHealth = updatedHealth,
                netFlatStanding = if (isShared) state.netFlatStanding + (amount - yourPortion) else state.netFlatStanding,
                toastMessage = if (isShared) {
                    "Added $cleanTitle (${formatRupees(perPerson)} each) & notified flat!"
                } else {
                    "Added personal expense: $cleanTitle (${formatRupees(amount)})"
                },
            )
        }
    }

    fun settleUpItem(settlementId: String, methodLabel: String) {
        _uiState.update { state ->
            val target = state.settlements.find { it.id == settlementId } ?: return@update state
            if (target.isSettled) return@update state
            val updated = state.settlements.map { item ->
                if (item.id == settlementId) {
                    item.copy(isSettled = true, settledMethod = methodLabel)
                } else {
                    item
                }
            }
            val updatedPaymentHistory = if (target.isYouOwe) {
                val priyaMate = state.flatmates.find { it.id == "priya" }
                val newPayment = PaymentHistoryRecord(
                    id = "pay_${System.currentTimeMillis()}",
                    recipientId = priyaMate?.id ?: "priya",
                    recipientName = priyaMate?.fullName ?: "Priya Sharma",
                    recipientAvatarUrl = priyaMate?.avatarUrl ?: target.avatarUrl,
                    title = target.description,
                    amount = target.amount,
                    dateLabel = "Just now",
                    method = methodLabel,
                )
                listOf(newPayment) + state.paymentHistory
            } else {
                state.paymentHistory
            }
            val msg = if (target.isYouOwe) {
                "Paid ${formatRupees(target.amount)} to Priya via $methodLabel!"
            } else {
                "Settlement reminder sent via $methodLabel!"
            }
            state.copy(
                settlements = updated,
                paymentHistory = updatedPaymentHistory,
                toastMessage = msg,
            )
        }
    }

    fun addRecurringBill(title: String, totalAmount: Int, dueDay: String) {
        if (title.isBlank() || totalAmount <= 0) return
        _uiState.update { state ->
            val perPerson = totalAmount / 4
            val newRec = RecurringBill(
                id = "rec_${System.currentTimeMillis()}",
                title = title.trim(),
                scheduleText = "Due $dueDay • ${formatRupees(perPerson)}/person",
                totalAmount = totalAmount,
                frequencyLabel = "Monthly",
                isAuto = true,
                iconKey = "wifi",
            )
            state.copy(
                recurringBills = state.recurringBills + newRec,
                toastMessage = "Added recurring bill: ${title.trim()}",
            )
        }
    }

    fun setInsightsFilter(filter: InsightsFilter) {
        _uiState.update { it.copy(insightsFilter = filter) }
    }

    fun setInsightsTab(tab: InsightsViewTab) {
        _uiState.update { it.copy(selectedInsightsTab = tab) }
    }

    fun recordDirectPayment(
        recipientId: String,
        recipientName: String,
        recipientAvatarUrl: String,
        title: String,
        amount: Int,
        method: String,
    ) {
        if (recipientName.isBlank() || amount <= 0) return
        val cleanName = recipientName.trim()
        val cleanTitle = title.trim().ifEmpty { "Direct Payment" }
        _uiState.update { state ->
            val record = PaymentHistoryRecord(
                id = "pay_${System.currentTimeMillis()}",
                recipientId = recipientId,
                recipientName = cleanName,
                recipientAvatarUrl = recipientAvatarUrl,
                title = cleanTitle,
                amount = amount,
                dateLabel = "Just now",
                method = method,
            )
            state.copy(
                paymentHistory = listOf(record) + state.paymentHistory,
                toastMessage = "Logged ${formatRupees(amount)} paid to $cleanName ($method)",
            )
        }
    }

    fun updateBudgetCaps(updatedCaps: Map<String, Int>) {
        _uiState.update { state ->
            val newHealth = state.budgetHealth.map { item ->
                val cap = updatedCaps[item.id] ?: item.cap
                item.copy(cap = cap.coerceAtLeast(500))
            }
            state.copy(
                budgetHealth = newHealth,
                monthlyBudgetCap = newHealth.sumOf { it.cap },
                toastMessage = "Category budget caps updated!",
            )
        }
    }

    fun selectTreat(treatId: String) {
        _uiState.update { it.copy(selectedTreatId = treatId) }
    }

    fun updateCheekyNote(note: String) {
        _uiState.update { it.copy(cheekyNote = note) }
    }

    fun setAttachedPhoto(uri: String?) {
        _uiState.update {
            it.copy(
                attachedPhotoUri = uri,
                toastMessage = if (uri != null) "Party proof photo attached! 📸" else null,
            )
        }
    }

    fun sendPartyDeliveredRequest() {
        _uiState.update { state ->
            val treat = state.treatOptions.find { it.id == state.selectedTreatId } ?: state.treatOptions.first()
            val newHistory = PartyHistoryItem(
                id = "hist_${System.currentTimeMillis()}",
                emoji = treat.emoji,
                title = "${treat.title} — ${state.cheekyNote.ifBlank { "Treat time!" }}",
                hostName = "Hosted by Rohan Verma",
                dateLabel = "Just now",
                amountLabel = formatRupees(treat.price),
                statusLabel = "Broadcasted",
            )
            val updatedMates = state.flatmates.map { mate ->
                if (mate.id == "rohan") {
                    mate.copy(
                        isInPartyJail = false,
                        partiesHosted = mate.partiesHosted + 1,
                    )
                } else {
                    mate
                }
            }
            state.copy(
                userIsMarkedForParty = false,
                flatmates = updatedMates,
                partyHistory = listOf(newHistory) + state.partyHistory,
                toastMessage = "Broadcasted '${treat.title}' to ${state.flatName}! ✨",
            )
        }
    }

    fun confirmVikramParty() {
        _uiState.update { state ->
            val conf = state.partyConfirmation
            if (conf.isConfirmedByUser) return@update state
            val updatedMates = state.flatmates.map { mate ->
                if (mate.id == "vikram") {
                    mate.copy(
                        isInPartyJail = false,
                        partiesHosted = mate.partiesHosted + 1,
                    )
                } else {
                    mate
                }
            }
            state.copy(
                partyConfirmation = conf.copy(
                    confirmedCount = conf.totalRequired,
                    approversSummary = "Priya, Rohan & You approved",
                    isConfirmedByUser = true,
                ),
                flatmates = updatedMates,
                toastMessage = "Party Settled & Vikram Unlocked! 🎉",
            )
        }
    }

    fun addFlatmate(
        fullName: String,
        phoneNumber: String? = null,
        sourceLabel: String = "Manual",
    ): String? {
        val cleanFull = fullName.trim()
        if (cleanFull.isEmpty()) {
            showToast("Enter a name to add to ${uiState.value.flatName}")
            return null
        }
        val cleanPhone = phoneNumber?.trim()?.takeIf { it.isNotEmpty() }
        val existing = _uiState.value.flatmates.find { mate ->
            mate.fullName.equals(cleanFull, ignoreCase = true) ||
                (cleanPhone != null && mate.phoneNumber == cleanPhone)
        }
        if (existing != null) {
            showToast("${existing.fullName} is already in ${_uiState.value.flatName}")
            return existing.id
        }

        val firstName = cleanFull.substringBefore(" ").take(12)
        val newId = "mate_${System.currentTimeMillis()}"
        val newMate = Flatmate(
            id = newId,
            name = firstName,
            fullName = cleanFull,
            avatarUrl = "",
            netAmount = 0,
            badgeTitle = if (sourceLabel == "Contacts") "From Contacts" else "Invited",
            phoneNumber = cleanPhone,
        )
        _uiState.update { state ->
            val newNotification = AppNotification(
                id = "notif_${System.currentTimeMillis()}",
                title = "$cleanFull joined ${state.flatName}",
                body = "Added via $sourceLabel. You can now split flat bills together.",
                timeAgo = "Just now",
            )
            state.copy(
                flatmates = state.flatmates + newMate,
                notifications = listOf(newNotification) + state.notifications,
                toastMessage = "Added $cleanFull to ${state.flatName}!",
            )
        }
        return newId
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(isUnread = false) })
        }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun dismissToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}
