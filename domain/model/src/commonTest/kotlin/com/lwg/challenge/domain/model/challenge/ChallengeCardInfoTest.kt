package com.lwg.challenge.domain.model.challenge

import com.lwg.challenge.domain.model.ActiveChallenge
import com.lwg.challenge.domain.model.OtherChallengeInfo
import com.lwg.challenge.domain.model.ActiveChallengeStatus
import com.lwg.challenge.domain.model.MyChallengeInfo
import com.lwg.challenge.domain.model.VerificationStatus
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ChallengeCardInfoTest {

    private fun other(
        nickname: String,
        verification: VerificationStatus = VerificationStatus.PENDING,
        forfeited: Boolean = false,
    ) = OtherChallengeInfo(
        userId = nickname.hashCode().toLong(),
        nickname = nickname,
        profileImageUrl = null,
        mission = "$nickname 미션",
        verificationStatus = verification,
        forfeited = forfeited,
    )

    private fun active(
        others: List<OtherChallengeInfo>,
        bet: Bet = Bet.Text("치킨 사기"),
        myPayout: Long? = null,
        myNetTransfer: Long? = null,
    ) = ActiveChallenge(
        challengeId = 1L,
        me = MyChallengeInfo(mission = "운동 1시간", verificationStatus = VerificationStatus.PENDING),
        others = others,
        deadline = LocalDateTime(2026, 11, 21, 0, 0),
        bet = bet,
        status = ActiveChallengeStatus.IN_PROGRESS,
        outcome = null,
        myPayout = myPayout,
        myNetTransfer = myNetTransfer,
    )

    private fun history(
        nicknames: List<String>,
        bet: Bet = Bet.Text("치킨 사기"),
        myPayout: Long? = null,
        myNetTransfer: Long? = null,
    ) = ChallengeHistory(
        challengeId = 1L,
        challengeDate = LocalDate(2026, 8, 21),
        myMission = "운동 1시간",
        others = nicknames.map { HistoryParticipant(nickname = it, mission = "$it 미션") },
        bet = bet,
        myResult = ChallengeOutcome.BOTH_LOSE,
        myPayout = myPayout,
        myNetTransfer = myNetTransfer,
    )

    @Test
    fun `홈 카드는 내기와 받은 포인트를 그대로 싣는다`() {
        val info = ChallengeCardInfo(active(listOf(other("민수")), bet = Bet.Point(10_000), myPayout = 20_000))

        assertEquals(Bet.Point(10_000), info.bet)
        assertEquals(20_000L, info.myPayout)
    }

    @Test
    fun `보관함 카드는 내기와 받은 포인트를 그대로 싣는다`() {
        val info = ChallengeCardInfo(history(listOf("민수"), bet = Bet.Point(10_000), myPayout = 0))

        assertEquals(Bet.Point(10_000), info.bet)
        assertEquals(0L, info.myPayout)
    }

    @Test
    fun `홈과 보관함 카드는 장부 변화를 그대로 싣는다`() {
        val home = ChallengeCardInfo(active(listOf(other("민수")), bet = Bet.Point(10_000), myPayout = 20_000, myNetTransfer = 10_000))
        val archive = ChallengeCardInfo(history(listOf("민수"), bet = Bet.Point(10_000), myPayout = 0, myNetTransfer = -10_000))

        assertEquals(10_000L, home.myNetTransfer)
        assertEquals(-10_000L, archive.myNetTransfer)
    }

    @Test
    fun `텍스트 내기 카드는 받은 포인트가 null 이다`() {
        val info = ChallengeCardInfo(history(listOf("민수")))

        assertEquals(Bet.Text("치킨 사기"), info.bet)
        assertNull(info.myPayout)
    }

    @Test
    fun `1대1 홈 카드는 그룹이 아니며 외 n명이 붙지 않는다`() {
        val info = ChallengeCardInfo(active(listOf(other("민수"))))

        assertFalse(info.isGroup)
        assertNull(info.moreOthersText)
        assertFalse(info.showsOthersStack)
        assertFalse(info.showsOthersNames)
        assertEquals("민수", info.firstOther.nickname)
    }

    @Test
    fun `3명 이상 홈 카드는 첫 사람 뒤에 나머지 인원을 붙이고 스택을 그린다`() {
        val info = ChallengeCardInfo(active(listOf(other("민수"), other("지연"), other("현우"))))

        assertTrue(info.isGroup)
        assertEquals("민수", info.firstOther.nickname)
        assertEquals("외 2명", info.moreOthersText)
        assertTrue(info.showsOthersStack)
        assertFalse(info.showsOthersNames)
    }

    @Test
    fun `그룹 홈 카드 요약 - 기권자를 뺀 사람 중 인증 수와 기권 수를 센다`() {
        val info = ChallengeCardInfo(
            active(
                listOf(
                    other("민수", VerificationStatus.VERIFIED),
                    other("지연"),
                    other("현우", VerificationStatus.VERIFIED, forfeited = true),
                    other("소영", VerificationStatus.VERIFIED),
                ),
            ),
        )

        assertEquals("3명 중 2명 인증", info.othersVerificationSummaryText)
        assertEquals("기권 1", info.othersForfeitedTagText)
    }

    @Test
    fun `그룹 홈 카드 요약 - 기권 0 이면 기권 표기를 생략한다`() {
        val info = ChallengeCardInfo(active(listOf(other("민수", VerificationStatus.VERIFIED), other("지연"))))

        assertEquals("2명 중 1명 인증", info.othersVerificationSummaryText)
        assertNull(info.othersForfeitedTagText)
    }

    @Test
    fun `프로필과 기권 여부가 카드 참가자로 그대로 넘어간다`() {
        val info = ChallengeCardInfo(
            active(listOf(other("민수").copy(profileImageUrl = "https://cdn/u/42.jpg"), other("지연", forfeited = true))),
        )

        assertEquals(listOf("https://cdn/u/42.jpg", null), info.others.map { it.profileImageUrl })
        assertEquals(listOf(false, true), info.others.map { it.forfeited })
    }

    @Test
    fun `보관함 그룹 카드는 스택 대신 이름을 가운뎃점으로 잇는다`() {
        val info = ChallengeCardInfo(history(listOf("지연", "현우", "소영")))

        assertTrue(info.showsOthersNames)
        assertFalse(info.showsOthersStack)
        assertEquals("외 2명", info.moreOthersText)
        assertEquals("지연·현우·소영", info.othersNicknamesText)
    }

    @Test
    fun `보관함 1대1 카드는 상대 미션 행을 그대로 쓴다`() {
        val info = ChallengeCardInfo(history(listOf("지연")))

        assertFalse(info.isGroup)
        assertFalse(info.showsOthersNames)
        assertEquals("지연 미션", info.firstOther.mission)
        assertNull(info.firstOther.verification)
    }
}
