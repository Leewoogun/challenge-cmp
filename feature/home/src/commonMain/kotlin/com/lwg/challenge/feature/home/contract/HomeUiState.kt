@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.lwg.challenge.feature.home.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.lwg.challenge.domain.model.ActiveChallenge
import com.lwg.challenge.domain.model.ActiveChallengeStatus
import com.lwg.challenge.domain.model.UserRecord
import com.lwg.challenge.domain.model.challenge.ChallengeMember
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.challenge.ReceivedChallenge
import com.lwg.challenge.domain.model.challenge.RejectRule
import com.lwg.challenge.domain.model.challenge.WaitingChallenge
import com.lwg.challenge.domain.model.user.UserInfo
import com.lwg.challenge.ui.components.card.component.MemberAvatar
import com.lwg.challenge.ui.components.card.component.MemberAvatarDot
import com.lwg.challenge.utils.datetime.KST
import com.lwg.challenge.utils.datetime.toRelativeKoreanString
import com.lwg.challenge.utils.isDebug
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toInstant
import kotlin.time.Duration.Companion.hours

@Stable
sealed interface HomeUiState {

    val hasUnreadNotification: Boolean get() = false

    /** debug 빌드에서만 노출하는 현재 로그인 계정 표기. release 에서는 null. */
    val debugAccountLabel: String? get() = null

    @Immutable
    data object Loading : HomeUiState

    @Immutable
    data class Data(
        val record: UserRecord,
        val challenges: List<ActiveChallenge>,
        val now: LocalDateTime,
        val userInfo: UserInfo? = null,
        val receivedChallenges: List<ReceivedChallenge> = emptyList(),
        val waitingChallenges: List<WaitingChallenge> = emptyList(),
        val unreadCount: Int = 0,
        val inFlightIds: Set<Long> = emptySet(),
    ) : HomeUiState {

        private val receivedAvatars: Map<Long, List<MemberAvatar>> =
            receivedChallenges.associate { it.challengeId to it.members.map(::responseAvatarOf) }

        private val waitingAvatars: Map<Long, List<MemberAvatar>> =
            waitingChallenges.associate { it.challengeId to it.members.map(::responseAvatarOf) }

        val inProgressChallenges: List<ActiveChallenge> =
            challenges.filter { it.status == ActiveChallengeStatus.IN_PROGRESS }

        val completedChallenges: List<ActiveChallenge> =
            challenges.filter { it.status == ActiveChallengeStatus.COMPLETED }

        val isInProgressEmpty: Boolean get() = inProgressChallenges.isEmpty()

        override val hasUnreadNotification: Boolean get() = unreadCount > 0

        val isRecordMuted: Boolean get() = record.isEmpty
        val streakText: String
            get() = if (record.currentStreak > 0) "${record.currentStreak}🔥" else "0"

        fun deadlineTextOf(challenge: ActiveChallenge): String =
            challenge.deadline.toRelativeKoreanString(now)

        fun deadlineTextOf(challenge: ReceivedChallenge): String =
            challenge.deadline.toRelativeKoreanString(now)

        /** 마감 1시간 이하면 강조 색으로 바꾼다. */
        fun isUrgent(challenge: ReceivedChallenge): Boolean =
            (challenge.deadline.toInstant(KST) - now.toInstant(KST)) <= 1.hours

        fun isActionable(challenge: ReceivedChallenge): Boolean =
            challenge.challengeId !in inFlightIds

        fun participantCountLabelOf(challenge: ReceivedChallenge): String? =
            if (challenge.participantCount >= 3) "나 포함 ${challenge.participantCount}명" else null

        fun avatarsOf(challenge: ReceivedChallenge): List<MemberAvatar> =
            receivedAvatars[challenge.challengeId].orEmpty()

        /** 다른 초대자가 2명까지면 이름으로, 그보다 많으면 수로 센다. 1:1 은 줄째 없다. */
        fun responseSummaryOf(challenge: ReceivedChallenge): String? {
            val members = challenge.members
            if (members.isEmpty()) return null
            val signed = members.filter { it.response == ParticipantResponse.SIGNED }
            val waiting = members.filter { it.response == ParticipantResponse.WAITING }
            return if (members.size <= 2) {
                (signed.map { "${it.nickname} 수락" } + waiting.map { "${it.nickname} 대기" }).joinToString(" · ")
            } else {
                "${signed.size}명 수락 · ${waiting.size}명 대기"
            }
        }

        /** 1:1 과 남은 사람끼리 규칙은 내 거절이 남의 판을 깨지 않아 바로 거절한다. */
        fun needsRejectConfirm(challenge: ReceivedChallenge): Boolean =
            challenge.rejectRule == RejectRule.CANCEL_ALL && challenge.participantCount >= 3

        fun rejectConfirmMessageOf(challenge: ReceivedChallenge): String =
            "이 도전장은 한 명이라도 거절하면 파기돼요. " +
                "거절하면 ${challenge.opponent.nickname} 포함 모두의 챌린지가 사라져요."

        val isWaitingSectionVisible: Boolean get() = waitingChallenges.isNotEmpty()

        fun deadlineTextOf(challenge: WaitingChallenge): String =
            challenge.deadline.toRelativeKoreanString(now)

        /** 인원은 거절자까지 센다 — 카드 스택도 거절자를 흐리게 남긴다. */
        fun waitingTitleOf(challenge: WaitingChallenge): String {
            val total = challenge.members.size + 1
            return if (challenge.sentByMe) {
                val first = challenge.members.first().nickname
                if (total == 2) "vs $first" else "vs $first 외 ${total - 2}명"
            } else {
                val challenger = challenge.members.firstOrNull { it.isChallenger } ?: challenge.members.first()
                "${challenger.nickname}의 도전장 · ${total}명"
            }
        }

        /** 서명 수에는 나(항상 서명)를 더한다. */
        fun waitingSummaryOf(challenge: WaitingChallenge): String {
            val members = challenge.members
            val total = members.size + 1
            if (total == 2) return "${members.first().nickname}의 응답을 기다리는 중"
            val signed = members.count { it.response == ParticipantResponse.SIGNED } + 1
            val rejected = members.count { it.response == ParticipantResponse.REJECTED }
            val base = "$signed/${total}명 서명"
            return if (rejected > 0) "$base · ${rejected}명 거절" else base
        }

        fun avatarsOf(challenge: WaitingChallenge): List<MemberAvatar> =
            waitingAvatars[challenge.challengeId].orEmpty()

        /** 버튼은 상세에만 둔다. 홈은 가능하다는 사실만 알린다. 신청자 조건은 서버 판정에 이미 들어 있다. */
        fun isStartNowHintVisible(challenge: WaitingChallenge): Boolean = challenge.canStartNow

        override val debugAccountLabel: String? get() = if (isDebug) userInfo?.nickname else null
    }
}

private fun responseAvatarOf(member: ChallengeMember): MemberAvatar = MemberAvatar(
    nickname = member.nickname,
    profileImageUrl = member.profileImageUrl,
    dot = when (member.response) {
        ParticipantResponse.SIGNED -> MemberAvatarDot.SUCCESS
        ParticipantResponse.WAITING -> MemberAvatarDot.WARNING
        ParticipantResponse.REJECTED -> MemberAvatarDot.ERROR
    },
    dimmed = member.response == ParticipantResponse.REJECTED,
)
