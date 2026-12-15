package com.lwg.challenge.remote.model.challenge

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject

/** 내기 3필드·지급액의 wire 키 이름과 null 처리를 고정한다. */
class PointBetSerializationTest {

    // KtorfitModule.provideJson() 과 같은 옵션.
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private fun body(betType: BetTypeDto, betContent: String?, betPoint: Long?) = ChallengeCreateBody(
        opponentIds = listOf(42L),
        myMission = "운동 1시간",
        betType = betType,
        betContent = betContent,
        betPoint = betPoint,
        challengeDate = "2026-12-05",
        signature = """{"v":1,"g":1000,"s":[]}""",
    )

    @Test
    fun `POINT 생성 body 는 betContent 를 키째 null 로 보낸다`() {
        val encoded = json.encodeToJsonElement(ChallengeCreateBody.serializer(), body(BetTypeDto.POINT, null, 10_000L)).jsonObject

        assertEquals(JsonPrimitive("POINT"), encoded["betType"])
        assertEquals(JsonNull, encoded["betContent"])
        assertEquals(JsonPrimitive(10_000L), encoded["betPoint"])
    }

    @Test
    fun `TEXT 생성 body 는 betPoint 를 키째 null 로 보낸다`() {
        val encoded = json.encodeToJsonElement(ChallengeCreateBody.serializer(), body(BetTypeDto.TEXT, "치킨 사기", null)).jsonObject

        assertEquals(JsonPrimitive("TEXT"), encoded["betType"])
        assertEquals(JsonPrimitive("치킨 사기"), encoded["betContent"])
        assertEquals(JsonNull, encoded["betPoint"])
    }

    @Test
    fun `포인트 진행 중 카드는 betContent null 과 myPayout 을 읽는다`() {
        val dto = json.decodeFromString(
            ActiveChallengeDto.serializer(),
            """
            {"challengeId":1,"deadline":"2026-12-05 00:00:00","betType":"POINT","betContent":null,"betPoint":10000,
             "status":"COMPLETED","myResult":"WIN","me":{"mission":"a","verificationStatus":"VERIFIED"},
             "others":[{"userId":2,"nickname":"민수","mission":"b","verificationStatus":"FAILED","forfeited":false}],
             "myPayout":20000}
            """.trimIndent(),
        )

        assertEquals(BetTypeDto.POINT, dto.betType)
        assertNull(dto.betContent)
        assertEquals(10_000L, dto.betPoint)
        assertEquals(20_000L, dto.myPayout)
    }

    @Test
    fun `목록 카드는 myNetTransfer 를 읽고 키가 없는 옛 응답은 null 이다`() {
        val active = json.decodeFromString(
            ActiveChallengeDto.serializer(),
            """
            {"challengeId":1,"deadline":"2026-12-05 00:00:00","betType":"POINT","betPoint":10000,
             "status":"COMPLETED","myResult":"LOSE","me":{"mission":"a","verificationStatus":"FAILED"},
             "others":[{"userId":2,"nickname":"민수","mission":"b","verificationStatus":"VERIFIED","forfeited":false}],
             "myPayout":0,"myNetTransfer":-10000}
            """.trimIndent(),
        )
        val history = json.decodeFromString(
            ChallengeHistoryDto.serializer(),
            """{"challengeId":1,"challengeDate":"2026-12-05","myMission":"a","others":[{"nickname":"민수","mission":"b"}],"betType":"POINT","betPoint":10000,"myResult":"DRAW","myPayout":10000,"myNetTransfer":0}""",
        )
        val old = json.decodeFromString(
            ChallengeHistoryDto.serializer(),
            """{"challengeId":1,"challengeDate":"2026-12-05","myMission":"a","others":[{"nickname":"민수","mission":"b"}],"betType":"TEXT","betContent":"치킨","myResult":"WIN"}""",
        )

        assertEquals(-10_000L, active.myNetTransfer)
        assertEquals(0L, history.myNetTransfer)
        assertNull(old.myNetTransfer)
    }

    @Test
    fun `상세 참가자 payout 과 pot 을 읽고 키가 없으면 null 이다`() {
        val participant = json.decodeFromString(
            ParticipantDto.serializer(),
            """{"userId":1,"nickname":"나","isMe":true,"isChallenger":true,"response":"SIGNED","payout":0}""",
        )
        val waiting = json.decodeFromString(
            ParticipantDto.serializer(),
            """{"userId":2,"nickname":"지연","isMe":false,"isChallenger":false,"response":"WAITING"}""",
        )

        assertEquals(0L, participant.payout)
        assertNull(waiting.payout)
    }

    @Test
    fun `betType 이 없으면 파싱이 실패한다`() {
        assertFailsWith<SerializationException> {
            json.decodeFromString(
                ReceivedChallengeDto.serializer(),
                """{"challengeId":1,"betContent":"커피","opponent":{"id":2},"participantCount":2}""",
            )
        }
    }

    @Test
    fun `모르는 betType 이 오면 파싱이 실패한다`() {
        assertFailsWith<SerializationException> {
            json.decodeFromString(
                ReceivedChallengeDto.serializer(),
                """{"challengeId":1,"betType":"COUPON","opponent":{"id":2},"participantCount":2}""",
            )
        }
    }
}
