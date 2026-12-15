package com.lwg.challenge.feature.ledger.list.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.ledger.LedgerSummaryRow
import com.lwg.challenge.ui.components.ledger.LedgerSummarySize

@Composable
internal fun LedgerSummaryCard(
    receivableTotal: Long,
    payableTotal: Long,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChallengeTheme.colorScheme.background.card,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        LedgerSummaryRow(
            receivableTotal = receivableTotal,
            payableTotal = payableTotal,
            size = LedgerSummarySize.Large,
            modifier = Modifier.padding(20.dp),
        )
    }
}

@ThemePreviews
@Composable
private fun LedgerSummaryCardPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            LedgerSummaryCard(receivableTotal = 32_000, payableTotal = 6_000)
        }
    }
}
