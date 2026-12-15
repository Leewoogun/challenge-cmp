package com.lwg.challenge.feature.ledger.friend.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

/**
 * 친구별 장부 맨 위 금액 카드. 라벨이 방향을 말하므로 금액에 부호를 붙이지 않는다.
 *
 * @param statusText 정산 단계 한 줄. 없으면 null
 * @param isStatusWarning 상대가 보냈대요 — 내가 확인할 차례라 warning 색 + 보냄 아이콘
 */
@Composable
internal fun FriendLedgerAmountCard(
    labelText: String,
    amountText: String,
    isReceivable: Boolean,
    isSettled: Boolean,
    statusText: String?,
    isStatusWarning: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChallengeTheme.colorScheme.background.card,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .semantics(mergeDescendants = true) {},
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (isSettled) {
                Icon(
                    imageVector = Icons.Filled.Handshake,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = ChallengeTheme.colorScheme.icon.secondary,
                )
                VerticalSpacer(8.dp)
                Text(
                    text = "주고받을 돈이 없어요",
                    style = ChallengeTheme.typography.medium14,
                    color = ChallengeTheme.colorScheme.text.secondary,
                )
                return@Column
            }

            Text(
                text = labelText,
                style = ChallengeTheme.typography.medium14,
                color = ChallengeTheme.colorScheme.text.secondary,
                textAlign = TextAlign.Center,
            )
            VerticalSpacer(4.dp)
            Text(
                text = amountText,
                style = ChallengeTheme.typography.bold30,
                color = if (isReceivable) {
                    ChallengeTheme.colorScheme.text.point
                } else {
                    ChallengeTheme.colorScheme.text.primary
                },
            )
            statusText?.let { text ->
                VerticalSpacer(8.dp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (isStatusWarning) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = ChallengeTheme.colorScheme.warning,
                        )
                    }
                    Text(
                        text = text,
                        style = ChallengeTheme.typography.medium12,
                        color = if (isStatusWarning) {
                            ChallengeTheme.colorScheme.warning
                        } else {
                            ChallengeTheme.colorScheme.text.secondary
                        },
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun FriendLedgerAmountCardPreviewBox(content: @Composable () -> Unit) {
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
private fun FriendLedgerAmountCardReceivableSentPreview() {
    FriendLedgerAmountCardPreviewBox {
        FriendLedgerAmountCard(
            labelText = "민수님에게 받을 돈",
            amountText = "30,000원",
            isReceivable = true,
            isSettled = false,
            statusText = "민수님이 25,000원을 보냈대요",
            isStatusWarning = true,
        )
    }
}

@ThemePreviews
@Composable
private fun FriendLedgerAmountCardPayableSentPreview() {
    FriendLedgerAmountCardPreviewBox {
        FriendLedgerAmountCard(
            labelText = "민수님에게 줄 돈",
            amountText = "5,000원",
            isReceivable = false,
            isSettled = false,
            statusText = "민수님이 확인하면 장부에서 지워져요",
            isStatusWarning = false,
        )
    }
}

@ThemePreviews
@Composable
private fun FriendLedgerAmountCardPayablePreview() {
    FriendLedgerAmountCardPreviewBox {
        FriendLedgerAmountCard(
            labelText = "민수님에게 줄 돈",
            amountText = "5,000원",
            isReceivable = false,
            isSettled = false,
            statusText = null,
            isStatusWarning = false,
        )
    }
}

@ThemePreviews
@Composable
private fun FriendLedgerAmountCardSettledPreview() {
    FriendLedgerAmountCardPreviewBox {
        FriendLedgerAmountCard(
            labelText = "민수님에게 받을 돈",
            amountText = "0원",
            isReceivable = false,
            isSettled = true,
            statusText = null,
            isStatusWarning = false,
        )
    }
}
