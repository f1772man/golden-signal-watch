package kr.goldensignal.watch.data.remote

import kr.goldensignal.watch.data.model.WatchSignalsResponse
import retrofit2.http.GET
import retrofit2.http.Query

object ApiConfig {
    const val BASE_URL = "https://golden-signal-api-nehezn4opa-du.a.run.app/"
}

interface WatchApi {
    @GET("watch/signals")
    suspend fun getSignals(@Query("tickers") tickers: String): WatchSignalsResponse
}
