package com.lwg.challenge.feature.mypage.mypage.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.formatPointBalance
import com.lwg.challenge.ui.components.ledger.LedgerSummaryRow

/**
 * 잔액(포인트)과 장부 합계(원). 단위가 달라 줄을 나누고, 카드 전체가 장부 입구다.
 * 프로필 카드 안에 넣으면 승·패·무 옆에 단위가 다른 숫자가 서게 되어 따로 둔다.
 *
 * @param isPointsNegative 잔액이 0 밑이면 값을 error 색으로 칠하고 포인트 내기를 못 한다는 줄을 붙인다
 */
@Composable
internal fun MyPointsCard(
    pointsText: String,
    isPointsNegative: Boolean,
    receivableTotal: Long?,
    payableTotal: Long?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChallengeTheme.colorScheme.background.card,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ChallengeTheme.colorScheme.background.cardSub),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Toll,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = ChallengeTheme.colorScheme.icon.point,
                    )
                }

                Text(
                    text = "내 포인트",
                    style = ChallengeTheme.typography.bold14,
                    color = ChallengeTheme.colorScheme.text.primary,
                    modifier = Modifier.weight(1f),
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = pointsText,
                        style = ChallengeTheme.typography.bold16,
                        color = if (isPointsNegative) {
                            ChallengeTheme.colorScheme.error
                        } else {
                            ChallengeTheme.colorScheme.text.point
                        },
                    )
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = ChallengeTheme.colorScheme.icon.secondary,
                    )
                }
            }

            if (isPointsNegative) {
                VerticalSpacer(8.dp)
                NegativePointsNotice()
            }

            VerticalSpacer(12.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(ChallengeTheme.colorScheme.line.border),
            )
            VerticalSpacer(12.dp)

            LedgerSummaryRow(receivableTotal = receivableTotal, payableTotal = payableTotal)
        }
    }
}

@Composable
private fun NegativePointsNotice() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.Block,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = ChallengeTheme.colorScheme.error,
        )
        Text(
            text = "지금은 포인트 내기를 할 수 없어요",
            style = ChallengeTheme.typography.medium12,
            color = ChallengeTheme.colorScheme.error,
        )
    }
}

@Composable
private fun MyPointsCardPreviewBox(content: @Composable () -> Unit) {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            content()
        }
    }
}

@ThemePreviews
@Composable
private fun MyPointsCardPreview() {
    MyPointsCardPreviewBox {
        MyPointsCard(
            pointsText = "100,000",
            isPointsNegative = false,
            receivableTotal = 32_000,
            payableTotal = 6_000,
            onClick = {},
        )
    }
}

/** 0원·0원도 그대로 보인다 — 장부 입구가 사라지지 않게. */
@ThemePreviews
@Composable
private fun MyPointsCardZeroLedgerPreview() {
    MyPointsCardPreviewBox {
        MyPointsCard(
            pointsText = "100,000",
            isPointsNegative = false,
            receivableTotal = 0,
            payableTotal = 0,
            onClick = {},
        )
    }
}

@ThemePreviews
@Composable
private fun MyPointsCardNegativePreview() {
    MyPointsCardPreviewBox {
        MyPointsCard(
            pointsText = "−20,000",
            isPointsNegative = true,
            receivableTotal = 0,
            payableTotal = 70_000,
            onClick = {},
        )
    }
}

@ThemePreviews
@Composable
private fun MyPointsCardUnknownPreview() {
    MyPointsCardPreviewBox {
        MyPointsCard(
            pointsText = "—",
            isPointsNegative = false,
            receivableTotal = null,
            payableTotal = null,
            onClick = {},
        )
    }
}
