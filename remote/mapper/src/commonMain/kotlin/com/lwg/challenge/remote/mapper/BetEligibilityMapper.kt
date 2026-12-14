package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.challenge.BetEligibility
import com.lwg.challenge.remote.model.challenge.BetEligibilityItemDto
import com.lwg.challenge.remote.model.challenge.BetEligibilityResponse

fun BetEligibilityResponse.toBetEligibility(): BetEligibility = BetEligibility(
    betPoint = data.betPoint,
    items = data.items.map(BetEligibilityItemDto::toBetEligibilityItem),
)

private fun BetEligibilityItemDto.toBetEligibilityItem(): BetEligibility.Item = BetEligibility.Item(
    userId = userId,
    canBet = canBet,
)
