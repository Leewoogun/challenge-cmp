package com.lwg.challenge.domain.usecase

import com.lwg.challenge.domain.model.ledger.SettlementSent
import com.lwg.challenge.domain.repository.LedgerRepository
import kotlinx.coroutines.flow.Flow

class SendSettlementUseCase(
    private val ledgerRepository: LedgerRepository,
) {

    operator fun invoke(
        friendId: Long,
        onError: (String) -> Unit,
    ): Flow<SettlementSent> = ledgerRepository.sendSettlement(friendId, onError)
}
