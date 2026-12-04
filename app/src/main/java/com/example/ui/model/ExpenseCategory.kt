package com.example.ui.model

import androidx.compose.ui.graphics.Color
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class ExpenseCategory(
    val id: String,
    val label: String,
    val emoji: String,
    val color: Color
)

data class QuickPreset(
    val label: String,
    val emoji: String,
    val amount: Double,
    val categoryId: String,
    val note: String,
    val accentBg: Color,
    val accentBorder: Color,
    val accentText: Color
)

data class MonthMeta(
    val monthName: String,
    val daysLeft: Int,
    val currentMonthPrefix: String,
    val totalDaysInMonth: Int
)

object PocketMateCatalog {
    val CATEGORIES = listOf(
        ExpenseCategory("Food & Canteen", "Food & Canteen", "🍔", Color(0xFFF97316)),
        ExpenseCategory("Bus/Auto/Metro", "Bus/Auto/Metro", "🚇", Color(0xFF3B82F6)),
        ExpenseCategory("Mobile Recharge & Subscriptions", "Recharge & Subs", "📱", Color(0xFF8B5CF6)),
        ExpenseCategory("Books & Stationery", "Books & Stationery", "📚", Color(0xFF10B981)),
        ExpenseCategory("Outings", "Outings", "🎬", Color(0xFFEC4899)),
        ExpenseCategory("Miscellaneous", "Miscellaneous", "🎒", Color(0xFF64748B))
    )

    val CATEGORY_MAP: Map<String, ExpenseCategory> = CATEGORIES.associateBy { it.id }

    val QUICK_CHIPS = listOf(10, 20, 50, 100, 200)

    val QUICK_PRESETS = listOf(
        QuickPreset(
            label = "Tea/Snacks",
            emoji = "☕",
            amount = 20.0,
            categoryId = "Food & Canteen",
            note = "Tea / Snacks",
            accentBg = Color(0xFFFFFBEB),
            accentBorder = Color(0xFFFDE68A),
            accentText = Color(0xFF92400E)
        ),
        QuickPreset(
            label = "Bus/Auto",
            emoji = "🛺",
            amount = 30.0,
            categoryId = "Bus/Auto/Metro",
            note = "Bus / Auto",
            accentBg = Color(0xFFF0F9FF),
            accentBorder = Color(0xFFBAE6FD),
            accentText = Color(0xFF075985)
        ),
        QuickPreset(
            label = "Lunch",
            emoji = "🍱",
            amount = 80.0,
            categoryId = "Food & Canteen",
            note = "Canteen Lunch",
            accentBg = Color(0xFFECFDF5),
            accentBorder = Color(0xFFA7F3D0),
            accentText = Color(0xFF065F46)
        )
    )

    val EXTRA_INCOME_SOURCES = listOf(
        "🎁 Gift / Parents",
        "💻 Freelance / Gig",
        "🔄 Refund / Cashback",
        "🤝 Friend Paid Back"
    )
}

fun formatInr(amount: Double): String {
    val rounded = kotlin.math.round(amount).toLong()
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return if (rounded < 0) {
        "-₹${formatter.format(kotlin.math.abs(rounded))}"
    } else {
        "₹${formatter.format(rounded)}"
    }
}

fun todayIso(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(Date())
}

fun currentMonthMeta(): MonthMeta {
    val cal = Calendar.getInstance()
    val year = cal.get(Calendar.YEAR)
    val monthZero = cal.get(Calendar.MONTH)
    val totalDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val today = cal.get(Calendar.DAY_OF_MONTH)
    val daysLeft = maxOf(1, totalDays - today + 1)
    val monthName = SimpleDateFormat("MMMM yyyy", Locale("en", "IN")).format(cal.time)
    val prefix = String.format(Locale.US, "%04d-%02d", year, monthZero + 1)
    return MonthMeta(
        monthName = monthName,
        daysLeft = daysLeft,
        currentMonthPrefix = prefix,
        totalDaysInMonth = totalDays
    )
}

fun isoMillisToDateString(millis: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(Date(millis))
}
