@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.lwg.challenge.feature.challenge.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lwg.challenge.domain.model.challenge.ChallengeCreateInput
import com.lwg.challenge.domain.model.friend.Friend
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.domain.repository.FriendsRepository
import com.lwg.challenge.domain.repository.UserInfoRepository
import com.lwg.challenge.domain.usecase.CreateChallengeUseCase
import com.lwg.challenge.feature.challenge.create.contract.BetType
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateModalEffect
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateStep
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateUiEffect
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateUiState
import com.lwg.challenge.feature.challenge.create.contract.MAX_INPUT_LENGTH
import com.lwg.challenge.feature.challenge.create.contract.MAX_INVITEES
import com.lwg.challenge.feature.challenge.create.contract.UserInputState
import com.lwg.challenge.feature.challenge.create.contract.sanitizePointInput
import com.lwg.challenge.feature.challenge.create.contract.selectableDatesFrom
import com.lwg.challenge.utils.datetime.endOfDayText
import com.lwg.challenge.utils.datetime.nowKst
import com.lwg.challenge.utils.flow.TriggerStateFlow
import com.lwg.challenge.utils.flow.triggerStateIn
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onEmpty
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam

@KoinViewModel
class ChallengeCreateViewModel(
    @InjectedParam preselectedFriendId: Long?,
    friendsRepository: FriendsRepository,
    private val userInfoRepository: UserInfoRepository,
    private val createChallengeUseCase: CreateChallengeUseCase,
    private val now: () -> LocalDateTime = ::nowKst,
) : ViewModel() {

    private val _friendListLoadFailed = MutableStateFlow(false)
    private val _myPoints = MutableStateFlow<Long?>(null)
    private val _userInputForm = MutableStateFlow(
        now().date.let { today ->
            UserInputState(today = today, challengeDate = today, pendingPreselectedFriendId = preselectedFriendId)
        },
    )

    private val friendsFlow = friendsRepository
        .getFriendList(
            onError = { message ->
                _friendListLoadFailed.update { true }
                showMessage(message)
            },
        )
        .onStart { _friendListLoadFailed.update { false } }
        .onEmpty { emit(emptyList()) }
        .onEach { friends -> resolvePreselectedFriend(friends) }

    val uiState: TriggerStateFlow<ChallengeCreateUiState> =
        combine(friendsFlow, _userInputForm, _friendListLoadFailed, _myPoints) { friends, form, friendListLoadFailed, myPoints ->
            form.toUiState(friends, friendListLoadFailed, myPoints)
        }.onStart { refreshMyPoints() }.triggerStateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(0),
            initialValue = ChallengeCreateUiState.Loading,
        )

    private val _uiEffect = MutableSharedFlow<ChallengeCreateUiEffect>()
    val uiEffect: SharedFlow<ChallengeCreateUiEffect> = _uiEffect.asSharedFlow()

    private val _modalEffect = MutableStateFlow<ChallengeCreateModalEffect>(ChallengeCreateModalEffect.Hidden)
    val modalEffect: StateFlow<ChallengeCreateModalEffect> = _modalEffect.asStateFlow()

    fun toggleFriend(friend: Friend) {
        _userInputForm.update { form ->
            val selected = form.selectedFriends
            when {
                selected.any { it.userId == friend.userId } ->
                    form.copy(selectedFriends = selected.filterNot { it.userId == friend.userId })

                selected.size >= MAX_INVITEES -> form

                else -> form.copy(selectedFriends = selected + friend)
            }
        }
    }

    fun goToMissionInputStep() {
        _userInputForm.update { form ->
            if (form.step == ChallengeCreateStep.FRIEND_PICK && form.selectedFriends.isNotEmpty()) {
                form.copy(step = ChallengeCreateStep.MISSION_INPUT)
            } else {
                form
            }
        }
    }

    fun goToOathStep() {
        _userInputForm.update { form ->
            if (form.step == ChallengeCreateStep.MISSION_INPUT && form.canProceedToOath(_myPoints.value)) {
                form.copy(step = ChallengeCreateStep.OATH)
            } else {
                form
            }
        }
    }

    fun goToPreviousStep() {
        _userInputForm.update { form ->
            if (form.isSubmitting) return@update form
            when (form.step) {
                ChallengeCreateStep.OATH -> form.copy(step = ChallengeCreateStep.MISSION_INPUT)
                ChallengeCreateStep.MISSION_INPUT -> form.copy(step = ChallengeCreateStep.FRIEND_PICK)
                ChallengeCreateStep.FRIEND_PICK -> form
            }
        }
    }

    fun updateMyMission(value: String) {
        _userInputForm.update { it.copy(myMission = value.take(MAX_INPUT_LENGTH)) }
    }

    fun updatePenalty(value: String) {
        _userInputForm.update { it.copy(penalty = value.take(MAX_INPUT_LENGTH)) }
    }

    fun selectBetType(type: BetType) {
        _userInputForm.update { it.copy(betType = type) }
    }

    fun updateBetPoint(value: String) {
        _userInputForm.update { it.copy(betPointInput = sanitizePointInput(value)) }
    }

    fun selectChallengeDate(date: LocalDate) {
        _userInputForm.update { it.copy(challengeDate = date) }
        _modalEffect.update { ChallengeCreateModalEffect.Hidden }
    }

    fun openDeadlineCalendar() {
        _modalEffect.update { ChallengeCreateModalEffect.DeadlineCalendar }
    }

    fun dismissModal() {
        _modalEffect.update { ChallengeCreateModalEffect.Hidden }
    }

    fun updateSignature(value: Signature) {
        _userInputForm.update { it.copy(signature = value) }
    }

    fun clearSignature() {
        _userInputForm.update { it.copy(signature = Signature.Empty) }
    }

    fun retryLoadFriends() {
        uiState.restart()
    }

    fun submit() {
        val form = _userInputForm.value
        if (form.selectedFriends.isEmpty()) return
        // 빈 서명은 서버가 거부한다 — 요청을 내보내기 전에 막는다.
        if (form.signature.isEmpty) return
        if (form.isSubmitting) return

        _userInputForm.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            createChallengeUseCase(
                input = ChallengeCreateInput(
                    opponentIds = form.selectedFriends.map { it.userId },
                    myMission = form.myMission.trim(),
                    bet = form.bet,
                    challengeDate = form.challengeDate,
                    signature = form.signature,
                ),
                onSuccess = { navigateBack() },
                onError = { message ->
                    // 실패 원인이 자정을 넘겨 범위 밖이 된 날짜일 수 있어 "오늘" 기준을 다시 잡는다
                    _userInputForm.update { current ->
                        val today = now().date
                        current.copy(
                            isSubmitting = false,
                            today = today,
                            challengeDate = current.challengeDate.takeIf { it in selectableDatesFrom(today) } ?: today,
                        )
                    }
                    showMessage(message)
                    // 잔액 부족 거부면 다른 기기에서 잔액이 바뀐 것이라 화면 잔액이 낡았다
                    refreshMyPoints()
                },
            )
        }
    }

    // 잔액은 캐시하지 않는다. 실패하면 null 로 두고 상한 검사를 서버에 맡긴다
    private fun refreshMyPoints() {
        viewModelScope.launch {
            userInfoRepository.getMyPoints(onError = {}).collect { points -> _myPoints.update { points } }
        }
    }

    // 대조는 첫 로드 1회뿐이다 — 재구독(WhileSubscribed)이 사용자가 바꾼 입력을 덮지 않게 한다
    private fun resolvePreselectedFriend(friends: List<Friend>) {
        _userInputForm.update { form ->
            val friendId = form.pendingPreselectedFriendId ?: return@update form
            form.copy(
                pendingPreselectedFriendId = null,
                selectedFriends = listOfNotNull(friends.find { it.userId == friendId }),
            )
        }
    }

    private fun navigateBack() {
        viewModelScope.launch {
            _uiEffect.emit(ChallengeCreateUiEffect.NavigateBack)
        }
    }

    private fun showMessage(message: String) {
        viewModelScope.launch {
            _uiEffect.emit(ChallengeCreateUiEffect.ShowMessage(message))
        }
    }

    private fun UserInputState.toUiState(
        friends: List<Friend>,
        friendListLoadFailed: Boolean,
        myPoints: Long?,
    ): ChallengeCreateUiState {
        // 대조 전에 아무도 안 고른 CTA 가 잠깐이라도 보이지 않게 한다
        if (pendingPreselectedFriendId != null) return ChallengeCreateUiState.Loading

        return when (step) {
            ChallengeCreateStep.FRIEND_PICK -> ChallengeCreateUiState.FriendPick(
                friends = friends,
                selectedFriendIds = selectedFriends.map { it.userId },
                loadFailed = friendListLoadFailed,
            )

            ChallengeCreateStep.MISSION_INPUT -> ChallengeCreateUiState.MissionInput(
                myMission = myMission,
                penalty = penalty,
                challengeDate = challengeDate,
                today = today,
                selectableDates = selectableDates,
                betType = betType,
                betPointInput = betPointInput,
                myPoints = myPoints,
            )

            ChallengeCreateStep.OATH -> ChallengeCreateUiState.Oath(
                opponents = selectedFriends,
                myMission = myMission,
                bet = bet,
                deadlineText = endOfDayText(challengeDate),
                signature = signature,
                isSubmitting = isSubmitting,
            )
        }
    }
}
