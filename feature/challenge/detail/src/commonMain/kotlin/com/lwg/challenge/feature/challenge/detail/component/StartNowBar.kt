package com.lwg.challenge.feature.challenge.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.components.button.NormalButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

private const val BAR_BACKGROUND_ALPHA = 0.9f

/** 화면 하단 고정 "지금 시작" 바. 스크롤과 무관하게 보여야 해서 스크롤 밖에 얹는다. */
@Composable
internal fun StartNowBar(
    summaryText: String,
    buttonText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ChallengeTheme.colorScheme.background.screen.copy(alpha = BAR_BACKGROUND_ALPHA)),
    ) {
        HorizontalDivider(thickness = 1.dp, color = ChallengeTheme.colorScheme.line.border)

        Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 16.dp)) {
            Text(
                text = summaryText,
                modifier = Modifier.fillMaxWidth(),
                style = ChallengeTheme.typography.medium12,
                color = ChallengeTheme.colorScheme.text.secondary,
                textAlign = TextAlign.Center,
            )

            VerticalSpacer(8.dp)

            NormalButton(
                text = buttonText,
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                containerColor = ChallengeTheme.colorScheme.button.background,
                contentColor = ChallengeTheme.colorScheme.button.text,
                textStyle = ChallengeTheme.typography.bold16,
            )
        }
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
                onClick = {},
            )
        }
    }
}

/** 요청이 나가 있는 동안 — 버튼만 잠긴다. */
@ThemePreviews
@Composable
private fun StartNowBarStartingPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            StartNowBar(
                summaryText = "2명 모임 · 2명 응답 대기",
                buttonText = "지금 2명으로 시작",
                onClick = {},
                enabled = false,
            )
        }
    }
}
