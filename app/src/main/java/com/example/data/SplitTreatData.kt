package com.example.data

import com.example.model.AppNotification
import com.example.model.BudgetHealthItem
import com.example.model.DonutSlice
import com.example.model.ExpenseCategory
import com.example.model.Flatmate
import com.example.model.MonthlyTrendPoint
import com.example.model.PartyConfirmation
import com.example.model.PartyHistoryItem
import com.example.model.PartyTreatOption
import com.example.model.PaymentHistoryRecord
import com.example.model.PendingApproval
import com.example.model.RecurringBill
import com.example.model.SettlementItem
import com.example.model.SharedBill
import com.example.model.TransactionItem
import java.text.NumberFormat
import java.util.Locale

object SplitTreatUrls {
    const val LOGO =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuAY9Savg_7te_Ocg-ZARENajd2_N3HJuFf99zs6VnLISF5HGTnse8kBJ3DC5dN7hRKt6Tqb86gi4TlaicGNlis6WwwZTDPhc6XAW8gzv6ySZ56F4mzcEAjvN0gnwp2ABn-7y2Fnt9qQ97ih3QfZnIP4Rszmgv5ICJJkngBtLYLsvAa9eGD97R-G1ykZztIoEnvDzDvqNilmsPa2ATStr-mQn1wwYh_jOONhRXGYQY4N"
    const val PROFILE_ROHAN =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuDP5C_-IEEIxPFSekexJ-rm-ykYaNjlB8kzJOSeXZmKnHgFJya9nstL0UglrlLlBPNNw6tN2sEL000E9cQoYo2f2ULfmBN6OmznEXccjMFoyimsw1BN0zSw3NyMfwbtgvB5IlaH_nHinucRMxTNA8u4zTMrP5UhwcpP4xkh2qxFhFbLHFZv2Qbg8rR8YF9FeY5vSLGVKWE63bdjcrjha-tSwKc0y8BrOZrY7i-9UW5u"
    const val AVATAR_ROHAN =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuBzALhGU9O2Jp6cg2lBo8auSveR7JfqwcHBYAqdtCQ9S1OR6aj6MwRXbEWkRfo5nJd2NkBtjg-PaNAw2zkEH2oKZgW-Mdsgnuf_cZANr64FyTjUlu36I5Fz_2uCwueaDQWiP3JcyZEDmBUvh1T-ZSNI2xpN-5CQVXotcuR9gtgW9B25KXaOOiFvx2OuEexezvWIPzVZ4oIoho4xJzET0nqVBm1ARs0lZCNyzUQnPJKx"
    const val AVATAR_PRIYA =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuAYXSwiCPceN8B19fNBJhsq4aKUHwI_gjoWcs-FGpa4iWESKnx-M9pw_zhC3L8dN90UxeBYe6dleRxmyTA3DubU6vetLwZaWE6VyxWruz-ZuCUUOJUJ5ubA1Nq3Oy0PxTaQ6Q__dA1FArpmxci2Hw6-SGmLBcXnG6xbI_Vt5NK680yhyJ3h1SsUHoD9jKtM-nlnUij56OEQ_XDHExC9MwfCJD-gtMHGsxwwSSmsUDsU"
    const val AVATAR_VIKRAM =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuBsuojHu3TTQg-7Ioavs6am3uE9Wmyu59eT7irV4icwEUkFHBXZRpdM6OfPbia-eliJ0tRn_P0U_lPlEpW-IJ_T2BY1hhR16ZGEDUrFr-dTgzKHmpF5ik7lHs0PslLaKEzmB3qtN-ocqJI44XD_AZhv-Ta3oGsgjoovy9LkfHGeKlkuDdAXsEJlVRHEbhtccMZGj8lkNVMU6QwBb6aGyn3iaH9FIUPPBVRCy1Lenxb8"
    const val AVATAR_ANANYA =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuDLMivn1XAk4YBAYg_G57DQJUot_U43ltdJIfdquabaJ5yXDJXR9eLUSMk56iXFbQ6lesNMQ-pLldU5cgoPizPOBl8503Aupxs54q0ikgXPTu3MuJwsmyvw8mtV0zUdjYWKjIS_SWWLTRmXth2uM0sLxwml8yc5d6RzrtfC6yNwnBcxvLGdGKiW6g6dSoxFGWo4r-PoEE8KgoH8xOeGa-bHz8rnq8p19NwMie7ypaBe"
    const val AVATAR_VIKRAM_PARTY_SHAME =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuAAqYbSece-LkCpddEZreT76099BV1wix8gb-JyXdYMiIjhus4g9Kh_H10gE0fX1vqGu4VrKhh5sGZIMy99fiAb_-IC9jB4uukWNNUmCJrcRzFs27LV8phhyFj9jVLzrxcA5Fw4_zAdPr-bY_FT79mhpk3FuQeMxp5RWDFZjFMyHf68yRnQJUKiMOuugQkM-zwLweXUc1NQLT5avua0dNV725uZ9TK9WN70UzgGrG73"
    const val PARTY_CHAI_SAMOSA_PHOTO =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuAzHzIX09ZSDu96GdXp56VEw_0RrLC5xQZKmImxUsPv1pFCYpQ0PewgY3MuzIpB-E9dfCx9YcsLUkxTbeRmc3yLpBRM2BA2HsY4iAS0QDa5HSXhl3SHIEeYGFMTqaPIL2QtUx9ES0ipbOmP7aqUOICtbrikDIoEgPX5rKZybnfmaOlucvKwjlxyApuQXhTlzOOg-i3uxANo2RgS7bs_ShKiZ7_Ny3zU9vN930FpVgDR"
    const val AVATAR_PRIYA_SETTLE =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuBuTHu-wixRGJbHTAGbMo_Nnxfl9U5xfsxQeJ8KTphI-WLnxl_OD6ZFpTGDNTpLKeErz5yPcG5ld4ngC2aSNi4wTzXpvLm5ihrQ7Afn8WbyuYB8wCJY_SW5aNXFFwGoAtwY2mr8c13JxRpdggKpZ5cWYXV81YiDX0C7DVhwl0yKUyzZBT0TRzMbMG4jc8BDjMNRXaz6i7ApqwYuqoYuxunFpBlH-_TbZIpaiXogo78l"
    const val AVATAR_ANANYA_SETTLE =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuDvkUyjZv3-lbyAvgPdNhrH4-IDygJ3kouHjrlaRyxhA9annazoiWguWTpNt8Rj3c2qe68u_T5oHhlGtlSNebTuJKdNMvQEZFLQoXnUI3ATFl1rf91fS7kkhpUK6xCM4DkM7p2WvtBZf4uhkKifkr_ZhOFPcxX4RJEaOhStW99Tq9o7n8HwHUkqVZdOesq-zSAPA-gvJKf1yAj-qxmUMCAVwRyc_MtiXIWrbVqZffIR"
    const val AVATAR_REJECT_PREVIEW =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuBbznbSVlAKw3Uu5Z8s_fn6eKXocLvB80X925TiSQ3faKQSD0ongZmoqkot6vmJtuS-Oq7BOb3iVU_nQwkkLWWn2EftY3CtWVNqqnLPMunvuhEpCOokvdgfqWlmoANlA8mCkWCdSeVNEIRt6ZMcV8vn6qCHO50tMUu14nooQOMcjXUg0Ga8yc9XxDP6SSnZrsqHPOCPoP9oGXnZnSZbE3rnzpKBb5-MCCb0N5WekbMd"
}

