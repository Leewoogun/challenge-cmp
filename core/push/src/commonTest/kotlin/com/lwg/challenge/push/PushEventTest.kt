package com.lwg.challenge.push

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PushEventTest {

    @Test
    fun `CHALLENGE_REQUEST 데이터를 ChallengeRequest 로 읽는다`() {
        val event = PushEvent.from(mapOf("type" to "CHALLENGE_REQUEST", "challengeId" to "7"))

        assertEquals(PushEvent.ChallengeRequest(7L), event)
    }

    @Test
    fun `CHALLENGE_ACCEPTED 데이터를 ChallengeAccepted 로 읽는다`() {
        val event = PushEvent.from(mapOf("type" to "CHALLENGE_ACCEPTED", "challengeId" to "7"))

        assertEquals(PushEvent.ChallengeAccepted(7L), event)
    }

    @Test
    fun `CHALLENGE_REJECTED 데이터를 ChallengeRejected 로 읽는다`() {
        val event = PushEvent.from(mapOf("type" to "CHALLENGE_REJECTED", "challengeId" to "7"))

        assertEquals(PushEvent.ChallengeRejected(7L), event)
    }

    @Test
    fun `OPPONENT_VERIFIED 데이터를 OpponentVerified 로 읽는다`() {
        val event = PushEvent.from(mapOf("type" to "OPPONENT_VERIFIED", "challengeId" to "7"))

        assertEquals(PushEvent.OpponentVerified(7L), event)
    }

    @Test
    fun `CHALLENGE_FORFEITED 데이터를 ChallengeForfeited 로 읽는다`() {
        val event = PushEvent.from(mapOf("type" to "CHALLENGE_FORFEITED", "challengeId" to "7"))

        assertEquals(PushEvent.ChallengeForfeited(7L), event)
    }

    @Test
    fun `CHALLENGE_STARTED 데이터를 ChallengeStarted 로 읽는다`() {
        val event = PushEvent.from(mapOf("type" to "CHALLENGE_STARTED", "challengeId" to "7"))

        assertEquals(PushEvent.ChallengeStarted(7L), event)
    }

    @Test
    fun `모르는 type 이면 null 을 반환한다`() {
        assertNull(PushEvent.from(mapOf("type" to "REMIND", "challengeId" to "7")))
    }

    @Test
    fun `type 키가 없으면 null 을 반환한다`() {
        assertNull(PushEvent.from(mapOf("challengeId" to "7")))
    }

    @Test
    fun `challengeId 키가 없으면 null 을 반환한다`() {
        assertNull(PushEvent.from(mapOf("type" to "CHALLENGE_ACCEPTED")))
    }

    @Test
    fun `challengeId 가 숫자가 아니면 null 을 반환한다`() {
        assertNull(PushEvent.from(mapOf("type" to "CHALLENGE_ACCEPTED", "challengeId" to "abc")))
    }

    @Test
    fun `challengeId 가 빈 문자열이면 null 을 반환한다`() {
        assertNull(PushEvent.from(mapOf("type" to "CHALLENGE_ACCEPTED", "challengeId" to "")))
    }

    @Test
    fun `of 는 CHALLENGE_REQUEST 를 ChallengeRequest 로 만든다`() {
        assertEquals(PushEvent.ChallengeRequest(7L), PushEvent.of("CHALLENGE_REQUEST", 7L))
    }

    @Test
    fun `of 는 CHALLENGE_ACCEPTED 를 ChallengeAccepted 로 만든다`() {
        assertEquals(PushEvent.ChallengeAccepted(7L), PushEvent.of("CHALLENGE_ACCEPTED", 7L))
    }

    @Test
    fun `of 는 CHALLENGE_REJECTED 를 ChallengeRejected 로 만든다`() {
        assertEquals(PushEvent.ChallengeRejected(7L), PushEvent.of("CHALLENGE_REJECTED", 7L))
    }

    @Test
    fun `of 는 OPPONENT_VERIFIED 를 OpponentVerified 로 만든다`() {
        assertEquals(PushEvent.OpponentVerified(7L), PushEvent.of("OPPONENT_VERIFIED", 7L))
    }

    @Test
    fun `of 는 CHALLENGE_FORFEITED 를 ChallengeForfeited 로 만든다`() {
        assertEquals(PushEvent.ChallengeForfeited(7L), PushEvent.of("CHALLENGE_FORFEITED", 7L))
    }

    @Test
    fun `of 는 모르는 타입이면 null 을 낸다`() {
        assertNull(PushEvent.of("SIGN_REQUEST", 7L))
    }

    @Test
    fun `of 는 referenceId 가 null 이면 null 을 낸다`() {
        assertNull(PushEvent.of("CHALLENGE_ACCEPTED", null))
    }

    @Test
    fun `of 는 CHALLENGE_STARTED 를 ChallengeStarted 로 만든다`() {
        assertEquals(PushEvent.ChallengeStarted(7L), PushEvent.of("CHALLENGE_STARTED", 7L))
    }

    /**
     * 아래 TYPE_ 단언들이 리터럴인 이유: 알림 목록은 타입 리터럴을 한 건도 갖지 않고 전부 이 상수를
     * 참조한다. 그래서 상수 값이 서버 어휘와 어긋나면 아이콘·색·목적지가 **한꺼번에** 폴백으로
     * 내려앉는데, 그 자리에서는 아무것도 실패하지 않는다. 상수끼리 비교하면 값이 틀려도 통과하므로
     * 서버가 쓰는 문자열을 여기 한 곳에 박아 둔다.
     */
    @Test
    fun `TYPE_CHALLENGE_REQUEST 는 서버가 보내는 문자열과 같다`() {
        assertEquals("CHALLENGE_REQUEST", PushEvent.TYPE_CHALLENGE_REQUEST)
    }

    @Test
    fun `TYPE_CHALLENGE_ACCEPTED 는 서버가 보내는 문자열과 같다`() {
        assertEquals("CHALLENGE_ACCEPTED", PushEvent.TYPE_CHALLENGE_ACCEPTED)
    }

    @Test
    fun `TYPE_CHALLENGE_REJECTED 는 서버가 보내는 문자열과 같다`() {
        assertEquals("CHALLENGE_REJECTED", PushEvent.TYPE_CHALLENGE_REJECTED)
    }

    @Test
    fun `TYPE_OPPONENT_VERIFIED 는 서버가 보내는 문자열과 같다`() {
        assertEquals("OPPONENT_VERIFIED", PushEvent.TYPE_OPPONENT_VERIFIED)
    }

    @Test
    fun `TYPE_CHALLENGE_FORFEITED 는 서버가 보내는 문자열과 같다`() {
        assertEquals("CHALLENGE_FORFEITED", PushEvent.TYPE_CHALLENGE_FORFEITED)
    }

    @Test
    fun `TYPE_CHALLENGE_STARTED 는 서버가 보내는 문자열과 같다`() {
        assertEquals("CHALLENGE_STARTED", PushEvent.TYPE_CHALLENGE_STARTED)
    }

    @Test
    fun `TYPE_SETTLEMENT_SENT 는 서버가 보내는 문자열과 같다`() {
        assertEquals("SETTLEMENT_SENT", PushEvent.TYPE_SETTLEMENT_SENT)
    }

    @Test
    fun `TYPE_SETTLEMENT_CONFIRMED 는 서버가 보내는 문자열과 같다`() {
        assertEquals("SETTLEMENT_CONFIRMED", PushEvent.TYPE_SETTLEMENT_CONFIRMED)
    }

    @Test
    fun `of 는 정산 알림 타입의 referenceId 를 상대 userId 로 읽는다`() {
        assertEquals(PushEvent.SettlementSent(42L), PushEvent.of(PushEvent.TYPE_SETTLEMENT_SENT, 42L))
        assertEquals(PushEvent.SettlementConfirmed(42L), PushEvent.of(PushEvent.TYPE_SETTLEMENT_CONFIRMED, 42L))
    }

    @Test
    fun `SETTLEMENT_SENT 데이터는 friendId 키로 SettlementSent 를 읽는다`() {
        val event = PushEvent.from(mapOf("type" to "SETTLEMENT_SENT", "friendId" to "42"))

        assertEquals(PushEvent.SettlementSent(42L), event)
    }

    @Test
    fun `SETTLEMENT_CONFIRMED 데이터는 friendId 키로 SettlementConfirmed 를 읽는다`() {
        val event = PushEvent.from(mapOf("type" to "SETTLEMENT_CONFIRMED", "friendId" to "42"))

        assertEquals(PushEvent.SettlementConfirmed(42L), event)
    }

    @Test
    fun `정산 알림은 challengeId 키만 있으면 null 을 반환한다`() {
        assertNull(PushEvent.from(mapOf("type" to "SETTLEMENT_SENT", "challengeId" to "7")))
    }

    @Test
    fun `챌린지 알림은 friendId 키를 보지 않는다`() {
        assertNull(PushEvent.from(mapOf("type" to "CHALLENGE_ACCEPTED", "friendId" to "42")))
    }

    @Test
    fun `KEY_FRIEND_ID 는 서버가 보내는 키와 같다`() {
        assertEquals("friendId", PushEvent.KEY_FRIEND_ID)
    }

    @Test
    fun `트레이 태그는 챌린지 알림이 challenge 접두어이고 정산 알림이 ledger 접두어다`() {
        assertEquals("challenge-7", PushEvent.ChallengeAccepted(7L).trayTag)
        assertEquals("challenge-7", PushEvent.ChallengeRequest(7L).trayTag)
        assertEquals("ledger-7", PushEvent.SettlementSent(7L).trayTag)
        assertEquals("ledger-7", PushEvent.SettlementConfirmed(7L).trayTag)
    }

    @Test
    fun `KEYS 는 소비 후 지워야 할 키를 모두 담는다`() {
        assertTrue(PushEvent.KEY_TYPE in PushEvent.KEYS)
        assertTrue(PushEvent.KEY_CHALLENGE_ID in PushEvent.KEYS)
        assertTrue(PushEvent.KEY_FRIEND_ID in PushEvent.KEYS)
        assertEquals(3, PushEvent.KEYS.size)
    }
}
