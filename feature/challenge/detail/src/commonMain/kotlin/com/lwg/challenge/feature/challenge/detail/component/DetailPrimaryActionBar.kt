package com.lwg.challenge.feature.challenge.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.lwg.challenge.designsystem.components.button.IconTextButton
import com.lwg.challenge.designsystem.components.button.IconTextButtonStyle
import com.lwg.challenge.designsystem.components.button.LoadingIconButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.feature.challenge.detail.contract.DetailPrimaryAction
import com.lwg.challenge.ui.components.ChallengeBottomCtaBar
import com.lwg.challenge.ui.components.CtaNotice
import com.lwg.challenge.ui.components.CtaNoticeTone

private const val VERIFY_CTA_TEXT = "인증하기"

private const val RETAKE_CTA_TEXT = "다시 찍기"

/**
 * 상세 하단 고정 주 버튼. 스크롤과 무관하게 보여야 해서 스크롤 밖에 얹는다.
 *
 * @param startNowSummaryText [DetailPrimaryAction.START_NOW] 에서만 버튼 위 안내로 쓴다.
 */
@Composable
internal fun DetailPrimaryActionBar(
    action: DetailPrimaryAction,
    startNowSummaryText: String,
    startNowButtonText: String,
    isStarting: Boolean,
    onStartNowClick: () -> Unit,
    onVerifyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 매 recomposition 새 List 를 넘기면 바 skipping 이 깨진다
    val notices = remember(action, startNowSummaryText) {
        if (action == DetailPrimaryAction.START_NOW) {
            listOf(CtaNotice(startNowSummaryText, CtaNoticeTone.SECONDARY))
        } else {
            emptyList()
        }
    }

    ChallengeBottomCtaBar(modifier = modifier, notices = notices) {
        when (action) {
            DetailPrimaryAction.START_NOW -> LoadingIconButton(
                text = startNowButtonText,
                icon = null,
                enabled = true,
                loading = isStarting,
                onClick = onStartNowClick,
            )

            DetailPrimaryAction.VERIFY -> LoadingIconButton(
                text = VERIFY_CTA_TEXT,
                icon = Icons.Filled.CameraAlt,
                enabled = true,
                loading = false,
                onClick = onVerifyClick,
            )

            // 이미 인증해 필수 행동이 아니라 보조 모양으로 둔다
            DetailPrimaryAction.RETAKE -> IconTextButton(
                text = RETAKE_CTA_TEXT,
                icon = Icons.Filled.Refresh,
                onClick = onVerifyClick,
                modifier = Modifier.fillMaxWidth(),
                style = IconTextButtonStyle.Outlined,
                textStyle = ChallengeTheme.typography.bold16,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun DetailPrimaryActionBarStartNowPreview() {
    DetailPrimaryActionBarPreview(action = DetailPrimaryAction.START_NOW)
}

/** 요청이 나가 있는 동안 — 버튼 자리에 스피너. */
@ThemePreviews
@Composable
private fun DetailPrimaryActionBarStartingPreview() {
    DetailPrimaryActionBarPreview(action = DetailPrimaryAction.START_NOW, isStarting = true)
}

@ThemePreviews
@Composable
private fun DetailPrimaryActionBarVerifyPreview() {
    DetailPrimaryActionBarPreview(action = DetailPrimaryAction.VERIFY)
}

@ThemePreviews
@Composable
private fun DetailPrimaryActionBarRetakePreview() {
    DetailPrimaryActionBarPreview(action = DetailPrimaryAction.RETAKE)
}

@Composable
private fun DetailPrimaryActionBarPreview(
    action: DetailPrimaryAction,
    isStarting: Boolean = false,
) {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            DetailPrimaryActionBar(
                action = action,
                startNowSummaryText = "2명 모임 · 2명 응답 대기",
                startNowButtonText = "지금 2명으로 시작",
                isStarting = isStarting,
                onStartNowClick = {},
                onVerifyClick = {},
            )
        }
    }
}
