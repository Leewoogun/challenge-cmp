package com.lwg.challenge.feature.mypage.mypage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lwg.challenge.domain.model.ThemeMode
import com.lwg.challenge.domain.usecase.GetMyPageDataUseCase
import com.lwg.challenge.domain.usecase.ObserveThemeModeUseCase
import com.lwg.challenge.domain.usecase.UpdateThemeModeUseCase
import com.lwg.challenge.domain.usecase.WithdrawUseCase
import com.lwg.challenge.feature.mypage.mypage.contract.MyPageModalEffect
import com.lwg.challenge.feature.mypage.mypage.contract.MyPageUiEffect
import com.lwg.challenge.feature.mypage.mypage.contract.MyPageUiState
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

    fun requestWithdraw() {
        if (_isWithdrawing.value) return
        _modalEffect.update { MyPageModalEffect.ConfirmWithdraw }
    }

    fun withdraw() {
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
            observeThemeModeUseCase(),
        ) { data, isWithdrawing, themeMode ->
            MyPageUiState.Data(
                record = data.record,
                userInfo = data.userInfo,
                myPoints = data.myPoints,
                isWithdrawing = isWithdrawing,
                themeMode = themeMode,
            )
        }.collect { send(it) }
    }

    private fun showMessage(message: String) {
        viewModelScope.launch {
            _uiEffect.emit(MyPageUiEffect.ShowMessage(message))
        }
    }
}
