package com.lwg.challenge.feature.ledger.friend.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.lwg.challenge.ui.components.formatWon

@Stable
sealed interface FriendLedgerModalEffect {

    @Immutable
    data object Hidden : FriendLedgerModalEffect

    /**
     * 다이얼로그 A — "보냈어요". 앱이 돈을 보낸다는 오해를 막는 자리라 첫 문장이 그 말이다.
     *
     * @property isLoading 요청 진행 중. 결과가 올 때까지 닫지 않는다
     */
    @Immutable
    data class SendConfirm(
        val nickname: String,
        val amount: Long,
        val isLoading: Boolean = false,
    ) : FriendLedgerModalEffect {

        val titleText: String get() = "${nickname}님에게 ${formatWon(amount)}을 보냈나요?"
        val messageText: String
            get() = "돈은 앱 밖에서 보내요. ${nickname}님이 받았다고 확인하면 장부에서 지워져요."
    }

    /**
     * 다이얼로그 B — "받았어요".
     *
     * @property confirmAmount 서버 `confirmAmount` 그대로. 확정 요청의 `expectedAmount` 로도 그대로 보낸다
     * @property remainingAfterConfirm 서버 값. 0 이거나 모르면 전액 문장을 쓴다
     * @property pointsNoticeText 확정 뒤 잔액이 음수가 될 때만 본문 끝에 붙는 한 문장
     */
    @Immutable
    data class ReceiveConfirm(
        val nickname: String,
        val confirmAmount: Long,
        val remainingAfterConfirm: Long?,
        val pointsNoticeText: String? = null,
        val isLoading: Boolean = false,
    ) : FriendLedgerModalEffect {

        val titleText: String get() = "${nickname}님에게 ${formatWon(confirmAmount)}을 받았나요?"
        val messageText: String
            get() = listOfNotNull(settleSentence, pointsNoticeText).joinToString(" ")

        private val settleSentence: String
            get() = remainingAfterConfirm?.takeIf { it > 0 }
                ?.let { "장부에서 ${formatWon(confirmAmount)}이 지워지고 ${formatWon(it)}은 남아요. 되돌릴 수 없어요." }
                ?: "장부에서 ${formatWon(confirmAmount)}이 지워져요. 되돌릴 수 없어요."
    }
}

@Stable
sealed interface FriendLedgerUiEffect {

    @Immutable
    data class ShowMessage(val message: String) : FriendLedgerUiEffect
}
