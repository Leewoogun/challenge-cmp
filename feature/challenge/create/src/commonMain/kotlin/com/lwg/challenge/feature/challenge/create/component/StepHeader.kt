package com.lwg.challenge.feature.challenge.create.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

/** 위저드 각 단계 상단의 질문 하나 + 답하는 법 한 줄. [subtitle] 이 null 이면 제목만 그린다. */
@Composable
internal fun StepHeader(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = ChallengeTheme.typography.bold20,
            color = ChallengeTheme.colorScheme.text.primary,
        )

        if (subtitle != null) {
            VerticalSpacer(4.dp)

            Text(
                text = subtitle,
                style = ChallengeTheme.typography.medium14,
                color = ChallengeTheme.colorScheme.text.secondary,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun StepHeaderPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            StepHeader(
                title = "누구에게 걸까요? 🔥",
                subtitle = "함께할 친구를 골라 주세요 · 최대 4명",
            )
        }
    }
}

@ThemePreviews
@Composable
private fun StepHeaderNoSubtitlePreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            StepHeader(title = "진 사람은 뭘 할까요? 😈", subtitle = null)
        }
    }
}
