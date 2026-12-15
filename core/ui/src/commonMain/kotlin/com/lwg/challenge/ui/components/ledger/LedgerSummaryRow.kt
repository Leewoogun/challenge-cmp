package com.lwg.challenge.ui.components.ledger

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.formatWon

private const val UNKNOWN_AMOUNT_TEXT = "—"

enum class LedgerSummarySize {
    /** 마이페이지 포인트 카드 아랫줄. 값 bold16. */
    Regular,

    /** 장부 화면 합계 카드. 값 bold24. */
    Large,
}

/**
 * 받을 돈 / 줄 돈 두 칸. 라벨이 방향을 말하므로 금액에 부호를 붙이지 않는다.
 *
 * @param receivableTotal 서버 합계 그대로. 조회 실패면 null 이고 `—` 로 그린다
 * @param payableTotal 서버 합계 그대로(0 이상). 조회 실패면 null
 */
@Composable
fun LedgerSummaryRow(
    receivableTotal: Long?,
    payableTotal: Long?,
    modifier: Modifier = Modifier,
    size: LedgerSummarySize = LedgerSummarySize.Regular,
) {
    val valueStyle = when (size) {
        LedgerSummarySize.Regular -> ChallengeTheme.typography.bold16
        LedgerSummarySize.Large -> ChallengeTheme.typography.bold24
    }

    Row(modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        LedgerSummaryCell(
            label = "받을 돈",
            amount = receivableTotal,
            valueStyle = valueStyle,
            valueColor = ChallengeTheme.colorScheme.text.point,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .width(1.dp)
                .fillMaxHeight()
                .background(ChallengeTheme.colorScheme.line.border),
        )
        LedgerSummaryCell(
            label = "줄 돈",
            amount = payableTotal,
            valueStyle = valueStyle,
            valueColor = ChallengeTheme.colorScheme.text.primary,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun LedgerSummaryCell(
    label: String,
    amount: Long?,
    valueStyle: TextStyle,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.semantics(mergeDescendants = true) {}) {
        Text(
            text = label,
            style = ChallengeTheme.typography.medium12,
            color = ChallengeTheme.colorScheme.text.secondary,
        )
        VerticalSpacer(4.dp)
        Text(
            text = amount?.let(::formatWon) ?: UNKNOWN_AMOUNT_TEXT,
            style = valueStyle,
            color = if (amount == null) ChallengeTheme.colorScheme.text.secondary else valueColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun LedgerSummaryRowPreviewBox(content: @Composable () -> Unit) {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            content()
        }
    }
}

@ThemePreviews
@Composable
private fun LedgerSummaryRowRegularPreview() {
    LedgerSummaryRowPreviewBox {
        LedgerSummaryRow(receivableTotal = 32_000, payableTotal = 6_000)
    }
}

@ThemePreviews
@Composable
private fun LedgerSummaryRowLargePreview() {
    LedgerSummaryRowPreviewBox {
        LedgerSummaryRow(receivableTotal = 32_000, payableTotal = 6_000, size = LedgerSummarySize.Large)
    }
}

@ThemePreviews
@Composable
private fun LedgerSummaryRowZeroPreview() {
    LedgerSummaryRowPreviewBox {
        LedgerSummaryRow(receivableTotal = 0, payableTotal = 0)
    }
}

@ThemePreviews
@Composable
private fun LedgerSummaryRowUnknownPreview() {
    LedgerSummaryRowPreviewBox {
        LedgerSummaryRow(receivableTotal = null, payableTotal = null)
    }
}
