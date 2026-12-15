package com.lwg.challenge.feature.challenge.create.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.ChallengeBottomSheet
import com.lwg.challenge.designsystem.components.ChallengeBottomSheetContent
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.components.button.IconTextButton
import com.lwg.challenge.designsystem.components.button.IconTextButtonStyle
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.friend.Friend
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateModalEffect
import com.lwg.challenge.feature.challenge.create.contract.FriendPair
import kotlinx.datetime.LocalDateTime

private const val NON_FRIEND_PAIRS_TITLE = "서로 친구가 아닌 사람이 있어요"

// 규칙 설명이지만 고칠 길(직접 적기 / 친구 다시 고르기)을 고르는 데 필요해 시트에 둔다
private const val NON_FRIEND_PAIRS_SUBTITLE = "포인트 내기는 모두 서로 친구여야 걸 수 있어요"

@Composable
internal fun NonFriendPairsSheet(
    sheet: ChallengeCreateModalEffect.NonFriendPairs,
    onSwitchToTextBet: () -> Unit,
    onReselectFriends: () -> Unit,
    onDismiss: () -> Unit,
) {
    ChallengeBottomSheet(
        onDismiss = onDismiss,
        title = NON_FRIEND_PAIRS_TITLE,
        subtitle = NON_FRIEND_PAIRS_SUBTITLE,
    ) {
        NonFriendPairsSheetBody(
            pairs = sheet.pairs,
            onSwitchToTextBet = onSwitchToTextBet,
            onReselectFriends = onReselectFriends,
        )
    }
}

@Composable
private fun NonFriendPairsSheetBody(
    pairs: List<FriendPair>,
    onSwitchToTextBet: () -> Unit,
    onReselectFriends: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        pairs.forEachIndexed { index, pair ->
            if (index > 0) HorizontalDivider(color = ChallengeTheme.colorScheme.line.dividerSub)
            NonFriendPairRow(pair = pair)
        }
    }

    VerticalSpacer(16.dp)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconTextButton(
            text = "직접 적기로 걸기",
            onClick = onSwitchToTextBet,
            style = IconTextButtonStyle.Outlined,
            textStyle = ChallengeTheme.typography.bold14,
            modifier = Modifier.weight(1f),
        )
        IconTextButton(
            text = "친구 다시 고르기",
            onClick = onReselectFriends,
            style = IconTextButtonStyle.Outlined,
            textStyle = ChallengeTheme.typography.bold14,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun NonFriendPairRow(pair: FriendPair) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "${pair.first.nickname}·${pair.second.nickname}",
            style = ChallengeTheme.typography.bold14,
            color = ChallengeTheme.colorScheme.text.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Block,
                contentDescription = null,
                tint = ChallengeTheme.colorScheme.error,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = "서로 친구가 아니에요",
                style = ChallengeTheme.typography.medium12,
                color = ChallengeTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun NonFriendPairsSheetPreviewBox(pairs: List<FriendPair>) {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            ChallengeBottomSheetContent(
                title = NON_FRIEND_PAIRS_TITLE,
                subtitle = NON_FRIEND_PAIRS_SUBTITLE,
                modifier = Modifier.background(ChallengeTheme.colorScheme.background.card),
            ) {
                NonFriendPairsSheetBody(pairs = pairs, onSwitchToTextBet = {}, onReselectFriends = {})
            }
        }
    }
}

@ThemePreviews
@Composable
private fun NonFriendPairsSheetOnePairPreview() {
    NonFriendPairsSheetPreviewBox(
        pairs = listOf(FriendPair(previewFriend(1, "현우"), previewFriend(2, "지연"))),
    )
}

@ThemePreviews
@Composable
private fun NonFriendPairsSheetManyPairsPreview() {
    NonFriendPairsSheetPreviewBox(
        pairs = listOf(
            FriendPair(previewFriend(1, "현우"), previewFriend(2, "지연")),
            FriendPair(previewFriend(2, "지연"), previewFriend(3, "소영")),
        ),
    )
}

private fun previewFriend(id: Long, nickname: String) = Friend(
    userId = id,
    nickname = nickname,
    profileImageUrl = null,
    since = LocalDateTime(2026, 1, 1, 0, 0),
)
