package com.lwg.challenge.feature.friends.list.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.button.IconTextButton
import com.lwg.challenge.designsystem.components.button.IconTextButtonStyle
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.ProfileImage

/** 친구 요청 카드. 받은 친구 요청 1건을 수락/거절 액션과 함께 표시. */
@Composable
internal fun FriendRequestCard(
    profileImageUrl: String?,
    nickname: String,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChallengeTheme.colorScheme.background.card,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ProfileImage(imageUrl = profileImageUrl, nickname = nickname)

            Text(
                text = nickname,
                style = ChallengeTheme.typography.bold14,
                color = ChallengeTheme.colorScheme.text.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconTextButton(
                    text = "수락",
                    icon = Icons.Filled.Check,
                    onClick = onAccept,
                    style = IconTextButtonStyle.Filled,
                    textStyle = ChallengeTheme.typography.bold14,
                    shape = RoundedCornerShape(12.dp),
                    minHeight = 48.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp),
                )
                IconTextButton(
                    text = "거절",
                    icon = Icons.Filled.Close,
                    onClick = onReject,
                    style = IconTextButtonStyle.Outlined,
                    textStyle = ChallengeTheme.typography.bold14,
                    shape = RoundedCornerShape(12.dp),
                    minHeight = 48.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp),
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun FriendRequestCardPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            FriendRequestCard(
                profileImageUrl = null,
                nickname = "도전왕",
                onAccept = {},
                onReject = {},
            )
        }
    }
}
