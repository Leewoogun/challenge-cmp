package com.lwg.challenge.feature.friends.search.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.EmptyStateContainer
import com.lwg.challenge.ui.components.ErrorStateCard

// 결과 영역이 카드 목록이라 카드 그릇을 쓰면 실패 안내가 검색 결과처럼 보인다.
@Composable
internal fun FriendsSearchErrorScreen(onRetryClick: () -> Unit) {
    ErrorStateCard(
        title = "검색하지 못했어요",
        onRetry = onRetryClick,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 64.dp),
        container = EmptyStateContainer.Plain,
    )
}

@ThemePreviews
@Composable
private fun FriendsSearchErrorScreenPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            FriendsSearchErrorScreen(onRetryClick = {})
        }
    }
}
