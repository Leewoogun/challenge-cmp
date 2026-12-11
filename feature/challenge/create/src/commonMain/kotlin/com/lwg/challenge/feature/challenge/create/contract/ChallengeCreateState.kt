package com.lwg.challenge.feature.challenge.create.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.friend.Friend
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.ui.components.REJECT_RULE_TEXT
import com.lwg.challenge.ui.components.contractText
import com.lwg.challenge.ui.components.formatPoint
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

        val ctaText: String
            get() = when (selectedFriendIds.size) {
                0 -> "친구를 골라"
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
        val penalty: String,
        val challengeDate: LocalDate,
        val today: LocalDate,
        val selectableDates: ClosedRange<LocalDate>,
        val betType: BetType,
        val betPointInput: String,
        val myPoints: Long?,
    ) : ChallengeCreateUiState {

        override val step: ChallengeCreateStep
            get() = ChallengeCreateStep.MISSION_INPUT

        val isPointBet: Boolean get() = betType == BetType.POINT

        // 조회에 실패하면 상한 검사를 서버(700)에 맡기고 `—` 로 둔다
        val myPointsText: String get() = myPoints?.let(::formatPoint) ?: "—"

        val isPointOverBalance: Boolean get() = isPointOverBalance(betPointInput, myPoints)

        val pointHintText: String
            get() = if (isPointOverBalance) {
                "포인트가 부족해요. 내 포인트까지만 걸 수 있어요"
            } else {
                "모두 같은 포인트를 걸어요 · 신청하면 내 포인트에서 바로 빠져요"
            }

        val tomorrow: LocalDate get() = today.plus(1, DateTimeUnit.DAY)

        val selectedDeadlineOption: DeadlineOption
            get() = when (challengeDate) {
                today -> DeadlineOption.TODAY
                tomorrow -> DeadlineOption.TOMORROW
                else -> DeadlineOption.CUSTOM
            }

        val todayHintText: String get() = kstDeadlineHintText(today)
        val tomorrowHintText: String get() = kstDeadlineHintText(tomorrow)
        val customHintText: String
            get() = when (selectedDeadlineOption) {
                DeadlineOption.CUSTOM -> kstDeadlineHintText(challengeDate)
                DeadlineOption.TODAY, DeadlineOption.TOMORROW -> "최대 3개월"
            }

        val canProceedToOath: Boolean
            get() = isMissionInputValid(myMission, betType, penalty, betPointInput, myPoints)

        val myMissionCount: Int get() = myMission.trim().length
        val penaltyCount: Int get() = penalty.trim().length

        val myMissionCounterText: String get() = "$myMissionCount/$MAX_INPUT_LENGTH"
        val penaltyCounterText: String get() = "$penaltyCount/$MAX_INPUT_LENGTH"

        val isMyMissionAtMax: Boolean get() = myMissionCount >= MAX_INPUT_LENGTH
        val isPenaltyAtMax: Boolean get() = penaltyCount >= MAX_INPUT_LENGTH
    }

    @Immutable
    data class Oath(
        val opponents: List<Friend>,
        val myMission: String,
        val bet: Bet,
        val deadlineText: String,
        val signature: Signature,
        val isSubmitting: Boolean,
    ) : ChallengeCreateUiState {

        override val step: ChallengeCreateStep
            get() = ChallengeCreateStep.OATH

        private val isGroup: Boolean get() = opponents.size >= 2

        val partyLabel: String get() = if (isGroup) "함께하는 사람" else "대결 상대"

        val partyText: String get() = opponents.joinToString("·") { it.nickname }

        val betText: String get() = bet.contractText

        // 3명 이상이면 계약서에 규칙 문장이 실리므로 신청자도 서명 전에 규칙을 본다
        val rejectRuleLabel: String? get() = if (isGroup) REJECT_RULE_TEXT else null

        /**
         * 유효 서명 판정은 "획 ≥ 1개" 뿐이다 — 서버 검증과 규칙이 갈라지면 클라를 통과한 서명이
         * 서버에서 거부된다.
         */
        val canSubmit: Boolean get() = !isSubmitting && !signature.isEmpty
    }
}

