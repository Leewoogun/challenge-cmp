package com.lwg.challenge.feature.challenge.oath

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.domain.repository.ChallengeRepository
import com.lwg.challenge.domain.repository.UserInfoRepository
import com.lwg.challenge.feature.challenge.oath.contract.MAX_OATH_MISSION_LENGTH
import com.lwg.challenge.feature.challenge.oath.contract.OathModalEffect
import com.lwg.challenge.feature.challenge.oath.contract.OathUiEffect
import com.lwg.challenge.feature.challenge.oath.contract.OathUiState
import com.lwg.challenge.feature.challenge.oath.contract.unanswerableMessage
import com.lwg.challenge.utils.datetime.nowKst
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
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam

private const val SUBMIT_SUCCESS_MESSAGE = "맹세가 완료됐어요 🔥"
private const val REJECT_SUCCESS_MESSAGE = "도전장을 거절했어요"

@KoinViewModel
class OathViewModel(
    @InjectedParam private val challengeId: Long,
    private val challengeRepository: ChallengeRepository,
    private val userInfoRepository: UserInfoRepository,
) : ViewModel() {

    // 조회 파이프라인 밖에 둬서 재조회해도 작성 중이던 미션·서명이 남는다.
    private val _myMission = MutableStateFlow("")
    private val _signature = MutableStateFlow(Signature.Empty)
    private val _isSubmitting = MutableStateFlow(false)
    private val _isRejecting = MutableStateFlow(false)
    private val _myPoints = MutableStateFlow<Long?>(null)

    // 이미 처리된 도전장이라 거부된 거면 서버 문구 대신 교체 문구를 띄워야 해서, 재조회 결과를 본 뒤에 낸다.
    private val _pendingFailureMessage = MutableStateFlow<String?>(null)

    private val _modalEffect = MutableStateFlow<OathModalEffect>(OathModalEffect.Hidden)
    val modalEffect: StateFlow<OathModalEffect> = _modalEffect.asStateFlow()

    private val _uiEffect = MutableSharedFlow<OathUiEffect>()
    val uiEffect: SharedFlow<OathUiEffect> = _uiEffect.asSharedFlow()

    val uiState: TriggerStateFlow<OathUiState> = oathFlow()
        .triggerStateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = OathUiState.Loading,
        )

    fun retry() {
        uiState.restart()
    }

    fun updateMyMission(value: String) {
        _myMission.update { value.take(MAX_OATH_MISSION_LENGTH) }
    }

    fun updateSignature(value: Signature) {
        _signature.update { value }
    }

    fun submit() {
        uiState.withData<OathUiState.Data> { data ->
            if (!data.canSubmit) return

            _isSubmitting.update { true }

            viewModelScope.launch {
                challengeRepository.acceptChallenge(
                    challengeId = challengeId,
                    myMission = data.myMission.trim(),
                    signature = data.signature,
                    onSuccess = { closeWithMessage(SUBMIT_SUCCESS_MESSAGE) },
                    onError = { message ->
                        _isSubmitting.update { false }
                        reloadAfterFailure(message)
                    },
                )
            }
        }
    }

    fun requestReject() {
        uiState.withData<OathUiState.Data> { data ->
            if (!data.canReject) return
            _modalEffect.update { OathModalEffect.RejectConfirm(data.rejectCounterpartNickname) }
        }
    }

    fun confirmReject() {
        uiState.withData<OathUiState.Data> { data ->
            if (!data.canReject) return

            _isRejecting.update { true }
            _modalEffect.update { modal -> (modal as? OathModalEffect.RejectConfirm)?.copy(isLoading = true) ?: modal }

            viewModelScope.launch {
                challengeRepository.rejectChallenge(
                    challengeId = challengeId,
                    onSuccess = {
                        hideModal()
                        closeWithMessage(REJECT_SUCCESS_MESSAGE)
                    },
                    onError = { message ->
                        hideModal()
                        _isRejecting.update { false }
                        reloadAfterFailure(message)
                    },
                )
            }
        }
    }

    /** 제출·거절 중에는 결과를 모른 채 화면을 잃게 되므로 이탈 자체를 막는다. */
    fun requestExit() {
        uiState.withData<OathUiState.Data> { data ->
            if (data.isBusy) return

            if (data.isDirty) {
                _modalEffect.update { OathModalEffect.ExitConfirm }
                return
            }
        }

        navigateBack()
    }

    fun confirmExit() {
        dismiss()
        navigateBack()
    }

    /** 거절 요청 중에는 결과를 모른 채 다이얼로그를 닫지 못하게 한다. */
    fun dismiss() {
        _modalEffect.update { modal ->
            if (modal is OathModalEffect.RejectConfirm && modal.isLoading) modal else OathModalEffect.Hidden
        }
    }

    private fun hideModal() {
        _modalEffect.update { OathModalEffect.Hidden }
    }

    private fun oathFlow(): Flow<OathUiState> = channelFlow {
        uiState.withData<OathUiState.Error> { send(OathUiState.Loading) }
        refreshMyPoints()

        challengeRepository.getChallengeDetail(
            challengeId = challengeId,
            onError = onError@{ message ->
                uiState.withData<OathUiState.Data> {
                    showMessage(takePendingFailureMessage() ?: message)
                    return@onError
                }
                trySend(OathUiState.Error(message))
            },
        ).collectLatest { detail ->
            // 폼을 한 번도 그리지 않고 로딩에서 바로 넘긴다
            val unanswerableMessage = detail.unanswerableMessage()
            if (unanswerableMessage != null) {
                takePendingFailureMessage()
                send(OathUiState.Unanswerable(challengeId = challengeId, message = unanswerableMessage))
                return@collectLatest
            }
            takePendingFailureMessage()?.let(::showMessage)

            val now = nowKst()
            combine(
                _myMission,
                _signature,
                _isSubmitting,
                _isRejecting,
                _myPoints,
            ) { myMission, signature, isSubmitting, isRejecting, myPoints ->
                OathUiState.Data(
                    detail = detail,
                    now = now,
                    myMission = myMission,
                    signature = signature,
                    isSubmitting = isSubmitting,
                    myPoints = myPoints,
                    isRejecting = isRejecting,
                )
            }.collect(::send)
        }
    }

    // 잔액 부족(705)이면 잔액이, 이미 처리됨(700)이면 도전장 상태가 낡았다 — 둘 다 재조회가 받는다
    private fun reloadAfterFailure(message: String) {
        _pendingFailureMessage.update { message }
        uiState.restart()
    }

    private fun takePendingFailureMessage(): String? = _pendingFailureMessage.getAndUpdate { null }

    private fun closeWithMessage(message: String) {
        // 화면이 닫히기 전에 메시지가 먼저 나가야 해서 한 코루틴에서 순서대로 보낸다.
        viewModelScope.launch {
            _uiEffect.emit(OathUiEffect.ShowMessage(message))
            _uiEffect.emit(OathUiEffect.NavigateBack)
        }
    }

    // 잔액은 캐시하지 않는다. 실패하면 null 로 두고 부족 판정을 서버(705)에 맡긴다
    private fun refreshMyPoints() {
        viewModelScope.launch {
            userInfoRepository.getMyPoints(onError = {}).collect { points -> _myPoints.update { points } }
        }
    }

    private fun navigateBack() {
        viewModelScope.launch {
            _uiEffect.emit(OathUiEffect.NavigateBack)
        }
    }

    private fun showMessage(message: String) {
        viewModelScope.launch {
            _uiEffect.emit(OathUiEffect.ShowMessage(message))
        }
    }
}
