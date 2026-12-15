package com.lwg.challenge.ui.components.ledger

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.HorizontalSpacer
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.formatWon

/**
 * 친구 전적의 이 친구와의 장부. 카드 전체가 친구별 장부로 가는 입구이고 정산 버튼은 두지 않는다.
 * 0원이면 호출부가 그리지 않는다.
 *
 * @param balance 서버 값 그대로(내 관점 ±). 라벨이 방향을 말하므로 금액은 크기만 그린다
 * @param sentAmount 미확정 "보냈어요" 금액. 할 일 한 줄을 고르는 데만 쓴다
 */
@Composable
fun FriendLedgerCard(
    balance: Long,
    sentAmount: Long?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val todo = ledgerTodoOf(balance, sentAmount)
    val description = listOfNotNull(ledgerAmountDescription(balance), todo?.text).joinToString(", ")

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = description
                role = Role.Button
                onClick(label = LEDGER_OPEN_CLICK_LABEL) {
                    onClick()
                    true
                }
            },
        shape = RoundedCornerShape(16.dp),
        color = ChallengeTheme.colorScheme.background.card,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = ledgerDirectionText(balance),
                    style = ChallengeTheme.typography.medium12,
                    color = ChallengeTheme.colorScheme.text.secondary,
                    modifier = Modifier.weight(1f),
                )
                todo?.let {
                    LedgerTodoLabel(todo = it)
                    HorizontalSpacer(12.dp)
                }
                Text(
                    text = LEDGER_OPEN_TEXT,
                    style = ChallengeTheme.typography.medium12,
                    color = ChallengeTheme.colorScheme.text.secondary,
                )
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = ChallengeTheme.colorScheme.icon.secondary,
                )
            }
            VerticalSpacer(4.dp)
            Text(
                text = formatWon(balance),
                style = ChallengeTheme.typography.bold16,
                color = if (balance > 0) {
                    ChallengeTheme.colorScheme.text.point
                } else {
                    ChallengeTheme.colorScheme.text.primary
                },
            )
        }
    }
}

private const val LEDGER_OPEN_TEXT = "장부"

@Composable
private fun FriendLedgerCardPreviewBox(content: @Composable () -> Unit) {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            content()
        }
    }
}

@ThemePreviews
@Composable
private fun FriendLedgerCardReceivablePreview() {
    FriendLedgerCardPreviewBox {
        FriendLedgerCard(balance = 30_000, sentAmount = null, onClick = {})
    }
}

@ThemePreviews
@Composable
private fun FriendLedgerCardSentToMePreview() {
    FriendLedgerCardPreviewBox {
        FriendLedgerCard(balance = 30_000, sentAmount = 25_000, onClick = {})
    }
}

@ThemePreviews
@Composable
private fun FriendLedgerCardPayablePreview() {
    FriendLedgerCardPreviewBox {
        FriendLedgerCard(balance = -5_000, sentAmount = null, onClick = {})
    }
}

@ThemePreviews
@Composable
private fun FriendLedgerCardAwaitingConfirmPreview() {
    FriendLedgerCardPreviewBox {
        FriendLedgerCard(balance = -5_000, sentAmount = 5_000, onClick = {})
    }
}
