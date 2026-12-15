package com.lwg.challenge.domain.usecase

import app.cash.turbine.test
import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.ledger.FriendLedgerPage
import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.ledger.LedgerItem
import com.lwg.challenge.domain.model.ledger.SettlementConfirmed
import com.lwg.challenge.domain.model.ledger.SettlementSent
import com.lwg.challenge.domain.repository.LedgerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GetLedgerUseCaseTest {

    private val ledger = Ledger(
        receivableTotal = 30_000L,
        payableTotal = 5_000L,
        items = listOf(
            LedgerItem(UserBrief(42L, "민수", null), -5_000L, null, null, confirmAmount = null, remainingAfterConfirm = null),
            LedgerItem(UserBrief(43L, "지연", null), 30_000L, null, null, confirmAmount = 30_000L, remainingAfterConfirm = 0L),
        ),
    )

    @Test
    fun `저장소가 준 장부를 그대로 흘린다`() = runTest {
        val useCase = GetLedgerUseCase(FakeLedgerRepository(ledger = ledger))

        useCase(onError = {}).test {
            assertEquals(ledger, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `실패하면 onError 로 전하고 아무것도 흘리지 않는다`() = runTest {
        val errors = mutableListOf<String>()
        val useCase = GetLedgerUseCase(FakeLedgerRepository(error = "네트워크 오류"))

        useCase(onError = { errors += it }).test {
            awaitComplete()
        }
        assertEquals(listOf("네트워크 오류"), errors)
    }

    @Test
    fun `친구 1명 장부는 그 친구 항목을 서버 값 그대로 흘린다`() = runTest {
        val useCase = GetLedgerUseCase(FakeLedgerRepository(ledger = ledger))

        useCase(friendId = 43L, onError = {}).test {
            assertEquals(ledger.items[1], awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `목록에 없는 친구는 장부가 0원이라 null 이다`() = runTest {
        val useCase = GetLedgerUseCase(FakeLedgerRepository(ledger = ledger))

        useCase(friendId = 99L, onError = {}).test {
            assertNull(awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `친구 1명 장부도 실패하면 아무것도 흘리지 않는다`() = runTest {
        val errors = mutableListOf<String>()
        val useCase = GetLedgerUseCase(FakeLedgerRepository(error = "네트워크 오류"))

        useCase(friendId = 43L, onError = { errors += it }).test {
            awaitComplete()
        }
        assertEquals(listOf("네트워크 오류"), errors)
    }

    private class FakeLedgerRepository(
        private val ledger: Ledger? = null,
        private val error: String? = null,
    ) : LedgerRepository {

        override fun getLedger(onError: (String) -> Unit): Flow<Ledger> = flow {
            error?.let(onError)
            ledger?.let { emit(it) }
        }

        override fun getFriendLedger(
            friendId: Long,
            nextLedgerEntryId: Long?,
            size: Int,
            onError: (String) -> Unit,
        ): Flow<FriendLedgerPage> = emptyFlow()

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
