package com.lwg.challenge.feature.friends.list.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.EmptyStateAction
import com.lwg.challenge.ui.components.EmptyStateCard

@Composable
internal fun FriendsEmptyScreen(
    onClickAddFriend: () -> Unit,
    onClickInvite: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        EmptyStateCard(
            title = "아직 친구가 없어요",
            subtitle = "친구를 추가하고 함께 챌린지를 시작해 보세요",
            icon = Icons.Filled.Group,
            primaryAction = EmptyStateAction("친구 추가하기", Icons.Filled.PersonAdd, onClickAddFriend),
            secondaryAction = EmptyStateAction("카카오톡으로 초대하기", Icons.AutoMirrored.Filled.Send, onClickInvite),
        )
    }
}

@ThemePreviews
@Composable
private fun FriendsEmptyScreenPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            FriendsEmptyScreen(
                onClickAddFriend = {},
                onClickInvite = {},
            )
        }
    }
}
