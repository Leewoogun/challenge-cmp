package com.lwg.challenge.domain.usecase

import com.lwg.challenge.domain.model.challenge.ChallengeDetail
import com.lwg.challenge.domain.repository.ChallengeRepository
import kotlinx.coroutines.flow.Flow

class GetChallengeDetailDataUseCase(
    private val challengeRepository: ChallengeRepository,
) {
    operator fun invoke(challengeId: Long, onError: (String) -> Unit): Flow<ChallengeDetail> =
        challengeRepository.getChallengeDetail(challengeId, onError)
}
