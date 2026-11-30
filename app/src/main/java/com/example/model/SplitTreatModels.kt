package com.example.model

enum class ThemeMode(val label: String) {
    SYSTEM("Auto"),
    LIGHT("Light"),
    DARK("Dark"),
}

enum class ExpenseCategory(
    val id: String,
    val label: String,
    val emoji: String,
) {
    GROCERIES("groceries", "Groceries", "🛒"),
    FOOD_DINING("food", "Food & Dining", "🍕"),
    RENT_FLAT("rent", "Rent & Flat", "🏠"),
    UTILITIES("utilities", "Utilities", "💡"),
    COMMUTE("commute", "Commute", "🚕"),
    SHOPPING("shopping", "Shopping", "🛍️"),
    PARTY_FUN("party", "Party & Fun", "🎉"),
}

data class DonutSlice(
    val id: String,
    val label: String,
    val percentage: Int,
    val amount: Int,
)

data class TransactionItem(
    val id: String,
    val title: String,
    val timestampLabel: String,
    val amount: Int,
    val isShared: Boolean,
    val tagLabel: String,
    val category: ExpenseCategory,
    val month: String = "Nov 2026",
)

data class Flatmate(
    val id: String,
    val name: String,
    val fullName: String,
    val avatarUrl: String,
    val netAmount: Int,
    val isOwner: Boolean = false,
    val isInPartyJail: Boolean = false,
    val partiesHosted: Int = 0,
    val rejectionsCount: Int = 0,
    val badgeTitle: String = "",
    val phoneNumber: String? = null,
)

enum class ApprovalStatus {
    PENDING,
    APPROVED,
    REJECTED,
}

data class PendingApproval(
    val id: String,
    val title: String,
    val description: String,
    val totalAmount: Int,
    val yourShare: Int,
    val addedBy: String,
    val splitCount: Int,
    val status: ApprovalStatus = ApprovalStatus.PENDING,
    val rejectionReason: String? = null,
)

data class SharedBill(
    val id: String,
    val title: String,
    val paidByText: String,
    val totalAmount: Int,
    val statusText: String,
    val badgeText: String? = null,
    val isSettled: Boolean = false,
    val isAutoSplit: Boolean = false,
    val iconKey: String,
)

data class SettlementItem(
    val id: String,
    val personName: String,
    val avatarUrl: String,
    val description: String,
    val amount: Int,
    val isYouOwe: Boolean,
    val isSettled: Boolean = false,
    val settledMethod: String? = null,
)

data class RecurringBill(
    val id: String,
    val title: String,
    val scheduleText: String,
    val totalAmount: Int,
    val frequencyLabel: String,
    val isAuto: Boolean,
    val iconKey: String,
)

data class PartyTreatOption(
    val id: String,
    val emoji: String,
    val title: String,
    val subtitle: String,
    val price: Int,
)

data class PartyConfirmation(
    val id: String,
    val hostName: String,
    val treatName: String,
    val quote: String,
    val photoUrl: String,
    val photoCaption: String,
    val priceLabel: String,
    val timeAgo: String,
    val confirmedCount: Int,
    val totalRequired: Int,
    val approversSummary: String,
    val isConfirmedByUser: Boolean = false,
)

data class PartyHistoryItem(
    val id: String,
    val emoji: String,
    val title: String,
    val hostName: String,
    val dateLabel: String,
    val amountLabel: String,
    val statusLabel: String,
)

data class MonthlyTrendPoint(
    val monthShort: String,
    val labelK: String,
    val fraction: Float,
    val isCurrent: Boolean = false,
)

data class BudgetHealthItem(
    val id: String,
    val title: String,
    val spent: Int,
    val cap: Int,
    val iconKey: String,
)

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val timeAgo: String,
    val isUnread: Boolean = true,
)

enum class InsightsFilter(val label: String) {
    ALL("All Spend"),
    PERSONAL("Personal Only"),
    FLAT_SHARE("Flat Share"),
}

enum class InsightsViewTab(val label: String) {
    TRENDS("Trends"),
    PIE_CHART("Pie Chart"),
    PAID_HISTORY("Paid History"),
}

data class CategoryPieSlice(
    val id: String,
    val label: String,
    val emoji: String,
    val amount: Int,
    val percentage: Int,
)

data class PaymentHistoryRecord(
    val id: String,
    val recipientId: String,
    val recipientName: String,
    val recipientAvatarUrl: String,
    val title: String,
    val amount: Int,
    val dateLabel: String,
    val method: String,
)
