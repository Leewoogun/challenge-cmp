package com.lwg.challenge.domain.usecase

import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.ledger.LedgerItem
import com.lwg.challenge.domain.repository.LedgerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetLedgerUseCase(
    private val ledgerRepository: LedgerRepository,
) {

    operator fun invoke(onError: (String) -> Unit): Flow<Ledger> =
        ledgerRepository.getLedger(onError)

    /** 친구 1명과의 장부. 목록에 없으면(0원) null 이다. 실패하면 아무것도 흘리지 않는다. */
    operator fun invoke(friendId: Long, onError: (String) -> Unit): Flow<LedgerItem?> =
        ledgerRepository.getLedger(onError).map { ledger ->
            ledger.items.firstOrNull { it.friend.userId == friendId }
        }
}
