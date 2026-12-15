package com.lwg.challenge.feature.mypage.mypage.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.lwg.challenge.domain.model.user.ActivePointChallenge
import com.lwg.challenge.domain.model.user.ActivePointChallengeStatus
import com.lwg.challenge.domain.model.user.FriendAmount
import com.lwg.challenge.ui.components.formatWon

@Stable
sealed interface MyPageModalEffect {

    @Immutable
    data object Hidden : MyPageModalEffect

    /** 막힘도 받을 돈도 없는 일반 탈퇴 확인. */
    @Immutable
    data object ConfirmWithdraw : MyPageModalEffect

    /** 받을 돈을 포기해야 탈퇴할 수 있다. 확인하면 포기에 동의한 채로 탈퇴한다. */
    @Immutable
    data class ConfirmForfeitReceivables(
        val receivables: List<FriendAmount>,
        val receivableTotal: Long,
    ) : MyPageModalEffect {

        val messageText: String
            get() = "받을 돈 ${formatWon(receivableTotal)}을 더는 받을 수 없어요. 되돌릴 수 없어요."
    }

    /**
     * 탈퇴할 수 없다는 안내. 확인 버튼이 아니라 다음 행동(장부 보기 / 홈으로)을 준다.
     *
     * @property payables 줄 돈 차단이 아니면 비어 있다
     * @property activePointChallenges 진행 중 포인트 판 차단이 아니면 비어 있다
     */
    @Immutable
    data class WithdrawBlocked(
        val payables: List<FriendAmount>,
        val activePointChallenges: List<ActivePointChallenge>,
    ) : MyPageModalEffect {

        val isPayableBlocked: Boolean get() = payables.isNotEmpty()

        val isPointGameBlocked: Boolean get() = activePointChallenges.isNotEmpty()

        /** 둘 다면 목록마다 소제목을 붙여 어느 쪽 막힘인지 가른다. */
        val isBothBlocked: Boolean get() = isPayableBlocked && isPointGameBlocked

        val titleText: String
            get() = when {
                isBothBlocked -> "정산하고 포인트 내기가 끝난 뒤 탈퇴할 수 있어요"
                isPayableBlocked -> "정산한 뒤 탈퇴할 수 있어요"
                else -> "포인트 내기가 끝난 뒤 탈퇴할 수 있어요"
            }

        val messageText: String?
            get() = when {
                isBothBlocked -> null
                isPayableBlocked -> "친구에게 줄 돈이 남아 있어요."
                else -> "서명한 포인트 내기가 진행 중이에요."
            }

        /** 줄 돈이 있으면 회복 길은 정산이라 장부로, 판만 남았으면 홈으로 보낸다. */
        val nextAction: WithdrawBlockedAction
            get() = if (isPayableBlocked) WithdrawBlockedAction.LEDGER else WithdrawBlockedAction.HOME

        val confirmLabel: String
            get() = when (nextAction) {
                WithdrawBlockedAction.LEDGER -> "장부 보기"
                WithdrawBlockedAction.HOME -> "홈으로"
            }

        fun statusTextOf(challenge: ActivePointChallenge): String = when (challenge.status) {
            ActivePointChallengeStatus.PENDING -> "시작 대기"
            ActivePointChallengeStatus.IN_PROGRESS,
            ActivePointChallengeStatus.UNKNOWN,
            -> "진행 중"
        }
    }
}

enum class WithdrawBlockedAction { LEDGER, HOME }

@Stable
sealed interface MyPageUiEffect {

    @Immutable
    data class ShowMessage(val message: String) : MyPageUiEffect

    /** 탈퇴가 성공하고 로컬 정리까지 끝났다. 화면이 로그인으로 보내야 한다. */
    @Immutable
    data object Withdrawn : MyPageUiEffect

    @Immutable
    data object NavigateToLedger : MyPageUiEffect

    @Immutable
    data object NavigateToHome : MyPageUiEffect
}
