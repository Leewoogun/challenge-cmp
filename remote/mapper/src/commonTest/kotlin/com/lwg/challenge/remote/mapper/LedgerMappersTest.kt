package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.ledger.FriendLedgerPage
import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.ledger.LedgerChallenge
import com.lwg.challenge.domain.model.ledger.LedgerEntry
import com.lwg.challenge.domain.model.ledger.LedgerEntryType
import com.lwg.challenge.domain.model.ledger.LedgerItem
import com.lwg.challenge.domain.model.ledger.SettlementConfirmed
import com.lwg.challenge.domain.model.ledger.SettlementSent
import com.lwg.challenge.remote.model.challenge.ChallengeOutcomeDto
import com.lwg.challenge.remote.model.friend.FriendRecordFriendDto
import com.lwg.challenge.remote.model.ledger.FriendLedgerData
import com.lwg.challenge.remote.model.ledger.FriendLedgerResponse
import com.lwg.challenge.remote.model.ledger.LedgerChallengeDto
import com.lwg.challenge.remote.model.ledger.LedgerData
import com.lwg.challenge.remote.model.ledger.LedgerEntryDto
import com.lwg.challenge.remote.model.ledger.LedgerItemDto
import com.lwg.challenge.remote.model.ledger.LedgerResponse
import com.lwg.challenge.remote.model.ledger.SettlementConfirmData
import com.lwg.challenge.remote.model.ledger.SettlementConfirmResponse
import com.lwg.challenge.remote.model.ledger.SettlementSentData
import com.lwg.challenge.remote.model.ledger.SettlementSentResponse
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LedgerMappersTest {

    private val minsuDto = FriendRecordFriendDto(userId = 42L, nickname = "민수", profileImageUrl = null)
    private val jiyeonDto = FriendRecordFriendDto(userId = 43L, nickname = "지연", profileImageUrl = "https://cdn/u/43.jpg")
    private val minsu = UserBrief(userId = 42L, nickname = "민수", profileImageUrl = null)
    private val jiyeon = UserBrief(userId = 43L, nickname = "지연", profileImageUrl = "https://cdn/u/43.jpg")
    private val sentAt = LocalDateTime(2026, 12, 14, 15, 20, 0)

    private fun entryDto(
        id: Long,
        type: String = "SETTLE",
        createdAt: LocalDateTime? = LocalDateTime(2026, 12, 14, 0, 0, 0),
        challenge: LedgerChallengeDto? = null,
    ) = LedgerEntryDto(ledgerEntryId = id, type = type, amount = 100L, createdAt = createdAt, challenge = challenge)

    private fun friendLedger(vararg entries: LedgerEntryDto, nextLedgerEntryId: Long? = null) = FriendLedgerResponse(
        FriendLedgerData(
            friend = jiyeonDto,
            balance = 30_000L,
            confirmAmount = 30_000L,
            remainingAfterConfirm = 0L,
            entries = entries.toList(),
            nextLedgerEntryId = nextLedgerEntryId,
            isPageEnd = nextLedgerEntryId == null,
        ),
    )

    /** 합계·남는 금액을 계산 결과와 다르게 심어 앱이 다시 계산하면 깨진다. */
    @Test
    fun `장부 목록은 합계와 항목을 서버 값과 순서 그대로 옮긴다`() {
        val result = LedgerResponse(
            LedgerData(
                receivableTotal = 99_999L,
                payableTotal = 1L,
                items = listOf(
                    LedgerItemDto(friend = minsuDto, balance = -5_000L, sentAmount = 5_000L, sentAt = sentAt),
                    LedgerItemDto(
                        friend = jiyeonDto,
                        balance = 30_000L,
                        confirmAmount = 20_000L,
                        remainingAfterConfirm = 7L,
                    ),
                ),
            ),
        ).toLedger()

        assertEquals(
            Ledger(
                receivableTotal = 99_999L,
                payableTotal = 1L,
                items = listOf(
                    LedgerItem(
                        friend = minsu,
                        balance = -5_000L,
                        sentAmount = 5_000L,
                        sentAt = sentAt,
                        confirmAmount = null,
                        remainingAfterConfirm = null,
                    ),
                    LedgerItem(
                        friend = jiyeon,
                        balance = 30_000L,
                        sentAmount = null,
                        sentAt = null,
                        confirmAmount = 20_000L,
                        remainingAfterConfirm = 7L,
                    ),
                ),
            ),
            result,
        )
    }

    @Test
    fun `친구별 장부는 머리 값과 행과 다음 키를 그대로 옮긴다`() {
        val result = friendLedger(
            entryDto(901L, type = "SETTLE"),
            entryDto(
                877L,
                type = "CHALLENGE",
                challenge = LedgerChallengeDto(
                    challengeId = 12L,
                    title = "운동 1시간 · 민수·지연",
                    challengeDate = LocalDate(2026, 12, 13),
                    betPoint = 10_000L,
                    myOutcome = ChallengeOutcomeDto.WIN,
                ),
            ),
            nextLedgerEntryId = 860L,
        ).toFriendLedgerPage()

        assertEquals(
            FriendLedgerPage(
                friend = jiyeon,
                balance = 30_000L,
                sentAmount = null,
                sentAt = null,
                confirmAmount = 30_000L,
                remainingAfterConfirm = 0L,
                entries = listOf(
                    LedgerEntry(901L, LedgerEntryType.SETTLE, 100L, LocalDateTime(2026, 12, 14, 0, 0, 0), null),
                    LedgerEntry(
                        877L,
                        LedgerEntryType.CHALLENGE,
                        100L,
                        LocalDateTime(2026, 12, 14, 0, 0, 0),
                        LedgerChallenge(
                            challengeId = 12L,
                            title = "운동 1시간 · 민수·지연",
                            challengeDate = LocalDate(2026, 12, 13),
                            betPoint = 10_000L,
                            myOutcome = ChallengeOutcome.WIN,
                        ),
                    ),
                ),
                nextLedgerEntryId = 860L,
                isPageEnd = false,
            ),
            result,
        )
    }

    @Test
    fun `세 type 은 같은 이름의 값으로 모르는 type 은 UNKNOWN 으로 옮기고 행은 남긴다`() {
        val entries = friendLedger(
            entryDto(4L, type = "CHALLENGE"),
            entryDto(3L, type = "SETTLE"),
            entryDto(2L, type = "FORFEIT"),
            entryDto(1L, type = "ADJUST"),
        ).toFriendLedgerPage().entries

        assertEquals(
            listOf(LedgerEntryType.CHALLENGE, LedgerEntryType.SETTLE, LedgerEntryType.FORFEIT, LedgerEntryType.UNKNOWN),
            entries.map { it.type },
        )
    }

    @Test
    fun `서버가 UNKNOWN 이라는 문자열을 보내도 UNKNOWN 이다`() {
        assertEquals(LedgerEntryType.UNKNOWN, LedgerEntryType.fromCode("UNKNOWN"))
        assertEquals(LedgerEntryType.UNKNOWN, LedgerEntryType.fromCode(""))
    }

    /** 행이 빠져도 다음 키는 서버 값 그대로여야 다음 쪽이 어긋나지 않는다. */
    @Test
    fun `createdAt 을 못 읽은 행만 버리고 다음 키와 isPageEnd 는 그대로다`() {
        val page = friendLedger(
            entryDto(3L),
            entryDto(2L, createdAt = null),
            entryDto(1L),
            nextLedgerEntryId = 0L,
        ).toFriendLedgerPage()

        assertEquals(listOf(3L, 1L), page.entries.map { it.ledgerEntryId })
        assertEquals(0L, page.nextLedgerEntryId)
        assertEquals(false, page.isPageEnd)
    }

    @Test
    fun `challengeDate 를 못 읽어도 행은 남고 날짜만 null 이다`() {
        val challenge = friendLedger(
            entryDto(
                1L,
                type = "CHALLENGE",
                challenge = LedgerChallengeDto(challengeId = 12L, challengeDate = null, myOutcome = ChallengeOutcomeDto.LOSE),
            ),
        ).toFriendLedgerPage().entries.single().challenge

        assertNull(challenge?.challengeDate)
        assertEquals(ChallengeOutcome.LOSE, challenge?.myOutcome)
    }

    @Test
    fun `빈 장부는 balance 0 과 빈 행이다`() {
        val page = FriendLedgerResponse(FriendLedgerData(friend = jiyeonDto)).toFriendLedgerPage()

        assertEquals(0L, page.balance)
        assertNull(page.confirmAmount)
        assertNull(page.remainingAfterConfirm)
        assertTrue(page.entries.isEmpty())
        assertTrue(page.isPageEnd)
    }

    @Test
    fun `보냈어요 응답은 잔액과 기록 금액과 시각을 그대로 옮긴다`() {
        val sent = SettlementSentResponse(SettlementSentData(balance = -5_000L, sentAmount = 5_000L, sentAt = sentAt))
            .toSettlementSent()

        assertEquals(SettlementSent(balance = -5_000L, sentAmount = 5_000L, sentAt = sentAt), sent)
    }

    /** 남은 잔액을 확정 금액과 무관하게 심어 앱이 계산하면 깨진다. */
    @Test
    fun `받았어요 응답은 확정 뒤 상태를 그대로 옮긴다`() {
        val confirmed = SettlementConfirmResponse(
            SettlementConfirmData(settledAmount = 20_000L, balance = 7L, sentAmount = null, sentAt = null, confirmAmount = 7L),
        ).toSettlementConfirmed()

        assertEquals(
            SettlementConfirmed(settledAmount = 20_000L, balance = 7L, sentAmount = null, sentAt = null, confirmAmount = 7L),
            confirmed,
        )
    }

    @Test
    fun `확정 뒤 포인트 잔액은 세 응답 모두 음수 그대로 옮긴다`() {
        val item = LedgerResponse(
            LedgerData(items = listOf(LedgerItemDto(friend = minsuDto, balance = 30_000L, pointsAfterConfirm = -20_000L))),
        ).toLedger().items.single()
        val page = FriendLedgerResponse(
            FriendLedgerData(friend = jiyeonDto, balance = 30_000L, pointsAfterConfirm = -20_000L),
        ).toFriendLedgerPage()
        val confirmed = SettlementConfirmResponse(
            SettlementConfirmData(settledAmount = 10_000L, balance = 20_000L, confirmAmount = 20_000L, pointsAfterConfirm = -1L),
        ).toSettlementConfirmed()

        assertEquals(-20_000L, item.pointsAfterConfirm)
        assertEquals(-20_000L, page.pointsAfterConfirm)
        assertEquals(-1L, confirmed.pointsAfterConfirm)
    }

    @Test
    fun `확정 뒤 포인트 잔액이 없는 옛 응답은 null 이다`() {
        val page = FriendLedgerResponse(FriendLedgerData(friend = jiyeonDto, balance = 30_000L)).toFriendLedgerPage()

        assertNull(page.pointsAfterConfirm)
    }
}
