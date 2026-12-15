package com.lwg.challenge.feature.mypage.mypage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lwg.challenge.domain.model.ThemeMode
import com.lwg.challenge.domain.model.user.WithdrawalBlocker
import com.lwg.challenge.domain.model.user.WithdrawalCheck
import com.lwg.challenge.domain.usecase.GetMyPageDataUseCase
import com.lwg.challenge.domain.usecase.GetWithdrawalCheckUseCase
import com.lwg.challenge.domain.usecase.ObserveThemeModeUseCase
import com.lwg.challenge.domain.usecase.UpdateThemeModeUseCase
import com.lwg.challenge.domain.usecase.WithdrawUseCase
import com.lwg.challenge.feature.mypage.mypage.contract.MyPageModalEffect
import com.lwg.challenge.feature.mypage.mypage.contract.MyPageUiEffect
import com.lwg.challenge.feature.mypage.mypage.contract.MyPageUiState
import com.lwg.challenge.feature.mypage.mypage.contract.WithdrawBlockedAction
import com.lwg.challenge.utils.flow.TriggerStateFlow
import com.lwg.challenge.utils.flow.triggerStateIn
import com.lwg.challenge.utils.flow.valueAs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class MyPageViewModel(
    private val getMyPageDataUseCase: GetMyPageDataUseCase,
    private val getWithdrawalCheckUseCase: GetWithdrawalCheckUseCase,
    private val withdrawUseCase: WithdrawUseCase,
    private val observeThemeModeUseCase: ObserveThemeModeUseCase,
    private val updateThemeModeUseCase: UpdateThemeModeUseCase,
) : ViewModel() {

    private val _modalEffect = MutableStateFlow<MyPageModalEffect>(MyPageModalEffect.Hidden)
    val modalEffect: StateFlow<MyPageModalEffect> get() = _modalEffect

    private val _uiEffect = MutableSharedFlow<MyPageUiEffect>()
    val uiEffect: SharedFlow<MyPageUiEffect> = _uiEffect.asSharedFlow()

    // 조회 파이프라인 밖에 둔다 — 탈퇴는 재조회 없이 진행 여부만 바꾸는 상태다.
    private val _isWithdrawing = MutableStateFlow(false)

    private val _isCheckingWithdrawal = MutableStateFlow(false)

    val uiState: TriggerStateFlow<MyPageUiState> = myPageStateFlow()
        .triggerStateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(0),
            initialValue = MyPageUiState.Loading,
        )

    /** 프로필 실패 카드의 "다시 시도". */
    fun retryProfile() {
        uiState.restart()
    }

    fun openLedger() {
        viewModelScope.launch { _uiEffect.emit(MyPageUiEffect.NavigateToLedger) }
    }

    /** 탈퇴 전 확인 결과로 다이얼로그를 고른다. 막힘·받을 돈 판정은 서버 값으로만 한다. */
    fun requestWithdraw() {
        if (_isWithdrawing.value || _isCheckingWithdrawal.value) return
        _isCheckingWithdrawal.update { true }

        viewModelScope.launch {
            getWithdrawalCheckUseCase(onError = ::showMessage).collect { check ->
                _modalEffect.update { withdrawModalOf(check) }
            }
            _isCheckingWithdrawal.update { false }
        }
    }

    /** @param forfeitReceivables 받을 돈 포기 확인에서 눌렀을 때만 true */
    fun withdraw(forfeitReceivables: Boolean = false) {
        if (_isWithdrawing.value) return
        _isWithdrawing.update { true }
        dismiss()

        viewModelScope.launch {
            withdrawUseCase(
                onSuccess = {
                    viewModelScope.launch { _uiEffect.emit(MyPageUiEffect.Withdrawn) }
                },
                onError = { message ->
                    _isWithdrawing.update { false }
                    showMessage(message)
                },
                forfeitReceivables = forfeitReceivables,
                onConflict = { message ->
                    _isWithdrawing.update { false }
                    showMessage(message)
                    requestWithdraw()
                },
            )
        }
    }

    fun selectWithdrawBlockedAction(action: WithdrawBlockedAction) {
        dismiss()
        viewModelScope.launch {
            _uiEffect.emit(
                when (action) {
                    WithdrawBlockedAction.LEDGER -> MyPageUiEffect.NavigateToLedger
                    WithdrawBlockedAction.HOME -> MyPageUiEffect.NavigateToHome
                },
            )
        }
    }

    fun selectThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            updateThemeModeUseCase(themeMode)
        }
    }

    fun dismiss() {
        _modalEffect.update { MyPageModalEffect.Hidden }
    }

    private fun myPageStateFlow(): Flow<MyPageUiState> = channelFlow {
        val previous = uiState.valueAs<MyPageUiState.Data>()
        if (previous?.isProfileLoadFailed == true) send(MyPageUiState.Loading)
        // 처음 그릴 때의 실패는 카드 안 문구가 말하므로, 제대로 그린 화면을 다시 받을 때만 스낵바로 알린다.
        val reportsError = previous?.isProfileLoadFailed == false

        combine(
            getMyPageDataUseCase(onError = { message -> if (reportsError) showMessage(message) }),
            _isWithdrawing,
            _isCheckingWithdrawal,
            observeThemeModeUseCase(),
        ) { data, isWithdrawing, isCheckingWithdrawal, themeMode ->
            MyPageUiState.Data(
                record = data.record,
                userInfo = data.userInfo,
                myPoints = data.myPoints,
                ledger = data.ledger,
                isWithdrawing = isWithdrawing,
                isCheckingWithdrawal = isCheckingWithdrawal,
                themeMode = themeMode,
            )
        }.collect { send(it) }
    }

    private fun withdrawModalOf(check: WithdrawalCheck): MyPageModalEffect {
        val payables = if (WithdrawalBlocker.PAYABLE in check.blockers) check.payables else emptyList()
        val activePointChallenges = if (WithdrawalBlocker.POINT_GAME_IN_PROGRESS in check.blockers) {
            check.activePointChallenges
        } else {
            emptyList()
        }
        return when {
            payables.isNotEmpty() || activePointChallenges.isNotEmpty() ->
                MyPageModalEffect.WithdrawBlocked(payables = payables, activePointChallenges = activePointChallenges)

            check.receivables.isNotEmpty() ->
                MyPageModalEffect.ConfirmForfeitReceivables(
                    receivables = check.receivables,
                    receivableTotal = check.receivableTotal,
                )

            else -> MyPageModalEffect.ConfirmWithdraw
        }
    }

    private fun showMessage(message: String) {
        viewModelScope.launch {
            _uiEffect.emit(MyPageUiEffect.ShowMessage(message))
        }
    }
}
