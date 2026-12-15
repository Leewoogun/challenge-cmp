package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.ActiveChallengeStatus
import com.lwg.challenge.domain.model.VerificationStatus
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.remote.model.challenge.ActiveChallengeResponse
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * `GET /api/v1/challenges/active` 원문 JSON 에서 도메인까지 한 번에 통과시킨다.
 *
 * [ActiveChallengeResponseMapperTest] 는 DTO 를 코드로 조립하므로 JSON 키 이름·날짜 포맷·enum 문자열이
 * 사각지대다. 서버가 shape 을 바꾸면 이 테스트가 깨져야 한다.
 */
class ActiveChallengeWireFixtureTest {

    // KtorfitModule.provideJson() 과 같은 옵션. 실제 응답 파싱과 조건이 어긋나면
    // 이 테스트가 통과해도 런타임 파싱을 보장하지 못한다.
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        prettyPrint = true
    }

    private val wireResponse =
        """{"data":{"activeChallenges":[
 {"challengeId":30,"status":"IN_PROGRESS","myResult":null,
  "deadline":"2026-08-26 00:00:00","betType":"TEXT","betContent":"사진",
  "me":{"mission":"책","verificationStatus":"VERIFIED"},
  "others":[{"userId":1,"nickname":"이우건","mission":"사진 테스크","verificationStatus":"VERIFIED","forfeited":false}]},
 {"challengeId":29,"status":"COMPLETED","myResult":"BOTH_LOSE",
  "deadline":"2026-08-19 00:00:00","betType":"TEXT","betContent":"커피",
  "me":{"mission":"인증22","verificationStatus":"FAILED"},
  "others":[{"userId":1,"nickname":"이우건","mission":"인증 테스트","verificationStatus":"FAILED","forfeited":false}]}
]},"error":false,"code":200,"message":""}"""

    // api-contract §10 예시 그대로 — 3명 그룹, others 2명 중 1명 기권.
    private val groupWireResponse =
        """{"data":{"activeChallenges":[
 {"challengeId":24,"status":"IN_PROGRESS","myResult":null,
  "deadline":"2026-11-21 00:00:00","betType":"TEXT","betContent":"치킨 사기",
  "me":{"mission":"운동 1시간","verificationStatus":"PENDING"},
  "others":[
    {"userId":42,"nickname":"민수","profileImageUrl":"https://cdn/u/42.jpg","mission":"책 30쪽","verificationStatus":"VERIFIED","forfeited":false},
    {"userId":43,"nickname":"지연","profileImageUrl":null,"mission":"물 2L","verificationStatus":"PENDING","forfeited":true}
  ]}
]},"error":false,"code":200,"message":""}"""

    private fun parse(): ActiveChallengeResponse = json.decodeFromString(wireResponse)

    private fun rawChallengeAt(index: Int): JsonObject =
        json.parseToJsonElement(wireResponse)
            .jsonObject.getValue("data")
            .jsonObject.getValue("activeChallenges")
            .jsonArray[index].jsonObject

    @Test
    fun `응답 원문이 ActiveChallengeResponse 로 역직렬화된다`() {
        val response = parse()

        assertEquals(200, response.code)
        assertFalse(response.error)
        assertEquals(2, response.data.activeChallenges.size)
    }

    @Test
    fun `서버가 준 순서가 보존된다 - 진행 중이 먼저 판정 완료가 나중`() {
        val result = parse().toActiveChallenges()

        assertEquals(listOf(30L, 29L), result.map { it.challengeId })
        assertEquals(
            listOf(ActiveChallengeStatus.IN_PROGRESS, ActiveChallengeStatus.COMPLETED),
            result.map { it.status },
        )
    }

    @Test
    fun `IN_PROGRESS 1대1 항목 - me 와 others 1명이 도메인으로 그대로 매핑된다`() {
        val challenge = parse().toActiveChallenges().first()

        assertEquals(30L, challenge.challengeId)
        assertEquals(ActiveChallengeStatus.IN_PROGRESS, challenge.status)
        assertNull(challenge.outcome)
        assertEquals(LocalDateTime(2026, 8, 26, 0, 0, 0), challenge.deadline)
        assertEquals("책", challenge.me.mission)
        assertEquals(VerificationStatus.VERIFIED, challenge.me.verificationStatus)
        val other = challenge.others.single()
        assertEquals(1L, other.userId)
        assertEquals("이우건", other.nickname)
        assertEquals("사진 테스크", other.mission)
        assertEquals(VerificationStatus.VERIFIED, other.verificationStatus)
        assertEquals(Bet.Text("사진"), challenge.bet)
    }

    @Test
    fun `COMPLETED 항목 - myResult 와 FAILED 인증 상태가 도메인까지 온다`() {
        val challenge = parse().toActiveChallenges().last()

        assertEquals(29L, challenge.challengeId)
        assertEquals(ActiveChallengeStatus.COMPLETED, challenge.status)
        assertEquals(ChallengeOutcome.BOTH_LOSE, challenge.outcome)
        assertEquals(VerificationStatus.FAILED, challenge.me.verificationStatus)
        assertEquals(VerificationStatus.FAILED, challenge.others.single().verificationStatus)
    }

    @Test
    fun `IN_PROGRESS 항목의 myResult 는 키가 있고 값만 null 이다`() {
        assertEquals(JsonNull, rawChallengeAt(0)["myResult"])

        val challenge = assertNotNull(parse().toActiveChallenges().firstOrNull())
        assertNull(challenge.outcome)
    }

    @Test
    fun `그룹 원문 - others 가 서버 순서대로 오고 기권자가 표시된다`() {
        val challenge = json.decodeFromString<ActiveChallengeResponse>(groupWireResponse).toActiveChallenges().single()

        assertEquals(listOf(42L, 43L), challenge.others.map { it.userId })
        assertEquals(listOf("민수", "지연"), challenge.others.map { it.nickname })
        assertEquals(listOf(false, true), challenge.others.map { it.forfeited })
        assertEquals(VerificationStatus.VERIFIED, challenge.others[0].verificationStatus)
    }

    @Test
    fun `그룹 원문 - others 의 profileImageUrl 이 값과 null 그대로 온다`() {
        val challenge = json.decodeFromString<ActiveChallengeResponse>(groupWireResponse).toActiveChallenges().single()

        assertEquals(listOf("https://cdn/u/42.jpg", null), challenge.others.map { it.profileImageUrl })
    }

    @Test
    fun `예전 opponent 단일 shape 이 오면 빈 값으로 넘어가지 않고 파싱이 실패한다`() {
        val legacyOpponent = """{"data":{"activeChallenges":[
 {"challengeId":30,"status":"IN_PROGRESS","myResult":null,
  "deadline":"2026-08-26 00:00:00","betType":"TEXT","betContent":"사진",
  "me":{"mission":"책","verificationStatus":"VERIFIED"},
  "opponent":{"nickname":"이우건","mission":"사진 테스크","verificationStatus":"VERIFIED"}}
]},"error":false,"code":200,"message":""}"""

        assertFailsWith<SerializationException> {
            json.decodeFromString<ActiveChallengeResponse>(legacyOpponent)
        }
    }

    @Test
    fun `예전 평평한 shape 이 오면 빈 값으로 넘어가지 않고 파싱이 실패한다`() {
        val legacyFlat = """{"data":{"activeChallenges":[
 {"challengeId":30,"status":"IN_PROGRESS","myResult":null,
  "myMission":"책","opponentNickname":"이우건","opponentMission":"사진 테스크",
  "deadline":"2026-08-26 00:00:00","myVerificationStatus":"VERIFIED",
  "opponentVerificationStatus":"VERIFIED","betType":"TEXT","betContent":"사진"}
]},"error":false,"code":200,"message":""}"""

        assertFailsWith<SerializationException> {
            json.decodeFromString<ActiveChallengeResponse>(legacyFlat)
        }
    }
}
