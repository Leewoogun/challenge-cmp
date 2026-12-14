package com.lwg.challenge.remote.model.challenge

import com.lwg.challenge.remote.model.BaseResponse
import kotlinx.serialization.Serializable

/**
 * GET /api/v1/challenges/bet-eligibility 성공 응답.
 */
@Serializable
data class BetEligibilityResponse(
    val data: BetEligibilityData = BetEligibilityData(),
) : BaseResponse()

@Serializable
data class BetEligibilityData(
    val betPoint: Long = 0L,
    val items: List<BetEligibilityItemDto> = emptyList(),
)

@Serializable
data class BetEligibilityItemDto(
    val userId: Long = 0L,
    val canBet: Boolean = false,
)
