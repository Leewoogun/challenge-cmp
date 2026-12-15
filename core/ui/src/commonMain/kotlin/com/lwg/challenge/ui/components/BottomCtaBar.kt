package com.lwg.challenge.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.components.button.LoadingIconButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

private const val BAR_BACKGROUND_ALPHA = 0.9f

/** 하단 CTA 바의 버튼 위 안내 한 줄. */
@Immutable
data class CtaNotice(val text: String, val tone: CtaNoticeTone)

enum class CtaNoticeTone {
    SECONDARY,
    WARNING,
}

/**
 * 화면 하단 고정 CTA 바 — 구분선 + 안내 줄(0~3) + 버튼(보통 `LoadingIconButton` 하나).
 *
 * `imePadding()` 을 걸지 않는다. `ChallengeScaffold` 가 이미 IME 를 반영해 바가 키보드 위로 올라온다.
 */
@Composable
fun ChallengeBottomCtaBar(
    modifier: Modifier = Modifier,
    notices: List<CtaNotice> = emptyList(),
    backgroundColor: Color? = null,
    showDivider: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor ?: ChallengeTheme.colorScheme.background.screen.copy(alpha = BAR_BACKGROUND_ALPHA)),
    ) {
        if (showDivider) {
            HorizontalDivider(thickness = 1.dp, color = ChallengeTheme.colorScheme.line.border)
        }

        Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp)) {
            notices.forEachIndexed { index, notice ->
                if (index > 0) VerticalSpacer(4.dp)

                Text(
                    text = notice.text,
                    style = ChallengeTheme.typography.medium12,
                    color = noticeColorOf(notice.tone),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (notices.isNotEmpty()) VerticalSpacer(8.dp)

            content()
        }
    }
}

@Composable
private fun noticeColorOf(tone: CtaNoticeTone): Color = when (tone) {
    CtaNoticeTone.WARNING -> ChallengeTheme.colorScheme.warning
    CtaNoticeTone.SECONDARY -> ChallengeTheme.colorScheme.text.secondary
}

@Composable
private fun ChallengeBottomCtaBarPreviewBox(content: @Composable () -> Unit) {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            content()
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengeBottomCtaBarPreview() {
    ChallengeBottomCtaBarPreviewBox {
        ChallengeBottomCtaBar {
            LoadingIconButton(
                text = "다음",
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                enabled = true,
                loading = false,
                onClick = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengeBottomCtaBarDisabledPreview() {
    ChallengeBottomCtaBarPreviewBox {
        ChallengeBottomCtaBar {
            LoadingIconButton(
                text = "친구를 골라 주세요",
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                enabled = false,
                loading = false,
                onClick = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengeBottomCtaBarLoadingPreview() {
    ChallengeBottomCtaBarPreviewBox {
        ChallengeBottomCtaBar {
            LoadingIconButton(text = "지금 시작하기", enabled = true, loading = true, onClick = {})
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengeBottomCtaBarWarningPreview() {
    ChallengeBottomCtaBarPreviewBox {
        ChallengeBottomCtaBar(
            notices = listOf(CtaNotice("최대 4명까지 함께할 수 있어요 (나 포함 5명)", CtaNoticeTone.WARNING)),
        ) {
            LoadingIconButton(
                text = "4명에게 걸기",
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                enabled = true,
                loading = false,
                onClick = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengeBottomCtaBarTwoNoticesPreview() {
    ChallengeBottomCtaBarPreviewBox {
        ChallengeBottomCtaBar(
            notices = listOf(
                CtaNotice("아직 2명이 응답하지 않았어요", CtaNoticeTone.SECONDARY),
                CtaNotice("서명하면 내 포인트에서 100P 가 빠져요", CtaNoticeTone.SECONDARY),
            ),
        ) {
            LoadingIconButton(text = "맹세한다! 🔥", enabled = true, loading = false, onClick = {})
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengeBottomCtaBarCardPreview() {
    ChallengeBottomCtaBarPreviewBox {
        ChallengeBottomCtaBar(
            backgroundColor = ChallengeTheme.colorScheme.background.card,
            showDivider = false,
        ) {
            LoadingIconButton(
                text = "다음",
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                enabled = true,
                loading = false,
                onClick = {},
            )
        }
    }
}
