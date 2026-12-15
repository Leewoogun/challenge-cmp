package com.lwg.challenge.feature.ledger.list

import app.cash.turbine.test
import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.ledger.LedgerItem
import com.lwg.challenge.domain.usecase.GetLedgerUseCase
import com.lwg.challenge.feature.ledger.list.FakeLedgerRepository.Outcome
import com.lwg.challenge.feature.ledger.list.contract.LedgerModalEffect
import com.lwg.challenge.feature.ledger.list.contract.LedgerUiEffect
import com.lwg.challenge.feature.ledger.list.contract.LedgerUiState
import com.lwg.challenge.navigation.Route
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class LedgerViewModelTest {

    private lateinit var fakeLedger: FakeLedgerRepository

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        fakeLedger = FakeLedgerRepository()
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // uiState 가 WhileSubscribed 라 구독해야 조회가 시작된다. 화면 진입 = 구독.
    private fun TestScope.createViewModel(): LedgerViewModel =
        LedgerViewModel(getLedgerUseCase = GetLedgerUseCase(fakeLedger)).also { viewModel ->
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect { } }
        }

    private fun item(userId: Long, nickname: String, balance: Long, sentAmount: Long? = null) = LedgerItem(
        friend = UserBrief(userId = userId, nickname = nickname, profileImageUrl = null),
        balance = balance,
        sentAmount = sentAmount,
        sentAt = null,
        confirmAmount = null,
        remainingAfterConfirm = null,
    )

    private val ledger = Ledger(
        receivableTotal = 30_000,
        payableTotal = 5_000,
        items = listOf(item(42, "민수", 30_000, sentAmount = 25_000), item(43, "현우", -5_000)),
    )

    @Test
    fun `첫 조회가 성공하면 서버 장부를 담은 Data 다`() = runTest {
        fakeLedger.enqueueLedger(Outcome.Success(ledger))

        val state = assertIs<LedgerUiState.Data>(createViewModel().uiState.value)

        assertEquals(ledger, state.ledger)
        assertEquals(listOf(42L, 43L), state.items.map { it.friend.userId })
    }

    @Test
    fun `합계는 행을 더하지 않고 서버 값을 그대로 쓴다`() = runTest {
        // 일부러 행 합과 다른 합계를 준다 — 앱이 더해서 그리면 이 값이 나오지 않는다
        fakeLedger.enqueueLedger(Outcome.Success(ledger.copy(receivableTotal = 99_999, payableTotal = 1)))

        val state = assertIs<LedgerUiState.Data>(createViewModel().uiState.value)

        assertEquals(99_999, state.receivableTotal)
        assertEquals(1, state.payableTotal)
    }

    @Test
    fun `서버 순서를 다시 정렬하지 않는다`() = runTest {
        val reversed = ledger.copy(items = ledger.items.reversed())
        fakeLedger.enqueueLedger(Outcome.Success(reversed))

        val state = assertIs<LedgerUiState.Data>(createViewModel().uiState.value)

        assertEquals(listOf(43L, 42L), state.items.map { it.friend.userId })
    }

    @Test
    fun `장부가 비어 있으면 Empty 다`() = runTest {
        fakeLedger.enqueueLedger(Outcome.Success(Ledger(receivableTotal = 0, payableTotal = 0, items = emptyList())))

        assertEquals(LedgerUiState.Empty, createViewModel().uiState.value)
    }

    @Test
    fun `첫 조회가 실패하면 서버 메시지를 담은 Error 다`() = runTest {
        fakeLedger.enqueueLedger(Outcome.Failure("네트워크 오류"))

        assertEquals(LedgerUiState.Error("네트워크 오류"), createViewModel().uiState.value)
    }

    @Test
    fun `Error 에서 다시 시도가 성공하면 Data 다`() = runTest {
        fakeLedger.enqueueLedger(Outcome.Failure("네트워크 오류"))
        fakeLedger.enqueueLedger(Outcome.Success(ledger))
        val viewModel = createViewModel()

        viewModel.retry()

        assertIs<LedgerUiState.Data>(viewModel.uiState.value)
        assertEquals(2, fakeLedger.getLedgerCallCount)
    }

    @Test
    fun `Data 가 보이는 중 다시 받기가 실패하면 화면은 두고 스낵바만 띄운다`() = runTest {
        fakeLedger.enqueueLedger(Outcome.Success(ledger))
        fakeLedger.enqueueLedger(Outcome.Failure("네트워크 오류"))
        val viewModel = createViewModel()

        viewModel.uiEffect.test {
            viewModel.retry()

            assertEquals(LedgerUiEffect.ShowMessage("네트워크 오류"), awaitItem())
        }
        assertIs<LedgerUiState.Data>(viewModel.uiState.value)
    }

    @Test
    fun `행의 목적지는 그 친구의 장부다`() = runTest {
        fakeLedger.enqueueLedger(Outcome.Success(ledger))

        val state = assertIs<LedgerUiState.Data>(createViewModel().uiState.value)

        assertEquals(Route.Ledger.Friend(42), state.routeOf(state.items.first()))
    }

    @Test
    fun `도움말을 열고 닫는다`() = runTest {
        fakeLedger.enqueueLedger(Outcome.Success(ledger))
        val viewModel = createViewModel()

        viewModel.showHelp()
        assertEquals(LedgerModalEffect.Help, viewModel.modalEffect.value)

        viewModel.dismiss()
        assertEquals(LedgerModalEffect.Hidden, viewModel.modalEffect.value)
    }
}