fun formatRupees(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${formatter.format(amount)}"
}

fun formatShortK(amount: Int): String {
    return if (amount >= 1000) {
        val k = amount / 1000.0
        val truncated = (k * 10).toInt() / 10.0
        if (truncated % 1.0 == 0.0) "₹${truncated.toInt()}k" else "₹${truncated}k"
    } else {
        formatRupees(amount)
    }
}

object SplitTreatInitialData {
    val months = listOf("Sep 2026", "Oct 2026", "Nov 2026", "Dec 2026")

    val flatmates = listOf(
        Flatmate(
            id = "rohan",
            name = "Rohan (You)",
            fullName = "Rohan Verma",
            avatarUrl = SplitTreatUrls.AVATAR_ROHAN,
            netAmount = 1850,
            isOwner = true,
            isInPartyJail = false,
            partiesHosted = 2,
            rejectionsCount = 1,
            badgeTitle = "Peacekeeper",
        ),
        Flatmate(
            id = "priya",
            name = "Priya",
            fullName = "Priya Sharma",
            avatarUrl = SplitTreatUrls.AVATAR_PRIYA,
            netAmount = 950,
            partiesHosted = 4,
            rejectionsCount = 0,
            badgeTitle = "Top Host",
        ),
        Flatmate(
            id = "vikram",
            name = "Vikram",
            fullName = "Vikram Mehta",
            avatarUrl = SplitTreatUrls.AVATAR_VIKRAM,
            netAmount = -300,
            isInPartyJail = true,
            partiesHosted = 1,
            rejectionsCount = 3,
            badgeTitle = "Party Jail King 🚨",
        ),
        Flatmate(
            id = "ananya",
            name = "Ananya",
            fullName = "Ananya Rao",
            avatarUrl = SplitTreatUrls.AVATAR_ANANYA,
            netAmount = 900,
            partiesHosted = 2,
            rejectionsCount = 0,
            badgeTitle = "Reliable",
        ),
    )

