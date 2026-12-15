package com.lwg.challenge.domain.usecase

import app.cash.turbine.test
import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.ledger.FriendLedgerPage
import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.ledger.LedgerEntry
import com.lwg.challenge.domain.model.ledger.LedgerEntryType
import com.lwg.challenge.domain.model.ledger.SettlementConfirmed
import com.lwg.challenge.domain.model.ledger.SettlementSent
import com.lwg.challenge.domain.repository.LedgerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GetFriendLedgerUseCaseTest {

    private val fakeRepository = FakeLedgerRepository()
    private val useCase = GetFriendLedgerUseCase(fakeRepository)
    private val jiyeon = UserBrief(43L, "지연", null)
    private val sentAt = LocalDateTime(2026, 12, 14, 15, 20, 0)

    private fun entry(id: Long, amount: Long = 100L) = LedgerEntry(
        ledgerEntryId = id,
        type = LedgerEntryType.SETTLE,
        amount = amount,
        createdAt = LocalDateTime(2026, 12, 14, 0, 0, 0),
        challenge = null,
    )

    private fun page(
        ids: List<Long>,
        nextLedgerEntryId: Long?,
        balance: Long = 30_000L,
        sentAmount: Long? = null,
        confirmAmount: Long? = null,
        remainingAfterConfirm: Long? = null,
        pointsAfterConfirm: Long? = null,
    ) = FriendLedgerPage(
        friend = jiyeon,
        balance = balance,
        sentAmount = sentAmount,
        sentAt = sentAmount?.let { sentAt },
        confirmAmount = confirmAmount,
        remainingAfterConfirm = remainingAfterConfirm,
        entries = ids.map { entry(it) },
        nextLedgerEntryId = nextLedgerEntryId,
        isPageEnd = nextLedgerEntryId == null,
        pointsAfterConfirm = pointsAfterConfirm,
    )

    /** 마지막 항목 877 과 다른 860 을 심어 앱이 키를 계산하면 깨진다. */
    @Test
    fun `다음 쪽은 응답의 nextLedgerEntryId 를 그대로 싣고 20 개씩 요청한다`() = runTest {
        fakeRepository.pages += page(listOf(901L, 877L), nextLedgerEntryId = 860L)
        fakeRepository.pages += page(listOf(860L, 700L), nextLedgerEntryId = null)

        useCase(friendId = 43L, onError = {}).test {
            assertFalse(awaitItem().isPageEnd)

            useCase.nextPage()

            val result = awaitItem()
            assertEquals(listOf(901L, 877L, 860L, 700L), result.entries.map { it.ledgerEntryId })
            assertTrue(result.isPageEnd)
            assertEquals(listOf(null, 860L), fakeRepository.requestedNextLedgerEntryIds)
            assertEquals(listOf(20, 20), fakeRepository.requestedSizes)
            assertEquals(listOf(43L, 43L), fakeRepository.requestedFriendIds)
        }
    }

    @Test
    fun `첫 쪽의 친구와 잔액과 보냈어요 값을 서버 값 그대로 싣는다`() = runTest {
        fakeRepository.pages += page(listOf(901L), nextLedgerEntryId = null, balance = -5_000L, sentAmount = 5_000L)

        useCase(friendId = 43L, onError = {}).test {
            val result = awaitItem()
            assertEquals(jiyeon, result.friend)
            assertEquals(-5_000L, result.balance)
            assertEquals(5_000L, result.sentAmount)
            assertEquals(sentAt, result.sentAt)
            assertNull(result.confirmAmount)
            assertNull(result.remainingAfterConfirm)
        }
    }

    /** 남는 금액을 잔액 − 확정 금액과 다르게 심어 앱이 뺄셈하면 깨진다. */
    @Test
    fun `확정 금액과 남는 금액을 서버 값 그대로 싣는다`() = runTest {
        fakeRepository.pages += page(
            listOf(901L),
            nextLedgerEntryId = null,
            balance = 30_000L,
            confirmAmount = 20_000L,
            remainingAfterConfirm = 7L,
        )

        useCase(friendId = 43L, onError = {}).test {
            val result = awaitItem()
            assertEquals(20_000L, result.confirmAmount)
            assertEquals(7L, result.remainingAfterConfirm)
        }
    }

    @Test
    fun `확정 뒤 포인트 잔액을 음수 그대로 싣는다`() = runTest {
        fakeRepository.pages += page(listOf(901L), nextLedgerEntryId = null, confirmAmount = 30_000L, pointsAfterConfirm = -20_000L)

        useCase(friendId = 43L, onError = {}).test {
            assertEquals(-20_000L, awaitItem().pointsAfterConfirm)
        }
    }

    /** 다음 쪽 사이에 판이 끝나 잔액이 바뀌었을 수 있다. */
    @Test
    fun `다음 쪽을 받으면 머리 값은 가장 최근 응답 값이다`() = runTest {
        fakeRepository.pages += page(
            listOf(901L),
            nextLedgerEntryId = 860L,
            balance = 30_000L,
            sentAmount = 30_000L,
            confirmAmount = 30_000L,
            remainingAfterConfirm = 0L,
        )
        fakeRepository.pages += page(
            listOf(860L),
            nextLedgerEntryId = null,
            balance = 33_334L,
            confirmAmount = 33_334L,
            remainingAfterConfirm = 0L,
        )

        useCase(friendId = 43L, onError = {}).test {
            awaitItem()
            useCase.nextPage()

            val result = awaitItem()
            assertEquals(33_334L, result.balance)
            assertNull(result.sentAmount)
            assertNull(result.sentAt)
            assertEquals(33_334L, result.confirmAmount)
        }
    }

    @Test
    fun `isPageEnd 인 쪽 다음에는 더 요청하지 않는다`() = runTest {
        fakeRepository.pages += page(listOf(901L), nextLedgerEntryId = null)

        useCase(friendId = 43L, onError = {}).test {
            assertTrue(awaitItem().isPageEnd)

            useCase.nextPage()

            expectNoEvents()
            assertEquals(listOf<Long?>(null), fakeRepository.requestedNextLedgerEntryIds)
        }
    }

    @Test
    fun `쪽 사이에 같은 ledgerEntryId 가 겹치면 먼저 받은 것 하나만 담는다`() = runTest {
        fakeRepository.pages += page(listOf(901L, 877L), nextLedgerEntryId = 877L)
        fakeRepository.pages += FriendLedgerPage(
            friend = jiyeon,
            balance = 30_000L,
            sentAmount = null,
            sentAt = null,
            confirmAmount = null,
            remainingAfterConfirm = null,
            entries = listOf(entry(877L, amount = -1L), entry(860L)),
            nextLedgerEntryId = null,
            isPageEnd = true,
        )

        useCase(friendId = 43L, onError = {}).test {
            awaitItem()
            useCase.nextPage()

            val entries = awaitItem().entries
            assertEquals(listOf(901L, 877L, 860L), entries.map { it.ledgerEntryId })
            assertEquals(100L, entries[1].amount)
        }
    }

    private class FakeLedgerRepository : LedgerRepository {

        val pages = ArrayDeque<FriendLedgerPage>()
        val requestedFriendIds = mutableListOf<Long>()
        val requestedNextLedgerEntryIds = mutableListOf<Long?>()
        val requestedSizes = mutableListOf<Int>()

        override fun getLedger(onError: (String) -> Unit): Flow<Ledger> = emptyFlow()

        override fun getFriendLedger(
            friendId: Long,
            nextLedgerEntryId: Long?,
            size: Int,
            onError: (String) -> Unit,
        ): Flow<FriendLedgerPage> = flow {
            requestedFriendIds += friendId
            requestedNextLedgerEntryIds += nextLedgerEntryId
            requestedSizes += size
            emit(pages.removeFirst())
        }

        override fun sendSettlement(
            friendId: Long,
            onError: (String) -> Unit,
        ): Flow<SettlementSent> = emptyFlow()

        override fun confirmSettlement(
            friendId: Long,
            expectedAmount: Long,
            onError: (String) -> Unit,
            onConflict: (String) -> Unit,
        ): Flow<SettlementConfirmed> = emptyFlow()
    }
}
