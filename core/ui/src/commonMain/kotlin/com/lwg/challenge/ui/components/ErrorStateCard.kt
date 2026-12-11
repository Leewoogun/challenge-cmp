package com.lwg.challenge.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

/**
 * 첫 조회 실패 화면의 카드.
 *
 * @param title `{무엇}을 불러오지 못했어요` 형태.
 */
@Composable
fun ErrorStateCard(
    title: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    container: EmptyStateContainer = EmptyStateContainer.Card,
) {
    // 서버 message 는 영문·하십시오체가 섞여 있어 부제로 쓰지 않는다. 원인 문구는 스낵바 몫.
    EmptyStateCard(
        title = title,
        subtitle = "잠시 후 다시 시도해 주세요",
        icon = Icons.Filled.CloudOff,
        modifier = modifier,
        primaryAction = EmptyStateAction("다시 시도", Icons.Filled.Refresh, onRetry),
        container = container,
    )
}

@ThemePreviews
@Composable
private fun ErrorStateCardPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ErrorStateCard(title = "랭킹을 불러오지 못했어요", onRetry = {})
        }
    }
}

@ThemePreviews
@Composable
private fun ErrorStateCardPlainPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ErrorStateCard(title = "검색하지 못했어요", onRetry = {}, container = EmptyStateContainer.Plain)
        }
    }
}
