package com.lwg.challenge.feature.ranking.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lwg.challenge.designsystem.components.ChallengeLoadingScreen
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

@Composable
internal fun RankingLoadingScreen() {
    ChallengeLoadingScreen()
}

@ThemePreviews
@Composable
private fun RankingLoadingScreenPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            RankingLoadingScreen()
        }
    }
}
