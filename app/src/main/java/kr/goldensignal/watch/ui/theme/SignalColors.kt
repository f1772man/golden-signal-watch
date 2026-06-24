package kr.goldensignal.watch.ui.theme

import androidx.compose.ui.graphics.Color

// --- Screen & card backgrounds ---
val BgScreen    = Color(0xFF05070D)
val BgCardActive = Color(0xFF161C2B)
val BgCardDim   = Color(0xFF11151F)
val BorderCard  = Color(0xFF2A3147)

// --- Accent & text ---
val GoldAccent   = Color(0xFFC9A24B)
val TextPrimary  = Color(0xFFF2F3F6)
val TextSecondary = Color(0xFF9A9DA6)

// --- Price change ---
val ChangeUp   = Color(0xFF5DCAA5)
val ChangeDown = Color(0xFFE2655F)

// --- Grade chip colors ---
private val GradeS_Bg = Color(0xFF412402); private val GradeS_Fg = Color(0xFFFAC775)
private val GradeA_Bg = Color(0xFF173404); private val GradeA_Fg = Color(0xFFC0DD97)
private val GradeB_Bg = Color(0xFF1A1F2B); private val GradeB_Fg = Color(0xFF9A9DA6)

// --- Buy state badge colors ---
private val StrongBuy_Bg = Color(0xFF2A1410); private val StrongBuy_Fg = Color(0xFFF0997B)
private val Buy_Bg       = Color(0xFF2A1F08); private val Buy_Fg       = Color(0xFFBA7517)
private val Watch_Bg     = Color(0xFF1A1F2B); private val Watch_Fg     = Color(0xFF9A9DA6)
private val Avoid_Bg     = Color(0xFF111317); private val Avoid_Fg     = Color(0xFF6B6E77)

// --- Sell badge ---
private val Sell_Bg = Color(0xFF2A1010); private val Sell_Fg = Color(0xFFE2655F)

data class ChipColors(val bg: Color, val fg: Color)

fun gradeChipColors(grade: String?): ChipColors = when (grade) {
    "S"  -> ChipColors(GradeS_Bg, GradeS_Fg)
    "A"  -> ChipColors(GradeA_Bg, GradeA_Fg)
    "B"  -> ChipColors(GradeB_Bg, GradeB_Fg)
    else -> ChipColors(GradeB_Bg, TextSecondary)
}

fun buyStateBadge(state: String?): ChipColors = when (state) {
    "강력매수" -> ChipColors(StrongBuy_Bg, StrongBuy_Fg)
    "매수적합" -> ChipColors(Buy_Bg,       Buy_Fg)
    "관심"    -> ChipColors(Watch_Bg,     Watch_Fg)
    "회피"    -> ChipColors(Avoid_Bg,     Avoid_Fg)
    else      -> ChipColors(Avoid_Bg,     Avoid_Fg)
}

fun sellBadge(): ChipColors = ChipColors(Sell_Bg, Sell_Fg)

fun changeColor(pct: Double?): Color = when {
    (pct ?: 0.0) > 0 -> ChangeUp
    (pct ?: 0.0) < 0 -> ChangeDown
    else              -> TextSecondary
}
