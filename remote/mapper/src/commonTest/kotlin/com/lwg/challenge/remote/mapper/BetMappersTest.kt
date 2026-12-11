package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeCreateInput
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.remote.model.challenge.BetTypeDto
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BetMappersTest {

    @Test
    fun `TEXT 와 betContent 만 있으면 텍스트 내기다`() {
        assertEquals(Bet.Text("치킨 사기"), betOf(BetTypeDto.TEXT, "치킨 사기", null))
    }

    @Test
    fun `POINT 와 betPoint 만 있으면 포인트 내기다`() {
        assertEquals(Bet.Point(10_000), betOf(BetTypeDto.POINT, null, 10_000))
    }

    @Test
    fun `TEXT 인데 betContent 가 없거나 betPoint 가 있으면 null`() {
        assertNull(betOf(BetTypeDto.TEXT, null, null))
        assertNull(betOf(BetTypeDto.TEXT, "치킨 사기", 10_000))
    }

    @Test
    fun `POINT 인데 betPoint 가 없거나 1 미만이거나 betContent 가 있으면 null`() {
        assertNull(betOf(BetTypeDto.POINT, null, null))
        assertNull(betOf(BetTypeDto.POINT, null, 0))
        assertNull(betOf(BetTypeDto.POINT, "", 10_000))
    }

    private fun input(bet: Bet) = ChallengeCreateInput(
        opponentIds = listOf(42L),
        myMission = "운동 1시간",
        challengeDate = LocalDate(2026, 12, 5),
        signature = Signature.Empty,
        bet = bet,
    )

    @Test
    fun `텍스트 내기 신청은 betPoint 를 null 로 보낸다`() {
        val body = input(Bet.Text("치킨 사기")).toBody()

        assertEquals(BetTypeDto.TEXT, body.betType)
        assertEquals("치킨 사기", body.betContent)
        assertNull(body.betPoint)
    }

    @Test
    fun `포인트 내기 신청은 betContent 를 null 로 보낸다`() {
        val body = input(Bet.Point(10_000)).toBody()

        assertEquals(BetTypeDto.POINT, body.betType)
        assertNull(body.betContent)
        assertEquals(10_000L, body.betPoint)
    }
}
