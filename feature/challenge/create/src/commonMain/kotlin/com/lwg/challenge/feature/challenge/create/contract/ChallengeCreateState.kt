package com.lwg.challenge.feature.challenge.create.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.friend.Friend
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.ui.components.CtaNotice
import com.lwg.challenge.ui.components.CtaNoticeTone
import com.lwg.challenge.ui.components.contractText
import com.lwg.challenge.ui.components.formatPoint
import com.lwg.challenge.ui.components.formatPointBalance
import com.lwg.challenge.utils.datetime.kstDeadlineHintText
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/** 미션 / 내기 입력 최대 길이. */
const val MAX_INPUT_LENGTH = 100

/** 함께할 수 있는 친구 수 상한(나 포함 5명). */
const val MAX_INVITEES = 4

/** 포인트 입력 자릿수 상한. 표시 폭을 지키려는 값이라 잔액 상한과는 별개다. */
const val MAX_POINT_DIGITS = 9

/** [MAX_POINT_DIGITS] 자리로 쓸 수 있는 가장 큰 금액. 더하기 버튼이 자릿수를 넘기지 않게 막는다. */
const val MAX_POINT_AMOUNT = 999_999_999L

@Stable
sealed interface ChallengeCreateUiState {

    val step: ChallengeCreateStep

    @Immutable
    data object Loading : ChallengeCreateUiState {
        override val step: ChallengeCreateStep
            get() = ChallengeCreateStep.FRIEND_PICK
    }

    @Immutable
    data class FriendPick(
        val friends: List<Friend>,
        val selectedFriendIds: List<Long>,
        val loadFailed: Boolean,
    ) : ChallengeCreateUiState {

        override val step: ChallengeCreateStep
            get() = ChallengeCreateStep.FRIEND_PICK

        val isFriendsEmpty: Boolean get() = friends.isEmpty() && !loadFailed

        val isMaxReached: Boolean get() = selectedFriendIds.size >= MAX_INVITEES

        val canProceed: Boolean get() = selectedFriendIds.isNotEmpty()

        val notices: List<CtaNotice>
            get() = if (isMaxReached) MAX_REACHED_NOTICES else emptyList()

        val ctaText: String
            get() = when (selectedFriendIds.size) {
                0 -> "친구를 골라 주세요"
                1 -> "${friends.find { it.userId == selectedFriendIds.single() }?.nickname.orEmpty()}에게 걸기"
                else -> "${selectedFriendIds.size}명에게 걸기"
            }

        fun isSelected(friend: Friend): Boolean = friend.userId in selectedFriendIds

        // 상한에 닿아도 고른 행은 눌러서 뺄 수 있어야 한다
        fun isSelectable(friend: Friend): Boolean = isSelected(friend) || !isMaxReached
    }

    @Immutable
    data class MissionInput(
        val myMission: String,
    ) : ChallengeCreateUiState {

        override val step: ChallengeCreateStep
            get() = ChallengeCreateStep.MISSION

        val canProceed: Boolean get() = isMissionValid(myMission)

        val myMissionCount: Int get() = myMission.trim().length

        val myMissionCounterText: String get() = "$myMissionCount/$MAX_INPUT_LENGTH"

        val isMyMissionAtMax: Boolean get() = myMissionCount >= MAX_INPUT_LENGTH
    }

