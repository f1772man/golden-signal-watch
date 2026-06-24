package kr.goldensignal.watch.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WatchSignalsResponse(
    @SerialName("updated_at") val updatedAt: String,
    val summary: SignalSummary,
    val signals: List<WatchSignal>
)

@Serializable
data class SignalSummary(
    @SerialName("strong_buy") val strongBuy: Int,
    val buy: Int,
    val sell: Int
)

@Serializable
data class WatchSignal(
    val ticker: String,
    val name: String,
    val grade: String?,
    @SerialName("buy_state") val buyState: String?,
    @SerialName("sell_level") val sellLevel: Int?,
    val overheat: String?,
    val price: Int?,
    @SerialName("change_pct") val changePct: Double?,
    @SerialName("change_amt") val changeAmt: Int?,
    val analyzed: Boolean
)
