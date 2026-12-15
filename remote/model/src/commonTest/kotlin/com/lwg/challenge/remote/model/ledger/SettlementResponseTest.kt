package com.lwg.challenge.remote.model.ledger

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SettlementResponseTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Test
    fun `보냈어요 응답은 음수 잔액과 기록 금액과 시각 그대로 들어온다`() {
        val data = json.decodeFromString<SettlementSentResponse>(
            """{"data":{"balance":-5000,"sentAmount":5000,"sentAt":"2026-12-14 15:20:00"},"error":false,"code":200,"message":""}""",
        ).data

        assertEquals(-5_000L, data.balance)
        assertEquals(5_000L, data.sentAmount)
        assertEquals(LocalDateTime(2026, 12, 14, 15, 20, 0), data.sentAt)
    }

    @Test
    fun `받았어요 응답은 확정 뒤 상태 그대로 들어온다`() {
        val data = json.decodeFromString<SettlementConfirmResponse>(
            """{"data":{"settledAmount":20000,"balance":10000,"sentAmount":null,"sentAt":null,"confirmAmount":10000},"error":false,"code":200,"message":""}""",
        ).data

        assertEquals(20_000L, data.settledAmount)
        assertEquals(10_000L, data.balance)
        assertNull(data.sentAmount)
        assertNull(data.sentAt)
        assertEquals(10_000L, data.confirmAmount)
    }

    @Test
    fun `전액 확정이면 confirmAmount 는 null 이다`() {
        val data = json.decodeFromString<SettlementConfirmResponse>(
            """{"data":{"settledAmount":30000,"balance":0,"sentAmount":null,"sentAt":null,"confirmAmount":null},"error":false,"code":200,"message":""}""",
        ).data

        assertEquals(30_000L, data.settledAmount)
        assertEquals(0L, data.balance)
        assertNull(data.confirmAmount)
    }

    @Test
    fun `확정 요청 body 는 expectedAmount 하나다`() {
        assertEquals(
            """{"expectedAmount":30000}""",
            json.encodeToString(SettlementConfirmRequest.serializer(), SettlementConfirmRequest(30_000L)),
        )
    }

    @Test
    fun `받았어요 응답의 확정 뒤 포인트 잔액은 음수도 그대로이고 키가 없으면 null 이다`() {
        val withPoints = json.decodeFromString<SettlementConfirmResponse>(
            """{"data":{"settledAmount":20000,"balance":10000,"confirmAmount":10000,"pointsAfterConfirm":-5000},"error":false,"code":200,"message":""}""",
        ).data
        val legacy = json.decodeFromString<SettlementConfirmResponse>(
            """{"data":{"settledAmount":20000,"balance":10000,"confirmAmount":10000},"error":false,"code":200,"message":""}""",
        ).data

        assertEquals(-5_000L, withPoints.pointsAfterConfirm)
        assertNull(legacy.pointsAfterConfirm)
    }
}
