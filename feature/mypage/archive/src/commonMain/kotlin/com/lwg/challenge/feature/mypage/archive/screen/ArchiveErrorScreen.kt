package com.lwg.challenge.feature.mypage.archive.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.ErrorStateCard

@Composable
internal fun ArchiveErrorScreen(onRetryClick: () -> Unit) {
    ErrorStateCard(
        title = "보관함을 불러오지 못했어요",
        onRetry = onRetryClick,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
    )
}

@ThemePreviews
@Composable
private fun ArchiveErrorScreenPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            ArchiveErrorScreen(onRetryClick = {})
        }
    }
}
