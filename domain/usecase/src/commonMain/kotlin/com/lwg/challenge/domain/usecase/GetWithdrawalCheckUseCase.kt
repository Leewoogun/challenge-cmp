package com.lwg.challenge.domain.usecase

import com.lwg.challenge.domain.model.user.WithdrawalCheck
import com.lwg.challenge.domain.repository.WithdrawRepository
import kotlinx.coroutines.flow.Flow

class GetWithdrawalCheckUseCase(
    private val withdrawRepository: WithdrawRepository,
) {

    operator fun invoke(onError: (String) -> Unit): Flow<WithdrawalCheck> =
        withdrawRepository.getWithdrawalCheck(onError)
}
