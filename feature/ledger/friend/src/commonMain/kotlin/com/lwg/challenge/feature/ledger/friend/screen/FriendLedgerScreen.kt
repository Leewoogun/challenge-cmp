package com.lwg.challenge.feature.ledger.friend.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.feature.ledger.friend.PreviewFriend
import com.lwg.challenge.feature.ledger.friend.PreviewLedgerEntries
import com.lwg.challenge.feature.ledger.friend.component.FriendLedgerAmountCard
import com.lwg.challenge.feature.ledger.friend.component.FriendLedgerNextPageIndicator
import com.lwg.challenge.feature.ledger.friend.component.LedgerEntriesEmptyText
import com.lwg.challenge.feature.ledger.friend.component.LedgerEntryRow
import com.lwg.challenge.feature.ledger.friend.contract.FriendLedgerUiState
import com.lwg.challenge.navigation.Route

@Composable
internal fun FriendLedgerScreen(
    uiState: FriendLedgerUiState.Data,
    listState: LazyListState,
    onEntryClick: (Route) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    ) {
        item(key = "amount") {
            FriendLedgerAmountCard(
                labelText = uiState.amountLabelText,
                amountText = uiState.amountText,
                isReceivable = uiState.isReceivable,
                isSettled = uiState.isSettled,
                statusText = uiState.statusText,
                isStatusWarning = uiState.isStatusWarning,
            )
        }

        item(key = "entries-header") {
            Text(
                text = "내역",
                style = ChallengeTheme.typography.bold14,
                color = ChallengeTheme.colorScheme.text.primary,
                modifier = Modifier
                    .padding(top = 24.dp, bottom = 4.dp)
                    .semantics { heading() },
            )
        }

        if (uiState.isEntriesEmpty) {
            item(key = "entries-empty") { LedgerEntriesEmptyText() }
        } else {
            items(
                items = uiState.entries,
                key = { entry -> entry.ledgerEntryId },
            ) { entry ->
                val route = uiState.routeOf(entry)
                LedgerEntryRow(
                    entry = entry,
                    title = uiState.entryTitleOf(entry),
                    subtitle = uiState.entrySubtitleOf(entry),
                    amountText = uiState.entryAmountTextOf(entry),
                    contentDescription = uiState.entryDescriptionOf(entry),
                    onClick = route?.let { { onEntryClick(it) } },
                )
            }
        }

        if (uiState.hasNextPage) {
            item(key = "next-page") { FriendLedgerNextPageIndicator() }
        }
    }
}

@Composable
private fun FriendLedgerScreenPreviewContainer(uiState: FriendLedgerUiState.Data) {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            FriendLedgerScreen(uiState = uiState, listState = rememberLazyListState(), onEntryClick = {})
        }
    }
}

private fun previewData(
    balance: Long,
    sentAmount: Long? = null,
    confirmAmount: Long? = null,
    remainingAfterConfirm: Long? = null,
    isPageEnd: Boolean = true,
) = FriendLedgerUiState.Data(
    friend = PreviewFriend,
    balance = balance,
    sentAmount = sentAmount,
    confirmAmount = confirmAmount,
    remainingAfterConfirm = remainingAfterConfirm,
    pointsAfterConfirm = null,
    entries = PreviewLedgerEntries,
    isPageEnd = isPageEnd,
)

@ThemePreviews
@Composable
private fun FriendLedgerScreenReceivableSentPreview() {
    FriendLedgerScreenPreviewContainer(
        previewData(balance = 30_000, sentAmount = 25_000, confirmAmount = 25_000, remainingAfterConfirm = 5_000),
    )
}

@ThemePreviews
@Composable
private fun FriendLedgerScreenPayablePreview() {
    FriendLedgerScreenPreviewContainer(previewData(balance = -5_000, isPageEnd = false))
}

@ThemePreviews
@Composable
private fun FriendLedgerScreenSettledPreview() {
    FriendLedgerScreenPreviewContainer(previewData(balance = 0))
}
