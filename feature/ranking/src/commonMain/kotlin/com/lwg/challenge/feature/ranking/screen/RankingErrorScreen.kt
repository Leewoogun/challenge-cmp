package com.lwg.challenge.feature.ranking.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.ErrorStateCard

/** 첫 조회 실패. 스피너에 머물면 다시 시도할 수단이 없어 재시도 버튼을 둔다. */
@Composable
internal fun RankingErrorScreen(onRetryClick: () -> Unit) {
    ErrorStateCard(
        title = "랭킹을 불러오지 못했어요",
        onRetry = onRetryClick,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
    )
}

@ThemePreviews
@Composable
private fun RankingErrorScreenPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            RankingErrorScreen(onRetryClick = {})
        }
    }
}
