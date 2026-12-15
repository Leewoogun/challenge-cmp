package com.lwg.challenge.feature.mypage.mypage

import app.cash.turbine.test
import com.lwg.challenge.domain.model.ThemeMode
import com.lwg.challenge.domain.model.UserRecord
import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.ledger.LedgerItem
import com.lwg.challenge.domain.model.user.ActivePointChallenge
import com.lwg.challenge.domain.model.user.ActivePointChallengeStatus
import com.lwg.challenge.domain.model.user.FriendAmount
import com.lwg.challenge.domain.model.user.WithdrawalBlocker
import com.lwg.challenge.domain.model.user.WithdrawalCheck
import com.lwg.challenge.domain.model.user.UserInfo
import com.lwg.challenge.domain.usecase.GetMyPageDataUseCase
import com.lwg.challenge.domain.usecase.GetWithdrawalCheckUseCase
import com.lwg.challenge.domain.usecase.LogoutUseCase
import com.lwg.challenge.domain.usecase.ObserveThemeModeUseCase
import com.lwg.challenge.domain.usecase.UpdateThemeModeUseCase
import com.lwg.challenge.domain.usecase.WithdrawUseCase
import com.lwg.challenge.feature.mypage.mypage.contract.MyPageModalEffect
import com.lwg.challenge.feature.mypage.mypage.contract.MyPageUiEffect
import com.lwg.challenge.feature.mypage.mypage.contract.MyPageUiState
import com.lwg.challenge.feature.mypage.mypage.contract.WithdrawBlockedAction
import com.lwg.challenge.ui.components.MINUS_SIGN
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MyPageViewModelTest {

    private lateinit var fakeRecord: FakeRecordRepository
    private lateinit var fakeUserInfo: FakeUserInfoRepository
    private lateinit var fakeWithdraw: FakeWithdrawRepository
    private lateinit var fakeLogin: FakeLoginRepository
    private lateinit var fakeTheme: FakeThemeRepository
    private lateinit var fakeLedger: FakeLedgerRepository

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        fakeRecord = FakeRecordRepository()
        fakeUserInfo = FakeUserInfoRepository()
        fakeWithdraw = FakeWithdrawRepository()
        fakeLogin = FakeLoginRepository()
        fakeTheme = FakeThemeRepository()
        fakeLedger = FakeLedgerRepository()
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): MyPageViewModel = MyPageViewModel(
        getMyPageDataUseCase = GetMyPageDataUseCase(fakeRecord, fakeUserInfo, fakeLedger),
        getWithdrawalCheckUseCase = GetWithdrawalCheckUseCase(fakeWithdraw),
        withdrawUseCase = WithdrawUseCase(
            fakeWithdraw,
            LogoutUseCase(fakeLogin, fakeUserInfo),
        ),
        observeThemeModeUseCase = ObserveThemeModeUseCase(fakeTheme),
        updateThemeModeUseCase = UpdateThemeModeUseCase(fakeTheme),
    )

    // uiState 가 WhileSubscribed 이므로 구독자가 있어야 파이프라인이 시작된다.
    // 초기 로딩 실패의 ShowMessage 를 검증하는 테스트는 이 호출을 `uiEffect.test { }` 안에 둬야 한다 —
    // uiEffect 가 replay 0 SharedFlow 라 collector 가 붙기 전에 emit 된 이펙트는 그대로 버려진다.
    private fun TestScope.subscribeUiState(viewModel: MyPageViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
    }

    @Test
    fun `전적과 유저 정보가 모두 오면 Data 에 둘 다 실린다`() = runTest {
        fakeRecord.record = UserRecord(win = 7, lose = 3, draw = 2, currentStreak = 3)
        fakeUserInfo.seedCache(
            UserInfo(id = 12, kakaoId = 999, nickname = "이우건", profileImageUrl = null),
        )

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value

        assertIs<MyPageUiState.Data>(state)
        assertEquals(7, state.record?.win)
        assertEquals("이우건", state.userInfo?.nickname)
        assertEquals("이우건", state.userInfo?.nickname.orEmpty())
    }

    @Test
    fun `잔액이 오면 쉼표를 찍어 보이고 조회에 실패하면 대시를 보인다`() = runTest {
        fakeRecord.record = UserRecord(win = 1, lose = 0, draw = 0, currentStreak = 1)
        fakeUserInfo.points = 1_000_000

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val loaded = assertIs<MyPageUiState.Data>(viewModel.uiState.value)
        assertEquals("1,000,000", loaded.myPointsText)

        fakeUserInfo.points = null
        val failed = createViewModel()
        subscribeUiState(failed)
        assertEquals("—", assertIs<MyPageUiState.Data>(failed.uiState.value).myPointsText)
    }

    /**
     * 유저 정보 Flow 가 아무것도 흘리지 않아도 combine 이 결과를 내야 한다. UseCase 의 `onEmpty`
     * 처리가 빠지면 마이페이지 전체가 Loading 에 영원히 갇힌다 — 그 회귀를 고정하는 테스트다.
     */
    @Test
    fun `userInfo 가 없어도 Data 를 낸다`() = runTest {
        fakeRecord.record = UserRecord(win = 5, lose = 1, draw = 0, currentStreak = 2)
        fakeUserInfo.error = "유저 조회 실패"

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value

        assertIs<MyPageUiState.Data>(state)
        assertEquals(5, state.record?.win)
        assertNull(state.userInfo)
        assertEquals("", state.userInfo?.nickname.orEmpty())
    }

    @Test
    fun `전적이 전부 0 이면 isRecordMuted 가 true`() = runTest {
        fakeRecord.record = UserRecord.Empty

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as MyPageUiState.Data

        assertTrue(state.isRecordMuted)
    }

    @Test
    fun `전적이 있으면 isRecordMuted 가 false`() = runTest {
        fakeRecord.record = UserRecord(win = 1, lose = 0, draw = 0, currentStreak = 1)

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as MyPageUiState.Data

        assertFalse(state.isRecordMuted)
    }

    @Test
    fun `전적이 하나도 없으면 요약 캡션이 기록 없음 문구다`() = runTest {
        fakeRecord.record = UserRecord.Empty

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as MyPageUiState.Data

        assertEquals("아직 기록이 없어요", state.recordSummary)
    }

    /**
     * 무가 분모에 들어가므로 전부 무승부도 0 분모가 아니다 — 승률 0% 로 정상 계산된다.
     * 분모를 `win + lose` 로 되돌리면 여기가 0 으로 나눠 터진다.
     */
    @Test
    fun `전부 무승부면 승률이 0 퍼센트다`() = runTest {
        fakeRecord.record = UserRecord(win = 0, lose = 0, draw = 3, currentStreak = 0)

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as MyPageUiState.Data

        assertEquals("승률 0%", state.recordSummary)
    }

    @Test
    fun `승률 분모에 무를 포함한다`() = runTest {
        fakeRecord.record = UserRecord(win = 7, lose = 3, draw = 2, currentStreak = 0)

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as MyPageUiState.Data

        assertEquals("승률 58%", state.recordSummary)
    }

    /** 5/8 = 62.5% — 정수 나눗셈이면 62 가 나온다. 서버 `Math.round` 와 방향을 맞춘 것을 고정한다. */
    @Test
    fun `승률은 버림이 아니라 반올림한다`() = runTest {
        fakeRecord.record = UserRecord(win = 5, lose = 3, draw = 0, currentStreak = 0)

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as MyPageUiState.Data

        assertEquals("승률 63%", state.recordSummary)
    }

    /** 처음 그릴 때의 실패는 캡션이 말한다 — 스낵바까지 내면 실패 개수만큼 쌓인다. */
    @Test
    fun `전적 조회가 처음 실패하면 스낵바 없이 캡션으로만 알린다`() = runTest {
        fakeRecord.error = "전적 조회 실패"
        fakeUserInfo.seedCache(
            UserInfo(id = 12, kakaoId = 999, nickname = "이우건", profileImageUrl = null),
        )

        val viewModel = createViewModel()

        viewModel.uiEffect.test {
            subscribeUiState(viewModel)
            expectNoEvents()
        }
        assertEquals("전적을 불러오지 못했어요", assertIs<MyPageUiState.Data>(viewModel.uiState.value).recordSummary)
    }

    /**
     * 전적 Flow 에 폴백이 없으면 combine 이 값을 못 내 화면이 Loading 에 영원히 갇힌다(무한 스피너).
     * 닉네임·아바타는 출처가 다른 성공한 데이터라 카드는 그려야 한다 — 그 회귀를 고정한다.
     */
    @Test
    fun `전적 조회가 실패해도 Data 를 내고 record 는 null 이다`() = runTest {
        fakeRecord.error = "전적 조회 실패"
        fakeUserInfo.seedCache(
            UserInfo(id = 12, kakaoId = 999, nickname = "이우건", profileImageUrl = null),
        )

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value

        assertIs<MyPageUiState.Data>(state)
        assertNull(state.record)
        assertEquals("이우건", state.userInfo?.nickname.orEmpty())
    }

    // UserRecord.Empty 로 폴백하면 여기가 "아직 기록이 없어요" 가 된다 — 7승 3패인 사람에게 하는 거짓말이다.
    @Test
    fun `전적 조회가 실패하면 요약 캡션이 조회 실패 문구다`() = runTest {
        fakeRecord.error = "전적 조회 실패"

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as MyPageUiState.Data

        assertEquals("전적을 불러오지 못했어요", state.recordSummary)
    }

    @Test
    fun `유저 정보를 처음 불러오지 못하면 프로필 실패 상태이고 스낵바는 내지 않는다`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeUserInfo.error = "유저 조회 실패"

        val viewModel = createViewModel()

        viewModel.uiEffect.test {
            subscribeUiState(viewModel)
            expectNoEvents()
        }
        assertTrue(assertIs<MyPageUiState.Data>(viewModel.uiState.value).isProfileLoadFailed)
    }

    @Test
    fun `프로필 실패에서 다시 시도하면 Loading 을 거쳐 프로필이 채워진다`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeUserInfo.error = "유저 조회 실패"

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        assertTrue(assertIs<MyPageUiState.Data>(viewModel.uiState.value).isProfileLoadFailed)

        fakeUserInfo.error = null
        fakeUserInfo.fetchResult = UserInfo(id = 12, kakaoId = 999, nickname = "이우건", profileImageUrl = null)
        val gate = CompletableDeferred<Unit>()
        fakeUserInfo.gate = gate
        viewModel.retryProfile()
        runCurrent()

        assertIs<MyPageUiState.Loading>(viewModel.uiState.value)

        gate.complete(Unit)
        runCurrent()

        val state = assertIs<MyPageUiState.Data>(viewModel.uiState.value)
        assertFalse(state.isProfileLoadFailed)
        assertEquals("이우건", state.userInfo?.nickname)
    }

    @Test
    fun `프로필이 보인 뒤 재조회가 실패하면 화면을 유지하고 스낵바를 낸다`() = runTest {
        fakeRecord.record = UserRecord(win = 7, lose = 3, draw = 2, currentStreak = 3)
        fakeUserInfo.seedCache(
            UserInfo(id = 12, kakaoId = 999, nickname = "이우건", profileImageUrl = null),
        )

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        assertIs<MyPageUiState.Data>(viewModel.uiState.value)

        fakeRecord.record = null
        fakeRecord.error = "전적 조회 실패"

        viewModel.uiEffect.test {
            viewModel.uiState.restart()
            runCurrent()
            val effect = assertIs<MyPageUiEffect.ShowMessage>(awaitItem())
            assertEquals("전적 조회 실패", effect.message)
            cancelAndIgnoreRemainingEvents()
        }
        val state = assertIs<MyPageUiState.Data>(viewModel.uiState.value)
        assertEquals("이우건", state.userInfo?.nickname)
    }

    @Test
    fun `탈퇴 확인을 누르면 다이얼로그가 뜬다`() = runTest {
        val viewModel = createViewModel()

        viewModel.requestWithdraw()

        assertEquals(MyPageModalEffect.ConfirmWithdraw, viewModel.modalEffect.value)
    }

    @Test
    fun `탈퇴가 성공하면 Withdrawn 을 발행하고 로컬을 정리한다`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiEffect.test {
            viewModel.withdraw()
            assertIs<MyPageUiEffect.Withdrawn>(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        assertTrue(fakeLogin.clearTokensCalled)
        assertTrue(fakeUserInfo.clearUserInfoCacheCalled)
        // 계정이 이미 사라져 끊을 세션이 없다.
        assertFalse(fakeLogin.logoutCalled)
        assertEquals(MyPageModalEffect.Hidden, viewModel.modalEffect.value)
    }

    // 계정이 그대로 살아 있으므로 재시도하려면 세션이 남아 있어야 한다.
    @Test
    fun `탈퇴가 실패하면 ShowMessage 를 발행하고 로컬을 정리하지 않는다`() = runTest {
        fakeWithdraw.error = "일시적인 문제로 탈퇴하지 못했어요. 잠시 후 다시 시도해주세요"

        val viewModel = createViewModel()

        viewModel.uiEffect.test {
            viewModel.withdraw()
            val effect = awaitItem()
            assertIs<MyPageUiEffect.ShowMessage>(effect)
            assertEquals("일시적인 문제로 탈퇴하지 못했어요. 잠시 후 다시 시도해주세요", effect.message)
            cancelAndIgnoreRemainingEvents()
        }

        assertFalse(fakeLogin.clearTokensCalled)
        assertFalse(fakeUserInfo.clearUserInfoCacheCalled)
    }

    @Test
    fun `탈퇴가 실패하면 다시 시도할 수 있다`() = runTest {
        fakeWithdraw.error = "탈퇴 실패"

        val viewModel = createViewModel()
        viewModel.withdraw()
        viewModel.withdraw()

        assertEquals(2, fakeWithdraw.callCount)
    }

    @Test
    fun `탈퇴 진행 중에는 중복 호출을 무시한다`() = runTest {
        fakeWithdraw.gate = CompletableDeferred()

        val viewModel = createViewModel()
        viewModel.withdraw()
        viewModel.withdraw()

        assertEquals(1, fakeWithdraw.callCount)
    }

    @Test
    fun `탈퇴 진행 중에는 확인 다이얼로그를 다시 띄우지 않는다`() = runTest {
        fakeWithdraw.gate = CompletableDeferred()

        val viewModel = createViewModel()
        viewModel.withdraw()
        viewModel.requestWithdraw()

        assertEquals(MyPageModalEffect.Hidden, viewModel.modalEffect.value)
    }

    @Test
    fun `탈퇴 진행 중이면 isWithdrawing 이 true 다`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeWithdraw.gate = CompletableDeferred()

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.withdraw()

        val state = viewModel.uiState.value as MyPageUiState.Data
        assertTrue(state.isWithdrawing)
    }

    @Test
    fun `저장된 테마가 없으면 다크가 선택돼 있다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)

        val data = assertIs<MyPageUiState.Data>(viewModel.uiState.value)
        assertTrue(data.isDarkThemeSelected)
        assertFalse(data.isLightThemeSelected)
    }

    @Test
    fun `라이트를 고르면 저장되고 선택 상태가 바뀐다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)

        viewModel.selectThemeMode(ThemeMode.LIGHT)

        val data = assertIs<MyPageUiState.Data>(viewModel.uiState.value)
        assertTrue(data.isLightThemeSelected)
        assertFalse(data.isDarkThemeSelected)
    }

    // region 장부 입구 · 잔액

    @Test
    fun `내 포인트 카드를 누르면 장부로 가는 Effect 를 낸다`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiEffect.test {
            viewModel.openLedger()
            assertEquals(MyPageUiEffect.NavigateToLedger, awaitItem())
        }
    }

    /** 항목 합과 다르게 심어 앱이 items 로 다시 더하면 깨진다. */
    @Test
    fun `장부 합계는 서버 합계를 그대로 보이고 항목으로 다시 더하지 않는다`() = runTest {
        fakeLedger.ledger = Ledger(
            receivableTotal = 32_000,
            payableTotal = 6_000,
            items = listOf(ledgerItem(42L, balance = 1_000), ledgerItem(43L, balance = -1_000)),
        )

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = assertIs<MyPageUiState.Data>(viewModel.uiState.value)

        assertEquals(32_000L, state.receivableTotal)
        assertEquals(6_000L, state.payableTotal)
    }

    @Test
    fun `장부 조회에 실패해도 화면을 그리고 합계만 비우며 스낵바를 내지 않는다`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeLedger.ledger = null

        val viewModel = createViewModel()

        viewModel.uiEffect.test {
            subscribeUiState(viewModel)
            expectNoEvents()
        }
        val state = assertIs<MyPageUiState.Data>(viewModel.uiState.value)
        assertNull(state.receivableTotal)
        assertNull(state.payableTotal)
    }

    @Test
    fun `잔액이 음수면 진짜 마이너스 기호로 보이고 음수 표시를 켠다`() = runTest {
        fakeUserInfo.points = -20_000

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = assertIs<MyPageUiState.Data>(viewModel.uiState.value)

        assertEquals("${MINUS_SIGN}20,000", state.myPointsText)
        assertTrue(state.isPointsNegative)
    }

    @Test
    fun `잔액이 0 이거나 모르면 음수 표시를 켜지 않는다`() = runTest {
        fakeUserInfo.points = 0
        val zero = createViewModel()
        subscribeUiState(zero)
        assertFalse(assertIs<MyPageUiState.Data>(zero.uiState.value).isPointsNegative)

        fakeUserInfo.points = null
        val unknown = createViewModel()
        subscribeUiState(unknown)
        assertFalse(assertIs<MyPageUiState.Data>(unknown.uiState.value).isPointsNegative)
    }

    // endregion

    // region 탈퇴 4갈래

    @Test
    fun `줄 돈이 있으면 친구별 목록과 장부 보기로 막는다`() = runTest {
        fakeWithdraw.defaultCheck = check(blockers = listOf(WithdrawalBlocker.PAYABLE), payables = listOf(friendAmount(42L, 5_000)))

        val viewModel = createViewModel()
        viewModel.requestWithdraw()

        val modal = assertIs<MyPageModalEffect.WithdrawBlocked>(viewModel.modalEffect.value)
        assertEquals(listOf(friendAmount(42L, 5_000)), modal.payables)
        assertTrue(modal.activePointChallenges.isEmpty())
        assertEquals("정산한 뒤 탈퇴할 수 있어요", modal.titleText)
        assertEquals("친구에게 줄 돈이 남아 있어요.", modal.messageText)
        assertEquals(WithdrawBlockedAction.LEDGER, modal.nextAction)
        assertEquals("장부 보기", modal.confirmLabel)
        assertEquals(0, fakeWithdraw.callCount)
    }

    @Test
    fun `진행 중 포인트 판이 있으면 판 목록과 홈으로로 막는다`() = runTest {
        val challenges = listOf(
            ActivePointChallenge(12L, "운동 1시간", ActivePointChallengeStatus.IN_PROGRESS),
            ActivePointChallenge(11L, "책 30쪽", ActivePointChallengeStatus.PENDING),
        )
        fakeWithdraw.defaultCheck = check(
            blockers = listOf(WithdrawalBlocker.POINT_GAME_IN_PROGRESS),
            activePointChallenges = challenges,
        )

        val viewModel = createViewModel()
        viewModel.requestWithdraw()

        val modal = assertIs<MyPageModalEffect.WithdrawBlocked>(viewModel.modalEffect.value)
        assertEquals(challenges, modal.activePointChallenges)
        assertEquals("포인트 내기가 끝난 뒤 탈퇴할 수 있어요", modal.titleText)
        assertEquals("서명한 포인트 내기가 진행 중이에요.", modal.messageText)
        assertEquals(listOf("진행 중", "시작 대기"), challenges.map(modal::statusTextOf))
        assertEquals(WithdrawBlockedAction.HOME, modal.nextAction)
        assertEquals("홈으로", modal.confirmLabel)
    }

    @Test
    fun `줄 돈과 진행 중 포인트 판이 둘 다면 두 목록을 함께 보이고 장부로 보낸다`() = runTest {
        fakeWithdraw.defaultCheck = check(
            blockers = listOf(WithdrawalBlocker.PAYABLE, WithdrawalBlocker.POINT_GAME_IN_PROGRESS),
            payables = listOf(friendAmount(42L, 5_000)),
            activePointChallenges = listOf(ActivePointChallenge(12L, "운동 1시간", ActivePointChallengeStatus.IN_PROGRESS)),
        )

        val viewModel = createViewModel()
        viewModel.requestWithdraw()

        val modal = assertIs<MyPageModalEffect.WithdrawBlocked>(viewModel.modalEffect.value)
        assertTrue(modal.isBothBlocked)
        assertEquals("정산하고 포인트 내기가 끝난 뒤 탈퇴할 수 있어요", modal.titleText)
        assertNull(modal.messageText)
        assertEquals(WithdrawBlockedAction.LEDGER, modal.nextAction)
    }

    /** 받을 돈은 차단이 아니다 — blockers 가 비어도 receivables 가 있으면 포기 확인을 거친다. */
    @Test
    fun `받을 돈만 있으면 포기 확인을 띄우고 합계는 서버 값을 쓴다`() = runTest {
        val receivables = listOf(friendAmount(42L, 30_000), friendAmount(43L, 2_000))
        // 항목 합(32,000)과 다르게 심어 앱이 다시 더하면 깨진다
        fakeWithdraw.defaultCheck = check(receivables = receivables, receivableTotal = 31_000)

        val viewModel = createViewModel()
        viewModel.requestWithdraw()

        val modal = assertIs<MyPageModalEffect.ConfirmForfeitReceivables>(viewModel.modalEffect.value)
        assertEquals(receivables, modal.receivables)
        assertEquals("받을 돈 31,000원을 더는 받을 수 없어요. 되돌릴 수 없어요.", modal.messageText)
    }

    @Test
    fun `받을 돈 포기를 확인하면 포기에 동의한 채로 탈퇴한다`() = runTest {
        fakeWithdraw.defaultCheck = check(receivables = listOf(friendAmount(42L, 30_000)), receivableTotal = 30_000)
        val viewModel = createViewModel()
        viewModel.requestWithdraw()

        viewModel.uiEffect.test {
            viewModel.withdraw(forfeitReceivables = true)
            assertIs<MyPageUiEffect.Withdrawn>(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(listOf(true), fakeWithdraw.forfeitReceivablesArgs)
        assertEquals(MyPageModalEffect.Hidden, viewModel.modalEffect.value)
    }

    @Test
    fun `막힘도 받을 돈도 없으면 기존 확인을 띄우고 포기 없이 탈퇴한다`() = runTest {
        val viewModel = createViewModel()
        viewModel.requestWithdraw()
        assertEquals(MyPageModalEffect.ConfirmWithdraw, viewModel.modalEffect.value)

        viewModel.withdraw()

        assertEquals(listOf(false), fakeWithdraw.forfeitReceivablesArgs)
    }

    @Test
    fun `탈퇴가 705 로 거부되면 서버 문구를 알리고 사전 확인을 다시 불러 다이얼로그를 고른다`() = runTest {
        fakeWithdraw.checks.addLast(FakeWithdrawRepository.CLEAR_CHECK)
        fakeWithdraw.checks.addLast(
            check(blockers = listOf(WithdrawalBlocker.PAYABLE), payables = listOf(friendAmount(42L, 5_000))),
        )
        fakeWithdraw.conflict = "정산 후 탈퇴할 수 있어요"
        val viewModel = createViewModel()
        viewModel.requestWithdraw()

        viewModel.uiEffect.test {
            viewModel.withdraw()
            assertEquals(MyPageUiEffect.ShowMessage("정산 후 탈퇴할 수 있어요"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(2, fakeWithdraw.checkCallCount)
        assertIs<MyPageModalEffect.WithdrawBlocked>(viewModel.modalEffect.value)
        assertFalse(fakeLogin.clearTokensCalled)
    }

    @Test
    fun `사전 확인이 실패하면 다이얼로그 없이 알리고 다시 누를 수 있다`() = runTest {
        fakeWithdraw.checks.addLast(null)
        val viewModel = createViewModel()
        subscribeUiState(viewModel)

        viewModel.uiEffect.test {
            viewModel.requestWithdraw()
            assertEquals(MyPageUiEffect.ShowMessage("탈퇴할 수 있는지 확인하지 못했어요"), awaitItem())
        }

        assertEquals(MyPageModalEffect.Hidden, viewModel.modalEffect.value)
        assertTrue(assertIs<MyPageUiState.Data>(viewModel.uiState.value).isWithdrawEnabled)
        viewModel.requestWithdraw()
        assertEquals(2, fakeWithdraw.checkCallCount)
    }

    @Test
    fun `사전 확인 중에는 탈퇴 항목을 잠그고 다시 눌러도 또 부르지 않는다`() = runTest {
        fakeWithdraw.checkGate = CompletableDeferred()
        val viewModel = createViewModel()
        subscribeUiState(viewModel)

        viewModel.requestWithdraw()
        viewModel.requestWithdraw()

        val state = assertIs<MyPageUiState.Data>(viewModel.uiState.value)
        assertTrue(state.isCheckingWithdrawal)
        assertFalse(state.isWithdrawEnabled)
        assertEquals(1, fakeWithdraw.checkCallCount)
    }

    @Test
    fun `막힘 안내의 다음 행동은 다이얼로그를 닫고 장부나 홈으로 보낸다`() = runTest {
        fakeWithdraw.defaultCheck = check(blockers = listOf(WithdrawalBlocker.PAYABLE), payables = listOf(friendAmount(42L, 5_000)))
        val viewModel = createViewModel()
        viewModel.requestWithdraw()

        viewModel.uiEffect.test {
            viewModel.selectWithdrawBlockedAction(WithdrawBlockedAction.LEDGER)
            assertEquals(MyPageUiEffect.NavigateToLedger, awaitItem())
            viewModel.selectWithdrawBlockedAction(WithdrawBlockedAction.HOME)
            assertEquals(MyPageUiEffect.NavigateToHome, awaitItem())
        }
        assertEquals(MyPageModalEffect.Hidden, viewModel.modalEffect.value)
    }

    // endregion

    private fun ledgerItem(userId: Long, balance: Long) = LedgerItem(
        friend = UserBrief(userId = userId, nickname = "친구$userId", profileImageUrl = null),
        balance = balance,
        sentAmount = null,
        sentAt = null,
        confirmAmount = null,
        remainingAfterConfirm = null,
    )

    private fun friendAmount(userId: Long, amount: Long) =
        FriendAmount(friend = UserBrief(userId = userId, nickname = "친구$userId", profileImageUrl = null), amount = amount)

    private fun check(
        blockers: List<WithdrawalBlocker> = emptyList(),
        payables: List<FriendAmount> = emptyList(),
        activePointChallenges: List<ActivePointChallenge> = emptyList(),
        receivables: List<FriendAmount> = emptyList(),
        receivableTotal: Long = 0,
    ) = WithdrawalCheck(
        canWithdraw = blockers.isEmpty(),
        blockers = blockers,
        payables = payables,
        activePointChallenges = activePointChallenges,
        receivables = receivables,
        receivableTotal = receivableTotal,
    )
}
