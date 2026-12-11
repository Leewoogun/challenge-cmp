package com.lwg.challenge.feature.notification.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.EmptyStateCard
import com.lwg.challenge.ui.components.EmptyStateContainer

/**
 * 알림 0건. 놓을 CTA 가 없어(이 사용자는 방금 홈에서 왔다) 카드 없는 Plain 으로 둔다.
 * 알림 권한과 목록은 다른 축이라 "알림을 켜세요" 같은 유도를 넣지 않는다.
 */
@Composable
internal fun NotificationEmptyScreen(modifier: Modifier = Modifier) {
    // filled 벨은 모르는 타입 폴백이 써서 outline 으로 둔다. NotificationsOff 는 끈 것처럼 보인다.
    EmptyStateCard(
        title = "아직 알림이 없어요",
        subtitle = "챌린지가 오가면 여기에 쌓여요",
        icon = Icons.Filled.NotificationsNone,
        modifier = modifier
            .padding(horizontal = 20.dp)
            .padding(top = 64.dp, bottom = 24.dp),
        container = EmptyStateContainer.Plain,
    )
}

@ThemePreviews
@Composable
private fun NotificationEmptyScreenPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            NotificationEmptyScreen()
        }
    }
}