    @Immutable
    data class BetInput(
        val betType: BetType,
        val penalty: String,
        val betPointInput: String,
        val myPoints: Long?,
        /** 초과 거절마다 1 씩 올라가 Composable 흔들림 애니메이션을 트리거한다. */
        val overflowFeedbackKey: Int = 0,
        /** 초과 거절 후 2초간 true — 금액·막대·한 줄을 error 색으로 그린다. */
        val isOverflowFeedback: Boolean = false,
        val isCheckingEligibility: Boolean = false,
    ) : ChallengeCreateUiState {

        override val step: ChallengeCreateStep
            get() = ChallengeCreateStep.BET

        val isPointBet: Boolean get() = betType == BetType.POINT

        val title: String get() = if (isPointBet) "얼마씩 걸까요? 😈" else "진 사람은 뭘 할까요? 😈"

        // 조회에 실패하면 상한 검사를 서버(700)에 맡기고 `—` 로 둔다
        val myPointsText: String get() = myPoints?.let(::formatPointBalance) ?: "—"

        // 0 이하면 걸 수 있는 금액이 없어 키패드 대신 부족 카드를 보인다
        val isPointBalanceExhausted: Boolean get() = isPointBet && myPoints != null && myPoints <= 0

        val betPointAmount: Long get() = betPointInput.toLongOrNull() ?: 0L

        val betPointAmountText: String get() = formatPoint(betPointAmount)

        val isBetPointEmpty: Boolean get() = betPointAmount == 0L

        /** 건 비율 막대: 금액 ÷ 잔액. 잔액 미확인이면 0. */
        val barRatio: Float
            get() = myPoints?.let { if (it > 0) (betPointAmount.toFloat() / it).coerceIn(0f, 1f) else 0f } ?: 0f

        /** 입력 중 미리보기일 뿐이고 실제 차감은 서버가 검증한다. 넘는 입력은 거절돼 음수가 되지 않는다. */
        val remainingPoints: Long? get() = myPoints?.let { it - betPointAmount }

        val remainingPointsText: String get() = remainingPoints?.let(::formatPoint) ?: "—"

        val canProceed: Boolean get() = !isCheckingEligibility && isBetValid(betType, penalty, betPointInput, myPoints)

        val penaltyCount: Int get() = penalty.trim().length

        val penaltyCounterText: String get() = "$penaltyCount/$MAX_INPUT_LENGTH"

        val isPenaltyAtMax: Boolean get() = penaltyCount >= MAX_INPUT_LENGTH
    }

    @Immutable
    data class DeadlineInput(
        val challengeDate: LocalDate,
        val today: LocalDate,
        val selectableDates: ClosedRange<LocalDate>,
    ) : ChallengeCreateUiState {

        override val step: ChallengeCreateStep
            get() = ChallengeCreateStep.DEADLINE

        val tomorrow: LocalDate get() = today.plus(1, DateTimeUnit.DAY)

        val selectedDeadlineOption: DeadlineOption
            get() = when (challengeDate) {
                today -> DeadlineOption.TODAY
                tomorrow -> DeadlineOption.TOMORROW
                else -> DeadlineOption.CUSTOM
            }

        /** 어느 카드를 골랐든 같은 자리에 고른 마감 한 줄. */
        val deadlineText: String get() = kstDeadlineHintText(challengeDate)

        val canProceed: Boolean get() = challengeDate in selectableDates
    }

    @Immutable
    data class Oath(
        val opponents: List<Friend>,
        val myMission: String,
        val bet: Bet,
        val deadlineText: String,
        val signature: Signature,
        val isSubmitting: Boolean,
        val isCheckingEligibility: Boolean = false,
        /** 포인트 내기일 때 하단 안내. 직접 적기면 비어 있다. ViewModel 이 구성한다. */
        val notices: List<CtaNotice>,
    ) : ChallengeCreateUiState {

        override val step: ChallengeCreateStep
            get() = ChallengeCreateStep.OATH

        val isGroup: Boolean get() = opponents.size >= 2

        val isPointBet: Boolean get() = bet is Bet.Point

        val partyLabel: String get() = if (isGroup) "함께하는 사람" else "대결 상대"

        val partyText: String get() = opponents.joinToString("·") { it.nickname }

        val betText: String get() = bet.contractText

        /**
         * 유효 서명 판정은 "획 ≥ 1개" 뿐이다 — 서버 검증과 규칙이 갈라지면 클라를 통과한 서명이
         * 서버에서 거부된다.
         */
        val canSubmit: Boolean get() = !isBusy && !signature.isEmpty

        val isBusy: Boolean get() = isSubmitting || isCheckingEligibility
    }
}

