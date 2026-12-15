package com.lwg.challenge.feature.challenge.detail.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.lwg.challenge.domain.model.challenge.ChallengeParticipant

@Stable
sealed interface ChallengeDetailModalEffect {

    @Immutable
    data object Hidden : ChallengeDetailModalEffect

    /**
     * 기권 확인 다이얼로그. 여기서 확정하기 전까지 요청은 나가지 않는다.
     *
     * @property message 남은 사람 수로 갈려 띄우는 시점의 Data 에서 정한다.
     */
    @Immutable
    data class ConfirmForfeit(val message: String) : ChallengeDetailModalEffect

    /**
     * "지금 시작" 확인 시트. 확정하기 전까지 요청은 나가지 않는다.
     *
     * @property starters 함께 시작하는 `SIGNED` 명단. 띄우는 시점의 Data 에서 정한다
     * @property leavers 시작하면 거절로 처리되는 `WAITING` 명단
     */
    @Immutable
    data class ConfirmStartNow(
        val starters: List<ChallengeParticipant>,
        val leavers: List<ChallengeParticipant>,
    ) : ChallengeDetailModalEffect {
        val startersTitle: String get() = "함께 시작 ${starters.size}명"
        val leaversTitle: String get() = "빠지는 사람 ${leavers.size}명"
        val confirmLabel: String get() = "${starters.size}명으로 시작"

        fun displayNameOf(participant: ChallengeParticipant): String = participant.displayName()
    }
}

@Stable
sealed interface ChallengeDetailUiEffect {

    @Immutable
    data class ShowMessage(val message: String) : ChallengeDetailUiEffect
}
