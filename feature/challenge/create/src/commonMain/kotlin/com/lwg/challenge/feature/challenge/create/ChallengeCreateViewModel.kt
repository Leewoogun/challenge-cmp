package com.lwg.challenge.feature.challenge.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lwg.challenge.domain.model.challenge.Bet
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
import com.lwg.challenge.feature.challenge.create.contract.MAX_POINT_AMOUNT
import com.lwg.challenge.feature.challenge.create.contract.UserInputState
import com.lwg.challenge.feature.challenge.create.contract.sanitizePointInput
import com.lwg.challenge.feature.challenge.create.contract.selectableDatesFrom
import com.lwg.challenge.ui.components.CtaNotice
import com.lwg.challenge.ui.components.CtaNoticeTone
import com.lwg.challenge.ui.components.formatPoint
import com.lwg.challenge.utils.datetime.endOfDayText
import com.lwg.challenge.utils.datetime.nowKst
import com.lwg.challenge.utils.flow.TriggerStateFlow
import com.lwg.challenge.utils.flow.triggerStateIn
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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

/** 초과 피드백(error 색 + 흔들림)이 꺼지기까지 시간. */
private const val OVERFLOW_FEEDBACK_DURATION_MS = 2_000L

/** 초과 거절 피드백 상태. 카운터 변화가 Composable 흔들림을 트리거하고, active 가 2초간 error 색을 유지한다. */
private data class OverflowFeedback(val key: Int = 0, val active: Boolean = false)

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
    private val _overflowFeedback = MutableStateFlow(OverflowFeedback())
    private var overflowResetJob: Job? = null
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
        combine(friendsFlow, _userInputForm, _friendListLoadFailed, _myPoints, _overflowFeedback) { friends, form, friendListLoadFailed, myPoints, overflow ->
            form.toUiState(friends, friendListLoadFailed, myPoints, overflow)
        }.triggerStateIn(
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

    fun goToNextStep() {
        moveStep { form ->
            if (form.canLeaveCurrentStep(_myPoints.value)) {
                form.copy(step = ChallengeCreateStep.entries[form.step.ordinal + 1])
            } else {
                form
            }
        }
    }

    // 단계만 옮기고 입력값은 건드리지 않는다 — 다시 앞으로 오면 그대로 남아 있다
    fun goToPreviousStep() {
        moveStep { form ->
            if (form.isSubmitting || form.step == ChallengeCreateStep.FRIEND_PICK) return@moveStep form
            form.copy(step = ChallengeCreateStep.entries[form.step.ordinal - 1])
        }
    }

    // 잔액은 거는 순간의 값이어야 해서 내기 단계에 새로 들어올 때마다 다시 받는다
    private fun moveStep(transform: (UserInputState) -> UserInputState) {
        val before = _userInputForm.value.step
        _userInputForm.update(transform)
        if (before != ChallengeCreateStep.BET && _userInputForm.value.step == ChallengeCreateStep.BET) {
            refreshMyPoints(onLoaded = ::clearBetPointIfOverBalance)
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

    fun appendBetPointDigit(digit: Int) {
        applyBetPoint(sanitizePointInput(_userInputForm.value.betPointInput + digit))
    }

    fun deleteBetPointDigit() {
        _userInputForm.update { it.copy(betPointInput = it.betPointInput.dropLast(1)) }
    }

    fun clearBetPoint() {
        _userInputForm.update { it.copy(betPointInput = "") }
    }

    fun addBetPoint(amount: Long) {
        val sum = (_userInputForm.value.betPointInput.toLongOrNull() ?: 0L) + amount
        applyBetPoint(sum.coerceAtMost(MAX_POINT_AMOUNT).toString())
    }

    // 잔액을 넘게 만드는 입력만 거절한다 — 잔액에 맞춰 채우면 사용자가 모르는 "전액" 이 된다. 잔액을 모르면 서버(700)에 맡긴다
    private fun applyBetPoint(candidate: String) {
        val myPoints = _myPoints.value
        if (myPoints != null && (candidate.toLongOrNull() ?: 0L) > myPoints) {
            triggerOverflowFeedback()
            return
        }
        _userInputForm.update { it.copy(betPointInput = candidate) }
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
    private fun refreshMyPoints(onLoaded: (Long) -> Unit = {}) {
        viewModelScope.launch {
            userInfoRepository.getMyPoints(onError = {}).collect { points ->
                _myPoints.update { points }
                onLoaded(points)
            }
        }
    }

    // 다시 들어왔더니 잔액이 줄어 있으면 비운다 — 남겨 두면 없앤 초과 상태가 되살아나고, 잔액에 맞추면 숨은 "전액" 이 된다
    private fun clearBetPointIfOverBalance(myPoints: Long) {
        if ((_userInputForm.value.betPointInput.toLongOrNull() ?: 0L) <= myPoints) return
        _userInputForm.update { it.copy(betPointInput = "") }
        triggerOverflowFeedback()
    }

    // 연속 초과 시 이전 타이머를 취소하고 다시 2초. key 가 바뀌면 Composable 이 흔들림 애니메이션을 다시 시작한다
    private fun triggerOverflowFeedback() {
        _overflowFeedback.update { OverflowFeedback(key = it.key + 1, active = true) }
        overflowResetJob?.cancel()
        overflowResetJob = viewModelScope.launch {
            delay(OVERFLOW_FEEDBACK_DURATION_MS)
            _overflowFeedback.update { it.copy(active = false) }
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
        overflow: OverflowFeedback,
    ): ChallengeCreateUiState {
        // 대조 전에 아무도 안 고른 CTA 가 잠깐이라도 보이지 않게 한다
        if (pendingPreselectedFriendId != null) return ChallengeCreateUiState.Loading

        return when (step) {
            ChallengeCreateStep.FRIEND_PICK -> ChallengeCreateUiState.FriendPick(
                friends = friends,
                selectedFriendIds = selectedFriends.map { it.userId },
                loadFailed = friendListLoadFailed,
            )

            ChallengeCreateStep.MISSION -> ChallengeCreateUiState.MissionInput(myMission = myMission)

            ChallengeCreateStep.BET -> ChallengeCreateUiState.BetInput(
                betType = betType,
                penalty = penalty,
                betPointInput = betPointInput,
                myPoints = myPoints,
                overflowFeedbackKey = overflow.key,
                isOverflowFeedback = overflow.active,
            )

            ChallengeCreateStep.DEADLINE -> ChallengeCreateUiState.DeadlineInput(
                challengeDate = challengeDate,
                today = today,
                selectableDates = selectableDates,
            )

            ChallengeCreateStep.OATH -> ChallengeCreateUiState.Oath(
                opponents = selectedFriends,
                myMission = myMission,
                bet = bet,
                deadlineText = endOfDayText(challengeDate),
                signature = signature,
                isSubmitting = isSubmitting,
                notices = buildOathNotices(bet, myPoints),
            )
        }
    }
}

/** 계약서 단계 하단 안내. 포인트 내기일 때만, 잔액 조회 실패면 잔액 줄 생략. */
private fun buildOathNotices(bet: Bet, myPoints: Long?): List<CtaNotice> {
    if (bet !is Bet.Point) return emptyList()
    return listOfNotNull(
        myPoints?.let { CtaNotice("내 포인트 ${formatPoint(it)}", CtaNoticeTone.SECONDARY) },
        CtaNotice("신청하면 ${formatPoint(bet.amount)} 포인트가 바로 빠져요", CtaNoticeTone.SECONDARY),
    )
}
