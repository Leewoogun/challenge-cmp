package com.lwg.challenge.data.repository

import com.lwg.challenge.data.datasource.remote.LedgerRemoteDataSource
import com.lwg.challenge.domain.model.ledger.FriendLedgerPage
import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.ledger.SettlementConfirmed
import com.lwg.challenge.domain.model.ledger.SettlementSent
import com.lwg.challenge.domain.repository.LedgerRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Single

@Single(binds = [LedgerRepository::class])
class LedgerRepositoryImpl(
    private val ledgerRemoteDataSource: LedgerRemoteDataSource,
) : LedgerRepository {

    override fun getLedger(onError: (String) -> Unit): Flow<Ledger> =
        ledgerRemoteDataSource.getLedger(onError)

    override fun getFriendLedger(
        friendId: Long,
        nextLedgerEntryId: Long?,
        size: Int,
        onError: (String) -> Unit,
    ): Flow<FriendLedgerPage> = ledgerRemoteDataSource.getFriendLedger(
        friendId = friendId,
        nextLedgerEntryId = nextLedgerEntryId,
        size = size,
        onError = onError,
    )

    override fun sendSettlement(
        friendId: Long,
        onError: (String) -> Unit,
    ): Flow<SettlementSent> = ledgerRemoteDataSource.sendSettlement(friendId, onError)

    override fun confirmSettlement(
        friendId: Long,
        expectedAmount: Long,
        onError: (String) -> Unit,
        onConflict: (String) -> Unit,
    ): Flow<SettlementConfirmed> = ledgerRemoteDataSource.confirmSettlement(
        friendId = friendId,
        expectedAmount = expectedAmount,
        onError = onError,
        onConflict = onConflict,
    )
}
