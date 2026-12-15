package com.lwg.challenge.feature.ledger.friend

import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.ledger.LedgerChallenge
import com.lwg.challenge.domain.model.ledger.LedgerEntry
import com.lwg.challenge.domain.model.ledger.LedgerEntryType
import com.lwg.challenge.feature.ledger.friend.contract.FriendLedgerCta
import com.lwg.challenge.feature.ledger.friend.contract.FriendLedgerModalEffect
import com.lwg.challenge.feature.ledger.friend.contract.FriendLedgerUiState
import com.lwg.challenge.feature.ledger.friend.contract.SettlementStage
import com.lwg.challenge.navigation.Route
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FriendLedgerStateTest {

    private val friend = UserBrief(userId = 42, nickname = "민수", profileImageUrl = null)

    private fun data(
        balance: Long,
        sentAmount: Long? = null,
        confirmAmount: Long? = null,
        remainingAfterConfirm: Long? = null,
        pointsAfterConfirm: Long? = null,
    ) = FriendLedgerUiState.Data(
        friend = friend,
        balance = balance,
        sentAmount = sentAmount,
        confirmAmount = confirmAmount,
        remainingAfterConfirm = remainingAfterConfirm,
        pointsAfterConfirm = pointsAfterConfirm,
        entries = emptyList(),
        isPageEnd = true,
    )

    private fun challengeEntry(amount: Long, outcome: ChallengeOutcome) = LedgerEntry(
        ledgerEntryId = 877,
        type = LedgerEntryType.CHALLENGE,
        amount = amount,
        createdAt = LocalDateTime(2026, 12, 14, 0, 5),
        challenge = LedgerChallenge(
            challengeId = 12,
            title = "매일 30분 걷기",
            challengeDate = LocalDate(2026, 12, 13),
            betPoint = 10_000,
            myOutcome = outcome,
        ),
    )

    private fun entry(type: LedgerEntryType, amount: Long) = LedgerEntry(
        ledgerEntryId = 901,
        type = type,
        amount = amount,
        createdAt = LocalDateTime(2026, 12, 14, 15, 30),
        challenge = null,
    )

    // region 정산 단계 (design §3-1)

    @Test
    fun `줄 돈 보내기 전이면 전액 보냈어요 버튼이다`() {
        val state = data(balance = -5_000)

        assertEquals(SettlementStage.PAYABLE, state.stage)
        assertEquals("민수님에게 줄 돈", state.amountLabelText)
        assertEquals("5,000원", state.amountText)
        assertNull(state.statusText)
        assertEquals(FriendLedgerCta.SEND, state.cta)
        assertEquals("5,000원 보냈어요", state.ctaText)
        assertTrue(state.isCtaEnabled)
    }

    @Test
    fun `지금 금액 그대로 보냈으면 확인 기다리는 중이고 버튼이 꺼진다`() {
        val state = data(balance = -5_000, sentAmount = 5_000)

        assertEquals(SettlementStage.PAYABLE_SENT, state.stage)
        assertEquals("민수님이 확인하면 장부에서 지워져요", state.statusText)
        assertEquals("확인 기다리는 중", state.ctaText)
        assertFalse(state.isCtaEnabled)
    }

    @Test
    fun `보낸 뒤 줄 돈이 늘었으면 보낸 금액을 알리고 지금 전액으로 다시 보낸다`() {
        val state = data(balance = -8_000, sentAmount = 5_000)

        assertEquals(SettlementStage.PAYABLE_SENT_OUTDATED, state.stage)
        assertEquals("5,000원은 보냈다고 알렸어요", state.statusText)
        assertEquals("8,000원 보냈어요", state.ctaText)
        assertTrue(state.isCtaEnabled)
    }

    @Test
    fun `받을 돈에 상대가 보냈대요면 warning 한 줄과 confirmAmount 버튼이다`() {
        val state = data(balance = 30_000, sentAmount = 25_000, confirmAmount = 25_000, remainingAfterConfirm = 5_000)

        assertEquals(SettlementStage.RECEIVABLE_SENT_TO_ME, state.stage)
        assertEquals("민수님에게 받을 돈", state.amountLabelText)
        assertEquals("민수님이 25,000원을 보냈대요", state.statusText)
        assertTrue(state.isStatusWarning)
        assertEquals("25,000원 받았어요", state.ctaText)
    }

    @Test
    fun `받을 돈 버튼 금액은 balance 가 아니라 서버 confirmAmount 다`() {
        val state = data(balance = 30_000, confirmAmount = 29_999)

        assertEquals(SettlementStage.RECEIVABLE, state.stage)
        assertEquals("29,999원 받았어요", state.ctaText)
    }

    @Test
    fun `0원이면 버튼이 없다`() {
        val state = data(balance = 0)

        assertTrue(state.isSettled)
        assertNull(state.cta)
    }

    // endregion

    // region 다이얼로그 문구 (design §3-2)

    @Test
    fun `보냈어요 다이얼로그는 앱 밖에서 보낸다고 말한다`() {
        val modal = FriendLedgerModalEffect.SendConfirm(nickname = "민수", amount = 5_000)

        assertEquals("민수님에게 5,000원을 보냈나요?", modal.titleText)
        assertEquals("돈은 앱 밖에서 보내요. 민수님이 받았다고 확인하면 장부에서 지워져요.", modal.messageText)
    }

    @Test
    fun `받았어요 다이얼로그는 남는 돈이 없으면 전액 문장이다`() {
        val full = FriendLedgerModalEffect.ReceiveConfirm(nickname = "민수", confirmAmount = 30_000, remainingAfterConfirm = 0)
        val unknown = FriendLedgerModalEffect.ReceiveConfirm(nickname = "민수", confirmAmount = 30_000, remainingAfterConfirm = null)

        assertEquals("민수님에게 30,000원을 받았나요?", full.titleText)
        assertEquals("장부에서 30,000원이 지워져요. 되돌릴 수 없어요.", full.messageText)
        assertEquals(full.messageText, unknown.messageText)
    }

    @Test
    fun `확정 뒤 포인트가 음수면 서버 숫자로 미리 알리는 문장을 낸다`() {
        val state = data(balance = 30_000, confirmAmount = 30_000, pointsAfterConfirm = -20_000)

        assertEquals(
            "내 포인트가 \u221220,000이 돼요. 0보다 적은 동안은 포인트 내기를 할 수 없어요.",
            state.negativePointsNoticeText,
        )
    }

    @Test
    fun `확정 뒤 포인트가 0 이거나 모르면 알리는 문장이 없다`() {
        assertNull(data(balance = 30_000, confirmAmount = 30_000, pointsAfterConfirm = 0).negativePointsNoticeText)
        assertNull(data(balance = 30_000, confirmAmount = 30_000, pointsAfterConfirm = null).negativePointsNoticeText)
    }

    @Test
    fun `받았어요 다이얼로그는 알리는 문장을 본문 끝에 붙인다`() {
        val modal = FriendLedgerModalEffect.ReceiveConfirm(
            nickname = "민수",
            confirmAmount = 30_000,
            remainingAfterConfirm = 0,
            pointsNoticeText = "내 포인트가 \u221220,000이 돼요. 0보다 적은 동안은 포인트 내기를 할 수 없어요.",
        )

        assertEquals(
            "장부에서 30,000원이 지워져요. 되돌릴 수 없어요. " +
                "내 포인트가 \u221220,000이 돼요. 0보다 적은 동안은 포인트 내기를 할 수 없어요.",
            modal.messageText,
        )
    }

    // endregion

    // region 내역 행

    @Test
    fun `판 행은 날짜와 결과 부호 금액 낭독 문구를 낸다`() {
        val state = data(balance = 10_000)
        val win = challengeEntry(amount = 10_000, outcome = ChallengeOutcome.WIN)

        assertEquals("매일 30분 걷기", state.entryTitleOf(win))
        assertEquals("12/13 이겼어요", state.entrySubtitleOf(win))
        assertEquals("+10,000원", state.entryAmountTextOf(win))
        assertEquals("매일 30분 걷기, 이겼어요, 10,000원 받을 돈", state.entryDescriptionOf(win))
        assertEquals(Route.Challenge.Detail(12), state.routeOf(win))
    }

    @Test
    fun `진 판 금액은 U+2212 마이너스 부호다`() {
        val state = data(balance = -10_000)
        val lose = challengeEntry(amount = -10_000, outcome = ChallengeOutcome.LOSE)

        assertEquals("−10,000원", state.entryAmountTextOf(lose))
        assertEquals("매일 30분 걷기, 졌어요, 10,000원 줄 돈", state.entryDescriptionOf(lose))
    }

    @Test
    fun `정산 탈퇴 행은 제목만 있고 눌리지 않는다`() {
        val state = data(balance = 0)
        val settle = entry(LedgerEntryType.SETTLE, amount = -15_000)
        val forfeit = entry(LedgerEntryType.FORFEIT, amount = 5_000)

        assertEquals("정산했어요", state.entryTitleOf(settle))
        assertNull(state.entrySubtitleOf(settle))
        assertNull(state.routeOf(settle))
        assertEquals("정산했어요, 15,000원", state.entryDescriptionOf(settle))
        assertEquals("민수님 탈퇴로 정리됐어요", state.entryTitleOf(forfeit))
        assertNull(state.routeOf(forfeit))
    }

    @Test
    fun `제목은 친구 닉네임으로 만든다`() {
        assertEquals("민수님과의 장부", data(balance = 0).titleText)
        assertEquals("친구별 장부", FriendLedgerUiState.Loading.titleText)
    }

    // endregion
}
