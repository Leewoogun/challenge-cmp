package com.lwg.challenge.feature.ledger.list.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.feature.ledger.list.PreviewLedger
import com.lwg.challenge.feature.ledger.list.component.LedgerSummaryCard
import com.lwg.challenge.feature.ledger.list.contract.LedgerUiState
import com.lwg.challenge.navigation.Route
import com.lwg.challenge.ui.components.ledger.LedgerFriendRow

@Composable
internal fun LedgerScreen(
    uiState: LedgerUiState.Data,
    onFriendClick: (Route) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    ) {
        item(key = "summary") {
            LedgerSummaryCard(
                receivableTotal = uiState.receivableTotal,
                payableTotal = uiState.payableTotal,
            )
        }

        item(key = "friends-header") {
            Text(
                text = "친구별",
                style = ChallengeTheme.typography.bold14,
                color = ChallengeTheme.colorScheme.text.primary,
                modifier = Modifier
                    .padding(top = 24.dp, bottom = 4.dp)
                    .semantics { heading() },
            )
        }

        items(
            items = uiState.items,
            key = { item -> item.friend.userId },
        ) { item ->
            LedgerFriendRow(
                item = item,
                onClick = { onFriendClick(uiState.routeOf(item)) },
            )
        }
    }
}

@ThemePreviews
@Composable
private fun LedgerScreenPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            LedgerScreen(uiState = LedgerUiState.Data(PreviewLedger), onFriendClick = {})
        }
    }
}
