@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.lwg.challenge.feature.friends.record.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.friend.FriendChallengeStatus
import com.lwg.challenge.domain.model.friend.FriendOngoingChallenge
import com.lwg.challenge.domain.model.friend.FriendPastChallenge
import com.lwg.challenge.domain.model.friend.FriendRecord
import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.ledger.LedgerItem
import com.lwg.challenge.navigation.Route
import com.lwg.challenge.ui.components.RESULT_BOTH_LOSE_TEXT
import com.lwg.challenge.utils.datetime.KST
import com.lwg.challenge.utils.datetime.toRelativeKoreanString
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number
import kotlinx.datetime.toInstant
import kotlin.time.Duration.Companion.hours

@Stable
sealed interface FriendRecordUiState {

    @Immutable
    data object Loading : FriendRecordUiState

    @Immutable
    data class Error(val message: String) : FriendRecordUiState

    @Immutable
    data class Empty(val friend: UserBrief) : FriendRecordUiState {

        val subtitleText: String get() = "${friend.nickname}에게 첫 도전장을 보내보세요"
    }

    /**
     * @property pastChallenges 지금까지 받은 지난 챌린지 쪽의 누적. 서버 순서 그대로다
     * @property now 결과를 받을 때 잰 기준 시각. 진행 중 카드의 남은 시간이 이 한 시계로 계산된다
     * @property ledger 이 친구와의 장부. 0원이거나 조회에 실패하면 null
     */
    @Immutable
    data class Data(
        val record: FriendRecord,
        val pastChallenges: List<FriendPastChallenge>,
        val isPageEnd: Boolean,
        val now: LocalDateTime,
        val ledger: LedgerItem? = null,
    ) : FriendRecordUiState {

        val friend: UserBrief get() = record.friend

        val myWinsText: String get() = record.score.myWins.toString()
        val friendWinsText: String get() = record.score.friendWins.toString()

        // 그리는 대상(스코어)과 같은 출처를 본다. 목록이 비었는지와는 다른 축이다.
        val isScoreMuted: Boolean
            get() = with(record.score) { myWins == 0 && friendWins == 0 && draws == 0 && bothLose == 0 }

        /** 라벨-값 쌍 하나가 1항목. 0인 항목은 빼고, 둘 다 0이면 null(줄 없음). */
        val scoreSubLineItems: List<String>? = listOfNotNull(
            record.score.draws.takeIf { it > 0 }?.let { "무 $it" },
            record.score.bothLose.takeIf { it > 0 }?.let { "$RESULT_BOTH_LOSE_TEXT $it" },
        ).ifEmpty { null }

        val scoreContentDescription: String
            get() = "나 ${record.score.myWins}승, ${friend.nickname} ${record.score.friendWins}승"

        /** 장부 카드에 그릴 장부. 0원이면 카드를 그리지 않는다. */
        val ledgerCard: LedgerItem? get() = ledger?.takeIf { it.balance != 0L }

        val ledgerRoute: Route get() = Route.Ledger.Friend(friend.userId)

        val hasOngoing: Boolean get() = record.ongoing.isNotEmpty()
        val ongoingCountText: String get() = "${record.ongoing.size}개"

        val isPastEmpty: Boolean get() = pastChallenges.isEmpty()
        val hasNextPage: Boolean get() = !isPageEnd

        // 그룹에선 친구가 아닌 제3자가 신청자일 수 있지만 라벨은 신청자가 누구인지 보지 않는다.
        fun statusLabelOf(challenge: FriendOngoingChallenge): String = when {
            challenge.status == FriendChallengeStatus.IN_PROGRESS -> "진행 중"
            challenge.myResponse == ParticipantResponse.WAITING -> "받은 도전장"
            challenge.sentByMe -> "보낸 도전장"
            else -> "시작 대기"
        }

        fun groupLabelOf(challenge: FriendOngoingChallenge): String? = groupLabelOf(challenge.participantCount)

        fun deadlineTextOf(challenge: FriendOngoingChallenge): String =
            challenge.deadline.toRelativeKoreanString(now)

        /** 마감 1시간 이하면 강조 색으로 바꾼다. */
        fun isUrgent(challenge: FriendOngoingChallenge): Boolean =
            (challenge.deadline.toInstant(KST) - now.toInstant(KST)) <= 1.hours

        // 수락+서명이 한 요청이라 아직 응답 전이면 맹세 화면으로 간다. 그룹에선 신청자가 아니어도 이미 서명했을 수 있어 sentByMe 로 가르지 않는다.
        fun routeOf(challenge: FriendOngoingChallenge): Route =
            if (challenge.myResponse == ParticipantResponse.WAITING) {
                Route.Challenge.Oath(challenge.challengeId)
            } else {
                Route.Challenge.Detail(challenge.challengeId)
            }

        fun routeOf(challenge: FriendPastChallenge): Route = Route.Challenge.Detail(challenge.challengeId)

        fun dateTextOf(challenge: FriendPastChallenge): String =
            "${challenge.challengeDate.month.number}월 ${challenge.challengeDate.day}일"

        /** 3명 이상 판만. 결과 pill 이 쌍 결과라 그룹 결과와 다를 수 있는 이유를 보인다. */
        fun groupLabelOf(challenge: FriendPastChallenge): String? = groupLabelOf(challenge.participantCount)

        private fun groupLabelOf(participantCount: Int): String? =
            participantCount.takeIf { it >= 3 }?.let { "${it}명 챌린지" }
    }
}
