package com.lwg.challenge.feature.challenge.oath.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeDetail
import com.lwg.challenge.domain.model.challenge.ChallengeParticipant
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.ui.components.contractText
import com.lwg.challenge.ui.components.formatPoint
import com.lwg.challenge.ui.components.formatPointBalance
import com.lwg.challenge.utils.datetime.toRelativeKoreanString
import kotlinx.datetime.LocalDateTime

/** 미션 입력 최대 길이. 서버 검증(trim 기준 1~100자)과 동일한 상한. */
const val MAX_OATH_MISSION_LENGTH = 100

@Stable
sealed interface OathUiState {

    @Immutable
    data object Loading : OathUiState

    @Immutable
    data class Error(val message: String) : OathUiState

    /** 이미 응답했거나 더 응답할 수 없는 도전장. 폼을 그리지 않고 상세로 교체한다. */
    @Immutable
    data class Unanswerable(val challengeId: Long, val message: String) : OathUiState

    @Immutable
    data class Data(
        val detail: ChallengeDetail,
        val now: LocalDateTime,
        val myMission: String,
        val signature: Signature,
        val isSubmitting: Boolean,
        val myPoints: Long?,
        val isRejecting: Boolean = false,
    ) : OathUiState {

        private val others: List<ChallengeParticipant> = detail.participants.filterNot { it.isMe }

        /** 나를 뺀 계약 당사자(거절 안 한 사람), 서버 순서. 미션 행과 서명자 명단이 같은 사람을 그린다. */
        val signers: List<ChallengeParticipant> =
            others.filter { it.response != ParticipantResponse.REJECTED }

        val missionRows: List<Pair<String, String?>> = signers.map { "${it.nickname}의 미션" to it.mission }

        val rejectedNicknames: List<String> =
            others.filter { it.response == ParticipantResponse.REJECTED }.map { it.nickname }

        /** 거절자는 당사자가 아니라 세지 않는다 — 3명 중 1명이 거절하면 1:1 모양으로 돌아간다. */
        val isGroupLayout: Boolean
            get() = detail.participants.count { it.response != ParticipantResponse.REJECTED } >= 3

        private val challenger: ChallengeParticipant get() = detail.participants.first { it.isChallenger }

        /** 3명 이상이면 누가 걸었는지(= 누가 "지금 시작" 을 누를 수 있는지)가 계약 조건이라 따로 적는다. */
        val challengerNickname: String? get() = challenger.nickname.takeIf { isGroupLayout }

        val partyLabel: String get() = if (isGroupLayout) "함께하는 사람" else "대결 상대"

        val partyText: String
            get() = if (isGroupLayout) {
                (signers.map { it.nickname } + "나").joinToString("·")
            } else {
                challenger.nickname
            }

        private val waitingCount: Int get() = others.count { it.response == ParticipantResponse.WAITING }

        /** 1:1 은 수락 = 시작이라 안내하지 않는다. */
        val startNoticeText: String?
            get() = if (!isGroupLayout || waitingCount == 0) {
                null
            } else {
                "아직 ${waitingCount}명이 응답하지 않았어요"
            }

        val deadlineText: String get() = detail.deadline.toRelativeKoreanString(now)

        val betText: String get() = detail.bet.contractText

        val isPointBet: Boolean get() = detail.bet is Bet.Point

        private val pointBetAmount: Long? get() = (detail.bet as? Bet.Point)?.amount

        // 잔액 비교는 입력 검증일 뿐이다. 잔액을 모르면 서버(705)에 맡긴다
        val isPointShort: Boolean
            get() {
                val amount = pointBetAmount ?: return false
                return myPoints != null && myPoints < amount
            }

        val pointBalanceNoticeText: String?
            get() {
                if (pointBetAmount == null) return null
                val points = myPoints ?: return null
                return "내 포인트 ${formatPointBalance(points)}"
            }

        /** 차감 경고는 잔액과 무관하게 서명 직전에 알아야 해서 잔액 조회에 실패해도 남긴다. */
        val pointDeductionNoticeText: String?
            get() = pointBetAmount?.let { "서명하면 ${formatPoint(it)} 포인트가 바로 빠져요" }

        val requiredPointsText: String get() = pointBetAmount?.let(::formatPoint).orEmpty()

        val myPointsText: String get() = myPoints?.let(::formatPointBalance).orEmpty()

        val myMissionCount: Int get() = myMission.trim().length

        val myMissionCounterText: String get() = "$myMissionCount/$MAX_OATH_MISSION_LENGTH"

        val isMyMissionAtMax: Boolean get() = myMissionCount >= MAX_OATH_MISSION_LENGTH

        /** 서명과 거절이 서로 다른 결과를 서버에 보내므로 하나가 진행 중이면 둘 다 잠근다. */
        val isBusy: Boolean get() = isSubmitting || isRejecting

        // 포인트가 부족해도 거절은 남긴다 — 이 화면에서 도전장을 끝낼 유일한 수단이다
        val canReject: Boolean get() = !isBusy

        /** 거절 확인 다이얼로그의 상대. 그룹이면 나만 빠지므로 null. */
        val rejectCounterpartNickname: String? get() = challenger.nickname.takeUnless { isGroupLayout }

        /** 서명 유효성은 서버와 같은 "획 ≥ 1개" 만 본다. */
        val canSubmit: Boolean
            get() = !isBusy &&
                !isPointShort &&
                myMissionCount in 1..MAX_OATH_MISSION_LENGTH &&
                !signature.isEmpty

        /** 아무것도 안 쓴 채 나가는 사람에게까지 이탈 확인을 묻지 않는다. */
        val isDirty: Boolean get() = myMission.isNotBlank() || !signature.isEmpty
    }
}

private const val STATUS_PENDING = "PENDING"

/** 맹세를 받을 수 없는 도전장이면 상세에 도착해 띄울 문구. 받을 수 있으면 null. */
internal fun ChallengeDetail.unanswerableMessage(): String? {
    val myResponse = participants.firstOrNull { it.isMe }?.response
    return when {
        myResponse == ParticipantResponse.SIGNED -> "이미 서명한 도전장이에요"
        myResponse == ParticipantResponse.REJECTED -> "이미 거절한 도전장이에요"
        status != STATUS_PENDING -> "더 이상 응답할 수 없는 도전장이에요"
        else -> null
    }
}
