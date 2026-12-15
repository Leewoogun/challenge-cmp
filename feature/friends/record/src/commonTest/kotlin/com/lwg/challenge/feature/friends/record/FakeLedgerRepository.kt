package com.lwg.challenge.feature.friends.record

import com.lwg.challenge.domain.model.ledger.FriendLedgerPage
import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.ledger.SettlementConfirmed
import com.lwg.challenge.domain.model.ledger.SettlementSent
import com.lwg.challenge.domain.repository.LedgerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow

class FakeLedgerRepository : LedgerRepository {

    /** null 이면 조회 실패로 emit 없이 끝난다. */
    var ledger: Ledger? = Ledger(receivableTotal = 0, payableTotal = 0, items = emptyList())

    override fun getLedger(onError: (String) -> Unit): Flow<Ledger> = flow {
        val current = ledger
        if (current == null) onError("장부를 불러오지 못했어요") else emit(current)
    }

    override fun getFriendLedger(
        friendId: Long,
        nextLedgerEntryId: Long?,
        size: Int,
        onError: (String) -> Unit,
    ): Flow<FriendLedgerPage> = emptyFlow()

    override fun sendSettlement(friendId: Long, onError: (String) -> Unit): Flow<SettlementSent> = emptyFlow()

    override fun confirmSettlement(
        friendId: Long,
        expectedAmount: Long,
        onError: (String) -> Unit,
        onConflict: (String) -> Unit,
    ): Flow<SettlementConfirmed> = emptyFlow()
}
