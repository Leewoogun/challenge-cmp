package com.lwg.challenge.remote.model.ledger

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LedgerResponseTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private fun decode(body: String) = json.decodeFromString<LedgerResponse>(body)

    @Test
    fun `계약 예시 원문이 합계와 항목 순서 그대로 들어온다`() {
        val data = decode(
            """
            {"data":{
              "receivableTotal":32000,"payableTotal":5000,
              "items":[
                {"friend":{"userId":42,"nickname":"민수","profileImageUrl":null},"balance":-5000,"sentAmount":5000,"sentAt":"2026-12-14 15:20:00"},
                {"friend":{"userId":43,"nickname":"지연","profileImageUrl":"https://cdn/u/43.jpg"},"balance":30000,"sentAmount":null,"sentAt":null}
              ]},
             "error":false,"code":200,"message":""}
            """.trimIndent(),
        ).data

        assertEquals(32_000L, data.receivableTotal)
        assertEquals(5_000L, data.payableTotal)
        assertEquals(listOf(42L, 43L), data.items.map { it.friend.userId })

        val sent = data.items[0]
        assertEquals("민수", sent.friend.nickname)
        assertNull(sent.friend.profileImageUrl)
        assertEquals(-5_000L, sent.balance)
        assertEquals(5_000L, sent.sentAmount)
        assertEquals(LocalDateTime(2026, 12, 14, 15, 20, 0), sent.sentAt)

        val notSent = data.items[1]
        assertEquals("https://cdn/u/43.jpg", notSent.friend.profileImageUrl)
        assertEquals(30_000L, notSent.balance)
        assertNull(notSent.sentAmount)
        assertNull(notSent.sentAt)
    }

    @Test
    fun `confirmAmount 와 remainingAfterConfirm 은 서버 값 그대로 들어온다`() {
        val item = decode(
            """{"data":{"receivableTotal":30000,"payableTotal":0,"items":[{"friend":{"userId":43,"nickname":"지연","profileImageUrl":null},"balance":30000,"sentAmount":20000,"sentAt":"2026-12-14 15:20:00","confirmAmount":20000,"remainingAfterConfirm":10000}]},"error":false,"code":200,"message":""}""",
        ).data.items.single()

        assertEquals(20_000L, item.confirmAmount)
        assertEquals(10_000L, item.remainingAfterConfirm)
    }

    @Test
    fun `confirmAmount 와 remainingAfterConfirm 키가 없는 옛 응답은 null 이다`() {
        val item = decode(
            """{"data":{"receivableTotal":30000,"payableTotal":0,"items":[{"friend":{"userId":43,"nickname":"지연","profileImageUrl":null},"balance":30000,"sentAmount":null,"sentAt":null}]},"error":false,"code":200,"message":""}""",
        ).data.items.single()

        assertNull(item.confirmAmount)
        assertNull(item.remainingAfterConfirm)
    }

    @Test
    fun `장부가 비면 합계 0 과 빈 목록이다`() {
        val data = decode(
            """{"data":{"receivableTotal":0,"payableTotal":0,"items":[]},"error":false,"code":200,"message":""}""",
        ).data

        assertEquals(0L, data.receivableTotal)
        assertEquals(0L, data.payableTotal)
        assertTrue(data.items.isEmpty())
    }

    @Test
    fun `sentAt 포맷이 어긋나면 그 값만 null 이고 응답은 산다`() {
        val item = decode(
            """{"data":{"receivableTotal":0,"payableTotal":5000,"items":[{"friend":{"userId":42,"nickname":"민수","profileImageUrl":null},"balance":-5000,"sentAmount":5000,"sentAt":"2026-12-14T15:20:00"}]},"error":false,"code":200,"message":""}""",
        ).data.items.single()

        assertEquals(5_000L, item.sentAmount)
        assertNull(item.sentAt)
    }

    @Test
    fun `확정 뒤 포인트 잔액은 음수도 그대로 들어오고 키가 없으면 null 이다`() {
        val data = decode(
            """{"data":{"receivableTotal":30000,"payableTotal":0,"items":[
              {"friend":{"userId":42,"nickname":"민수","profileImageUrl":null},"balance":30000,
               "confirmAmount":30000,"remainingAfterConfirm":0,"pointsAfterConfirm":-20000},
              {"friend":{"userId":43,"nickname":"지연","profileImageUrl":null},"balance":-5000}
            ]},"error":false,"code":200,"message":""}""",
        ).data

        assertEquals(-20_000L, data.items[0].pointsAfterConfirm)
        assertNull(data.items[1].pointsAfterConfirm)
    }
}
