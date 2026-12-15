package com.lwg.challenge.data.datasource.remote

import com.lwg.challenge.domain.model.ledger.FriendLedgerPage
import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.ledger.SettlementConfirmed
import com.lwg.challenge.domain.model.ledger.SettlementSent
import kotlinx.coroutines.flow.Flow

interface LedgerRemoteDataSource {

    fun getLedger(onError: (String) -> Unit): Flow<Ledger>

    fun getFriendLedger(
        friendId: Long,
        nextLedgerEntryId: Long?,
        size: Int,
        onError: (String) -> Unit,
    ): Flow<FriendLedgerPage>

    fun sendSettlement(
        friendId: Long,
        onError: (String) -> Unit,
    ): Flow<SettlementSent>

    /** @param onConflict code 705 — `expectedAmount` 가 서버 금액과 달라 다시 조회해야 한다 */
    fun confirmSettlement(
        friendId: Long,
        expectedAmount: Long,
        onError: (String) -> Unit,
        onConflict: (String) -> Unit,
    ): Flow<SettlementConfirmed>
}
