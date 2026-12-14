package com.lwg.challenge.feature.challenge.oath.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable

@Stable
sealed interface OathModalEffect {

    @Immutable
    data object Hidden : OathModalEffect

    /** 작성 중 이탈 확인. 미션·서명이 하나라도 있을 때만 띄운다. */
    @Immutable
    data object ExitConfirm : OathModalEffect

    /**
     * @property counterpartNickname 1:1 신청자. 그룹이면 null
     * @property isLoading 거절 요청 진행 중. 결과가 올 때까지 다이얼로그를 닫지 않는다
     */
    @Immutable
    data class RejectConfirm(
        val counterpartNickname: String?,
        val isLoading: Boolean = false,
    ) : OathModalEffect
}

@Stable
sealed interface OathUiEffect {

    @Immutable
    data class ShowMessage(val message: String) : OathUiEffect

    @Immutable
    data object NavigateBack : OathUiEffect
}
