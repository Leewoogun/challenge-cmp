package com.lwg.challenge.remote.model.challenge

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.long
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** `is` 접두사 Boolean 키와 생성 body 의 wire 키 이름을 고정한다. 서버 키와 어긋나면 기본값으로 조용히 흡수된다. */
class GroupChallengeSerializationTest {

    // KtorfitModule.provideJson() 과 같은 옵션.
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Test
    fun `ParticipantDto 는 isMe 와 isChallenger 키 이름 그대로 직렬화된다`() {
        val encoded = json.encodeToJsonElement(
            ParticipantDto.serializer(),
            ParticipantDto(isMe = true, isChallenger = false, response = ParticipantResponseDto.SIGNED),
        ).jsonObject

        assertEquals(JsonPrimitive(true), encoded["isMe"])
        assertEquals(JsonPrimitive(false), encoded["isChallenger"])
        assertEquals(JsonPrimitive("SIGNED"), encoded["response"])
    }

    @Test
    fun `ParticipantDto 는 isMe 와 isChallenger 키를 그대로 읽는다`() {
        val decoded = json.decodeFromString<ParticipantDto>(
            """{"userId":1,"nickname":"나","isMe":true,"isChallenger":true,"response":"WAITING"}""",
        )

        assertTrue(decoded.isMe)
        assertTrue(decoded.isChallenger)
        assertEquals(ParticipantResponseDto.WAITING, decoded.response)
    }

    @Test
    fun `MemberDto 는 isChallenger 키를 그대로 읽는다`() {
        val decoded = json.decodeFromString<MemberDto>(
            """{"userId":42,"nickname":"민수","profileImageUrl":null,"isChallenger":true,"response":"REJECTED"}""",
        )

        assertTrue(decoded.isChallenger)
        assertEquals(ParticipantResponseDto.REJECTED, decoded.response)
    }

    @Test
    fun `ChallengeCreateBody 는 opponentIds 배열을 싣고 opponentId 와 rejectRule 은 없다`() {
        val encoded = json.encodeToJsonElement(
            ChallengeCreateBody.serializer(),
            ChallengeCreateBody(
                opponentIds = listOf(42L, 43L, 44L),
                myMission = "오늘 운동 1시간 하기",
                betType = BetTypeDto.TEXT,
                betContent = "치킨 사기",
                betPoint = null,
                challengeDate = "2026-11-20",
                signature = """{"v":1,"g":1000,"s":[[123,456,130,460]]}""",
            ),
        ).jsonObject

        assertEquals(
            setOf("opponentIds", "myMission", "betType", "betContent", "betPoint", "challengeDate", "signature"),
            encoded.keys,
        )
        assertEquals(listOf(42L, 43L, 44L), (encoded.getValue("opponentIds") as JsonArray).map { (it as JsonPrimitive).long })
        assertFalse("opponentId" in encoded)
        assertFalse("rejectRule" in encoded)
    }
}
