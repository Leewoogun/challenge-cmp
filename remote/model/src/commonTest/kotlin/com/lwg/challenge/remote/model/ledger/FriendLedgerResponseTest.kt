package com.lwg.challenge.remote.model.ledger

import com.lwg.challenge.remote.model.challenge.ChallengeOutcomeDto
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FriendLedgerResponseTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private fun decode(body: String) = json.decodeFromString<FriendLedgerResponse>(body)

    /** 다음 값은 이번 쪽 마지막 항목(877)이 아니라 다음 쪽 첫 항목(860)의 id 다. */
    @Test
    fun `계약 예시 원문은 머리 값과 행과 다음 키로 들어온다`() {
        val data = decode(
            """
            {"data":{
              "friend":{"userId":43,"nickname":"지연","profileImageUrl":null},
              "balance":30000,"sentAmount":null,"sentAt":null,
              "entries":[
                {"ledgerEntryId":901,"type":"SETTLE","amount":-20000,"createdAt":"2026-12-14 15:30:00","challenge":null},
                {"ledgerEntryId":877,"type":"CHALLENGE","amount":3334,"createdAt":"2026-12-14 00:05:12",
                 "challenge":{"challengeId":12,"title":"운동 1시간 · 민수·지연","challengeDate":"2026-12-13","betPoint":10000,"myOutcome":"WIN"}}
              ],
              "nextLedgerEntryId":860,"isPageEnd":false},
             "error":false,"code":200,"message":""}
            """.trimIndent(),
        ).data

        assertEquals(43L, data.friend.userId)
        assertEquals("지연", data.friend.nickname)
        assertEquals(30_000L, data.balance)
        assertNull(data.sentAmount)
        assertNull(data.sentAt)
        assertEquals(860L, data.nextLedgerEntryId)
        assertFalse(data.isPageEnd)

        val settle = data.entries[0]
        assertEquals(901L, settle.ledgerEntryId)
        assertEquals("SETTLE", settle.type)
        assertEquals(-20_000L, settle.amount)
        assertEquals(LocalDateTime(2026, 12, 14, 15, 30, 0), settle.createdAt)
        assertNull(settle.challenge)

        val challenge = assertNotNull(data.entries[1].challenge)
        assertEquals(3_334L, data.entries[1].amount)
        assertEquals(12L, challenge.challengeId)
        assertEquals("운동 1시간 · 민수·지연", challenge.title)
        assertEquals(LocalDate(2026, 12, 13), challenge.challengeDate)
        assertEquals(10_000L, challenge.betPoint)
        assertEquals(ChallengeOutcomeDto.WIN, challenge.myOutcome)
    }

    @Test
    fun `끝 쪽은 nextLedgerEntryId null 과 isPageEnd true 로 들어온다`() {
        val data = decode(
            """{"data":{"friend":{"userId":43,"nickname":"지연","profileImageUrl":null},"balance":0,"sentAmount":null,"sentAt":null,"entries":[],"nextLedgerEntryId":null,"isPageEnd":true},"error":false,"code":200,"message":""}""",
        ).data

        assertTrue(data.entries.isEmpty())
        assertEquals(0L, data.balance)
        assertNull(data.nextLedgerEntryId)
        assertTrue(data.isPageEnd)
    }

    /** false 로 떨어지면 null 키로 첫 쪽을 반복 요청한다. */
    @Test
    fun `isPageEnd 키가 빠지면 true 다`() {
        val data = decode(
            """{"data":{"friend":{"userId":43,"nickname":"지연","profileImageUrl":null},"balance":0,"entries":[]},"error":false,"code":200,"message":""}""",
        ).data

        assertTrue(data.isPageEnd)
    }

    @Test
    fun `모르는 type 이 와도 응답 전체가 깨지지 않고 문자열 그대로 들어온다`() {
        val entry = decode(
            """{"data":{"friend":{"userId":43,"nickname":"지연","profileImageUrl":null},"balance":100,"entries":[{"ledgerEntryId":5,"type":"ADJUST","amount":100,"createdAt":"2026-12-14 00:00:00","challenge":null}],"nextLedgerEntryId":null,"isPageEnd":true},"error":false,"code":200,"message":""}""",
        ).data.entries.single()

        assertEquals("ADJUST", entry.type)
    }

    @Test
    fun `머리의 confirmAmount 와 remainingAfterConfirm 은 서버 값 그대로 들어온다`() {
        val data = decode(
            """{"data":{"friend":{"userId":43,"nickname":"지연","profileImageUrl":null},"balance":30000,"sentAmount":null,"sentAt":null,"confirmAmount":30000,"remainingAfterConfirm":0,"entries":[],"nextLedgerEntryId":null,"isPageEnd":true},"error":false,"code":200,"message":""}""",
        ).data

        assertEquals(30_000L, data.confirmAmount)
        assertEquals(0L, data.remainingAfterConfirm)
    }

    @Test
    fun `머리의 confirmAmount 와 remainingAfterConfirm 키가 없는 옛 응답은 null 이다`() {
        val data = decode(
            """{"data":{"friend":{"userId":43,"nickname":"지연","profileImageUrl":null},"balance":30000,"entries":[],"nextLedgerEntryId":null,"isPageEnd":true},"error":false,"code":200,"message":""}""",
        ).data

        assertNull(data.confirmAmount)
        assertNull(data.remainingAfterConfirm)
    }

    @Test
    fun `보냈어요 미확정 건은 금액과 시각으로 들어온다`() {
        val data = decode(
            """{"data":{"friend":{"userId":42,"nickname":"민수","profileImageUrl":null},"balance":-5000,"sentAmount":5000,"sentAt":"2026-12-14 15:20:00","entries":[],"nextLedgerEntryId":null,"isPageEnd":true},"error":false,"code":200,"message":""}""",
        ).data

        assertEquals(-5_000L, data.balance)
        assertEquals(5_000L, data.sentAmount)
        assertEquals(LocalDateTime(2026, 12, 14, 15, 20, 0), data.sentAt)
    }

    @Test
    fun `확정 뒤 포인트 잔액은 음수도 그대로 들어오고 키가 없는 옛 응답은 null 이다`() {
        val withPoints = decode(
            """{"data":{"friend":{"userId":43,"nickname":"지연","profileImageUrl":null},"balance":30000,
              "confirmAmount":30000,"remainingAfterConfirm":0,"pointsAfterConfirm":-20000,
              "entries":[],"nextLedgerEntryId":null,"isPageEnd":true},"error":false,"code":200,"message":""}""",
        ).data
        val legacy = decode(
            """{"data":{"friend":{"userId":43,"nickname":"지연","profileImageUrl":null},"balance":30000,
              "entries":[],"nextLedgerEntryId":null,"isPageEnd":true},"error":false,"code":200,"message":""}""",
        ).data

        assertEquals(-20_000L, withPoints.pointsAfterConfirm)
        assertNull(legacy.pointsAfterConfirm)
    }
}
