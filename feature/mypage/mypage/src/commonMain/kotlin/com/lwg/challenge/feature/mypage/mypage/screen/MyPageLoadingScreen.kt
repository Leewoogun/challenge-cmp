package com.lwg.challenge.feature.mypage.mypage.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lwg.challenge.designsystem.components.ChallengeLoadingScreen
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

@Composable
internal fun MyPageLoadingScreen() {
    ChallengeLoadingScreen()
}

@ThemePreviews
@Composable
private fun MyPageLoadingScreenPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            MyPageLoadingScreen()
        }
    }
}
