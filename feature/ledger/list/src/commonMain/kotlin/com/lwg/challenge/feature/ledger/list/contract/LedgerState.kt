package com.lwg.challenge.feature.ledger.list.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.ledger.LedgerItem
import com.lwg.challenge.navigation.Route

@Stable
sealed interface LedgerUiState {

    @Immutable
    data object Loading : LedgerUiState

    @Immutable
    data class Error(val message: String) : LedgerUiState

    @Immutable
    data object Empty : LedgerUiState

    /** 합계·목록·정렬 모두 서버 값 그대로다. */
    @Immutable
    data class Data(val ledger: Ledger) : LedgerUiState {

        val receivableTotal: Long get() = ledger.receivableTotal
        val payableTotal: Long get() = ledger.payableTotal
        val items: List<LedgerItem> get() = ledger.items

        fun routeOf(item: LedgerItem): Route = Route.Ledger.Friend(item.friend.userId)
    }
}
