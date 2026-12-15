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
    /** 서로 친구가 아닌 초대자 쌍, 초대 순. 키가 없는 옛 응답도 빈 목록으로 읽는다. */
    val nonFriendPairs: List<NonFriendPairDto> = emptyList(),
)

@Serializable
data class NonFriendPairDto(
    val userIdA: Long = 0L,
    val userIdB: Long = 0L,
)

@Serializable
data class BetEligibilityItemDto(
    val userId: Long = 0L,
    val canBet: Boolean = false,
)
