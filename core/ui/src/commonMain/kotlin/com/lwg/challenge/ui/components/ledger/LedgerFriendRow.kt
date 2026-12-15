package com.lwg.challenge.ui.components.ledger

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.HorizontalSpacer
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.ledger.LedgerItem
import com.lwg.challenge.ui.components.ProfileImage
import com.lwg.challenge.ui.components.formatSignedWon

const val LEDGER_OPEN_CLICK_LABEL = "장부 보기"

/**
 * 장부 목록의 친구 1명. 라벨 없이 금액만 놓이는 자리라 부호를 붙이고, 낭독은 방향을 말로 읽는다.
 */
@Composable
fun LedgerFriendRow(
    item: LedgerItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = item.rowDescription
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = description
                role = Role.Button
                onClick(label = LEDGER_OPEN_CLICK_LABEL) {
                    onClick()
                    true
                }
            }
            .padding(horizontal = 4.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileImage(
            imageUrl = item.friend.profileImageUrl,
            nickname = item.friend.nickname,
            size = 40.dp,
            shape = CircleShape,
            textStyle = ChallengeTheme.typography.medium16,
        )
        HorizontalSpacer(12.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.friend.nickname,
                style = ChallengeTheme.typography.bold14,
                color = ChallengeTheme.colorScheme.text.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            item.todo?.let { todo ->
                VerticalSpacer(2.dp)
                LedgerTodoLabel(todo = todo)
            }
        }
        HorizontalSpacer(8.dp)
        Text(
            text = formatSignedWon(item.balance),
            style = ChallengeTheme.typography.bold16,
            color = if (item.balance > 0) {
                ChallengeTheme.colorScheme.text.point
            } else {
                ChallengeTheme.colorScheme.text.primary
            },
            maxLines = 1,
        )
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = ChallengeTheme.colorScheme.icon.secondary,
        )
    }
}

private fun previewItem(nickname: String, balance: Long, sentAmount: Long? = null) = LedgerItem(
    friend = UserBrief(userId = nickname.hashCode().toLong(), nickname = nickname, profileImageUrl = null),
    balance = balance,
    sentAmount = sentAmount,
    sentAt = null,
    confirmAmount = if (balance > 0) sentAmount ?: balance else null,
    remainingAfterConfirm = if (balance > 0) 0 else null,
)

@Composable
private fun LedgerFriendRowPreviewBox(content: @Composable () -> Unit) {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(horizontal = 16.dp),
        ) {
            content()
        }
    }
}

@ThemePreviews
@Composable
private fun LedgerFriendRowReceivablePreview() {
    LedgerFriendRowPreviewBox {
        LedgerFriendRow(item = previewItem("지연", balance = 30_000), onClick = {})
    }
}

@ThemePreviews
@Composable
private fun LedgerFriendRowSentToMePreview() {
    LedgerFriendRowPreviewBox {
        LedgerFriendRow(item = previewItem("민수", balance = 30_000, sentAmount = 25_000), onClick = {})
    }
}

@ThemePreviews
@Composable
private fun LedgerFriendRowPayablePreview() {
    LedgerFriendRowPreviewBox {
        LedgerFriendRow(item = previewItem("현우", balance = -5_000), onClick = {})
    }
}

@ThemePreviews
@Composable
private fun LedgerFriendRowAwaitingConfirmPreview() {
    LedgerFriendRowPreviewBox {
        LedgerFriendRow(item = previewItem("소영", balance = -1_000, sentAmount = 1_000), onClick = {})
    }
}
