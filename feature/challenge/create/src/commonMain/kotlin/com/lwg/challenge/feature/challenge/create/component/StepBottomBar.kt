package com.lwg.challenge.feature.challenge.create.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.feature.challenge.create.contract.StepNotice
import com.lwg.challenge.feature.challenge.create.contract.StepNoticeTone
import com.lwg.challenge.ui.components.LoadingIconButton

private const val BAR_BACKGROUND_ALPHA = 0.9f

/**
 * 다섯 단계가 함께 쓰는 하단 고정 바 — 안내 한 줄(있을 때만) + 전체 폭 버튼.
 *
 * `imePadding()` 을 걸지 않는다. `ChallengeScaffold` 가 이미 IME 를 반영해 바가 키보드 위로 올라온다.
 */
@Composable
internal fun StepBottomBar(
    buttonText: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.AutoMirrored.Filled.ArrowForward,
    loading: Boolean = false,
    notice: StepNotice? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ChallengeTheme.colorScheme.background.screen.copy(alpha = BAR_BACKGROUND_ALPHA)),
    ) {
        HorizontalDivider(thickness = 1.dp, color = ChallengeTheme.colorScheme.line.border)

        Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp)) {
            if (notice != null) {
                Text(
                    text = notice.text,
                    style = ChallengeTheme.typography.medium12,
                    color = noticeColorOf(notice.tone),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                VerticalSpacer(8.dp)
            }

            LoadingIconButton(
                text = buttonText,
                icon = icon,
                enabled = enabled,
                loading = loading,
                onClick = onClick,
            )
        }
    }
}

@Composable
private fun noticeColorOf(tone: StepNoticeTone): Color = when (tone) {
    StepNoticeTone.WARNING -> ChallengeTheme.colorScheme.warning
    StepNoticeTone.SECONDARY -> ChallengeTheme.colorScheme.text.secondary
}

@Composable
private fun StepBottomBarPreviewBox(content: @Composable () -> Unit) {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            content()
        }
    }
}

@ThemePreviews
@Composable
private fun StepBottomBarPreview() {
    StepBottomBarPreviewBox {
        StepBottomBar(buttonText = "다음", enabled = true, onClick = {})
    }
}

@ThemePreviews
@Composable
private fun StepBottomBarDisabledPreview() {
    StepBottomBarPreviewBox {
        StepBottomBar(buttonText = "친구를 골라 주세요", enabled = false, onClick = {})
    }
}

@ThemePreviews
@Composable
private fun StepBottomBarWarningPreview() {
    StepBottomBarPreviewBox {
        StepBottomBar(
            buttonText = "4명에게 걸기",
            enabled = true,
            onClick = {},
            notice = StepNotice("최대 4명까지 함께할 수 있어요 (나 포함 5명)", StepNoticeTone.WARNING),
        )
    }
}

@ThemePreviews
@Composable
private fun StepBottomBarSecondaryPreview() {
    StepBottomBarPreviewBox {
        StepBottomBar(
            buttonText = "다음",
            enabled = true,
            onClick = {},
            notice = StepNotice("모두 같은 포인트를 걸어요 · 신청하면 내 포인트에서 바로 빠져요", StepNoticeTone.SECONDARY),
        )
    }
}
