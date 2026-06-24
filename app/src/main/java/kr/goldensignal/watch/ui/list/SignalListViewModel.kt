package kr.goldensignal.watch.ui.list

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kr.goldensignal.watch.data.layer.WatchlistDataLayerClient
import kr.goldensignal.watch.data.model.WatchSignalsResponse
import kr.goldensignal.watch.data.remote.RetrofitClient
import kr.goldensignal.watch.data.repo.SignalRepository

sealed class UiState {
    object Loading : UiState()
    data class Success(val data: WatchSignalsResponse) : UiState()
    data class Error(val message: String) : UiState()
}

class SignalListViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = SignalRepository(api = RetrofitClient.api)
    private val dataLayerClient = WatchlistDataLayerClient(app)

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState

    // 폰앱 DataItem 없을 때 보호용 fallback
    private var currentTickers: List<String> = SignalRepository.FALLBACK_TICKERS

    init {
        viewModelScope.launch {
            // 1. 앱 시작 시 기존 DataItem 즉시 읽기
            // 1. 앱 시작 시 — 백그라운드 서비스가 저장한 watchlist 우선 읽기
            val saved = loadWatchlistFromPrefs()
            if (saved != null) {
                currentTickers = saved   // 폰 연동됨 (빈 리스트면 빈 화면)
            }
// saved == null 이면 currentTickers 는 FALLBACK 유지 (연동 전)

            // 2. 폰앱 watchlist 변경 구독 → 변경 즉시 재조회
            dataLayerClient.watchlistFlow()
                .onEach { tickers ->
                    currentTickers = tickers   // 빈 리스트도 반영 (관심종목 0개 = 빈 화면)
                    doRefresh()
                }
                .launchIn(viewModelScope)

            // 3. 1분 폴링
            while (isActive) {
                doRefresh()
                delay(60_000L)
            }
        }
    }

    // SharedPreferences 에서 watchlist 읽기
// 반환: null = 키 없음(연동 전), emptyList = 관심종목 0개, 값 = 종목들
    private fun loadWatchlistFromPrefs(): List<String>? {
        val prefs = getApplication<Application>()
            .getSharedPreferences("watchlist_cache", android.content.Context.MODE_PRIVATE)
        val raw = prefs.getString("tickers", null) ?: return null
        if (raw.isBlank()) return emptyList()
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    private suspend fun doRefresh() {
        try {
            val response = repository.fetchSignals(currentTickers)
            _uiState.value = UiState.Success(response)
        } catch (e: Exception) {
            _uiState.value = UiState.Error(e.message ?: "알 수 없는 오류")
        }
    }
}
