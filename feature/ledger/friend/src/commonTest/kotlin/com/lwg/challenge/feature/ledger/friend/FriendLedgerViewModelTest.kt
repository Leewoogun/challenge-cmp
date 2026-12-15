package com.lwg.challenge.feature.ledger.friend

import app.cash.turbine.test
import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.ledger.FriendLedgerPage
import com.lwg.challenge.domain.model.ledger.LedgerEntry
import com.lwg.challenge.domain.model.ledger.LedgerEntryType
import com.lwg.challenge.domain.model.ledger.SettlementConfirmed
import com.lwg.challenge.domain.model.ledger.SettlementSent
import com.lwg.challenge.domain.usecase.ConfirmSettlementUseCase
import com.lwg.challenge.domain.usecase.GetFriendLedgerUseCase
import com.lwg.challenge.domain.usecase.SendSettlementUseCase
import com.lwg.challenge.feature.ledger.friend.FakeLedgerRepository.Outcome
import com.lwg.challenge.feature.ledger.friend.contract.FriendLedgerModalEffect
import com.lwg.challenge.feature.ledger.friend.contract.FriendLedgerUiEffect
import com.lwg.challenge.feature.ledger.friend.contract.FriendLedgerUiState
import com.lwg.challenge.feature.ledger.friend.contract.SettlementStage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDateTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FriendLedgerViewModelTest {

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

    private fun TestScope.createViewModel(): FriendLedgerViewModel =
        FriendLedgerViewModel(
            friendId = FRIEND.userId,
            getFriendLedgerUseCase = GetFriendLedgerUseCase(fakeLedger),
            sendSettlementUseCase = SendSettlementUseCase(fakeLedger),
            confirmSettlementUseCase = ConfirmSettlementUseCase(fakeLedger),
        ).also { viewModel ->
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect { } }
        }

    private fun dataState(viewModel: FriendLedgerViewModel): FriendLedgerUiState.Data =
        assertIs<FriendLedgerUiState.Data>(viewModel.uiState.value)

    private fun entry(id: Long) = LedgerEntry(
        ledgerEntryId = id,
        type = LedgerEntryType.SETTLE,
        amount = -1_000,
        createdAt = LocalDateTime(2026, 12, 14, 15, 30),
        challenge = null,
    )

    // isPageEnd 는 서버 불변식(isPageEnd == (nextLedgerEntryId == null))대로 만든다.
    private fun page(
        balance: Long,
        sentAmount: Long? = null,
        confirmAmount: Long? = null,
        remainingAfterConfirm: Long? = null,
        pointsAfterConfirm: Long? = null,
        entryIds: List<Long> = listOf(901L),
        nextLedgerEntryId: Long? = null,
    ) = Outcome.Success(
        FriendLedgerPage(
            friend = FRIEND,
            balance = balance,
            sentAmount = sentAmount,
            sentAt = null,
            confirmAmount = confirmAmount,
            remainingAfterConfirm = remainingAfterConfirm,
            entries = entryIds.map(::entry),
            nextLedgerEntryId = nextLedgerEntryId,
            isPageEnd = nextLedgerEntryId == null,
            pointsAfterConfirm = pointsAfterConfirm,
        ),
    )

    private val payablePage get() = page(balance = -5_000)
    private val receivableSentPage
        get() = page(balance = 30_000, sentAmount = 25_000, confirmAmount = 25_000, remainingAfterConfirm = 5_000)

    // region 조회 · 페이지

    @Test
    fun `첫 쪽을 받으면 서버 값 그대로 Data 다`() = runTest {
        fakeLedger.enqueuePage(page(balance = 30_000, confirmAmount = 30_000, entryIds = listOf(905L, 903L), nextLedgerEntryId = 860L))

        val state = dataState(createViewModel())

        assertEquals(FRIEND, state.friend)
        assertEquals(30_000, state.balance)
        assertEquals(listOf(905L, 903L), state.entries.map { it.ledgerEntryId })
        assertTrue(state.hasNextPage)
        assertEquals(listOf<Long?>(null), fakeLedger.requestedNextLedgerEntryIds)
    }

    @Test
    fun `다음 쪽은 서버가 준 커서로 받아 뒤에 붙인다`() = runTest {
        fakeLedger.enqueuePage(page(balance = 30_000, entryIds = listOf(905L, 903L), nextLedgerEntryId = 860L))
        fakeLedger.enqueuePage(page(balance = 30_000, entryIds = listOf(860L, 850L), nextLedgerEntryId = null))
        val viewModel = createViewModel()

        viewModel.nextPage()

        val state = dataState(viewModel)
        assertEquals(listOf(905L, 903L, 860L, 850L), state.entries.map { it.ledgerEntryId })
        assertFalse(state.hasNextPage)
        assertEquals(listOf(null, 860L), fakeLedger.requestedNextLedgerEntryIds)
    }

    @Test
    fun `마지막 쪽이면 다음 쪽을 더 요청하지 않는다`() = runTest {
        fakeLedger.enqueuePage(page(balance = 30_000, entryIds = listOf(905L), nextLedgerEntryId = null))
        val viewModel = createViewModel()

        viewModel.nextPage()

        assertEquals(listOf<Long?>(null), fakeLedger.requestedNextLedgerEntryIds)
    }

    @Test
    fun `다음 쪽이 실패하면 받은 내역은 두고 스낵바를 띄운다`() = runTest {
        fakeLedger.enqueuePage(page(balance = 30_000, entryIds = listOf(905L), nextLedgerEntryId = 860L))
        fakeLedger.enqueuePage(Outcome.Failure("네트워크 오류"))
        val viewModel = createViewModel()

        viewModel.uiEffect.test {
            viewModel.nextPage()
            assertEquals(FriendLedgerUiEffect.ShowMessage("네트워크 오류"), awaitItem())
        }
        assertEquals(listOf(905L), dataState(viewModel).entries.map { it.ledgerEntryId })
    }

    @Test
    fun `첫 조회가 실패하면 Error 이고 다시 시도로 Data 가 된다`() = runTest {
        fakeLedger.enqueuePage(Outcome.Failure("상대를 찾을 수 없어요"))
        fakeLedger.enqueuePage(payablePage)
        val viewModel = createViewModel()

        assertEquals(FriendLedgerUiState.Error("상대를 찾을 수 없어요"), viewModel.uiState.value)

        viewModel.retry()

        assertEquals(-5_000, dataState(viewModel).balance)
    }

    // endregion

    // region 보냈어요

    @Test
    fun `줄 돈이면 보냈어요 다이얼로그를 지금 줄 돈 전액으로 연다`() = runTest {
        fakeLedger.enqueuePage(payablePage)
        val viewModel = createViewModel()

        viewModel.requestSettlement()

        assertEquals(FriendLedgerModalEffect.SendConfirm(nickname = "민수", amount = 5_000), viewModel.modalEffect.value)
    }

    @Test
    fun `보냈어요가 성공하면 응답으로 상태를 바꾸고 알렸다고 띄운다`() = runTest {
        fakeLedger.enqueuePage(payablePage)
        fakeLedger.enqueueSend(Outcome.Success(SettlementSent(balance = -5_000, sentAmount = 5_000, sentAt = null)))
        val viewModel = createViewModel()
        viewModel.requestSettlement()

        viewModel.uiEffect.test {
            viewModel.confirmSend()
            assertEquals(FriendLedgerUiEffect.ShowMessage("민수님에게 알렸어요"), awaitItem())
        }

        val state = dataState(viewModel)
        assertEquals(5_000, state.sentAmount)
        assertEquals(SettlementStage.PAYABLE_SENT, state.stage)
        assertFalse(state.isCtaEnabled)
        assertEquals(FriendLedgerModalEffect.Hidden, viewModel.modalEffect.value)
    }

    @Test
    fun `보냈어요가 실패하면 다이얼로그를 닫고 스낵바를 띄우고 화면은 그대로다`() = runTest {
        fakeLedger.enqueuePage(payablePage)
        fakeLedger.enqueueSend(Outcome.Failure("보낼 돈이 없어요"))
        val viewModel = createViewModel()
        viewModel.requestSettlement()

        viewModel.uiEffect.test {
            viewModel.confirmSend()
            assertEquals(FriendLedgerUiEffect.ShowMessage("보낼 돈이 없어요"), awaitItem())
        }

        assertEquals(FriendLedgerModalEffect.Hidden, viewModel.modalEffect.value)
        assertNull(dataState(viewModel).sentAmount)
    }

    @Test
    fun `보냈어요 요청 중 다시 눌러도 한 번만 보낸다`() = runTest {
        fakeLedger.enqueuePage(payablePage)
        fakeLedger.enqueueSend(Outcome.Pending)
        val viewModel = createViewModel()
        viewModel.requestSettlement()

        viewModel.confirmSend()
        viewModel.confirmSend()

        assertEquals(1, fakeLedger.sendCallCount)
        val modal = assertIs<FriendLedgerModalEffect.SendConfirm>(viewModel.modalEffect.value)
        assertTrue(modal.isLoading)
    }

    @Test
    fun `요청 중에는 다이얼로그를 닫거나 새로 열지 못한다`() = runTest {
        fakeLedger.enqueuePage(payablePage)
        fakeLedger.enqueueSend(Outcome.Pending)
        val viewModel = createViewModel()
        viewModel.requestSettlement()
        viewModel.confirmSend()
        val loading = viewModel.modalEffect.value

        viewModel.dismiss()
        viewModel.requestSettlement()

        assertEquals(loading, viewModel.modalEffect.value)
    }

    @Test
    fun `확인 기다리는 중이면 다이얼로그를 열지 않는다`() = runTest {
        fakeLedger.enqueuePage(page(balance = -5_000, sentAmount = 5_000))
        val viewModel = createViewModel()

        viewModel.requestSettlement()

        assertEquals(FriendLedgerModalEffect.Hidden, viewModel.modalEffect.value)
    }

    // endregion

    // region 받았어요

    @Test
    fun `받았어요 다이얼로그는 서버 confirmAmount 와 남는 금액을 그대로 쓴다`() = runTest {
        // 일부러 balance − sentAmount 와 다른 값을 준다 — 앱이 계산하면 이 값이 나오지 않는다
        fakeLedger.enqueuePage(page(balance = 30_000, sentAmount = 25_000, confirmAmount = 12_345, remainingAfterConfirm = 7_777))
        val viewModel = createViewModel()

        assertEquals("12,345원 받았어요", dataState(viewModel).ctaText)
        viewModel.requestSettlement()

        val modal = assertIs<FriendLedgerModalEffect.ReceiveConfirm>(viewModel.modalEffect.value)
        assertEquals(12_345, modal.confirmAmount)
        assertEquals("장부에서 12,345원이 지워지고 7,777원은 남아요. 되돌릴 수 없어요.", modal.messageText)
    }

    @Test
    fun `확정 뒤 포인트가 음수면 받았어요 다이얼로그 끝에 서버 숫자로 알린다`() = runTest {
        fakeLedger.enqueuePage(page(balance = 30_000, confirmAmount = 30_000, remainingAfterConfirm = 0, pointsAfterConfirm = -20_000))
        val viewModel = createViewModel()

        viewModel.requestSettlement()

        val modal = assertIs<FriendLedgerModalEffect.ReceiveConfirm>(viewModel.modalEffect.value)
        assertEquals(
            "장부에서 30,000원이 지워져요. 되돌릴 수 없어요. " +
                "내 포인트가 \u221220,000이 돼요. 0보다 적은 동안은 포인트 내기를 할 수 없어요.",
            modal.messageText,
        )
    }

    @Test
    fun `받았어요는 expectedAmount 로 confirmAmount 를 그대로 보낸다`() = runTest {
        fakeLedger.enqueuePage(page(balance = 30_000, sentAmount = 25_000, confirmAmount = 12_345, remainingAfterConfirm = 7_777))
        fakeLedger.enqueueConfirm(Outcome.Pending)
        val viewModel = createViewModel()
        viewModel.requestSettlement()

        viewModel.confirmReceive()

        assertEquals(listOf(12_345L), fakeLedger.requestedExpectedAmounts)
    }

    @Test
    fun `받았어요가 성공하면 응답으로 상태를 바꾸고 지웠다고 띄운 뒤 내역을 다시 받는다`() = runTest {
        fakeLedger.enqueuePage(receivableSentPage)
        fakeLedger.enqueueConfirm(
            Outcome.Success(
                SettlementConfirmed(
                    settledAmount = 25_000,
                    balance = 5_000,
                    sentAmount = null,
                    sentAt = null,
                    confirmAmount = 5_000,
                    pointsAfterConfirm = -3_000,
                ),
            ),
        )
        // 재조회 응답을 붙잡아 두어 응답으로 바뀐 상태를 본다
        fakeLedger.enqueuePage(Outcome.Pending)
        val viewModel = createViewModel()
        viewModel.requestSettlement()

        viewModel.uiEffect.test {
            viewModel.confirmReceive()
            assertEquals(FriendLedgerUiEffect.ShowMessage("장부에서 25,000원을 지웠어요"), awaitItem())
        }

        val state = dataState(viewModel)
        assertEquals(5_000, state.balance)
        assertNull(state.sentAmount)
        assertEquals(5_000, state.confirmAmount)
        assertNull(state.remainingAfterConfirm)
        assertEquals(-3_000, state.pointsAfterConfirm)
        assertEquals(SettlementStage.RECEIVABLE, state.stage)
        assertEquals(FriendLedgerModalEffect.Hidden, viewModel.modalEffect.value)
        assertEquals(listOf<Long?>(null, null), fakeLedger.requestedNextLedgerEntryIds)
    }

    @Test
    fun `받았어요가 705 면 서버 문구를 띄우고 장부를 다시 받는다`() = runTest {
        fakeLedger.enqueuePage(receivableSentPage)
        fakeLedger.enqueueConfirm(Outcome.Conflict("금액이 바뀌었어요. 다시 확인해 주세요"))
        fakeLedger.enqueuePage(page(balance = 32_000, confirmAmount = 32_000, remainingAfterConfirm = 0))
        val viewModel = createViewModel()
        viewModel.requestSettlement()

        viewModel.uiEffect.test {
            viewModel.confirmReceive()
            assertEquals(FriendLedgerUiEffect.ShowMessage("금액이 바뀌었어요. 다시 확인해 주세요"), awaitItem())
        }

        assertEquals(FriendLedgerModalEffect.Hidden, viewModel.modalEffect.value)
        assertEquals(32_000, dataState(viewModel).confirmAmount)
        assertEquals("32,000원 받았어요", dataState(viewModel).ctaText)
    }

    @Test
    fun `받았어요가 실패하면 다이얼로그를 닫고 스낵바만 띄운다`() = runTest {
        fakeLedger.enqueuePage(receivableSentPage)
        fakeLedger.enqueueConfirm(Outcome.Failure("네트워크 오류"))
        val viewModel = createViewModel()
        viewModel.requestSettlement()

        viewModel.uiEffect.test {
            viewModel.confirmReceive()
            assertEquals(FriendLedgerUiEffect.ShowMessage("네트워크 오류"), awaitItem())
        }

        assertEquals(FriendLedgerModalEffect.Hidden, viewModel.modalEffect.value)
        assertEquals(30_000, dataState(viewModel).balance)
        assertEquals(listOf<Long?>(null), fakeLedger.requestedNextLedgerEntryIds)
    }

    @Test
    fun `받았어요 요청 중 다시 눌러도 한 번만 확정한다`() = runTest {
        fakeLedger.enqueuePage(receivableSentPage)
        fakeLedger.enqueueConfirm(Outcome.Pending)
        val viewModel = createViewModel()
        viewModel.requestSettlement()

        viewModel.confirmReceive()
        viewModel.confirmReceive()

        assertEquals(1, fakeLedger.confirmCallCount)
    }

    // endregion

    private companion object {
        val FRIEND = UserBrief(userId = 42, nickname = "민수", profileImageUrl = null)
    }
}