    val initialTransactions = listOf(
        TransactionItem(
            id = "tx1",
            title = "Swiggy Instamart",
            timestampLabel = "Today, 4:15 PM",
            amount = 420,
            isShared = false,
            tagLabel = "Personal",
            category = ExpenseCategory.GROCERIES,
        ),
        TransactionItem(
            id = "tx2",
            title = "Flat Wi-Fi Share (ACT)",
            timestampLabel = "Yesterday, 8:30 PM",
            amount = 299,
            isShared = true,
            tagLabel = "Flat 402B Share",
            category = ExpenseCategory.UTILITIES,
        ),
        TransactionItem(
            id = "tx3",
            title = "Metro Card Recharge",
            timestampLabel = "24 Nov, 9:10 AM",
            amount = 500,
            isShared = false,
            tagLabel = "Personal",
            category = ExpenseCategory.COMMUTE,
        ),
        TransactionItem(
            id = "tx4",
            title = "Zepto Late Munchies",
            timestampLabel = "22 Nov, 11:45 PM",
            amount = 185,
            isShared = true,
            tagLabel = "Flat 402B Share",
            category = ExpenseCategory.FOOD_DINING,
        ),
        TransactionItem(
            id = "tx5",
            title = "Third Wave Coffee",
            timestampLabel = "20 Nov, 6:10 PM",
            amount = 340,
            isShared = false,
            tagLabel = "Personal",
            category = ExpenseCategory.FOOD_DINING,
        ),
        TransactionItem(
            id = "tx6",
            title = "Bescom Electricity Share",
            timestampLabel = "18 Nov, 10:05 AM",
            amount = 613,
            isShared = true,
            tagLabel = "Flat 402B Share",
            category = ExpenseCategory.UTILITIES,
        ),
    )

    val initialDonutSlices = listOf(
        DonutSlice("food", "Food & Dining", 35, 8638),
        DonutSlice("rent", "Rent & Flat", 28, 6910),
        DonutSlice("fun", "Shopping & Fun", 19, 4690),
        DonutSlice("commute", "Commute", 18, 4442),
    )

    val initialPendingApproval = PendingApproval(
        id = "pend_1",
        title = "Blinkit Groceries",
        description = "Milk, snacks, cold brews & eggs",
        totalAmount = 1200,
        yourShare = 300,
        addedBy = "Priya",
        splitCount = 4,
    )

    val initialSharedBills = listOf(
        SharedBill(
            id = "bill_rent",
            title = "Monthly Flat Rent",
            paidByText = "Paid by Rohan • Split ₹9,000 each",
            totalAmount = 36000,
            statusText = "Settled",
            badgeText = "Recurring 1st",
            isSettled = true,
            iconKey = "roofing",
        ),
        SharedBill(
            id = "bill_wifi",
            title = "ACT Fibernet Wi-Fi",
            paidByText = "Paid by Ananya • Split ₹299 each",
            totalAmount = 1196,
            statusText = "Active",
            badgeText = "Auto-split",
            isAutoSplit = true,
            iconKey = "wifi",
        ),
        SharedBill(
            id = "bill_maid",
            title = "House Maid Salary",
            paidByText = "Paid by Priya • Split ₹1,000 each",
            totalAmount = 4000,
            statusText = "Nov 5",
            iconKey = "cleaning",
        ),
        SharedBill(
            id = "bill_power",
            title = "Bescom Electricity Bill",
            paidByText = "Paid by Vikram • Split ₹612.50 each",
            totalAmount = 2450,
            statusText = "Nov 3",
            iconKey = "bolt",
        ),
    )

