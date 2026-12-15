package com.lwg.challenge.remote.datasource

import com.lwg.challenge.data.datasource.remote.LedgerRemoteDataSource
import com.lwg.challenge.domain.model.ledger.FriendLedgerPage
import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.ledger.SettlementConfirmed
import com.lwg.challenge.domain.model.ledger.SettlementSent
import com.lwg.challenge.remote.api.LedgerApi
import com.lwg.challenge.remote.datasource.util.suspendOnFailureWithConflict
import com.lwg.challenge.remote.mapper.toFriendLedgerPage
import com.lwg.challenge.remote.mapper.toLedger
import com.lwg.challenge.remote.mapper.toSettlementConfirmed
import com.lwg.challenge.remote.mapper.toSettlementSent
import com.lwg.challenge.remote.model.ledger.SettlementConfirmRequest
import com.lwg.challenge.remote.network.util.suspendOnFailureWithErrorHandling
import com.lwg.challenge.remote.network.util.suspendOnSuccess
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single

@Single(binds = [LedgerRemoteDataSource::class])
class LedgerRemoteDataSourceImpl(
    private val ledgerApi: LedgerApi,
) : LedgerRemoteDataSource {

    override fun getLedger(onError: (String) -> Unit): Flow<Ledger> = flow {
        ledgerApi.getLedger()
            .suspendOnSuccess { this@flow.emit(response.toLedger()) }
            .suspendOnFailureWithErrorHandling(onError)
    }

    override fun getFriendLedger(
        friendId: Long,
        nextLedgerEntryId: Long?,
        size: Int,
        onError: (String) -> Unit,
    ): Flow<FriendLedgerPage> = flow {
        ledgerApi.getFriendLedger(friendId = friendId, nextLedgerEntryId = nextLedgerEntryId, size = size)
            .suspendOnSuccess { this@flow.emit(response.toFriendLedgerPage()) }
            .suspendOnFailureWithErrorHandling(onError)
    }

    override fun sendSettlement(
        friendId: Long,
        onError: (String) -> Unit,
    ): Flow<SettlementSent> = flow {
        ledgerApi.sendSettlement(friendId)
            .suspendOnSuccess { this@flow.emit(response.toSettlementSent()) }
            .suspendOnFailureWithErrorHandling(onError)
    }

    override fun confirmSettlement(
        friendId: Long,
        expectedAmount: Long,
        onError: (String) -> Unit,
        onConflict: (String) -> Unit,
    ): Flow<SettlementConfirmed> = flow {
        ledgerApi.confirmSettlement(friendId, SettlementConfirmRequest(expectedAmount))
            .suspendOnSuccess { this@flow.emit(response.toSettlementConfirmed()) }
            .suspendOnFailureWithConflict(onConflict = onConflict, onError = onError)
    }
}
