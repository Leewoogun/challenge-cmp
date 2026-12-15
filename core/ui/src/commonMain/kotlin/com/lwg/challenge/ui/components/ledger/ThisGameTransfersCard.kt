package com.lwg.challenge.ui.components.ledger

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.HorizontalSpacer
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.components.button.ChallengeTextButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.challenge.PointTransfer
import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.ui.components.formatWon

/**
 * 끝난 포인트 판의 "이 판에서 오간 돈". 행마다 라벨(`민수에게 받을 돈`)이 방향을 말하므로 금액에 부호를 붙이지 않는다.
 *
 * @param transfers 서버 순서 그대로(신청자 → 초대 순). 비어 있으면 `주고받을 돈이 없어요` 한 줄
 */
@Composable
fun ThisGameTransfersCard(
    transfers: List<PointTransfer>,
    onLedgerClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChallengeTheme.colorScheme.background.card,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)) {
            Text(
                text = "이 판에서 오간 돈",
                style = ChallengeTheme.typography.bold14,
                color = ChallengeTheme.colorScheme.text.primary,
            )
            VerticalSpacer(4.dp)

            if (transfers.isEmpty()) {
                Text(
                    text = "주고받을 돈이 없어요",
                    style = ChallengeTheme.typography.medium14,
                    color = ChallengeTheme.colorScheme.text.secondary,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            } else {
                transfers.forEach { transfer -> TransferRow(transfer = transfer) }
            }

            ChallengeTextButton(
                text = "장부에서 보기",
                onClick = onLedgerClick,
                color = ChallengeTheme.colorScheme.text.point,
                textStyle = ChallengeTheme.typography.medium14,
                contentPadding = PaddingValues(start = 0.dp, end = 16.dp),
            )
        }
    }
}

@Composable
private fun TransferRow(transfer: PointTransfer) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "${transfer.user.nickname}에게 ${ledgerDirectionText(transfer.amount)}",
            style = ChallengeTheme.typography.medium14,
            color = ChallengeTheme.colorScheme.text.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        HorizontalSpacer(8.dp)
        Text(
            text = formatWon(transfer.amount),
            style = ChallengeTheme.typography.bold14,
            color = if (transfer.amount > 0) {
                ChallengeTheme.colorScheme.text.point
            } else {
                ChallengeTheme.colorScheme.text.primary
            },
        )
    }
}

@Composable
private fun ThisGameTransfersCardPreviewBox(content: @Composable () -> Unit) {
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
private fun ThisGameTransfersCardPreview() {
    ThisGameTransfersCardPreviewBox {
        ThisGameTransfersCard(
            transfers = listOf(
                PointTransfer(user = UserBrief(userId = 1, nickname = "민수", profileImageUrl = null), amount = 10_000),
                PointTransfer(user = UserBrief(userId = 2, nickname = "지연", profileImageUrl = null), amount = -3_333),
            ),
            onLedgerClick = {},
        )
    }
}

@ThemePreviews
@Composable
private fun ThisGameTransfersCardEmptyPreview() {
    ThisGameTransfersCardPreviewBox {
        ThisGameTransfersCard(transfers = emptyList(), onLedgerClick = {})
    }
}
