package com.lwg.challenge.domain.usecase

import com.lwg.challenge.domain.model.challenge.BetEligibility
import com.lwg.challenge.domain.repository.ChallengeRepository
import kotlinx.coroutines.flow.Flow

class CheckBetEligibilityUseCase(
    private val challengeRepository: ChallengeRepository,
) {

    operator fun invoke(
        betPoint: Long,
        userIds: List<Long>,
        onError: (String) -> Unit,
    ): Flow<BetEligibility> = challengeRepository.getBetEligibility(
        betPoint = betPoint,
        userIds = userIds,
        onError = onError,
    )
}
