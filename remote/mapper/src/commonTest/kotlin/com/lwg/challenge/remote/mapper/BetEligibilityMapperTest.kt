package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.challenge.BetEligibility
import com.lwg.challenge.remote.model.challenge.BetEligibilityData
import com.lwg.challenge.remote.model.challenge.BetEligibilityItemDto
import com.lwg.challenge.remote.model.challenge.BetEligibilityResponse
import com.lwg.challenge.remote.model.challenge.NonFriendPairDto
import kotlin.test.Test
import kotlin.test.assertEquals

class BetEligibilityMapperTest {

    private fun response(betPoint: Long, vararg items: BetEligibilityItemDto) =
        BetEligibilityResponse(BetEligibilityData(betPoint = betPoint, items = items.toList()))

    /** 오름차순이 아닌 순서를 심어 매퍼가 정렬하면 깨진다. */
    @Test
    fun `items 는 서버가 준 요청 순서 그대로다`() {
        val result = response(
            10_000,
            BetEligibilityItemDto(userId = 15, canBet = false),
            BetEligibilityItemDto(userId = 12, canBet = true),
            BetEligibilityItemDto(userId = 30, canBet = false),
        ).toBetEligibility()

        assertEquals(listOf(15L, 12L, 30L), result.items.map { it.userId })
    }

    @Test
    fun `canBet 은 서버 값 그대로 옮긴다`() {
        val result = response(
            10_000,
            BetEligibilityItemDto(userId = 12, canBet = true),
            BetEligibilityItemDto(userId = 15, canBet = false),
        ).toBetEligibility()

        assertEquals(
            BetEligibility(
                betPoint = 10_000,
                items = listOf(
                    BetEligibility.Item(userId = 12, canBet = true),
                    BetEligibility.Item(userId = 15, canBet = false),
                ),
            ),
            result,
        )
    }

    @Test
    fun `nonFriendPairs 는 쌍과 순서를 그대로 옮긴다`() {
        val result = BetEligibilityResponse(
            BetEligibilityData(betPoint = 10_000, nonFriendPairs = listOf(NonFriendPairDto(15L, 12L), NonFriendPairDto(12L, 30L))),
        ).toBetEligibility()

        assertEquals(
            listOf(
                BetEligibility.NonFriendPair(firstUserId = 15L, secondUserId = 12L),
                BetEligibility.NonFriendPair(firstUserId = 12L, secondUserId = 30L),
            ),
            result.nonFriendPairs,
        )
    }

    @Test
    fun `nonFriendPairs 가 없으면 빈 목록이다`() {
        assertEquals(emptyList(), response(10_000, BetEligibilityItemDto(12, true)).toBetEligibility().nonFriendPairs)
    }

    @Test
    fun `betPoint 는 응답 에코를 그대로 싣는다`() {
        assertEquals(3_500L, response(3_500, BetEligibilityItemDto(12, true)).toBetEligibility().betPoint)
    }
}
