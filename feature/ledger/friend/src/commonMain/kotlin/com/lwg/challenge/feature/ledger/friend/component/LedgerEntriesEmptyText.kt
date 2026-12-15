package com.lwg.challenge.feature.ledger.friend.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

@Composable
internal fun LedgerEntriesEmptyText(modifier: Modifier = Modifier) {
    Text(
        text = "아직 내역이 없어요",
        style = ChallengeTheme.typography.medium14,
        color = ChallengeTheme.colorScheme.text.secondary,
        modifier = modifier.padding(vertical = 12.dp),
    )
}

@ThemePreviews
@Composable
private fun LedgerEntriesEmptyTextPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            LedgerEntriesEmptyText()
        }
    }
}