    val initialSettlements = listOf(
        SettlementItem(
            id = "settle_priya",
            personName = "You owe Priya",
            avatarUrl = SplitTreatUrls.AVATAR_PRIYA_SETTLE,
            description = "Vegetable market & maid bonus",
            amount = 450,
            isYouOwe = true,
        ),
        SettlementItem(
            id = "settle_ananya",
            personName = "Ananya owes you",
            avatarUrl = SplitTreatUrls.AVATAR_ANANYA_SETTLE,
            description = "Zepto groceries & Wi-Fi bill",
            amount = 900,
            isYouOwe = false,
        ),
    )

    val initialRecurringBills = listOf(
        RecurringBill(
            id = "rec_rent",
            title = "Flat Rent",
            scheduleText = "Due 1st of month • ₹9,000/person",
            totalAmount = 36000,
            frequencyLabel = "Remind on",
            isAuto = true,
            iconKey = "home",
        ),
        RecurringBill(
            id = "rec_wifi",
            title = "ACT Fibernet",
            scheduleText = "Due 5th of month • ₹299/person",
            totalAmount = 1196,
            frequencyLabel = "Split on",
            isAuto = true,
            iconKey = "wifi",
        ),
        RecurringBill(
            id = "rec_maid",
            title = "House Maid",
            scheduleText = "Due 1st of month • ₹1,000/person",
            totalAmount = 4000,
            frequencyLabel = "Monthly",
            isAuto = false,
            iconKey = "cleaning",
        ),
    )

    val treatOptions = listOf(
        PartyTreatOption("chai", "☕", "Chai & Samosa", "₹250 quick treat", 250),
        PartyTreatOption("pizza", "🍕", "Pizza Night", "₹800 flat feast", 800),
        PartyTreatOption("biryani", "🍛", "Biryani Treat", "₹1,200 plan", 1200),
        PartyTreatOption("custom", "🎁", "Custom Treat", "Waffles or beer", 500),
    )

    val initialPartyConfirmation = PartyConfirmation(
        id = "party_1",
        hostName = "Vikram",
        treatName = "Chai & Samosa Treat! ☕",
        quote = "“Samosas waiting on the dining table guys! Hot chutney included.”",
        photoUrl = SplitTreatUrls.PARTY_CHAI_SAMOSA_PHOTO,
        photoCaption = "Living Room Table • 4 Chai Cups",
        priceLabel = "₹250 Treat",
        timeAgo = "12m ago",
        confirmedCount = 2,
        totalRequired = 3,
        approversSummary = "Priya & Rohan approved",
    )

    val initialPartyHistory = listOf(
        PartyHistoryItem(
            id = "hist_1",
            emoji = "🍛",
            title = "Meghana Chicken Biryani Night",
            hostName = "Hosted by Priya Sharma",
            dateLabel = "14 Nov 2026",
            amountLabel = "₹1,240",
            statusLabel = "3/3 Verified",
        ),
        PartyHistoryItem(
            id = "hist_2",
            emoji = "🍕",
            title = "Late Night Sourdough Pizza",
            hostName = "Hosted by Rohan Verma",
            dateLabel = "02 Nov 2026",
            amountLabel = "₹890",
            statusLabel = "Party Mark Cleared",
        ),
        PartyHistoryItem(
            id = "hist_3",
            emoji = "🧇",
            title = "Belgian Waffle & Cold Brew",
            hostName = "Hosted by Ananya Rao",
            dateLabel = "19 Oct 2026",
            amountLabel = "₹620",
            statusLabel = "3/3 Verified",
        ),
    )

    val monthlyTrends = listOf(
        MonthlyTrendPoint("Jun", "20.5k", 0.65f),
        MonthlyTrendPoint("Jul", "23k", 0.75f),
        MonthlyTrendPoint("Aug", "21k", 0.68f),
        MonthlyTrendPoint("Sep", "25k", 0.82f),
        MonthlyTrendPoint("Oct", "26.2k", 0.88f),
        MonthlyTrendPoint("Nov", "₹24.6k", 0.80f, isCurrent = true),
    )

    val initialBudgetHealth = listOf(
        BudgetHealthItem("food_groceries", "Food & Groceries", 8638, 9000, "restaurant"),
        BudgetHealthItem("rent_maint", "Rent & Maintenance", 6910, 7000, "apartment"),
        BudgetHealthItem("commute_transit", "Commute & Transit", 4442, 5000, "commute"),
        BudgetHealthItem("shopping_parties", "Shopping & Parties", 4690, 4000, "celebration"),
    )

