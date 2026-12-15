package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.challenge.BetEligibility
import com.lwg.challenge.remote.model.challenge.BetEligibilityItemDto
import com.lwg.challenge.remote.model.challenge.BetEligibilityResponse
import com.lwg.challenge.remote.model.challenge.NonFriendPairDto

fun BetEligibilityResponse.toBetEligibility(): BetEligibility = BetEligibility(
    betPoint = data.betPoint,
    items = data.items.map(BetEligibilityItemDto::toBetEligibilityItem),
    nonFriendPairs = data.nonFriendPairs.map(NonFriendPairDto::toNonFriendPair),
)

private fun NonFriendPairDto.toNonFriendPair(): BetEligibility.NonFriendPair =
    BetEligibility.NonFriendPair(firstUserId = userIdA, secondUserId = userIdB)

private fun BetEligibilityItemDto.toBetEligibilityItem(): BetEligibility.Item = BetEligibility.Item(
    userId = userId,
    canBet = canBet,
)
