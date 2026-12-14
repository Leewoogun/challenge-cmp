@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.lwg.challenge.feature.home

import app.cash.turbine.test
import com.lwg.challenge.domain.model.ActiveChallenge
import com.lwg.challenge.domain.model.OtherChallengeInfo
import com.lwg.challenge.domain.model.ActiveChallengeStatus
import com.lwg.challenge.domain.model.MyChallengeInfo
import com.lwg.challenge.domain.model.UserRecord
import com.lwg.challenge.domain.model.VerificationStatus
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeCardInfo
import com.lwg.challenge.domain.model.challenge.ChallengeMember
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.challenge.ReceivedChallenge
import com.lwg.challenge.domain.model.challenge.ReceivedOpponentInfo
import com.lwg.challenge.domain.model.challenge.WaitingChallenge
import com.lwg.challenge.domain.model.user.UserInfo
import com.lwg.challenge.domain.repository.ChallengeRepository
import com.lwg.challenge.domain.usecase.GetHomeDataUseCase
import com.lwg.challenge.feature.home.contract.HomeModalEffect
import com.lwg.challenge.feature.home.contract.HomeUiEffect
import com.lwg.challenge.feature.home.contract.HomeUiState
import com.lwg.challenge.ui.components.card.component.MemberAvatarDot
import com.lwg.challenge.utils.datetime.KST
import com.lwg.challenge.utils.datetime.nowKst
import com.lwg.challenge.utils.isDebug
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private lateinit var fakeRecord: FakeRecordRepository
    private lateinit var fakeChallenges: FakeActiveChallengeRepository
    private lateinit var fakeUserInfo: FakeUserInfoRepository
    private lateinit var fakeChallengeRepo: FakeChallengeRepository
    private lateinit var fakeNotification: FakeNotificationRepository

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        fakeRecord = FakeRecordRepository()
        fakeChallenges = FakeActiveChallengeRepository()
        fakeUserInfo = FakeUserInfoRepository()
        fakeChallengeRepo = FakeChallengeRepository()
        fakeNotification = FakeNotificationRepository()
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): HomeViewModel =
        HomeViewModel(
            GetHomeDataUseCase(
                fakeRecord,
                fakeChallenges,
                fakeUserInfo,
                fakeChallengeRepo,
                fakeNotification,
            ),
            fakeChallengeRepo,
        )

    // uiState 가 WhileSubscribed 이므로 구독자가 있어야 파이프라인이 시작된다.
    // 초기 로딩 실패의 ShowMessage 를 검증하는 테스트는 이 호출을 `uiEffect.test { }` 안에 둬야 한다 —
    // uiEffect 가 replay 0 SharedFlow 라 collector 가 붙기 전에 emit 된 이펙트는 그대로 버려진다.
    private fun TestScope.subscribeUiState(viewModel: HomeViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
    }

    // ViewModel 이 내부에서 nowKst() 를 재측정하므로 픽스처도 실제 시계 기준 상대값으로 만든다.
    private fun LocalDateTime.plus(duration: Duration): LocalDateTime =
        (toInstant(KST) + duration).toLocalDateTime(KST)

    private fun receivedChallenge(
        challengeId: Long = 1L,
        nickname: String = "민수",
        mission: String = "책 30페이지 읽기",
        bet: String = "커피 사기",
        deadline: LocalDateTime = nowKst().plus(3.hours),
        participantCount: Int = 2,
        members: List<ChallengeMember> = emptyList(),
    ) = ReceivedChallenge(
        challengeId = challengeId,
        opponent = ReceivedOpponentInfo(
            id = challengeId * 10,
            nickname = nickname,
            profileImageUrl = null,
            mission = mission,
        ),
        bet = Bet.Text(bet),
        deadline = deadline,
        createdAt = nowKst(),
        participantCount = participantCount,
        members = members,
    )

    private fun member(
        nickname: String,
        response: ParticipantResponse,
        isChallenger: Boolean = false,
    ) = ChallengeMember(
        userId = nickname.hashCode().toLong(),
        nickname = nickname,
        profileImageUrl = null,
        isChallenger = isChallenger,
        response = response,
    )

    private fun waitingChallenge(
        challengeId: Long = 301L,
        sentByMe: Boolean = true,
        canStartNow: Boolean = false,
        members: List<ChallengeMember> = listOf(member("수아", ParticipantResponse.WAITING)),
    ) = WaitingChallenge(
        challengeId = challengeId,
        sentByMe = sentByMe,
        canStartNow = canStartNow,
        myMission = "오늘 운동 1시간 하기",
        bet = Bet.Text("치킨 사기"),
        deadline = nowKst().plus(3.hours),
        members = members,
    )

    private fun other(
        nickname: String,
        verificationStatus: VerificationStatus = VerificationStatus.PENDING,
        forfeited: Boolean = false,
    ) = OtherChallengeInfo(
        userId = nickname.hashCode().toLong(),
        nickname = nickname,
        profileImageUrl = null,
        mission = "$nickname 미션",
        verificationStatus = verificationStatus,
        forfeited = forfeited,
    )

    private fun activeChallenge(
        challengeId: Long = 1001L,
        myMission: String = "오늘 운동 1시간 하기",
        opponentNickname: String = "민수",
        opponentMission: String = "책 30페이지 읽기",
        deadline: LocalDateTime = LocalDateTime.parse("2026-12-31T23:59:59"),
        myVerificationStatus: VerificationStatus = VerificationStatus.PENDING,
        opponentVerificationStatus: VerificationStatus = VerificationStatus.VERIFIED,
        penalty: String = "커피 사기 ☕",
        status: ActiveChallengeStatus = ActiveChallengeStatus.IN_PROGRESS,
        outcome: ChallengeOutcome? = null,
        others: List<OtherChallengeInfo> = listOf(
            other(nickname = opponentNickname, verificationStatus = opponentVerificationStatus)
                .copy(mission = opponentMission),
        ),
    ) = ActiveChallenge(
        challengeId = challengeId,
        me = MyChallengeInfo(
            mission = myMission,
            verificationStatus = myVerificationStatus,
        ),
        others = others,
        deadline = deadline,
        bet = Bet.Text(penalty),
        status = status,
        outcome = outcome,
        myPayout = null,
    )

    private fun completedChallenge(
        challengeId: Long,
        outcome: ChallengeOutcome = ChallengeOutcome.WIN,
    ) = activeChallenge(
        challengeId = challengeId,
        status = ActiveChallengeStatus.COMPLETED,
        outcome = outcome,
    )

    @Test
    fun `둘 다 성공하면 Data 로 전이`() = runTest {
        fakeRecord.record = UserRecord(win = 7, lose = 3, draw = 2, currentStreak = 3)
        fakeChallenges.challenges = emptyList()

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value

        assertIs<HomeUiState.Data>(state)
        assertEquals(7, state.record.win)
    }


    @Test
    fun `진행 중 챌린지 0 이면 isInProgressEmpty`() = runTest {
        fakeRecord.record = UserRecord(win = 5, lose = 1, draw = 0, currentStreak = 2)
        fakeChallenges.challenges = emptyList()

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as HomeUiState.Data

        assertTrue(state.isInProgressEmpty)
    }

    @Test
    fun `진행 중 챌린지가 있으면 isInProgressEmpty 가 아니며 카드 정보가 그대로 전달된다`() = runTest {
        fakeRecord.record = UserRecord(win = 7, lose = 3, draw = 2, currentStreak = 3)
        fakeChallenges.challenges = listOf(activeChallenge(challengeId = 1001L))

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as HomeUiState.Data

        assertFalse(state.isInProgressEmpty)
        assertEquals(1, state.challenges.size)
        assertEquals(1001L, state.challenges.first().challengeId)
    }

    @Test
    fun `기록 조회가 처음 실패하면 Error 로 전이하고 스낵바는 내지 않는다`() = runTest {
        fakeRecord.error = "전적 조회 실패"
        fakeChallenges.challenges = emptyList()

        val viewModel = createViewModel()

        viewModel.uiEffect.test {
            subscribeUiState(viewModel)
            expectNoEvents()
        }
        assertIs<HomeUiState.Error>(viewModel.uiState.value)
    }

    @Test
    fun `진행 중 조회가 처음 실패해도 Error 로 전이한다`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeChallenges.error = "챌린지 조회 실패"

        val viewModel = createViewModel()
        subscribeUiState(viewModel)

        assertIs<HomeUiState.Error>(viewModel.uiState.value)
    }

    /** 실패 개수만큼 스낵바가 쌓이지 않게 Error 화면 하나로 갈음한다. */
    @Test
    fun `첫 조회에서 여러 곳이 함께 실패해도 스낵바 없이 Error 만 보인다`() = runTest {
        fakeRecord.error = "전적 조회 실패"
        fakeChallenges.error = "챌린지 조회 실패"
        fakeChallengeRepo.error = "받은 도전장 조회 실패"
        fakeNotification.error = "알림 개수 조회 실패"

        val viewModel = createViewModel()

        viewModel.uiEffect.test {
            subscribeUiState(viewModel)
            expectNoEvents()
        }
        assertIs<HomeUiState.Error>(viewModel.uiState.value)
    }

    @Test
    fun `Error 에서는 FAB 를 숨기고 Data 에서는 보인다`() = runTest {
        fakeRecord.error = "전적 조회 실패"
        fakeChallenges.challenges = emptyList()

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        assertFalse(viewModel.uiState.value.isFabVisible)

        fakeRecord.error = null
        fakeRecord.record = UserRecord.Empty
        viewModel.retry()
        runCurrent()

        assertTrue(viewModel.uiState.value.isFabVisible)
    }

    @Test
    fun `Error 에서 다시 시도하면 Loading 을 거쳐 Data 가 된다`() = runTest {
        fakeRecord.error = "전적 조회 실패"
        fakeChallenges.challenges = emptyList()

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        assertIs<HomeUiState.Error>(viewModel.uiState.value)

        fakeRecord.error = null
        fakeRecord.record = UserRecord(win = 7, lose = 3, draw = 2, currentStreak = 3)
        val gate = CompletableDeferred<Unit>()
        fakeRecord.gate = gate
        viewModel.retry()
        runCurrent()

        assertIs<HomeUiState.Loading>(viewModel.uiState.value)
        assertEquals(2, fakeRecord.callCount)

        gate.complete(Unit)
        runCurrent()

        val state = assertIs<HomeUiState.Data>(viewModel.uiState.value)
        assertEquals(7, state.record.win)
    }

    @Test
    fun `Data 가 보인 뒤 재조회가 실패하면 화면을 유지하고 스낵바를 낸다`() = runTest {
        fakeRecord.record = UserRecord(win = 7, lose = 3, draw = 2, currentStreak = 3)
        fakeChallenges.challenges = emptyList()

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        assertIs<HomeUiState.Data>(viewModel.uiState.value)

        fakeRecord.record = null
        fakeRecord.error = "전적 조회 실패"

        viewModel.uiEffect.test {
            viewModel.uiState.restart()
            runCurrent()
            val effect = assertIs<HomeUiEffect.ShowMessage>(awaitItem())
            assertEquals("전적 조회 실패", effect.message)
            cancelAndIgnoreRemainingEvents()
        }
        val state = assertIs<HomeUiState.Data>(viewModel.uiState.value)
        assertEquals(7, state.record.win)
    }

    @Test
    fun `init 시 양쪽 API 가 1회씩 호출된다`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeChallenges.challenges = emptyList()

        val viewModel = createViewModel()
        subscribeUiState(viewModel)

        assertEquals(1, fakeRecord.callCount)
        assertEquals(1, fakeChallenges.callCount)
    }

    @Test
    fun `캐시 있으면 init 시 즉시 userInfo 노출`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeChallenges.challenges = emptyList()
        fakeUserInfo.seedCache(
            UserInfo(id = 12, kakaoId = 999, nickname = "이우건", profileImageUrl = null),
        )

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as HomeUiState.Data

        assertEquals("이우건", state.userInfo?.nickname)
    }

    @Test
    fun `캐시 없으면 init 트리거가 fetch + 관찰로 노출`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeChallenges.challenges = emptyList()
        fakeUserInfo.fetchResult =
            UserInfo(id = 7, kakaoId = 1, nickname = "민수", profileImageUrl = null)

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as HomeUiState.Data

        assertEquals("민수", state.userInfo?.nickname)
        assertEquals(1, fakeUserInfo.getUserInfoCallCount)
    }

    @Test
    fun `유저 조회 실패 시 ShowMessage 1회 + userInfo 는 null`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeChallenges.challenges = emptyList()
        fakeUserInfo.error = "유저 조회 실패"

        val viewModel = createViewModel()

        viewModel.uiEffect.test {
            subscribeUiState(viewModel)
            val effect = awaitItem()
            assertIs<HomeUiEffect.ShowMessage>(effect)
            assertEquals("유저 조회 실패", effect.message)
            cancelAndIgnoreRemainingEvents()
        }
        val state = viewModel.uiState.value as HomeUiState.Data
        assertEquals(null, state.userInfo)
    }

    @Test
    fun `받은 도전장이 있으면 카드 문구가 그대로 매핑된다`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeChallenges.challenges = emptyList()
        fakeChallengeRepo.challenges = listOf(
            receivedChallenge(challengeId = 55L, nickname = "민수", bet = "커피 사기"),
        )

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as HomeUiState.Data

        assertEquals(1, state.receivedChallenges.size)
        val item = state.receivedChallenges.first()
        assertEquals(55L, item.challengeId)
        assertEquals("민수", item.opponent.nickname)
        assertEquals(Bet.Text("커피 사기"), item.bet)
    }

    @Test
    fun `받은 도전장 조회가 실패해도 홈은 Data 로 전이하고 ShowMessage 를 발행한다`() = runTest {
        fakeRecord.record = UserRecord(win = 5, lose = 1, draw = 0, currentStreak = 2)
        fakeChallenges.challenges = emptyList()
        fakeChallengeRepo.error = "받은 도전장 조회 실패"

        val viewModel = createViewModel()

        viewModel.uiEffect.test {
            subscribeUiState(viewModel)
            val effect = awaitItem()
            assertIs<HomeUiEffect.ShowMessage>(effect)
            assertEquals("받은 도전장 조회 실패", effect.message)
            cancelAndIgnoreRemainingEvents()
        }

        val state = viewModel.uiState.value
        assertIs<HomeUiState.Data>(state)
        assertTrue(state.receivedChallenges.isEmpty())
    }

    @Test
    fun `안 읽은 알림이 있으면 벨 뱃지가 켜지고 0 이면 꺼진다`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeChallenges.challenges = emptyList()
        fakeNotification.unreadCount = 3

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as HomeUiState.Data

        assertEquals(3, state.unreadCount)
        assertTrue(state.hasUnreadNotification)

        fakeNotification.unreadCount = 0
        viewModel.uiState.restart()
        runCurrent()

        assertFalse((viewModel.uiState.value as HomeUiState.Data).hasUnreadNotification)
    }

    /** 8dp 점 하나 때문에 홈 전체가 Loading 에 갇히면 안 된다. */
    @Test
    fun `안 읽은 개수 조회가 실패해도 홈은 Data 로 전이하고 뱃지는 꺼진다`() = runTest {
        fakeRecord.record = UserRecord(win = 5, lose = 1, draw = 0, currentStreak = 2)
        fakeChallenges.challenges = emptyList()
        fakeNotification.error = "알림 개수 조회 실패"

        val viewModel = createViewModel()

        viewModel.uiEffect.test {
            subscribeUiState(viewModel)
            val effect = awaitItem()
            assertIs<HomeUiEffect.ShowMessage>(effect)
            assertEquals("알림 개수 조회 실패", effect.message)
            cancelAndIgnoreRemainingEvents()
        }

        val state = viewModel.uiState.value
        assertIs<HomeUiState.Data>(state)
        assertFalse(state.hasUnreadNotification)
    }


    /**
     * 수락은 별도 라우트(맹세 화면)로 빠져 홈 ViewModel 에 성공 콜백이 없다. 맹세 후 홈이 갱신되는
     * 유일한 근거가 `WhileSubscribed(0)` 의 이 재구독 재조회다.
     * 이 동작이 깨지면 수락에 성공해도 받은 도전장이 홈에 그대로 남는다.
     */
    @Test
    fun `구독이 끊겼다 다시 붙으면 목록을 재조회한다`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeChallenges.challenges = emptyList()
        fakeChallengeRepo.challenges = listOf(receivedChallenge(challengeId = 95L))

        val viewModel = createViewModel()

        val subscription = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
        assertEquals(1, fakeChallengeRepo.callCount)

        // 맹세 화면 push 로 홈 컴포지션이 dispose 되는 상황. stopTimeout 이 0이라도 STOP 은
        // 스케줄러를 한 번 돌려야 실제로 발화하므로 runCurrent 가 필요하다.
        subscription.cancelAndJoin()
        runCurrent()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
        runCurrent()

        assertEquals(2, fakeChallengeRepo.callCount)
    }

    /**
     * 알림 목록이 진입만으로 전부 읽음 처리를 하는데, 홈에는 그 사실을 전해 받을 콜백이 없다.
     * 돌아온 홈이 안 읽은 개수를 서버에서 다시 받는 것이 뱃지가 꺼지는 유일한 근거다.
     */
    @Test
    fun `알림 목록에서 돌아오면 홈이 안 읽은 개수를 다시 받아 뱃지를 끈다`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeChallenges.challenges = emptyList()
        fakeNotification.unreadCount = 3

        val viewModel = createViewModel()

        val subscription = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
        assertTrue((viewModel.uiState.value as HomeUiState.Data).hasUnreadNotification)
        assertEquals(1, fakeNotification.callCount)

        // 알림 목록으로 push 되면 홈 컴포지션이 dispose 된다. STOP 은 스케줄러를 한 번 돌려야
        // 실제로 발화하므로 runCurrent 가 필요하다.
        subscription.cancelAndJoin()
        runCurrent()
        fakeNotification.unreadCount = 0

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
        runCurrent()

        assertEquals(2, fakeNotification.callCount)
        val state = viewModel.uiState.value as HomeUiState.Data
        assertEquals(0, state.unreadCount)
        assertFalse(state.hasUnreadNotification)
    }

    @Test
    fun `restart 하면 구독을 유지한 채 목록을 재조회하고 직전 값을 잃지 않는다`() = runTest {
        fakeRecord.record = UserRecord(win = 7, lose = 3, draw = 2, currentStreak = 3)
        fakeChallenges.challenges = emptyList()
        fakeChallengeRepo.challenges = listOf(receivedChallenge(challengeId = 96L))

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        assertEquals(1, fakeChallengeRepo.callCount)

        viewModel.uiState.restart()
        runCurrent()

        assertEquals(2, fakeChallengeRepo.callCount)
        // STOP 은 replay 캐시를 비우지 않으므로 재조회 중에도 Loading 으로 되돌아가지 않는다.
        val state = viewModel.uiState.value
        assertIs<HomeUiState.Data>(state)
        assertEquals(7, state.record.win)
    }

    @Test
    fun `거절을 누르면 확인 다이얼로그만 띄우고 요청은 보내지 않는다`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeChallenges.challenges = emptyList()
        fakeChallengeRepo.challenges = listOf(receivedChallenge(challengeId = 87L))

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val item = (viewModel.uiState.value as HomeUiState.Data).receivedChallenges.first()

        viewModel.requestReject(item)

        val modal = assertIs<HomeModalEffect.RejectConfirm>(viewModel.modalEffect.value)
        assertEquals(item, modal.challenge)
        assertEquals(0, fakeChallengeRepo.rejectCallCount)
    }

    @Test
    fun `거절 확인을 취소하면 다이얼로그만 내리고 요청은 보내지 않는다`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeChallenges.challenges = emptyList()
        fakeChallengeRepo.challenges = listOf(receivedChallenge(challengeId = 87L))

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val item = (viewModel.uiState.value as HomeUiState.Data).receivedChallenges.first()

        viewModel.requestReject(item)
        viewModel.dismiss()

        assertEquals(HomeModalEffect.Hidden, viewModel.modalEffect.value)
        assertEquals(0, fakeChallengeRepo.rejectCallCount)
    }

    @Test
    fun `거절 다이얼로그는 1대1 이면 신청자를 그룹이면 null 을 넘긴다`() {
        val oneOnOne = HomeModalEffect.RejectConfirm(receivedChallenge(challengeId = 1L, nickname = "민수"))
        val group = HomeModalEffect.RejectConfirm(receivedChallenge(challengeId = 2L, participantCount = 3))

        assertEquals("민수", oneOnOne.counterpartNickname)
        assertNull(group.counterpartNickname)
    }

    @Test
    fun `거절 요청 중에는 다이얼로그를 연 채 로딩으로 두고 끝나면 닫는다`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeChallenges.challenges = emptyList()
        fakeChallengeRepo.challenges = listOf(receivedChallenge(challengeId = 86L))
        val gatedRepo = GatedRejectRepository(fakeChallengeRepo)

        val viewModel = HomeViewModel(
            GetHomeDataUseCase(fakeRecord, fakeChallenges, fakeUserInfo, gatedRepo, fakeNotification),
            gatedRepo,
        )
        subscribeUiState(viewModel)
        val item = (viewModel.uiState.value as HomeUiState.Data).receivedChallenges.first()

        viewModel.requestReject(item)
        viewModel.confirmReject(item)
        viewModel.dismiss()

        assertEquals(HomeModalEffect.RejectConfirm(item, isLoading = true), viewModel.modalEffect.value)

        gatedRepo.result.complete(null)
        advanceUntilIdle()

        assertEquals(HomeModalEffect.Hidden, viewModel.modalEffect.value)
    }

    @Test
    fun `거절을 확인하면 해당 id 로 요청하고 성공 스낵바를 낸 뒤 목록을 재조회한다`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeChallenges.challenges = emptyList()
        fakeChallengeRepo.challenges = listOf(receivedChallenge(challengeId = 88L))

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val item = (viewModel.uiState.value as HomeUiState.Data).receivedChallenges.first()
        val callCountBeforeReject = fakeChallengeRepo.callCount

        viewModel.uiEffect.test {
            viewModel.requestReject(item)
            viewModel.confirmReject(item)

            val effect = assertIs<HomeUiEffect.ShowMessage>(awaitItem())
            assertEquals("도전장을 거절했어요", effect.message)
            cancelAndIgnoreRemainingEvents()
        }
        advanceUntilIdle()

        assertEquals(HomeModalEffect.Hidden, viewModel.modalEffect.value)
        assertEquals(1, fakeChallengeRepo.rejectCallCount)
        assertEquals(88L, fakeChallengeRepo.lastRejectedId)
        assertEquals(callCountBeforeReject + 1, fakeChallengeRepo.callCount)
    }

    @Test
    fun `거절 확인 뒤 요청이 실패하면 서버 문구를 띄우고 재조회한다`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeChallenges.challenges = emptyList()
        fakeChallengeRepo.challenges = listOf(receivedChallenge(challengeId = 89L))
        fakeChallengeRepo.rejectError = "이미 응답한 도전장이에요"

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val item = (viewModel.uiState.value as HomeUiState.Data).receivedChallenges.first()
        val callCountBeforeReject = fakeChallengeRepo.callCount

        viewModel.uiEffect.test {
            viewModel.requestReject(item)
            viewModel.confirmReject(item)
            val effect = assertIs<HomeUiEffect.ShowMessage>(awaitItem())
            assertEquals("이미 응답한 도전장이에요", effect.message)
            cancelAndIgnoreRemainingEvents()
        }
        advanceUntilIdle()

        assertEquals(HomeModalEffect.Hidden, viewModel.modalEffect.value)
        assertEquals(callCountBeforeReject + 1, fakeChallengeRepo.callCount)
    }

    // isDebug 는 테스트 실행 타깃의 빌드 타입에 따라 달라지므로 양쪽 분기를 모두 고정한다.
    @Test
    fun `userInfo 가 있으면 debug 빌드에서만 debugAccountLabel 이 닉네임이다`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeChallenges.challenges = emptyList()
        fakeUserInfo.seedCache(
            UserInfo(id = 12, kakaoId = 999, nickname = "이우건", profileImageUrl = null),
        )

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as HomeUiState.Data

        if (isDebug) {
            assertEquals("이우건", state.debugAccountLabel)
        } else {
            assertNull(state.debugAccountLabel)
        }
    }

    @Test
    fun `userInfo 가 null 이면 debugAccountLabel 도 null 이다`() = runTest {
        fakeRecord.record = UserRecord.Empty
        fakeChallenges.challenges = emptyList()

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as HomeUiState.Data

        assertNull(state.userInfo)
        assertNull(state.debugAccountLabel)
    }

    @Test
    fun `마감까지 1시간 이하면 isUrgent 이고 넘으면 아니다`() = runTest {
        val now = nowKst()
        fakeRecord.record = UserRecord.Empty
        fakeChallenges.challenges = emptyList()
        fakeChallengeRepo.challenges = listOf(
            receivedChallenge(challengeId = 91L, deadline = now.plus(30.minutes)),
            receivedChallenge(challengeId = 92L, deadline = now.plus(3.hours)),
        )

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as HomeUiState.Data
        val items = state.receivedChallenges

        assertTrue(state.isUrgent(items.first { it.challengeId == 91L }))
        assertFalse(state.isUrgent(items.first { it.challengeId == 92L }))
    }

    @Test
    fun `진행 중과 판정 완료가 섞여 오면 두 목록으로 정확히 갈린다`() = runTest {
        fakeRecord.record = UserRecord(win = 5, lose = 1, draw = 0, currentStreak = 2)
        fakeChallenges.challenges = listOf(
            activeChallenge(challengeId = 10L),
            completedChallenge(challengeId = 20L, outcome = ChallengeOutcome.WIN),
            activeChallenge(challengeId = 30L),
            completedChallenge(challengeId = 40L, outcome = ChallengeOutcome.BOTH_LOSE),
        )

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as HomeUiState.Data

        assertEquals(listOf(10L, 30L), state.inProgressChallenges.map { it.challengeId })
        assertEquals(listOf(20L, 40L), state.completedChallenges.map { it.challengeId })
        assertEquals(ChallengeOutcome.WIN, state.completedChallenges.first().outcome)
    }

    /**
     * 판정된 카드가 같은 배열에 섞여 온다는 이유만으로 진행 중 빈 상태가 사라지면 안 된다 —
     * 빈 상태 문구가 "진행 중인 챌린지가 없어요" 라 화면과 문구가 어긋난다.
     */
    @Test
    fun `진행 중 0건이면 판정 완료가 있어도 isInProgressEmpty`() = runTest {
        fakeRecord.record = UserRecord(win = 5, lose = 1, draw = 0, currentStreak = 2)
        fakeChallenges.challenges = listOf(
            completedChallenge(challengeId = 21L),
            completedChallenge(challengeId = 22L, outcome = ChallengeOutcome.DRAW),
        )

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as HomeUiState.Data

        assertTrue(state.isInProgressEmpty)
        assertTrue(state.inProgressChallenges.isEmpty())
        assertEquals(2, state.completedChallenges.size)
    }


    // 정렬 책임은 서버에 있다. 분할이 안정적이지 않으면 서버가 정한 순서가 화면에서 뒤집힌다.
    @Test
    fun `서버가 준 순서가 각 구획 안에서 보존된다`() = runTest {
        fakeRecord.record = UserRecord(win = 5, lose = 1, draw = 0, currentStreak = 2)
        fakeChallenges.challenges = listOf(
            completedChallenge(challengeId = 70L),
            activeChallenge(challengeId = 71L),
            completedChallenge(challengeId = 72L, outcome = ChallengeOutcome.LOSE),
            activeChallenge(challengeId = 73L),
            activeChallenge(challengeId = 74L),
        )

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        val state = viewModel.uiState.value as HomeUiState.Data

        assertEquals(listOf(71L, 73L, 74L), state.inProgressChallenges.map { it.challengeId })
        assertEquals(listOf(70L, 72L), state.completedChallenges.map { it.challengeId })
        // 원본은 손대지 않는다.
        assertEquals(
            listOf(70L, 71L, 72L, 73L, 74L),
            state.challenges.map { it.challengeId },
        )
    }

    private fun TestScope.dataWith(
        received: List<ReceivedChallenge> = emptyList(),
        waiting: List<WaitingChallenge>? = null,
        active: List<ActiveChallenge> = emptyList(),
    ): Pair<HomeViewModel, HomeUiState.Data> {
        fakeRecord.record = UserRecord.Empty
        fakeChallenges.challenges = active
        fakeChallengeRepo.challenges = received
        fakeChallengeRepo.waitingChallenges = waiting
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        return viewModel to (viewModel.uiState.value as HomeUiState.Data)
    }

    @Test
    fun `시작 대기가 있으면 섹션이 보이고 진행 중 건수에 섞이지 않는다`() = runTest {
        val (_, state) = dataWith(
            waiting = listOf(waitingChallenge(challengeId = 301L), waitingChallenge(challengeId = 302L)),
            active = listOf(activeChallenge(challengeId = 10L)),
        )

        assertTrue(state.isWaitingSectionVisible)
        assertEquals(listOf(301L, 302L), state.waitingChallenges.map { it.challengeId })
        assertEquals(listOf(10L), state.inProgressChallenges.map { it.challengeId })
    }

    @Test
    fun `시작 대기가 0건이면 섹션째 숨긴다`() = runTest {
        val (_, state) = dataWith(waiting = emptyList())

        assertFalse(state.isWaitingSectionVisible)
    }

    @Test
    fun `시작 대기 조회가 비어 끝나도 홈은 Data 로 전이하고 섹션은 숨는다`() = runTest {
        val (_, state) = dataWith(waiting = null)

        assertFalse(state.isWaitingSectionVisible)
    }

    @Test
    fun `대기 카드 제목 - 내가 보낸 1대1 은 vs 상대`() = runTest {
        val challenge = waitingChallenge(members = listOf(member("수아", ParticipantResponse.WAITING)))
        val (_, state) = dataWith(waiting = listOf(challenge))

        assertEquals("vs 수아", state.waitingTitleOf(challenge))
    }

    @Test
    fun `대기 카드 제목 - 내가 보낸 그룹은 첫 사람 외 나머지 수이고 거절자도 센다`() = runTest {
        val challenge = waitingChallenge(
            members = listOf(
                member("민수", ParticipantResponse.SIGNED),
                member("지연", ParticipantResponse.SIGNED),
                member("현우", ParticipantResponse.WAITING),
                member("소영", ParticipantResponse.REJECTED),
            ),
        )
        val (_, state) = dataWith(waiting = listOf(challenge))

        assertEquals("vs 민수 외 3명", state.waitingTitleOf(challenge))
    }

    @Test
    fun `대기 카드 제목 - 내가 수락한 그룹은 신청자의 도전장이고 인원은 붙이지 않는다`() = runTest {
        val challenge = waitingChallenge(
            sentByMe = false,
            members = listOf(
                member("지연", ParticipantResponse.SIGNED, isChallenger = true),
                member("현우", ParticipantResponse.WAITING),
            ),
        )
        val (_, state) = dataWith(waiting = listOf(challenge))

        assertEquals("지연의 도전장", state.waitingTitleOf(challenge))
    }

    @Test
    fun `대기 카드 요약 - 2명이면 상대 응답을 기다린다고 말한다`() = runTest {
        val challenge = waitingChallenge(members = listOf(member("수아", ParticipantResponse.WAITING)))
        val (_, state) = dataWith(waiting = listOf(challenge))

        assertEquals("수아의 응답을 기다리는 중", state.waitingSummaryOf(challenge))
    }

    @Test
    fun `대기 카드 요약 - 3명 이상은 나를 더한 서명 수이고 거절 수는 꼬리 표식으로 뺀다`() = runTest {
        val challenge = waitingChallenge(
            members = listOf(
                member("민수", ParticipantResponse.SIGNED),
                member("지연", ParticipantResponse.SIGNED),
                member("현우", ParticipantResponse.WAITING),
                member("소영", ParticipantResponse.REJECTED),
            ),
        )
        val (_, state) = dataWith(waiting = listOf(challenge))

        assertEquals("3/5명 서명", state.waitingSummaryOf(challenge))
        assertEquals("거절 1", state.waitingRejectedTagOf(challenge))
    }

    @Test
    fun `대기 카드 요약 - 거절자가 없으면 거절 표기를 생략한다`() = runTest {
        val challenge = waitingChallenge(
            sentByMe = false,
            members = listOf(
                member("지연", ParticipantResponse.SIGNED, isChallenger = true),
                member("현우", ParticipantResponse.WAITING),
            ),
        )
        val (_, state) = dataWith(waiting = listOf(challenge))

        assertEquals("2/3명 서명", state.waitingSummaryOf(challenge))
        assertNull(state.waitingRejectedTagOf(challenge))
    }

    // 신청자가 아닌데 canStartNow=true 인 조합은 서버가 주지 않는다. 앱이 sentByMe 로 다시 거르지 않는지 고정한다.
    @Test
    fun `지금 시작 안내는 서버 canStartNow 만 따른다`() = runTest {
        val sentAndStartable = waitingChallenge(challengeId = 1L, sentByMe = true, canStartNow = true)
        val sentNotStartable = waitingChallenge(challengeId = 2L, sentByMe = true, canStartNow = false)
        val acceptedStartable = waitingChallenge(challengeId = 3L, sentByMe = false, canStartNow = true)
        val (_, state) = dataWith(waiting = listOf(sentAndStartable, sentNotStartable, acceptedStartable))

        assertTrue(state.isStartNowHintVisible(sentAndStartable))
        assertFalse(state.isStartNowHintVisible(sentNotStartable))
        assertTrue(state.isStartNowHintVisible(acceptedStartable))
    }

    @Test
    fun `대기 카드 아바타 - 응답대로 점이 찍히고 거절자는 흐리다`() = runTest {
        val challenge = waitingChallenge(
            members = listOf(
                member("민수", ParticipantResponse.SIGNED),
                member("현우", ParticipantResponse.WAITING),
                member("소영", ParticipantResponse.REJECTED),
            ),
        )
        val (_, state) = dataWith(waiting = listOf(challenge))
        val avatars = state.avatarsOf(challenge)

        assertEquals(
            listOf(MemberAvatarDot.SUCCESS, MemberAvatarDot.WARNING, MemberAvatarDot.ERROR),
            avatars.map { it.dot },
        )
        assertEquals(listOf(false, false, true), avatars.map { it.dimmed })
    }

    @Test
    fun `받은 도전장 - 3명 이상이면 나 포함 인원 라벨이 붙고 1대1 은 없다`() = runTest {
        val group = receivedChallenge(challengeId = 1L, participantCount = 4)
        val oneOnOne = receivedChallenge(challengeId = 2L, participantCount = 2)
        val (_, state) = dataWith(received = listOf(group, oneOnOne))

        assertEquals("나 포함 4명", state.participantCountLabelOf(group))
        assertNull(state.participantCountLabelOf(oneOnOne))
    }

    @Test
    fun `받은 도전장 요약 - 다른 초대자가 2명까지면 대기자 이름으로 말한다`() = runTest {
        val challenge = receivedChallenge(
            participantCount = 4,
            members = listOf(member("지연", ParticipantResponse.WAITING), member("민수", ParticipantResponse.SIGNED)),
        )
        val (_, state) = dataWith(received = listOf(challenge))

        assertEquals("지연 응답 대기", state.responseSummaryOf(challenge))
    }

    @Test
    fun `받은 도전장 요약 - 다른 초대자가 3명 이상이면 대기자 수로 센다`() = runTest {
        val challenge = receivedChallenge(
            participantCount = 5,
            members = listOf(
                member("민수", ParticipantResponse.SIGNED),
                member("지연", ParticipantResponse.SIGNED),
                member("현우", ParticipantResponse.WAITING),
            ),
        )
        val (_, state) = dataWith(received = listOf(challenge))

        assertEquals("1명 응답 대기", state.responseSummaryOf(challenge))
    }

    @Test
    fun `받은 도전장 요약 - 대기자가 없으면 모두 수락했다고 말한다`() = runTest {
        val challenge = receivedChallenge(
            participantCount = 4,
            members = listOf(member("지연", ParticipantResponse.SIGNED), member("민수", ParticipantResponse.SIGNED)),
        )
        val (_, state) = dataWith(received = listOf(challenge))

        assertEquals("모두 수락했어요", state.responseSummaryOf(challenge))
    }

    @Test
    fun `받은 도전장 요약 - 1대1 은 응답 줄이 없다`() = runTest {
        val challenge = receivedChallenge()
        val (_, state) = dataWith(received = listOf(challenge))

        assertNull(state.responseSummaryOf(challenge))
    }

    @Test
    fun `그룹 거절도 1대1 과 같은 확인을 거친 뒤 요청한다`() = runTest {
        val challenge = receivedChallenge(
            challengeId = 80L,
            participantCount = 4,
            members = listOf(member("민수", ParticipantResponse.SIGNED), member("지연", ParticipantResponse.WAITING)),
        )
        val (viewModel, _) = dataWith(received = listOf(challenge))

        viewModel.requestReject(challenge)
        assertIs<HomeModalEffect.RejectConfirm>(viewModel.modalEffect.value)
        assertEquals(0, fakeChallengeRepo.rejectCallCount)

        viewModel.confirmReject(challenge)
        advanceUntilIdle()

        assertEquals(1, fakeChallengeRepo.rejectCallCount)
        assertEquals(80L, fakeChallengeRepo.lastRejectedId)
    }

    @Test
    fun `그룹 진행 중 카드 요약은 기권자를 뺀 사람 중 인증 수와 기권 수다`() = runTest {
        val (_, state) = dataWith(
            active = listOf(
                activeChallenge(
                    challengeId = 401L,
                    others = listOf(
                        other("민수", VerificationStatus.VERIFIED),
                        other("지연"),
                        other("현우", forfeited = true),
                        other("소영", VerificationStatus.VERIFIED),
                    ),
                ),
            ),
        )

        val cardInfo = ChallengeCardInfo(state.inProgressChallenges.single())

        assertTrue(cardInfo.showsOthersStack)
        assertEquals("외 3명", cardInfo.moreOthersText)
        assertEquals("3명 중 2명 인증", cardInfo.othersVerificationSummaryText)
        assertEquals("기권 1", cardInfo.othersForfeitedTagText)
    }
}

/** 거절 결과를 [result] 가 채워질 때까지 붙잡아 진행 중 상태를 본다. null 이면 성공, 아니면 그 문구로 실패. */
private class GatedRejectRepository(
    private val delegate: FakeChallengeRepository,
) : ChallengeRepository by delegate {

    val result = CompletableDeferred<String?>()

    override suspend fun rejectChallenge(
        challengeId: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        result.await().let { if (it == null) onSuccess() else onError(it) }
    }
}
