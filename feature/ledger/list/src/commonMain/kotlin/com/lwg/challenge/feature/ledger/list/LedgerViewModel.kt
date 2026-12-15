package com.lwg.challenge.feature.ledger.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lwg.challenge.domain.usecase.GetLedgerUseCase
import com.lwg.challenge.feature.ledger.list.contract.LedgerModalEffect
import com.lwg.challenge.feature.ledger.list.contract.LedgerUiEffect
import com.lwg.challenge.feature.ledger.list.contract.LedgerUiState
import com.lwg.challenge.utils.flow.TriggerStateFlow
import com.lwg.challenge.utils.flow.triggerStateIn
import com.lwg.challenge.utils.flow.withData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class LedgerViewModel(
    private val getLedgerUseCase: GetLedgerUseCase,
) : ViewModel() {

    private val _modalEffect = MutableStateFlow<LedgerModalEffect>(LedgerModalEffect.Hidden)
    val modalEffect: StateFlow<LedgerModalEffect> = _modalEffect.asStateFlow()

    private val _uiEffect = MutableSharedFlow<LedgerUiEffect>()
    val uiEffect: SharedFlow<LedgerUiEffect> = _uiEffect.asSharedFlow()

    // 친구별 장부에서 정산하고 돌아오면 다시 받아야 해서 구독이 끊기면 바로 멈춘다.
    val uiState: TriggerStateFlow<LedgerUiState> = ledgerFlow()
        .triggerStateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(0),
            initialValue = LedgerUiState.Loading,
        )

    fun retry() {
        uiState.restart()
    }

    fun showHelp() {
        _modalEffect.update { LedgerModalEffect.Help }
    }

    fun dismiss() {
        _modalEffect.update { LedgerModalEffect.Hidden }
    }

    private fun ledgerFlow(): Flow<LedgerUiState> = channelFlow {
        uiState.withData<LedgerUiState.Error> { send(LedgerUiState.Loading) }

        getLedgerUseCase(
            onError = { message ->
                when (uiState.value) {
                    LedgerUiState.Loading, is LedgerUiState.Error -> trySend(LedgerUiState.Error(message))
                    is LedgerUiState.Data, LedgerUiState.Empty -> showMessage(message)
                }
            },
        ).collect { ledger ->
            send(if (ledger.items.isEmpty()) LedgerUiState.Empty else LedgerUiState.Data(ledger))
        }
    }

    private fun showMessage(message: String) {
        viewModelScope.launch {
            _uiEffect.emit(LedgerUiEffect.ShowMessage(message))
        }
    }
}