/** 위저드에서 사용자가 입력한 값. 단계를 오가도 유지되도록 ViewModel 이 들고 있는다. */
internal data class UserInputState(
    val step: ChallengeCreateStep = ChallengeCreateStep.FRIEND_PICK,
    /** 고른 순서 그대로 서버 `opponentIds` 순서가 된다. */
    val selectedFriends: List<Friend> = emptyList(),
    val myMission: String = "",
    /** 토글로 오가도 반대쪽 입력값은 지우지 않는다. 보낼 때는 [betType] 쪽만 쓴다. */
    val betType: BetType = BetType.POINT,
    val penalty: String = "",
    /** 숫자만 담는다. 쉼표는 표시할 때만 붙인다. */
    val betPointInput: String = "",
    val today: LocalDate,
    val challengeDate: LocalDate,
    val signature: Signature = Signature.Empty,
    val isSubmitting: Boolean = false,
    /** 금액 단계 `다음`·제출 직전의 걸 수 있는지 조회 중. 그동안 두 버튼을 잠근다. */
    val isCheckingEligibility: Boolean = false,
    /** 진입 시 미리 고를 친구. 친구 목록과 대조하기 전까지만 값이 있다. */
    val pendingPreselectedFriendId: Long? = null,
) {
    val selectableDates: ClosedRange<LocalDate> get() = selectableDatesFrom(today)

    val bet: Bet
        get() = when (betType) {
            BetType.TEXT -> Bet.Text(penalty.trim())
            BetType.POINT -> Bet.Point(betPointInput.toLongOrNull() ?: 0L)
        }

    /** 지금 단계의 입력만 본다. 앞 단계 값은 그 단계를 떠날 때 이미 검사했다. */
    fun canLeaveCurrentStep(myPoints: Long?): Boolean = !isSubmitting && !isCheckingEligibility && when (step) {
        ChallengeCreateStep.FRIEND_PICK -> selectedFriends.isNotEmpty()
        ChallengeCreateStep.MISSION -> isMissionValid(myMission)
        ChallengeCreateStep.BET -> isBetValid(betType, penalty, betPointInput, myPoints)
        ChallengeCreateStep.DEADLINE -> challengeDate in selectableDates
        ChallengeCreateStep.OATH -> false
    }
}

// 입력 단계에서 이미 거절하지만 다음 버튼의 안전장치로 한 번 더 본다. 잔액을 모르면 서버에 맡긴다
internal fun isPointOverBalance(betPointInput: String, myPoints: Long?): Boolean {
    val amount = betPointInput.toLongOrNull() ?: return false
    return myPoints != null && amount > myPoints
}

private fun isMissionValid(myMission: String): Boolean = myMission.trim().length in 1..MAX_INPUT_LENGTH

private fun isBetValid(betType: BetType, penalty: String, betPointInput: String, myPoints: Long?): Boolean =
    when (betType) {
        BetType.TEXT -> penalty.trim().length in 1..MAX_INPUT_LENGTH
        BetType.POINT -> (betPointInput.toLongOrNull() ?: 0L) >= 1 && !isPointOverBalance(betPointInput, myPoints)
    }

/** 붙여넣은 쉼표·공백·글자는 버리고 앞자리 0 을 지운다. */
internal fun sanitizePointInput(value: String): String =
    value.filter(Char::isDigit).trimStart('0').take(MAX_POINT_DIGITS)

/** 서버와 같은 규칙 — 월 단위 덧셈은 말일을 clamp 한다(11/30 + 3개월 = 2/28). */
internal fun selectableDatesFrom(today: LocalDate): ClosedRange<LocalDate> =
    today..today.plus(3, DateTimeUnit.MONTH)

// get() 이 매번 새 List 를 만들면 하단 바 skipping 이 깨져 상수로 고정한다
private val MAX_REACHED_NOTICES = listOf(
    CtaNotice("더 고를 수 없어요", CtaNoticeTone.WARNING),
)

/** 내기 종류 칩. 선언 순서가 칩 순서다. 기본은 포인트지만 금액이 비어 있어 1 이상 넣어야 넘어간다. */
enum class BetType(val label: String) {
    POINT("포인트 걸기"),
    TEXT("직접 적기"),
}

/** 마감 카드 3종. 선택 강조는 선택한 날짜에서 파생한다. */
enum class DeadlineOption(val label: String) {
    TODAY("오늘 자정"),
    TOMORROW("내일 자정"),
    CUSTOM("날짜 선택"),
}

/** 한 화면에 결정 하나. 진행 바 칸 수가 이 순서와 개수를 따른다. */
enum class ChallengeCreateStep {
    FRIEND_PICK,
    MISSION,
    BET,
    DEADLINE,
    OATH,
}
