package com.lwg.challenge.domain.usecase

import app.cash.turbine.test
import com.lwg.challenge.domain.model.ledger.FriendLedgerPage
import com.lwg.challenge.domain.model.ledger.Ledger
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

class SettlementUseCaseTest {

    private val fakeRepository = FakeLedgerRepository()
    private val sendSettlement = SendSettlementUseCase(fakeRepository)
    private val confirmSettlement = ConfirmSettlementUseCase(fakeRepository)

    private val sent = SettlementSent(balance = -5_000L, sentAmount = 5_000L, sentAt = LocalDateTime(2026, 12, 14, 15, 20, 0))
    private val confirmed = SettlementConfirmed(settledAmount = 20_000L, balance = 10_000L, sentAmount = null, sentAt = null, confirmAmount = 10_000L)

    @Test
    fun `보냈어요는 그 친구로 요청하고 서버 결과를 그대로 흘린다`() = runTest {
        fakeRepository.sent = sent

        sendSettlement(friendId = 42L, onError = {}).test {
            assertEquals(sent, awaitItem())
            awaitComplete()
        }
        assertEquals(listOf(42L), fakeRepository.sentFriendIds)
    }

    @Test
    fun `보낼 돈이 없으면 onError 만 오고 흐르지 않는다`() = runTest {
        fakeRepository.error = "보낼 돈이 없어요"
        val errors = mutableListOf<String>()

        sendSettlement(friendId = 42L, onError = { errors += it }).test { awaitComplete() }

        assertEquals(listOf("보낼 돈이 없어요"), errors)
    }

    @Test
    fun `받았어요는 넘겨받은 expectedAmount 를 손대지 않고 싣는다`() = runTest {
        fakeRepository.confirmed = confirmed

        confirmSettlement(friendId = 43L, expectedAmount = 20_000L, onError = {}, onConflict = {}).test {
            assertEquals(confirmed, awaitItem())
            awaitComplete()
        }
        assertEquals(listOf(43L to 20_000L), fakeRepository.confirmRequests)
    }

    @Test
    fun `금액이 바뀌면 onConflict 로만 오고 onError 는 오지 않는다`() = runTest {
        fakeRepository.conflict = "금액이 바뀌었어요. 다시 확인해 주세요"
        val errors = mutableListOf<String>()
        val conflicts = mutableListOf<String>()

        confirmSettlement(
            friendId = 43L,
            expectedAmount = 20_000L,
            onError = { errors += it },
            onConflict = { conflicts += it },
        ).test { awaitComplete() }

        assertEquals(listOf("금액이 바뀌었어요. 다시 확인해 주세요"), conflicts)
        assertEquals(emptyList(), errors)
    }

    private class FakeLedgerRepository : LedgerRepository {

        var sent: SettlementSent? = null
        var confirmed: SettlementConfirmed? = null
        var error: String? = null
        var conflict: String? = null
        val sentFriendIds = mutableListOf<Long>()
        val confirmRequests = mutableListOf<Pair<Long, Long>>()

        override fun getLedger(onError: (String) -> Unit): Flow<Ledger> = emptyFlow()

        override fun getFriendLedger(
            friendId: Long,
            nextLedgerEntryId: Long?,
            size: Int,
            onError: (String) -> Unit,
        ): Flow<FriendLedgerPage> = emptyFlow()

        override fun sendSettlement(
            friendId: Long,
            onError: (String) -> Unit,
        ): Flow<SettlementSent> = flow {
            sentFriendIds += friendId
            error?.let(onError)
            sent?.let { emit(it) }
        }

        override fun confirmSettlement(
            friendId: Long,
            expectedAmount: Long,
            onError: (String) -> Unit,
            onConflict: (String) -> Unit,
        ): Flow<SettlementConfirmed> = flow {
            confirmRequests += friendId to expectedAmount
            error?.let(onError)
            conflict?.let(onConflict)
            confirmed?.let { emit(it) }
        }
    }
}
