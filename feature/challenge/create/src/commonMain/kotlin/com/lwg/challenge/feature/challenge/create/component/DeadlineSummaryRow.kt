package com.lwg.challenge.feature.challenge.create.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

/** 고른 마감 한 줄 `🕒 마감 12/12(토) 24:00`. 카드마다 안내를 달던 자리를 대신한다. */
@Composable
internal fun DeadlineSummaryRow(
    deadlineText: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Schedule,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = ChallengeTheme.colorScheme.icon.point,
        )
        Text(
            text = "마감",
            style = ChallengeTheme.typography.medium14,
            color = ChallengeTheme.colorScheme.text.secondary,
        )
        Text(
            text = deadlineText,
            style = ChallengeTheme.typography.bold14,
            color = ChallengeTheme.colorScheme.text.primary,
        )
    }
}

@ThemePreviews
@Composable
private fun DeadlineSummaryRowPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            DeadlineSummaryRow(deadlineText = "12/12(토) 24:00")
        }
    }
}