/** 위저드에서 사용자가 입력한 값. 단계를 오가도 유지되도록 ViewModel 이 들고 있는다. */
internal data class UserInputState(
    val step: ChallengeCreateStep = ChallengeCreateStep.FRIEND_PICK,
    /** 고른 순서 그대로 서버 `opponentIds` 순서가 된다. */
    val selectedFriends: List<Friend> = emptyList(),
    val myMission: String = "",
    /** 토글로 오가도 반대쪽 입력값은 지우지 않는다. 보낼 때는 [betType] 쪽만 쓴다. */
    val betType: BetType = BetType.TEXT,
    val penalty: String = "",
    /** 숫자만 담는다. 쉼표는 표시할 때만 붙인다. */
    val betPointInput: String = "",
    val today: LocalDate,
    val challengeDate: LocalDate,
    val signature: Signature = Signature.Empty,
    val isSubmitting: Boolean = false,
    /** 진입 시 미리 고를 친구. 친구 목록과 대조하기 전까지만 값이 있다. */
    val pendingPreselectedFriendId: Long? = null,
) {
    val selectableDates: ClosedRange<LocalDate> get() = selectableDatesFrom(today)

    val bet: Bet
        get() = when (betType) {
            BetType.TEXT -> Bet.Text(penalty.trim())
            BetType.POINT -> Bet.Point(betPointInput.toLongOrNull() ?: 0L)
        }

    fun canProceedToOath(myPoints: Long?): Boolean =
        !isSubmitting && isMissionInputValid(myMission, betType, penalty, betPointInput, myPoints)
}

// 잔액 비교는 입력 검증일 뿐이다. 서버도 같은 검사를 하고, 잔액을 모르면 서버에 맡긴다
private fun isPointOverBalance(betPointInput: String, myPoints: Long?): Boolean {
    val amount = betPointInput.toLongOrNull() ?: return false
    return myPoints != null && amount > myPoints
}

private fun isMissionInputValid(
    myMission: String,
    betType: BetType,
    penalty: String,
    betPointInput: String,
    myPoints: Long?,
): Boolean {
    val isBetValid = when (betType) {
        BetType.TEXT -> penalty.trim().length in 1..MAX_INPUT_LENGTH
        BetType.POINT -> (betPointInput.toLongOrNull() ?: 0L) >= 1 && !isPointOverBalance(betPointInput, myPoints)
    }
    return myMission.trim().length in 1..MAX_INPUT_LENGTH && isBetValid
}

/** 붙여넣은 쉼표·공백·글자는 버리고 앞자리 0 을 지운다. */
internal fun sanitizePointInput(value: String): String =
    value.filter(Char::isDigit).trimStart('0').take(MAX_POINT_DIGITS)

/** 서버와 같은 규칙 — 월 단위 덧셈은 말일을 clamp 한다(11/30 + 3개월 = 2/28). */
internal fun selectableDatesFrom(today: LocalDate): ClosedRange<LocalDate> =
    today..today.plus(3, DateTimeUnit.MONTH)

/** 내기 종류 토글. 기본은 텍스트 — 들어오자마자 포인트가 선택돼 있으면 모르고 걸 수 있다. */
enum class BetType(val label: String) {
    TEXT("직접 적기"),
    POINT("포인트 걸기"),
}

/** 마감 카드 3종. 선택 강조는 선택한 날짜에서 파생한다. */
enum class DeadlineOption(val label: String) {
    TODAY("오늘 자정"),
    TOMORROW("내일 자정"),
    CUSTOM("날짜 선택"),
}

enum class ChallengeCreateStep {
    FRIEND_PICK,
    MISSION_INPUT,
    OATH,
}
