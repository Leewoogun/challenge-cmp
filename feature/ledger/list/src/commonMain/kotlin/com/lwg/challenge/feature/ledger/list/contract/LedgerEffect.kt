package com.lwg.challenge.feature.ledger.list.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable

@Stable
sealed interface LedgerModalEffect {

    @Immutable
    data object Hidden : LedgerModalEffect

    /** 장부 쓰는 법 도움말 시트. */
    @Immutable
    data object Help : LedgerModalEffect
}

@Stable
sealed interface LedgerUiEffect {

    @Immutable
    data class ShowMessage(val message: String) : LedgerUiEffect
}
