package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeMember
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.remote.model.challenge.BetTypeDto
import com.lwg.challenge.remote.model.challenge.MemberDto
import com.lwg.challenge.remote.model.challenge.ParticipantResponseDto
import com.lwg.challenge.remote.model.challenge.ReceivedChallengeDto
import com.lwg.challenge.remote.model.challenge.ReceivedChallengeOpponentDto
import com.lwg.challenge.remote.model.challenge.ReceivedChallengesData
import com.lwg.challenge.remote.model.challenge.ReceivedChallengesResponse
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ChallengeMappersTest {

    private val dto = ReceivedChallengeDto(
        challengeId = 7L,
        betType = BetTypeDto.TEXT,
        betContent = "커피 사기",
        challengeDate = LocalDate(2026, 7, 28),
        deadline = LocalDateTime(2026, 7, 28, 15, 4, 5),
        createdAt = LocalDateTime(2026, 7, 28, 2, 11, 0),
        opponent = ReceivedChallengeOpponentDto(
            id = 42L,
            nickname = "민수",
            profileImageUrl = "https://example.com/profile.jpg",
            mission = "오늘 운동 1시간 하기",
        ),
        participantCount = 2,
        members = emptyList(),
    )

    // KtorfitModule.provideJson() 과 같은 옵션.
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        prettyPrint = true
    }

    // api-contract §9 — 4명 그룹에 초대받은 나. 신청자는 opponent, 다른 초대자 둘이 members 다.
    private val groupWire = """
        {"error":false,"code":200,"message":"","data":{"challenges":[
          {"challengeId":24,"betType":"TEXT","betContent":"치킨 사기","challengeDate":"2026-11-20",
           "deadline":"2026-11-21 00:00:00","createdAt":"2026-11-18 10:00:00",
           "opponent":{"id":1,"nickname":"우건","profileImageUrl":null,"mission":"운동 1시간"},
           "participantCount":4,"members":[
             {"userId":42,"nickname":"민수","profileImageUrl":"https://cdn/u/42.jpg","isChallenger":false,"response":"SIGNED"},
             {"userId":43,"nickname":"지연","profileImageUrl":null,"isChallenger":false,"response":"WAITING"}
           ]}
        ]}}
    """.trimIndent()

    private fun response(vararg challenges: ReceivedChallengeDto) =
        ReceivedChallengesResponse(ReceivedChallengesData(challenges = challenges.toList()))

    @Test
    fun `정상 wire 포맷 - 필드가 도메인으로 정확히 매핑`() {
        val result = response(dto).toReceivedChallenges()

        assertEquals(0, result.droppedCount)
        val challenge = result.items.single()
        assertEquals(7L, challenge.challengeId)
        assertEquals(42L, challenge.opponent.id)
        assertEquals("민수", challenge.opponent.nickname)
        assertEquals("https://example.com/profile.jpg", challenge.opponent.profileImageUrl)
        assertEquals("오늘 운동 1시간 하기", challenge.opponent.mission)
        assertEquals(Bet.Text("커피 사기"), challenge.bet)
        assertEquals(LocalDateTime(2026, 7, 28, 15, 4, 5), challenge.deadline)
        assertEquals(LocalDateTime(2026, 7, 28, 2, 11, 0), challenge.createdAt)
        assertEquals(2, challenge.participantCount)
        assertEquals(emptyList(), challenge.members)
    }

    @Test
    fun `members 는 서버 순서대로 매핑된다`() {
        val members = listOf(
            MemberDto(userId = 43L, nickname = "지연", isChallenger = false, response = ParticipantResponseDto.WAITING),
            MemberDto(userId = 42L, nickname = "민수", isChallenger = false, response = ParticipantResponseDto.SIGNED),
        )

        val challenge = response(dto.copy(participantCount = 4, members = members)).toReceivedChallenges().items.single()

        assertEquals(listOf(43L, 42L), challenge.members.map { it.userId })
        assertEquals(4, challenge.participantCount)
    }

    @Test
    fun `그룹 원문이 participantCount 와 members 로 도메인까지 온다`() {
        val challenge = json.decodeFromString<ReceivedChallengesResponse>(groupWire).toReceivedChallenges().items.single()

        assertEquals(1L, challenge.opponent.id)
        assertEquals(4, challenge.participantCount)
        assertEquals(
            listOf(
                ChallengeMember(42L, "민수", "https://cdn/u/42.jpg", isChallenger = false, response = ParticipantResponse.SIGNED),
                ChallengeMember(43L, "지연", null, isChallenger = false, response = ParticipantResponse.WAITING),
            ),
            challenge.members,
        )
    }

    @Test
    fun `deadline 이 null - 해당 항목 제외되고 droppedCount 1`() {
        val result = response(dto.copy(deadline = null)).toReceivedChallenges()

        assertEquals(emptyList(), result.items)
        assertEquals(1, result.droppedCount)
    }

    @Test
    fun `여러 건 중 deadline null 인 항목만 제외`() {
        val result = response(dto, dto.copy(deadline = null)).toReceivedChallenges()

        assertEquals(listOf(7L), result.items.map { it.challengeId })
        assertEquals(1, result.droppedCount)
    }

    @Test
    fun `createdAt 만 null - 항목은 유지되고 createdAt null`() {
        val result = response(dto.copy(createdAt = null)).toReceivedChallenges()

        assertEquals(0, result.droppedCount)
        val challenge = result.items.single()
        assertNull(challenge.createdAt)
        assertEquals(LocalDateTime(2026, 7, 28, 15, 4, 5), challenge.deadline)
    }

    @Test
    fun `opponent profileImageUrl null - null 유지`() {
        val result = response(dto.copy(opponent = dto.opponent.copy(profileImageUrl = null))).toReceivedChallenges()

        assertNull(result.items.single().opponent.profileImageUrl)
    }

    @Test
    fun `빈 배열 - items 비고 droppedCount 0`() {
        val result = response().toReceivedChallenges()

        assertEquals(emptyList(), result.items)
        assertEquals(0, result.droppedCount)
    }

    @Test
    fun `포인트 내기 받은 도전장 - Bet Point 로 매핑`() {
        val point = dto.copy(betType = BetTypeDto.POINT, betContent = null, betPoint = 10_000)

        assertEquals(Bet.Point(10_000), response(point).toReceivedChallenges().items.single().bet)
    }

    @Test
    fun `내기 필드 조합이 어긋난 항목 - 제외되고 droppedCount 1`() {
        val result = response(dto, dto.copy(challengeId = 8L, betContent = null)).toReceivedChallenges()

        assertEquals(listOf(7L), result.items.map { it.challengeId })
        assertEquals(1, result.droppedCount)
    }
}
