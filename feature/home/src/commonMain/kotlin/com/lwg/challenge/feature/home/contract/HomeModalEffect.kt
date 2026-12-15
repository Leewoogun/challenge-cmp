package com.lwg.challenge.feature.home.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.lwg.challenge.domain.model.challenge.ReceivedChallenge

@Stable
sealed interface HomeModalEffect {

    @Immutable
    data object Hidden : HomeModalEffect

    /** @property isLoading 거절 요청 진행 중. 결과가 올 때까지 다이얼로그를 닫지 않는다 */
    @Immutable
    data class RejectConfirm(
        val challenge: ReceivedChallenge,
        val isLoading: Boolean = false,
    ) : HomeModalEffect {

        /** 거절 확인 다이얼로그의 상대. 그룹이면 나만 빠지므로 null. */
        val counterpartNickname: String?
            get() = challenge.opponent.nickname.takeIf { challenge.participantCount < GROUP_MIN_PARTICIPANTS }
    }
}

private const val GROUP_MIN_PARTICIPANTS = 3
