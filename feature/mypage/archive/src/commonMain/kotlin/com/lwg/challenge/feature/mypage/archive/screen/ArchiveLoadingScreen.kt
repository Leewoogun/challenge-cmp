package com.lwg.challenge.feature.mypage.archive.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lwg.challenge.designsystem.components.ChallengeLoadingScreen
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

@Composable
internal fun ArchiveLoadingScreen() {
    ChallengeLoadingScreen()
}

@ThemePreviews
@Composable
private fun ArchiveLoadingScreenPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            ArchiveLoadingScreen()
        }
    }
}
