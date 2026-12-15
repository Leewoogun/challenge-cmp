package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.ActiveChallengeStatus
import com.lwg.challenge.domain.model.VerificationStatus
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.remote.model.challenge.ActiveChallengeDto
import com.lwg.challenge.remote.model.challenge.ActiveChallengeListData
import com.lwg.challenge.remote.model.challenge.ActiveChallengeMeDto
import com.lwg.challenge.remote.model.challenge.ActiveChallengeOtherDto
import com.lwg.challenge.remote.model.challenge.ActiveChallengeResponse
import com.lwg.challenge.remote.model.challenge.ActiveChallengeStatusDto
import com.lwg.challenge.remote.model.challenge.BetTypeDto
import com.lwg.challenge.remote.model.challenge.ChallengeOutcomeDto
import com.lwg.challenge.remote.model.challenge.VerificationStatusDto
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ActiveChallengeResponseMapperTest {

    private val dto = ActiveChallengeDto(
        challengeId = 1001L,
        deadline = LocalDateTime(2026, 7, 28, 15, 4, 5),
        betType = BetTypeDto.TEXT,
        betContent = "커피 사기 ☕",
        status = ActiveChallengeStatusDto.IN_PROGRESS,
        myResult = null,
        me = ActiveChallengeMeDto(
            mission = "오늘 운동 1시간 하기",
            verificationStatus = VerificationStatusDto.PENDING,
        ),
        others = listOf(
            ActiveChallengeOtherDto(
                userId = 42L,
                nickname = "민수",
                profileImageUrl = null,
                mission = "책 30페이지 읽기",
                verificationStatus = VerificationStatusDto.VERIFIED,
                forfeited = false,
            ),
        ),
    )

    private val opponent = dto.others.single()

    private val completedDto = dto.copy(
        challengeId = 2001L,
        status = ActiveChallengeStatusDto.COMPLETED,
        myResult = ChallengeOutcomeDto.WIN,
    )

    private fun response(vararg challenges: ActiveChallengeDto) =
        ActiveChallengeResponse(ActiveChallengeListData(activeChallenges = challenges.toList()))

    @Test
    fun `정상 wire 포맷 - 필드가 도메인으로 정확히 매핑`() {
        val result = response(dto).toActiveChallenges()
        val challenge = result.single()
        assertEquals(1001L, challenge.challengeId)
        assertEquals("오늘 운동 1시간 하기", challenge.me.mission)
        val other = challenge.others.single()
        assertEquals(42L, other.userId)
        assertEquals("민수", other.nickname)
        assertEquals("책 30페이지 읽기", other.mission)
        assertEquals(false, other.forfeited)
        assertEquals(LocalDateTime(2026, 7, 28, 15, 4, 5), challenge.deadline)
        assertEquals(VerificationStatus.PENDING, challenge.me.verificationStatus)
        assertEquals(VerificationStatus.VERIFIED, other.verificationStatus)
        assertEquals(Bet.Text("커피 사기 ☕"), challenge.bet)
        assertEquals(ActiveChallengeStatus.IN_PROGRESS, challenge.status)
        assertNull(challenge.outcome)
    }

    @Test
    fun `IN_PROGRESS - status 는 IN_PROGRESS 이고 outcome 은 null`() {
        val result = response(dto).toActiveChallenges()

        val challenge = result.single()
        assertEquals(ActiveChallengeStatus.IN_PROGRESS, challenge.status)
        assertNull(challenge.outcome)
    }

    @Test
    fun `COMPLETED + myResult WIN - status 는 COMPLETED 이고 outcome 은 WIN`() {
        val result = response(completedDto).toActiveChallenges()

        val challenge = result.single()
        assertEquals(ActiveChallengeStatus.COMPLETED, challenge.status)
        assertEquals(ChallengeOutcome.WIN, challenge.outcome)
    }

    @Test
    fun `myResult 4값 - 각각 대응하는 ChallengeOutcome 으로 매핑`() {
        val result = response(
            completedDto.copy(myResult = ChallengeOutcomeDto.WIN),
            completedDto.copy(myResult = ChallengeOutcomeDto.LOSE),
            completedDto.copy(myResult = ChallengeOutcomeDto.DRAW),
            completedDto.copy(myResult = ChallengeOutcomeDto.BOTH_LOSE),
        ).toActiveChallenges()

        assertEquals(
            listOf(
                ChallengeOutcome.WIN,
                ChallengeOutcome.LOSE,
                ChallengeOutcome.DRAW,
                ChallengeOutcome.BOTH_LOSE,
            ),
            result.map { it.outcome },
        )
    }

    @Test
    fun `진행 중과 판정 완료가 섞여도 서버가 준 순서가 보존된다`() {
        val result = response(
            dto.copy(challengeId = 1L, status = ActiveChallengeStatusDto.IN_PROGRESS),
            dto.copy(challengeId = 2L, status = ActiveChallengeStatusDto.IN_PROGRESS),
            completedDto.copy(challengeId = 3L, myResult = ChallengeOutcomeDto.LOSE),
            completedDto.copy(challengeId = 4L, myResult = ChallengeOutcomeDto.DRAW),
        ).toActiveChallenges()

        assertEquals(listOf(1L, 2L, 3L, 4L), result.map { it.challengeId })
        assertEquals(
            listOf(
                ActiveChallengeStatus.IN_PROGRESS,
                ActiveChallengeStatus.IN_PROGRESS,
                ActiveChallengeStatus.COMPLETED,
                ActiveChallengeStatus.COMPLETED,
            ),
            result.map { it.status },
        )
    }

    @Test
    fun `deadline null - 해당 항목 제외`() {
        val result = response(
            dto,
            dto.copy(challengeId = 1002L, deadline = null),
        ).toActiveChallenges()

        assertEquals(listOf(1001L), result.map { it.challengeId })
    }

    @Test
    fun `others 가 빈 항목 - 해당 항목 제외`() {
        val result = response(
            dto,
            dto.copy(challengeId = 1002L, others = emptyList()),
        ).toActiveChallenges()

        assertEquals(listOf(1001L), result.map { it.challengeId })
    }

    @Test
    fun `VerificationStatusDto - 도메인 3종 모두 매핑`() {
        val result = response(
            dto.copy(
                me = dto.me.copy(verificationStatus = VerificationStatusDto.PENDING),
                others = listOf(opponent.copy(verificationStatus = VerificationStatusDto.VERIFIED)),
            ),
            dto.copy(
                me = dto.me.copy(verificationStatus = VerificationStatusDto.FAILED),
                others = listOf(opponent.copy(verificationStatus = VerificationStatusDto.PENDING)),
            ),
        ).toActiveChallenges()

        assertEquals(
            listOf(VerificationStatus.PENDING, VerificationStatus.FAILED),
            result.map { it.me.verificationStatus },
        )
        assertEquals(
            listOf(VerificationStatus.VERIFIED, VerificationStatus.PENDING),
            result.map { it.others.single().verificationStatus },
        )
    }

    @Test
    fun `others 3명 - 서버가 준 순서와 기권 여부가 그대로 매핑된다`() {
        val group = dto.copy(
            others = listOf(
                opponent,
                opponent.copy(userId = 43L, nickname = "지연", forfeited = true),
                opponent.copy(userId = 44L, nickname = "소영", verificationStatus = VerificationStatusDto.FAILED),
            ),
        )

        val others = response(group).toActiveChallenges().single().others

        assertEquals(listOf(42L, 43L, 44L), others.map { it.userId })
        assertEquals(listOf(false, true, false), others.map { it.forfeited })
        assertEquals(VerificationStatus.FAILED, others[2].verificationStatus)
    }

    @Test
    fun `others profileImageUrl - 값은 그대로 null 은 null 로 매핑된다`() {
        val group = dto.copy(
            others = listOf(
                opponent.copy(profileImageUrl = "https://cdn/u/42.jpg"),
                opponent.copy(userId = 43L, profileImageUrl = null),
            ),
        )

        val others = response(group).toActiveChallenges().single().others

        assertEquals(listOf("https://cdn/u/42.jpg", null), others.map { it.profileImageUrl })
    }

    @Test
    fun `포인트 내기 - 내기와 내가 받은 포인트가 그대로 간다`() {
        val point = completedDto.copy(betType = BetTypeDto.POINT, betContent = null, betPoint = 10_000, myPayout = 20_000)

        val challenge = response(point).toActiveChallenges().single()

        assertEquals(Bet.Point(10_000), challenge.bet)
        assertEquals(20_000L, challenge.myPayout)
    }

    /** myPayout 과 다른 값을 심어 두 필드가 섞이면 깨진다. */
    @Test
    fun `포인트 내기 - myNetTransfer 가 myPayout 과 따로 그대로 간다`() {
        val point = completedDto.copy(
            betType = BetTypeDto.POINT,
            betContent = null,
            betPoint = 10_000,
            myPayout = 20_000,
            myNetTransfer = -10_000,
        )

        val challenge = response(point).toActiveChallenges().single()

        assertEquals(20_000L, challenge.myPayout)
        assertEquals(-10_000L, challenge.myNetTransfer)
    }

    @Test
    fun `텍스트 내기 - myNetTransfer 는 null 이다`() {
        assertNull(response(dto).toActiveChallenges().single().myNetTransfer)
    }

    @Test
    fun `텍스트 내기 - myPayout 은 null 이다`() {
        assertNull(response(dto).toActiveChallenges().single().myPayout)
    }

    @Test
    fun `내기 필드 조합이 어긋난 항목 - 해당 항목 제외`() {
        val result = response(
            dto,
            dto.copy(challengeId = 1002L, betType = BetTypeDto.POINT),
        ).toActiveChallenges()

        assertEquals(listOf(1001L), result.map { it.challengeId })
    }
}
