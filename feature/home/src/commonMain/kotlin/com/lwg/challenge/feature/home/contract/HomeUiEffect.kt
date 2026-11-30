package com.lwg.challenge.feature.home.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.lwg.challenge.domain.model.challenge.ReceivedChallenge

@Stable
sealed interface HomeModalEffect {

    @Immutable
    data object Hidden : HomeModalEffect

    /**
     * 파기 규칙 그룹의 거절 확인. 여기서 확정하기 전까지 거절 요청은 나가지 않는다.
     *
     * @property message 신청자 닉네임이 들어가 띄우는 시점의 Data 에서 정한다.
     */
    @Immutable
    data class ConfirmReject(
        val challenge: ReceivedChallenge,
        val message: String,
    ) : HomeModalEffect
}

@Stable
sealed interface HomeUiEffect {

    @Immutable
    data class ShowMessage(val message: String) : HomeUiEffect
}
