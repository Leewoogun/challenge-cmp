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
import androidx.compose.material.icons.filled.CheckCircle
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
import kotlinx.datetime.LocalDateTime

@Composable
internal fun BetIneligibleSheet(
    sheet: ChallengeCreateModalEffect.BetIneligible,
    onChangeAmount: () -> Unit,
    onExclude: () -> Unit,
    onDismiss: () -> Unit,
) {
    ChallengeBottomSheet(
        onDismiss = onDismiss,
        title = sheet.title,
        subtitle = sheet.subtitle,
    ) {
        BetIneligibleSheetBody(sheet = sheet, onChangeAmount = onChangeAmount, onExclude = onExclude)
    }
}

@Composable
private fun BetIneligibleSheetBody(
    sheet: ChallengeCreateModalEffect.BetIneligible,
    onChangeAmount: () -> Unit,
    onExclude: () -> Unit,
) {
    if (sheet.isGroup) {
        Column(modifier = Modifier.fillMaxWidth()) {
            sheet.friends.forEachIndexed { index, friend ->
                if (index > 0) HorizontalDivider(color = ChallengeTheme.colorScheme.line.dividerSub)
                FriendEligibilityRow(friend = friend, canBet = sheet.canBet(friend))
            }
        }

        VerticalSpacer(16.dp)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconTextButton(
            text = "금액 바꾸기",
            onClick = onChangeAmount,
            style = IconTextButtonStyle.Outlined,
            textStyle = ChallengeTheme.typography.bold14,
            modifier = Modifier.weight(1f),
        )
        if (sheet.canExclude) {
            IconTextButton(
                text = sheet.excludeButtonText,
                onClick = onExclude,
                style = IconTextButtonStyle.Outlined,
                textStyle = ChallengeTheme.typography.bold14,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun FriendEligibilityRow(friend: Friend, canBet: Boolean) {
    val color = if (canBet) ChallengeTheme.colorScheme.success else ChallengeTheme.colorScheme.error

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = friend.nickname,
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
                imageVector = if (canBet) Icons.Filled.CheckCircle else Icons.Filled.Block,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = if (canBet) "걸 수 있어요" else "포인트가 부족해요",
                style = ChallengeTheme.typography.medium12,
                color = color,
            )
        }
    }
}

@Composable
private fun BetIneligibleSheetPreviewBox(sheet: ChallengeCreateModalEffect.BetIneligible) {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            ChallengeBottomSheetContent(
                title = sheet.title,
                subtitle = sheet.subtitle,
                modifier = Modifier.background(ChallengeTheme.colorScheme.background.card),
            ) {
                BetIneligibleSheetBody(sheet = sheet, onChangeAmount = {}, onExclude = {})
            }
        }
    }
}

@ThemePreviews
@Composable
private fun BetIneligibleSheetOneOnOnePreview() {
    BetIneligibleSheetPreviewBox(
        sheet = ChallengeCreateModalEffect.BetIneligible(
            friends = listOf(previewFriend(1, "민수")),
            ineligibleFriendIds = listOf(1),
        ),
    )
}

@ThemePreviews
@Composable
private fun BetIneligibleSheetGroupPreview() {
    BetIneligibleSheetPreviewBox(
        sheet = ChallengeCreateModalEffect.BetIneligible(
            friends = listOf(previewFriend(3, "현우"), previewFriend(1, "민수"), previewFriend(2, "지연")),
            ineligibleFriendIds = listOf(3),
        ),
    )
}

@ThemePreviews
@Composable
private fun BetIneligibleSheetGroupAllIneligiblePreview() {
    BetIneligibleSheetPreviewBox(
        sheet = ChallengeCreateModalEffect.BetIneligible(
            friends = listOf(previewFriend(1, "민수"), previewFriend(2, "지연")),
            ineligibleFriendIds = listOf(1, 2),
        ),
    )
}

private fun previewFriend(id: Long, nickname: String) = Friend(
    userId = id,
    nickname = nickname,
    profileImageUrl = null,
    since = LocalDateTime(2026, 1, 1, 0, 0),
)
