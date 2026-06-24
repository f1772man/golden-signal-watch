package kr.goldensignal.watch.data.repo

import kr.goldensignal.watch.data.model.SignalSummary
import kr.goldensignal.watch.data.model.WatchSignal
import kr.goldensignal.watch.data.model.WatchSignalsResponse
import kr.goldensignal.watch.data.remote.WatchApi

class SignalRepository(private val api: WatchApi? = null) {

    companion object {
        private const val USE_MOCK = false
        val FALLBACK_TICKERS = listOf(
            "005930", "267260", "000660", "373220", "207940", "005490", "123456"
        )
    }

    suspend fun fetchSignals(tickers: List<String>): WatchSignalsResponse {
        if (USE_MOCK) return MOCK_RESPONSE
        requireNotNull(api) { "WatchApi must be provided when USE_MOCK is false" }
        return api.getSignals(tickers.joinToString(","))
    }
}

// summary: strong_buy=3(강력매수), buy=2(매수적합), sell=1(sell_level>=2)
private val MOCK_RESPONSE = WatchSignalsResponse(
    updatedAt = "2026-06-24T09:32:00+09:00",
    summary = SignalSummary(strongBuy = 3, buy = 2, sell = 1),
    signals = listOf(
        WatchSignal("005930", "삼성전자",       "S", "강력매수", 0, "정상", 71800,  3.1,  2200, true),
        WatchSignal("267260", "HD현대일렉트릭",  "A", "강력매수", 0, "경계", 253000, 2.4,  6000, true),
        WatchSignal("000660", "SK하이닉스",     "S", "강력매수", 0, "과열", 185000, 1.8,  3300, true),
        WatchSignal("373220", "LG에너지솔루션", "A", "매수적합", 0, "정상", 312000, 1.2,  3700, true),
        WatchSignal("207940", "삼성바이오로직스","B", "매수적합", 0, "정상", 890000, 0.6,  5000, true),
        WatchSignal("005490", "POSCO홀딩스",    "A", "관심",    2, "경계", 298000, -0.5, -1500, true),
        WatchSignal("123456", "나노텍세미",      null, null,    null, null, 3500,  -1.5,  -54,  false)
    )
)
