package kr.goldensignal.watch.data.layer

import android.content.Context
import android.net.Uri
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.WearableListenerService

class WatchlistListenerService : WearableListenerService() {

    companion object {
        const val PATH = "/golden-signal/watchlist"
        const val KEY_TICKERS = "tickers"
        const val PREFS = "watchlist_cache"
        const val PREFS_KEY = "tickers"
    }

    override fun onDataChanged(events: DataEventBuffer) {
        for (event in events) {
            if (event.dataItem.uri.path != PATH) continue
            when (event.type) {
                DataEvent.TYPE_CHANGED -> {
                    val tickers = DataMapItem.fromDataItem(event.dataItem)
                        .dataMap.getString(KEY_TICKERS) ?: ""
                    saveTickers(tickers)
                }
                DataEvent.TYPE_DELETED -> saveTickers("")
            }
        }
    }

    private fun saveTickers(tickers: String) {
        getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(PREFS_KEY, tickers)
            .apply()
    }
}
class WatchlistDataLayerClient(context: Context) {

    companion object {
        const val PATH = "/golden-signal/watchlist"
        const val KEY_TICKERS = "tickers"
    }

    private val dataClient: DataClient = Wearable.getDataClient(context)

    suspend fun getWatchlist(): List<String> = withContext(Dispatchers.IO) {
        try {
            val uri = Uri.parse("wear://*$PATH")
            val items = Tasks.await(dataClient.getDataItems(uri))
            val tickers = items.firstOrNull()?.let { item ->
                DataMapItem.fromDataItem(item)
                    .dataMap.getString(KEY_TICKERS)
                    ?.split(",")
                    ?.map { it.trim() }
                    ?.filter { it.isNotEmpty() }
            } ?: emptyList()
            items.release()
            tickers
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun watchlistFlow(): Flow<List<String>> = callbackFlow {
        val listener = DataClient.OnDataChangedListener { events ->
            for (event in events) {
                if (event.dataItem.uri.path != PATH) continue
                when (event.type) {
                    DataEvent.TYPE_CHANGED -> {
                        val tickers = DataMapItem.fromDataItem(event.dataItem)
                            .dataMap.getString(KEY_TICKERS)
                            ?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }
                            ?: emptyList()
                        trySend(tickers)
                    }
                    DataEvent.TYPE_DELETED -> trySend(emptyList())
                }
            }
        }
        dataClient.addListener(listener)
        awaitClose { dataClient.removeListener(listener) }
    }
}
