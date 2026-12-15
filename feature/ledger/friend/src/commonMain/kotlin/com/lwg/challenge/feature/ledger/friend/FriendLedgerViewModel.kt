package com.lwg.challenge.feature.ledger.friend

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lwg.challenge.domain.usecase.ConfirmSettlementUseCase
import com.lwg.challenge.domain.usecase.FriendLedgerResult
import com.lwg.challenge.domain.usecase.GetFriendLedgerUseCase
import com.lwg.challenge.domain.usecase.SendSettlementUseCase
import com.lwg.challenge.feature.ledger.friend.contract.FriendLedgerModalEffect
import com.lwg.challenge.feature.ledger.friend.contract.FriendLedgerUiEffect
import com.lwg.challenge.feature.ledger.friend.contract.FriendLedgerUiState
import com.lwg.challenge.feature.ledger.friend.contract.SettlementStage
import com.lwg.challenge.ui.components.formatWon
import com.lwg.challenge.utils.flow.updateWithData
import com.lwg.challenge.utils.flow.valueAs
import com.lwg.challenge.utils.flow.withData
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam

/** 친구 1명과의 장부·정산. 내역 누적과 다음 키는 [GetFriendLedgerUseCase] 가 쥐고, 정산 응답은 그 위에 덮어쓴다. */
@KoinViewModel
class FriendLedgerViewModel(
    @InjectedParam private val friendId: Long,
    private val getFriendLedgerUseCase: GetFriendLedgerUseCase,
    private val sendSettlementUseCase: SendSettlementUseCase,
    private val confirmSettlementUseCase: ConfirmSettlementUseCase,
) : ViewModel() {

    private val _modalEffect = MutableStateFlow<FriendLedgerModalEffect>(FriendLedgerModalEffect.Hidden)
    val modalEffect: StateFlow<FriendLedgerModalEffect> = _modalEffect.asStateFlow()

    private val _uiEffect = MutableSharedFlow<FriendLedgerUiEffect>()
    val uiEffect: SharedFlow<FriendLedgerUiEffect> = _uiEffect.asSharedFlow()

    // 정산 응답을 조회 결과 위에 덮어써야 해서 파생 Flow 가 아니라 직접 갱신하는 상태로 둔다.
    private val _uiState = MutableStateFlow<FriendLedgerUiState>(FriendLedgerUiState.Loading)
    val uiState: StateFlow<FriendLedgerUiState> = _uiState
        .onStart { startLedger() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FriendLedgerUiState.Loading,
        )

    private var ledgerJob: Job? = null

    fun nextPage() {
        getFriendLedgerUseCase.nextPage()
    }

    fun retry() {
        _uiState.update { FriendLedgerUiState.Loading }
        getFriendLedgerUseCase.refresh()
    }

    fun requestSettlement() {
        if (_modalEffect.value != FriendLedgerModalEffect.Hidden) return
        _uiState.withData<FriendLedgerUiState.Data> { data ->
            val modal = when (data.stage) {
                SettlementStage.PAYABLE, SettlementStage.PAYABLE_SENT_OUTDATED ->
                    FriendLedgerModalEffect.SendConfirm(nickname = data.friend.nickname, amount = data.sendAmount)
                SettlementStage.RECEIVABLE, SettlementStage.RECEIVABLE_SENT_TO_ME ->
                    FriendLedgerModalEffect.ReceiveConfirm(
                        nickname = data.friend.nickname,
                        confirmAmount = data.confirmAmount ?: return,
                        remainingAfterConfirm = data.remainingAfterConfirm,
                        pointsNoticeText = data.negativePointsNoticeText,
                    )
                SettlementStage.NONE, SettlementStage.PAYABLE_SENT -> return
            }
            _modalEffect.update { modal }
        }
    }

    fun confirmSend() {
        val modal = _modalEffect.valueAs<FriendLedgerModalEffect.SendConfirm>() ?: return
        if (modal.isLoading) return
        _modalEffect.update { modal.copy(isLoading = true) }

        viewModelScope.launch {
            sendSettlementUseCase(friendId = friendId, onError = ::failSettlement).collect { sent ->
                _uiState.updateWithData<FriendLedgerUiState, FriendLedgerUiState.Data> {
                    it.copy(balance = sent.balance, sentAmount = sent.sentAmount)
                }
                hideModal()
                showMessage("${modal.nickname}님에게 알렸어요")
            }
        }
    }

    fun confirmReceive() {
        val modal = _modalEffect.valueAs<FriendLedgerModalEffect.ReceiveConfirm>() ?: return
        if (modal.isLoading) return
        _modalEffect.update { modal.copy(isLoading = true) }

        viewModelScope.launch {
            confirmSettlementUseCase(
                friendId = friendId,
                expectedAmount = modal.confirmAmount,
                onError = ::failSettlement,
                onConflict = ::conflictSettlement,
            ).collect { confirmed ->
                // 남는 금액은 응답에 없어 앱이 빼지 않도록 비우고, 새 SETTLE 행은 첫 쪽을 다시 받아 채운다.
                _uiState.updateWithData<FriendLedgerUiState, FriendLedgerUiState.Data> {
                    it.copy(
                        balance = confirmed.balance,
                        sentAmount = confirmed.sentAmount,
                        confirmAmount = confirmed.confirmAmount,
                        remainingAfterConfirm = null,
                        pointsAfterConfirm = confirmed.pointsAfterConfirm,
                    )
                }
                hideModal()
                showMessage("장부에서 ${formatWon(confirmed.settledAmount)}을 지웠어요")
                getFriendLedgerUseCase.refresh()
            }
        }
    }

    /** 요청 중에는 결과를 모른 채 다이얼로그를 닫지 못하게 한다. */
    fun dismiss() {
        _modalEffect.update { modal ->
            val isLoading = when (modal) {
                is FriendLedgerModalEffect.SendConfirm -> modal.isLoading
                is FriendLedgerModalEffect.ReceiveConfirm -> modal.isLoading
                FriendLedgerModalEffect.Hidden -> false
            }
            if (isLoading) modal else FriendLedgerModalEffect.Hidden
        }
    }

    private fun startLedger() {
        if (ledgerJob != null) return
        ledgerJob = viewModelScope.launch {
            getFriendLedgerUseCase(friendId = friendId, onError = ::failLoad).collect { result ->
                _uiState.update { result.toUiState() }
            }
        }
    }

    private fun failLoad(message: String) {
        if (_uiState.valueAs<FriendLedgerUiState.Data>() != null) {
            showMessage(message)
        } else {
            _uiState.update { FriendLedgerUiState.Error(message) }
        }
    }

    private fun failSettlement(message: String) {
        hideModal()
        showMessage(message)
    }

    private fun conflictSettlement(message: String) {
        hideModal()
        showMessage(message)
        getFriendLedgerUseCase.refresh()
    }

    private fun hideModal() {
        _modalEffect.update { FriendLedgerModalEffect.Hidden }
    }

    private fun showMessage(message: String) {
        viewModelScope.launch {
            _uiEffect.emit(FriendLedgerUiEffect.ShowMessage(message))
        }
    }

    private fun FriendLedgerResult.toUiState(): FriendLedgerUiState = FriendLedgerUiState.Data(
        friend = friend,
        balance = balance,
        sentAmount = sentAmount,
        confirmAmount = confirmAmount,
        remainingAfterConfirm = remainingAfterConfirm,
        pointsAfterConfirm = pointsAfterConfirm,
        entries = entries,
        isPageEnd = isPageEnd,
    )
}
