package com.lwg.challenge.feature.challenge.oath.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.ErrorStateCard

/** 계약서를 아직 한 번도 못 받아온 상태. */
@Composable
internal fun OathErrorScreen(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ErrorStateCard(
        title = "계약서를 불러오지 못했어요",
        onRetry = onRetry,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 16.dp),
    )
}

@ThemePreviews
@Composable
private fun OathErrorScreenPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            OathErrorScreen(onRetry = {})
        }
    }
}
