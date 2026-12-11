package com.lwg.challenge.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lwg.challenge.domain.repository.ChallengeRepository
import com.lwg.challenge.domain.usecase.GetHomeDataUseCase
import com.lwg.challenge.feature.home.contract.HomeUiEffect
import com.lwg.challenge.feature.home.contract.HomeUiState
import com.lwg.challenge.domain.model.challenge.ReceivedChallenge
import com.lwg.challenge.utils.datetime.nowKst
import com.lwg.challenge.utils.flow.TriggerStateFlow
import com.lwg.challenge.utils.flow.triggerStateIn
import com.lwg.challenge.utils.flow.valueAs
import com.lwg.challenge.utils.flow.withData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class HomeViewModel(
    private val getHomeDataUseCase: GetHomeDataUseCase,
    private val challengeRepository: ChallengeRepository,
) : ViewModel() {

    private val _inFlightIds = MutableStateFlow<Set<Long>>(emptySet())

    private val _uiEffect = MutableSharedFlow<HomeUiEffect>()
    val uiEffect: SharedFlow<HomeUiEffect> = _uiEffect.asSharedFlow()

    val uiState: TriggerStateFlow<HomeUiState> =
        combine(homeStateFlow(), _inFlightIds) { state, inFlightIds ->
            when (state) {
                is HomeUiState.Data -> state.copy(inFlightIds = inFlightIds)
                HomeUiState.Loading, HomeUiState.Error -> state
            }
        }.triggerStateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(0),
            initialValue = HomeUiState.Loading,
        )

    /** 첫 조회 실패 화면의 "다시 시도". */
    fun retry() {
        uiState.restart()
    }

    fun rejectChallenge(challenge: ReceivedChallenge) {
        val challengeId = challenge.challengeId
        if (challengeId in _inFlightIds.value) return

        _inFlightIds.update { it + challengeId }

        viewModelScope.launch {
            challengeRepository.rejectChallenge(
                challengeId = challengeId,
                onSuccess = uiState::restart,
                onError = { message ->
                    showMessage(message)
                    uiState.restart()
                },
            )
            _inFlightIds.update { it - challengeId }
        }
    }

    // 기록·진행 중이 실패하면 UseCase 가 아무것도 내지 않고 끝난다(나머지는 기본값으로 흘린다).
    private fun homeStateFlow(): Flow<HomeUiState> = channelFlow {
        uiState.withData<HomeUiState.Error> { send(HomeUiState.Loading) }
        val hasShownData = uiState.valueAs<HomeUiState.Data>() != null
        // 첫 조회가 Error 로 끝나면 화면 하나로 갈음하려고, Data 가 뜰 때까지 문구를 붙잡아 둔다.
        val pendingMessages = mutableListOf<String>()
        var emitted = false

        getHomeDataUseCase(
            onError = { message ->
                if (hasShownData || emitted) showMessage(message) else pendingMessages += message
            },
        ).collect { data ->
            emitted = true
            send(
                HomeUiState.Data(
                    record = data.record,
                    challenges = data.challenges,
                    now = nowKst(),
                    userInfo = data.userInfo,
                    receivedChallenges = data.receivedChallenges,
                    waitingChallenges = data.waitingChallenges,
                    unreadCount = data.unreadCount,
                ),
            )
            pendingMessages.forEach(::showMessage)
            pendingMessages.clear()
        }

        if (!emitted && !hasShownData) send(HomeUiState.Error)
    }

    private fun showMessage(message: String) {
        viewModelScope.launch {
            _uiEffect.emit(HomeUiEffect.ShowMessage(message))
        }
    }
}
