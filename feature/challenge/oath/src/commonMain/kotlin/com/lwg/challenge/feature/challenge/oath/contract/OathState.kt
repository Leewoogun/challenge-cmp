package com.lwg.challenge.feature.challenge.oath.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.lwg.challenge.domain.model.challenge.ChallengeDetail
import com.lwg.challenge.domain.model.challenge.ChallengeParticipant
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.challenge.RejectRule
import com.lwg.challenge.domain.model.signature.Signature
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

    @Immutable
    data class Data(
        val detail: ChallengeDetail,
        val now: LocalDateTime,
        val myMission: String,
        val signature: Signature,
        val isSubmitting: Boolean,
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
                when (detail.rejectRule) {
                    RejectRule.CANCEL_ALL -> "아직 ${waitingCount}명이 응답하지 않았어. 모두 수락하면 시작돼"
                    RejectRule.CONTINUE ->
                        "아직 ${waitingCount}명이 응답하지 않았어. 모두 응답하거나 신청자가 먼저 시작하면 시작돼"
                }
            }

        val deadlineText: String get() = detail.deadline.toRelativeKoreanString(now)

        val myMissionCount: Int get() = myMission.trim().length

        val myMissionCounterText: String get() = "$myMissionCount/$MAX_OATH_MISSION_LENGTH"

        val isMyMissionAtMax: Boolean get() = myMissionCount >= MAX_OATH_MISSION_LENGTH

        /** 서명 유효성은 서버와 같은 "획 ≥ 1개" 만 본다. */
        val canSubmit: Boolean
            get() = !isSubmitting &&
                myMissionCount in 1..MAX_OATH_MISSION_LENGTH &&
                !signature.isEmpty

        /** 아무것도 안 쓴 채 나가는 사람에게까지 이탈 확인을 묻지 않는다. */
        val isDirty: Boolean get() = myMission.isNotBlank() || !signature.isEmpty
    }
}
