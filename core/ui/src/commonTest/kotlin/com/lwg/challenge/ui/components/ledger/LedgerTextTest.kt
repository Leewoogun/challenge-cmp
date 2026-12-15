package com.lwg.challenge.ui.components.ledger

import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.ledger.LedgerItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LedgerTextTest {

    private fun item(nickname: String, balance: Long, sentAmount: Long? = null) = LedgerItem(
        friend = UserBrief(userId = 1, nickname = nickname, profileImageUrl = null),
        balance = balance,
        sentAmount = sentAmount,
        sentAt = null,
        confirmAmount = null,
        remainingAfterConfirm = null,
    )

    @Test
    fun `받을 쪽에 보냈어요가 있으면 보냈대요다`() {
        assertEquals(LedgerTodo.SENT_TO_ME, ledgerTodoOf(balance = 30_000, sentAmount = 25_000))
    }

    @Test
    fun `줄 쪽에 보냈어요가 있으면 확인 대기다`() {
        assertEquals(LedgerTodo.AWAITING_CONFIRM, ledgerTodoOf(balance = -5_000, sentAmount = 5_000))
    }

    @Test
    fun `보냈어요가 없으면 할 일이 없다`() {
        assertNull(ledgerTodoOf(balance = 30_000, sentAmount = null))
        assertNull(ledgerTodoOf(balance = -5_000, sentAmount = null))
    }

    @Test
    fun `목록 행 낭독은 부호 대신 방향을 말로 읽는다`() {
        assertEquals("민수, 받을 돈 30,000원, 보냈대요", item("민수", 30_000, sentAmount = 25_000).rowDescription)
        assertEquals("현우, 줄 돈 5,000원", item("현우", -5_000).rowDescription)
        assertEquals("소영, 줄 돈 1,000원, 확인 대기", item("소영", -1_000, sentAmount = 1_000).rowDescription)
    }
}
