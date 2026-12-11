package com.lwg.challenge.feature.challenge.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.lwg.challenge.designsystem.components.button.LoadingIconButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.ChallengeBottomCtaBar
import com.lwg.challenge.ui.components.CtaNotice
import com.lwg.challenge.ui.components.CtaNoticeTone

/** 화면 하단 고정 "지금 시작" 바. 스크롤과 무관하게 보여야 해서 스크롤 밖에 얹는다. */
@Composable
internal fun StartNowBar(
    summaryText: String,
    buttonText: String,
    loading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 매 recomposition 새 List 를 넘기면 바 skipping 이 깨진다
    val notices = remember(summaryText) { listOf(CtaNotice(summaryText, CtaNoticeTone.SECONDARY)) }

    ChallengeBottomCtaBar(modifier = modifier, notices = notices) {
        LoadingIconButton(
            text = buttonText,
            icon = null,
            enabled = true,
            loading = loading,
            onClick = onClick,
        )
    }
}

@ThemePreviews
@Composable
private fun StartNowBarPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            StartNowBar(
                summaryText = "2명 모임 · 2명 응답 대기",
                buttonText = "지금 2명으로 시작",
                loading = false,
                onClick = {},
            )
        }
    }
}

/** 요청이 나가 있는 동안 — 버튼 자리에 스피너. */
@ThemePreviews
@Composable
private fun StartNowBarStartingPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            StartNowBar(
                summaryText = "2명 모임 · 2명 응답 대기",
                buttonText = "지금 2명으로 시작",
                loading = true,
                onClick = {},
            )
        }
    }
}
