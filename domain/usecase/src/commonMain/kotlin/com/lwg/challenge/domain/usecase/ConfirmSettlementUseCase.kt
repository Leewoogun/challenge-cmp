package com.lwg.challenge.domain.usecase

import com.lwg.challenge.domain.model.ledger.SettlementConfirmed
import com.lwg.challenge.domain.repository.LedgerRepository
import kotlinx.coroutines.flow.Flow

class ConfirmSettlementUseCase(
    private val ledgerRepository: LedgerRepository,
) {

    /**
     * @param expectedAmount 장부의 `confirmAmount` 그대로. 앱이 계산한 값을 넣지 않는다
     * @param onConflict 금액이 바뀌었다. 서버 message 를 보여주고 장부를 다시 불러야 한다
     */
    operator fun invoke(
        friendId: Long,
        expectedAmount: Long,
        onError: (String) -> Unit,
        onConflict: (String) -> Unit,
    ): Flow<SettlementConfirmed> = ledgerRepository.confirmSettlement(
        friendId = friendId,
        expectedAmount = expectedAmount,
        onError = onError,
        onConflict = onConflict,
    )
}