    val initialNotifications = listOf(
        AppNotification(
            id = "notif_1",
            title = "Priya added Blinkit Groceries",
            body = "₹1,200 split 4 ways (₹300 your share) needs approval.",
            timeAgo = "5m ago",
        ),
        AppNotification(
            id = "notif_2",
            title = "Vikram posted Party Proof ☕",
            body = "Chai & Samosas waiting on the dining table! Confirm to unlock him.",
            timeAgo = "12m ago",
        ),
        AppNotification(
            id = "notif_3",
            title = "Tanmay owes Weekend Flat Treat",
            body = "Tap Claim on Home to log the chai & samosa run.",
            timeAgo = "2h ago",
            isUnread = false,
        ),
    )

    val initialPaymentHistory = listOf(
        PaymentHistoryRecord(
            id = "pay_1",
            recipientId = "priya",
            recipientName = "Priya Sharma",
            recipientAvatarUrl = SplitTreatUrls.AVATAR_PRIYA,
            title = "House Maid Salary Share",
            amount = 1000,
            dateLabel = "25 Nov, 7:20 PM",
            method = "GPay",
        ),
        PaymentHistoryRecord(
            id = "pay_2",
            recipientId = "nair_landlord",
            recipientName = "Mr. Nair (Landlord)",
            recipientAvatarUrl = "",
            title = "Monthly Flat Rent (Nov)",
            amount = 9000,
            dateLabel = "01 Nov, 10:15 AM",
            method = "UPI Bank",
        ),
        PaymentHistoryRecord(
            id = "pay_3",
            recipientId = "vikram",
            recipientName = "Vikram Mehta",
            recipientAvatarUrl = SplitTreatUrls.AVATAR_VIKRAM,
            title = "Bescom Electricity Share",
            amount = 613,
            dateLabel = "18 Nov, 10:05 AM",
            method = "PhonePe",
        ),
        PaymentHistoryRecord(
            id = "pay_4",
            recipientId = "ananya",
            recipientName = "Ananya Rao",
            recipientAvatarUrl = SplitTreatUrls.AVATAR_ANANYA,
            title = "ACT Fibernet Wi-Fi Share",
            amount = 299,
            dateLabel = "16 Nov, 8:30 PM",
            method = "GPay",
        ),
        PaymentHistoryRecord(
            id = "pay_5",
            recipientId = "priya",
            recipientName = "Priya Sharma",
            recipientAvatarUrl = SplitTreatUrls.AVATAR_PRIYA,
            title = "Weekly Veggies & Milk Run",
            amount = 380,
            dateLabel = "10 Nov, 6:40 PM",
            method = "Paytm",
        ),
        PaymentHistoryRecord(
            id = "pay_6",
            recipientId = "nair_landlord",
            recipientName = "Mr. Nair (Landlord)",
            recipientAvatarUrl = "",
            title = "Monthly Flat Rent (Oct)",
            amount = 9000,
            dateLabel = "01 Oct, 9:50 AM",
            method = "UPI Bank",
        ),
        PaymentHistoryRecord(
            id = "pay_7",
            recipientId = "priya",
            recipientName = "Priya Sharma",
            recipientAvatarUrl = SplitTreatUrls.AVATAR_PRIYA,
            title = "Kitchen Essentials & Oil",
            amount = 540,
            dateLabel = "24 Oct, 5:10 PM",
            method = "GPay",
        ),
        PaymentHistoryRecord(
            id = "pay_8",
            recipientId = "vikram",
            recipientName = "Vikram Mehta",
            recipientAvatarUrl = SplitTreatUrls.AVATAR_VIKRAM,
            title = "Weekend Pizza & Soda Split",
            amount = 420,
            dateLabel = "19 Oct, 11:20 PM",
            method = "Cash",
        ),
        PaymentHistoryRecord(
            id = "pay_9",
            recipientId = "ananya",
            recipientName = "Ananya Rao",
            recipientAvatarUrl = SplitTreatUrls.AVATAR_ANANYA,
            title = "Zepto Late Night Snacks",
            amount = 185,
            dateLabel = "12 Oct, 11:45 PM",
            method = "GPay",
        ),
        PaymentHistoryRecord(
            id = "pay_10",
            recipientId = "nair_landlord",
            recipientName = "Mr. Nair (Landlord)",
            recipientAvatarUrl = "",
            title = "Monthly Flat Rent (Sep)",
            amount = 9000,
            dateLabel = "01 Sep, 10:02 AM",
            method = "UPI Bank",
        ),
    )
}
