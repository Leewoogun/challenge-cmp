package com.lwg.challenge.remote.model.user

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WithdrawalCheckResponseTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private fun decode(body: String) = json.decodeFromString<WithdrawalCheckResponse>(body).data

    @Test
    fun `계약 예시 원문이 사유와 목록과 합계 그대로 들어온다`() {
        val data = decode(
            """
            {"data":{
              "canWithdraw":false,
              "blockers":["PAYABLE","POINT_GAME_IN_PROGRESS"],
              "payables":[{"friend":{"userId":42,"nickname":"민수","profileImageUrl":null},"amount":5000}],
              "activePointChallenges":[{"challengeId":12,"title":"운동 1시간","status":"IN_PROGRESS"}],
              "receivables":[{"friend":{"userId":43,"nickname":"지연","profileImageUrl":null},"amount":30000}],
              "receivableTotal":30000},
             "error":false,"code":200,"message":""}
            """.trimIndent(),
        )

        assertFalse(data.canWithdraw)
        assertEquals(listOf("PAYABLE", "POINT_GAME_IN_PROGRESS"), data.blockers)
        assertEquals(42L, data.payables.single().friend.userId)
        assertEquals(5_000L, data.payables.single().amount)
        val challenge = data.activePointChallenges.single()
        assertEquals(12L, challenge.challengeId)
        assertEquals("운동 1시간", challenge.title)
        assertEquals("IN_PROGRESS", challenge.status)
        assertEquals("지연", data.receivables.single().friend.nickname)
        assertEquals(30_000L, data.receivables.single().amount)
        assertEquals(30_000L, data.receivableTotal)
    }

    @Test
    fun `막힌 것이 없으면 빈 목록과 canWithdraw true 다`() {
        val data = decode(
            """{"data":{"canWithdraw":true,"blockers":[],"payables":[],"activePointChallenges":[],"receivables":[],"receivableTotal":0},"error":false,"code":200,"message":""}""",
        )

        assertTrue(data.canWithdraw)
        assertTrue(data.blockers.isEmpty())
        assertEquals(0L, data.receivableTotal)
    }

    @Test
    fun `canWithdraw 키가 빠지면 탈퇴 가능으로 읽지 않는다`() {
        assertFalse(decode("""{"data":{},"error":false,"code":200,"message":""}""").canWithdraw)
    }
}
