package com.lwg.challenge.remote.model.challenge

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BetEligibilityResponseTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private fun decode(body: String) = json.decodeFromString<BetEligibilityResponse>(body)

    @Test
    fun `nonFriendPairs 는 userId 쌍 순서 그대로 들어온다`() {
        val data = decode(
            """{"data":{"betPoint":10000,"items":[{"userId":12,"canBet":true},{"userId":15,"canBet":true}],"nonFriendPairs":[{"userIdA":12,"userIdB":15},{"userIdA":15,"userIdB":30}]},"error":false,"code":200,"message":""}""",
        ).data

        assertEquals(listOf(NonFriendPairDto(12L, 15L), NonFriendPairDto(15L, 30L)), data.nonFriendPairs)
    }

    @Test
    fun `nonFriendPairs 키가 없는 옛 응답은 빈 목록이다`() {
        val data = decode(
            """{"data":{"betPoint":10000,"items":[{"userId":12,"canBet":true}]},"error":false,"code":200,"message":""}""",
        ).data

        assertTrue(data.nonFriendPairs.isEmpty())
        assertEquals(1, data.items.size)
    }
}
