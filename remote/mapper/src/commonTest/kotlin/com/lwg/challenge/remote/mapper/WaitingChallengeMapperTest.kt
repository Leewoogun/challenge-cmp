package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.remote.model.challenge.WaitingChallengesResponse
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** `GET /api/v1/challenges/waiting` 원문 → DTO → 도메인. [groupWire] 는 api-contract §8 예시 그대로다. */
class WaitingChallengeMapperTest {

    // KtorfitModule.provideJson() 과 같은 옵션.
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        prettyPrint = true
    }

    private val groupWire = """
        {
          "error": false, "code": 200, "message": "",
          "data": {
            "challenges": [
              {
                "challengeId": 24,
                "sentByMe": true,
                "canStartNow": true,
                "myMission": "운동 1시간",
                "betType": "TEXT", "betContent": "치킨 사기",
                "deadline": "2026-11-21 00:00:00",
                "members": [
                  { "userId": 42, "nickname": "민수", "profileImageUrl": null, "isChallenger": false, "response": "SIGNED" },
                  { "userId": 43, "nickname": "지연", "profileImageUrl": null, "isChallenger": false, "response": "WAITING" },
                  { "userId": 44, "nickname": "소영", "profileImageUrl": null, "isChallenger": false, "response": "REJECTED" }
                ]
              },
              {
                "challengeId": 20,
                "sentByMe": false,
                "canStartNow": false,
                "myMission": "책 30쪽",
                "betType": "TEXT", "betContent": "커피",
                "deadline": "2026-11-22 00:00:00",
                "members": [
                  { "userId": 7, "nickname": "현우", "profileImageUrl": "https://cdn/u/7.jpg", "isChallenger": true, "response": "SIGNED" },
                  { "userId": 43, "nickname": "지연", "profileImageUrl": null, "isChallenger": false, "response": "WAITING" }
                ]
              }
            ]
          }
        }
    """.trimIndent()

    private fun parse(raw: String = groupWire): WaitingChallengesResponse = json.decodeFromString(raw)

    @Test
    fun `원문 필드가 도메인으로 매핑되고 서버 순서가 보존된다`() {
        val mapped = parse().toWaitingChallenges()
        val first = mapped.items.first()

        assertEquals(0, mapped.droppedCount)
        assertEquals(listOf(24L, 20L), mapped.items.map { it.challengeId })
        assertTrue(first.sentByMe)
        assertTrue(first.canStartNow)
        assertEquals("운동 1시간", first.myMission)
        assertEquals(Bet.Text("치킨 사기"), first.bet)
        assertEquals(LocalDateTime(2026, 11, 21, 0, 0, 0), first.deadline)
    }

    @Test
    fun `members 에 거절자가 포함되고 순서가 그대로다`() {
        val members = parse().toWaitingChallenges().items.first().members

        assertEquals(listOf(42L, 43L, 44L), members.map { it.userId })
        assertEquals(
            listOf(ParticipantResponse.SIGNED, ParticipantResponse.WAITING, ParticipantResponse.REJECTED),
            members.map { it.response },
        )
    }

    @Test
    fun `남이 신청한 챌린지는 members 맨 앞이 신청자다`() {
        val received = parse().toWaitingChallenges().items.last()

        assertFalse(received.sentByMe)
        assertFalse(received.canStartNow)
        assertTrue(received.members.first().isChallenger)
        assertEquals("https://cdn/u/7.jpg", received.members.first().profileImageUrl)
    }

    @Test
    fun `deadline 을 못 읽은 항목만 제외하고 droppedCount 에 센다`() {
        val mapped = parse(groupWire.replace("2026-11-21 00:00:00", "2026-11-21T00:00:00")).toWaitingChallenges()

        assertEquals(listOf(20L), mapped.items.map { it.challengeId })
        assertEquals(1, mapped.droppedCount)
    }

    @Test
    fun `members 가 빈 항목은 제외하고 droppedCount 에 센다`() {
        val emptyMembersItem = """
            {
              "challengeId": 30, "sentByMe": true, "canStartNow": false,
              "myMission": "물 2L", "betType": "TEXT", "betContent": "커피", "deadline": "2026-11-23 00:00:00", "members": []
            },
        """.trimIndent()
        val mapped = parse(groupWire.replace("\"challenges\": [", "\"challenges\": [$emptyMembersItem")).toWaitingChallenges()

        assertEquals(listOf(24L, 20L), mapped.items.map { it.challengeId })
        assertEquals(1, mapped.droppedCount)
    }

    @Test
    fun `빈 목록이면 items 가 비고 droppedCount 0`() {
        val mapped = parse("""{"error":false,"code":200,"message":"","data":{"challenges":[]}}""").toWaitingChallenges()

        assertEquals(emptyList(), mapped.items)
        assertEquals(0, mapped.droppedCount)
    }

    @Test
    fun `모르는 response 값이 오면 파싱이 실패한다`() {
        assertFailsWith<SerializationException> { parse(groupWire.replace("\"REJECTED\"", "\"LEFT\"")) }
    }

    @Test
    fun `포인트 내기 항목은 Bet Point 로 매핑된다`() {
        val mapped = parse(groupWire.replace("\"betType\": \"TEXT\", \"betContent\": \"치킨 사기\"", "\"betType\": \"POINT\", \"betPoint\": 10000"))
            .toWaitingChallenges()

        assertEquals(Bet.Point(10_000), mapped.items.first().bet)
    }

    @Test
    fun `내기 필드 조합이 어긋난 항목은 제외하고 droppedCount 에 센다`() {
        val mapped = parse(groupWire.replace("\"betType\": \"TEXT\", \"betContent\": \"치킨 사기\"", "\"betType\": \"POINT\""))
            .toWaitingChallenges()

        assertEquals(listOf(20L), mapped.items.map { it.challengeId })
        assertEquals(1, mapped.droppedCount)
    }
}
