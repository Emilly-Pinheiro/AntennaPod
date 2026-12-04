package de.danoeh.antennapod.wearos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import de.danoeh.antennapod.net.sync.wearinterface.WearConnectionUtils
import de.danoeh.antennapod.wearos.sync.WearMessageSender
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

data class WearListUiState<T>(
    val items: List<T>? = null,
    val isPhoneSupported: Boolean = true,
    val isTimedOut: Boolean = false,
    val titleRes: Int = 0
)

abstract class WearListViewModel<T>(
    application: Application,
    private val path: String,
    private val dataFlow: StateFlow<Map<String, List<T>>>
) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(
        WearListUiState<T>(titleRes = NavigationNames.getTitleResForPath(path))
    )
    val uiState: StateFlow<WearListUiState<T>> = _uiState

    init {
        viewModelScope.launch {
            dataFlow.collect { map ->
                _uiState.update { it.copy(items = map[path]) }
            }
        }

        viewModelScope.launch {
            val isSupported = withContext(Dispatchers.IO) {
                WearConnectionUtils.isPhoneSupported(getApplication())
            }
            if (!isSupported) {
                _uiState.update { it.copy(isPhoneSupported = false) }
                return@launch
            }
            WearMessageSender.send(getApplication(), path)
            val received = withTimeoutOrNull(10.seconds) {
                dataFlow.first { it.containsKey(path) }
            }
            if (received == null) {
                _uiState.update { it.copy(isTimedOut = true) }
            }
        }
    }
}
