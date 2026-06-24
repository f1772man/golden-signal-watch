package kr.goldensignal.watch.ui.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.Text
import kr.goldensignal.watch.data.model.WatchSignal
import kr.goldensignal.watch.ui.theme.*
import java.text.DecimalFormat

@Composable
fun SignalCard(signal: WatchSignal) {
    val priceFormat = DecimalFormat("#,###")
    val cardBg = if (signal.analyzed) BgCardActive else BgCardDim

    Card(
        onClick = {},
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            if (!signal.analyzed) {
                FallbackCard(signal = signal, priceFormat = priceFormat)
                return@Column
            }

            // 1층: 등급칩 + 종목명 / 신호배지
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    signal.grade?.let { grade ->
                        val chip = gradeChipColors(grade)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(chip.bg)
                        ) {
                            Text(
                                text = grade,
                                color = chip.fg,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(5.dp))
                    }
                    Text(
                        text = signal.name,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                // 매도 우선(level>=2), 아니면 매수상태 배지
                val sellLevel = signal.sellLevel ?: 0
                if (sellLevel >= 2) {
                    val badge = sellBadge()
                    BadgeChip(label = "매도Lv$sellLevel", bg = badge.bg, fg = badge.fg)
                } else if (signal.buyState != null) {
                    val badge = buyStateBadge(signal.buyState)
                    BadgeChip(label = signal.buyState, bg = badge.bg, fg = badge.fg)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 2층: 현재가
            Text(
                text = signal.price?.let { "${priceFormat.format(it)}원" } ?: "-",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(3.dp))

            // 3층: 등락률 + 변동액
            val pct = signal.changePct
            val color = changeColor(pct)
            val sign = if ((pct ?: 0.0) > 0) "+" else ""
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${sign}${pct ?: "-"}%",
                    color = color,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(6.dp))
                signal.changeAmt?.let { amt ->
                    Text(
                        text = "${sign}${priceFormat.format(amt)}원",
                        color = color,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun FallbackCard(signal: WatchSignal, priceFormat: DecimalFormat) {
    Text(text = signal.name, color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    Spacer(modifier = Modifier.height(4.dp))
    Text(text = "분석 대상 아님", color = TextSecondary.copy(alpha = 0.5f), fontSize = 11.sp)
    signal.price?.let {
        Spacer(modifier = Modifier.height(4.dp))
        val color = changeColor(signal.changePct)
        Text(
            text = "${priceFormat.format(it)}원",
            color = TextSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        val sign = if ((signal.changePct ?: 0.0) > 0) "+" else ""
        Text(
            text = "${sign}${signal.changePct ?: "-"}%",
            color = color,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun BadgeChip(label: String, bg: Color, fg: Color) {
    Box(
        modifier = Modifier
            .background(bg, RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp)
    ) {
        Text(text = label, color = fg, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}
