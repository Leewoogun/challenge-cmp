package com.lwg.challenge.push

import com.lwg.challenge.navigation.Route
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class PushEventRouteTest {

    @Test
    fun `ChallengeRequest 는 맹세 화면으로 간다`() {
        assertEquals(Route.Challenge.Oath(7L), PushEvent.ChallengeRequest(7L).toRoute())
    }

    @Test
    fun `ChallengeAccepted 는 챌린지 상세로 간다`() {
        assertEquals(Route.Challenge.Detail(7L), PushEvent.ChallengeAccepted(7L).toRoute())
    }

    @Test
    fun `ChallengeRejected 는 챌린지 상세로 간다`() {
        assertEquals(Route.Challenge.Detail(7L), PushEvent.ChallengeRejected(7L).toRoute())
    }

    @Test
    fun `OpponentVerified 는 챌린지 상세로 간다`() {
        assertEquals(Route.Challenge.Detail(7L), PushEvent.OpponentVerified(7L).toRoute())
    }

    @Test
    fun `ChallengeForfeited 는 챌린지 상세로 간다`() {
        assertEquals(Route.Challenge.Detail(7L), PushEvent.ChallengeForfeited(7L).toRoute())
    }

    @Test
    fun `ChallengeStarted 는 챌린지 상세로 간다`() {
        assertEquals(Route.Challenge.Detail(7L), PushEvent.ChallengeStarted(7L).toRoute())
    }

    @Test
    fun `SettlementSent 는 보낸 친구의 친구별 장부로 간다`() {
        assertEquals(Route.Ledger.Friend(42L), PushEvent.SettlementSent(42L).toRoute())
    }

    @Test
    fun `SettlementConfirmed 는 받은 친구의 친구별 장부로 간다`() {
        assertEquals(Route.Ledger.Friend(42L), PushEvent.SettlementConfirmed(42L).toRoute())
    }

    @Test
    fun `어떤 알림도 탭 루트로 보내지 않는다`() {
        val tabRoots = setOf(Route.Home, Route.Ranking, Route.Friends.List, Route.MyPage.Main)
        val events = listOf(
            PushEvent.ChallengeRequest(7L),
            PushEvent.ChallengeAccepted(7L),
            PushEvent.ChallengeRejected(7L),
            PushEvent.OpponentVerified(7L),
            PushEvent.ChallengeForfeited(7L),
            PushEvent.ChallengeStarted(7L),
            PushEvent.SettlementSent(7L),
            PushEvent.SettlementConfirmed(7L),
        )

        events.forEach { event -> assertFalse(event.toRoute() in tabRoots, "$event") }
    }
}
