package com.lwg.challenge.feature.ledger.list.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.EmptyStateCard
import com.lwg.challenge.ui.components.EmptyStateContainer

@Composable
internal fun LedgerEmptyScreen() {
    EmptyStateCard(
        title = "주고받을 돈이 없어요",
        subtitle = null,
        icon = Icons.Filled.Handshake,
        container = EmptyStateContainer.Plain,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 48.dp),
    )
}

@ThemePreviews
@Composable
private fun LedgerEmptyScreenPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            LedgerEmptyScreen()
        }
    }
}
