package com.lwg.challenge.feature.challenge.create

import app.cash.turbine.test
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.friend.Friend
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.domain.model.signature.SignaturePoint
import com.lwg.challenge.domain.model.signature.SignatureStroke
import com.lwg.challenge.domain.model.challenge.BetEligibility
import com.lwg.challenge.domain.usecase.CheckBetEligibilityUseCase
import com.lwg.challenge.domain.usecase.CreateChallengeUseCase
import com.lwg.challenge.feature.challenge.create.contract.BetType
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateModalEffect
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateStep
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateUiEffect
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateUiState
import com.lwg.challenge.feature.challenge.create.contract.DeadlineOption
import com.lwg.challenge.ui.components.CtaNotice
import com.lwg.challenge.ui.components.CtaNoticeTone
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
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
class ChallengeCreateViewModelTest {

    private lateinit var fakeFriendsRepository: FakeFriendsRepository
    private lateinit var fakeChallengeRepository: FakeChallengeRepository
    private lateinit var fakeUserInfoRepository: FakeUserInfoRepository

    // 자정 경계를 재현하려고 테스트 도중 바꾼다
    private var currentNow = LocalDateTime(2026, 11, 16, 12, 0, 0)

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        fakeFriendsRepository = FakeFriendsRepository()
        fakeChallengeRepository = FakeChallengeRepository()
        fakeUserInfoRepository = FakeUserInfoRepository()
        currentNow = LocalDateTime(2026, 11, 16, 12, 0, 0)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(preselectedFriendId: Long? = null): ChallengeCreateViewModel =
        ChallengeCreateViewModel(
            preselectedFriendId = preselectedFriendId,
            friendsRepository = fakeFriendsRepository,
            userInfoRepository = fakeUserInfoRepository,
            createChallengeUseCase = CreateChallengeUseCase(fakeChallengeRepository),
            checkBetEligibilityUseCase = CheckBetEligibilityUseCase(fakeChallengeRepository),
            now = { currentNow },
        )

    // uiState 가 WhileSubscribed 이므로 구독자가 있어야 파이프라인이 시작된다.
    private fun TestScope.subscribeUiState(viewModel: ChallengeCreateViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
    }

    // 중간에 다른 단계가 스쳐 지나가는지 보려고 구독하면서 받은 상태를 모두 남긴다.
    private fun TestScope.recordUiStates(viewModel: ChallengeCreateViewModel): List<ChallengeCreateUiState> {
        val history = mutableListOf<ChallengeCreateUiState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { history += it }
        }
        return history
    }

    private fun ChallengeCreateViewModel.friendPick():ChallengeCreateUiState.FriendPick =
        assertIs<ChallengeCreateUiState.FriendPick>(uiState.value)

    private fun ChallengeCreateViewModel.missionInput(): ChallengeCreateUiState.MissionInput =
        assertIs<ChallengeCreateUiState.MissionInput>(uiState.value)

    private fun ChallengeCreateViewModel.betInput(): ChallengeCreateUiState.BetInput =
        assertIs<ChallengeCreateUiState.BetInput>(uiState.value)

    private fun ChallengeCreateViewModel.deadlineInput(): ChallengeCreateUiState.DeadlineInput =
        assertIs<ChallengeCreateUiState.DeadlineInput>(uiState.value)

    private fun ChallengeCreateViewModel.oath(): ChallengeCreateUiState.Oath =
        assertIs<ChallengeCreateUiState.Oath>(uiState.value)

    private fun ChallengeCreateViewModel.pickFriends(vararg friends: Friend) {
        friends.forEach { toggleFriend(it) }
        goToNextStep()
    }

    private fun ChallengeCreateViewModel.typeBetPoint(digits: String) {
        clearBetPoint()
        digits.forEach { appendBetPointDigit(it.digitToInt()) }
    }

    private fun ChallengeCreateViewModel.goToBetStep(friends: List<Friend> = listOf(sampleFriend(9))) {
        pickFriends(*friends.toTypedArray())
        updateMyMission("오늘 운동 1시간 하기")
        goToNextStep()
    }

    private fun ChallengeCreateViewModel.goToDeadlineStep(friends: List<Friend> = listOf(sampleFriend(9))) {
        goToBetStep(friends)
        selectBetType(BetType.TEXT)
        updatePenalty("커피 사기")
        goToNextStep()
    }

    private fun ChallengeCreateViewModel.fillMissionAndGoToOath(friends: List<Friend> = listOf(sampleFriend(9))) {
        goToDeadlineStep(friends)
        goToNextStep()
    }

    private fun ChallengeCreateViewModel.goToPointOathStep(friends: List<Friend>, betPoint: String = "10000") {
        goToBetStep(friends)
        typeBetPoint(betPoint)
        goToNextStep()
        goToNextStep()
        updateSignature(sampleSignature())
    }

    private fun ChallengeCreateViewModel.betIneligibleSheet(): ChallengeCreateModalEffect.BetIneligible =
        assertIs<ChallengeCreateModalEffect.BetIneligible>(modalEffect.value)

    private fun ineligibleFor(vararg userIds: Long): (Long, List<Long>) -> BetEligibility = { betPoint, ids ->
        BetEligibility(betPoint, ids.map { BetEligibility.Item(userId = it, canBet = it !in userIds) })
    }

    private fun sampleFriend(id: Long, nickname: String = "친구$id") = Friend(
        userId = id,
        nickname = nickname,
        profileImageUrl = null,
        since = LocalDateTime.parse("2026-01-01T00:00:00"),
    )

    private fun sampleSignature() = Signature(
        strokes = listOf(
            SignatureStroke(listOf(SignaturePoint(10, 20), SignaturePoint(30, 40))),
        ),
    )

    @Test
    fun `init 시 친구 목록을 1회 조회하고 상대 선택 단계로 진입한다`() = runTest {
        fakeFriendsRepository.friends = listOf(sampleFriend(1), sampleFriend(2))

        val viewModel = createViewModel()
        subscribeUiState(viewModel)

        assertEquals(1, fakeFriendsRepository.callCount)
        val state = viewModel.friendPick()
        assertEquals(listOf(1L, 2L), state.friends.map { it.userId })
    }

    @Test
    fun `친구가 0명이면 빈 상태이고 로드 실패는 아니다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)

        val state = viewModel.friendPick()
        assertTrue(state.isFriendsEmpty)
        assertFalse(state.loadFailed)
    }

    @Test
    fun `친구 목록 로드 실패 시 Loading 에 갇히지 않고 loadFailed 와 함께 Data 로 전이한다`() = runTest {
        fakeFriendsRepository.error = "네트워크 오류가 발생하였습니다."

        val viewModel = createViewModel()

        viewModel.uiEffect.test {
            subscribeUiState(viewModel)

            val effect = awaitItem()
            assertIs<ChallengeCreateUiEffect.ShowMessage>(effect)
            assertEquals("네트워크 오류가 발생하였습니다.", effect.message)
            cancelAndIgnoreRemainingEvents()
        }

        val state = viewModel.friendPick()
        assertTrue(state.loadFailed)
        assertFalse(state.isFriendsEmpty)
    }

    @Test
    fun `retryLoadFriends 는 목록을 재조회하고 loadFailed 를 되돌린다`() = runTest {
        fakeFriendsRepository.error = "네트워크 오류가 발생하였습니다."

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        assertTrue(viewModel.friendPick().loadFailed)

        fakeFriendsRepository.error = null
        fakeFriendsRepository.friends = listOf(sampleFriend(1))
        viewModel.retryLoadFriends()

        assertEquals(2, fakeFriendsRepository.callCount)
        val state = viewModel.friendPick()
        assertFalse(state.loadFailed)
        assertEquals(listOf(1L), state.friends.map { it.userId })
    }

    @Test
    fun `toggleFriend 는 담기만 하고 단계를 넘기지 않는다`() = runTest {
        fakeFriendsRepository.friends = listOf(sampleFriend(7))

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.toggleFriend(sampleFriend(7))

        assertEquals(listOf(7L), viewModel.friendPick().selectedFriendIds)
    }

    @Test
    fun `친구 선택은 한 명 이상 골랐을 때만 미션 단계로 넘어간다`() = runTest {
        fakeFriendsRepository.friends = listOf(sampleFriend(7))

        val viewModel = createViewModel()
        subscribeUiState(viewModel)

        viewModel.goToNextStep()
        viewModel.friendPick()

        viewModel.toggleFriend(sampleFriend(7))
        viewModel.goToNextStep()
        viewModel.missionInput()
    }

    @Test
    fun `여러 명을 고르면 고른 순서를 보존하고 다시 누르면 뺀다`() = runTest {
        fakeFriendsRepository.friends = listOf(sampleFriend(1), sampleFriend(2), sampleFriend(3))

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.toggleFriend(sampleFriend(3))
        viewModel.toggleFriend(sampleFriend(1))
        viewModel.toggleFriend(sampleFriend(2))
        assertEquals(listOf(3L, 1L, 2L), viewModel.friendPick().selectedFriendIds)

        viewModel.toggleFriend(sampleFriend(1))
        assertEquals(listOf(3L, 2L), viewModel.friendPick().selectedFriendIds)
    }

    @Test
    fun `4명이 차면 5번째 선택은 무시하고 고른 행은 뺄 수 있다`() = runTest {
        val friends = (1L..5L).map { sampleFriend(it) }
        fakeFriendsRepository.friends = friends

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        friends.take(4).forEach { viewModel.toggleFriend(it) }

        val full = viewModel.friendPick()
        assertTrue(full.isMaxReached)
        assertFalse(full.isSelectable(friends[4]))
        assertTrue(full.isSelectable(friends[0]))

        viewModel.toggleFriend(friends[4])
        assertEquals(listOf(1L, 2L, 3L, 4L), viewModel.friendPick().selectedFriendIds)

        viewModel.toggleFriend(friends[1])
        val afterRemove = viewModel.friendPick()
        assertEquals(listOf(1L, 3L, 4L), afterRemove.selectedFriendIds)
        assertFalse(afterRemove.isMaxReached)
        assertTrue(afterRemove.isSelectable(friends[4]))
    }

    @Test
    fun `CTA 는 0명이면 비활성 1명이면 닉네임 2명 이상이면 인원수로 바뀐다`() = runTest {
        fakeFriendsRepository.friends = listOf(sampleFriend(1, "민수"), sampleFriend(2, "지연"), sampleFriend(3, "현우"))

        val viewModel = createViewModel()
        subscribeUiState(viewModel)

        val none = viewModel.friendPick()
        assertEquals("친구를 골라 주세요", none.ctaText)
        assertFalse(none.canProceed)

        viewModel.toggleFriend(sampleFriend(2, "지연"))
        val one = viewModel.friendPick()
        assertEquals("지연에게 걸기", one.ctaText)
        assertTrue(one.canProceed)

        viewModel.toggleFriend(sampleFriend(1, "민수"))
        viewModel.toggleFriend(sampleFriend(3, "현우"))
        val three = viewModel.friendPick()
        assertEquals("3명에게 걸기", three.ctaText)
        assertTrue(three.canProceed)
    }

    @Test
    fun `goToPreviousStep 은 상대 선택 단계로 돌아가되 선택값을 유지한다`() = runTest {
        fakeFriendsRepository.friends = listOf(sampleFriend(7))

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(7))
        viewModel.goToPreviousStep()

        assertEquals(listOf(7L), viewModel.friendPick().selectedFriendIds)
    }

    @Test
    fun `미션이 공백뿐이면 내기 단계로 넘어갈 수 없다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(7))

        viewModel.updateMyMission("   ")
        assertFalse(viewModel.missionInput().canProceed)

        viewModel.goToNextStep()
        viewModel.missionInput()
    }

    @Test
    fun `미션 단계 버튼은 미션만 본다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(7))

        viewModel.updateMyMission("오늘 운동 1시간 하기")

        assertTrue(viewModel.missionInput().canProceed)
        viewModel.goToNextStep()
        viewModel.betInput()
    }

    @Test
    fun `내기를 입력하지 않으면 마감 단계로 넘어갈 수 없다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep()

        assertFalse(viewModel.betInput().canProceed)
        viewModel.goToNextStep()
        viewModel.betInput()

        viewModel.selectBetType(BetType.TEXT)
        viewModel.updatePenalty("커피 사기")
        assertTrue(viewModel.betInput().canProceed)
        viewModel.goToNextStep()
        viewModel.deadlineInput()
    }

    @Test
    fun `마감 단계는 기본 마감이 이미 골라져 있어 바로 맹세로 넘어간다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToDeadlineStep(listOf(sampleFriend(7)))

        assertTrue(viewModel.deadlineInput().canProceed)
        viewModel.goToNextStep()
        assertEquals(listOf(7L), viewModel.oath().opponents.map { it.userId })
    }

    @Test
    fun `진행 단계는 친구 미션 내기 마감 맹세 순서다`() = runTest {
        val viewModel = createViewModel()
        val history = recordUiStates(viewModel)
        viewModel.fillMissionAndGoToOath()

        assertEquals(
            listOf(
                ChallengeCreateStep.FRIEND_PICK,
                ChallengeCreateStep.MISSION,
                ChallengeCreateStep.BET,
                ChallengeCreateStep.DEADLINE,
                ChallengeCreateStep.OATH,
            ),
            history.filterNot { it is ChallengeCreateUiState.Loading }.map { it.step }.distinct(),
        )
    }

    @Test
    fun `goToPreviousStep 은 맹세에서 친구 선택까지 한 단계씩 내려가고 입력값을 그대로 둔다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToDeadlineStep()
        viewModel.selectChallengeDate(viewModel.deadlineInput().tomorrow)
        viewModel.goToNextStep()
        viewModel.oath()

        viewModel.goToPreviousStep()
        assertEquals(DeadlineOption.TOMORROW, viewModel.deadlineInput().selectedDeadlineOption)

        viewModel.goToPreviousStep()
        assertEquals("커피 사기", viewModel.betInput().penalty)

        viewModel.goToPreviousStep()
        assertEquals("오늘 운동 1시간 하기", viewModel.missionInput().myMission)

        viewModel.goToPreviousStep()
        assertEquals(listOf(9L), viewModel.friendPick().selectedFriendIds)

        // 첫 단계에서는 더 내려갈 곳이 없다 — 화면을 벗어나는 건 Route 의 popBackStack 책임이다.
        viewModel.goToPreviousStep()
        viewModel.friendPick()
    }

    @Test
    fun `뒤로 갔다가 다시 앞으로 오면 내기 종류와 양쪽 입력이 그대로다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep()
        viewModel.updatePenalty("커피 사기")
        viewModel.selectBetType(BetType.POINT)
        viewModel.typeBetPoint("10000")

        viewModel.goToPreviousStep()
        viewModel.goToPreviousStep()
        viewModel.goToNextStep()
        viewModel.goToNextStep()

        val bet = viewModel.betInput()
        assertEquals(BetType.POINT, bet.betType)
        assertEquals("10000", bet.betPointInput)
        assertEquals("커피 사기", bet.penalty)
    }

    @Test
    fun `친구 미리 선택 진입은 친구 선택 단계에서 그 친구가 골라진 채 시작한다`() = runTest {
        fakeFriendsRepository.friends = listOf(sampleFriend(1), sampleFriend(7, "민수"))

        val viewModel = createViewModel(preselectedFriendId = 7)
        val history = recordUiStates(viewModel)

        assertTrue(history.none { it is ChallengeCreateUiState.MissionInput })
        // 대조 전 빈 선택이 스쳐 지나가면 CTA 가 비활성으로 깜빡인다
        assertTrue(history.filterIsInstance<ChallengeCreateUiState.FriendPick>().all { it.selectedFriendIds == listOf(7L) })
        val state = viewModel.friendPick()
        assertEquals(listOf(7L), state.selectedFriendIds)
        assertEquals("민수에게 걸기", state.ctaText)
        assertTrue(state.canProceed)
    }

    @Test
    fun `미리 고른 친구도 눌러서 빼고 다른 친구를 더 고를 수 있다`() = runTest {
        fakeFriendsRepository.friends = listOf(sampleFriend(1), sampleFriend(7))

        val viewModel = createViewModel(preselectedFriendId = 7)
        subscribeUiState(viewModel)

        viewModel.toggleFriend(sampleFriend(1))
        assertEquals(listOf(7L, 1L), viewModel.friendPick().selectedFriendIds)

        viewModel.toggleFriend(sampleFriend(7))
        assertEquals(listOf(1L), viewModel.friendPick().selectedFriendIds)
    }

    @Test
    fun `친구 미리 선택 진입이어도 미션 입력에서 뒤로 가면 친구 선택으로 돌아간다`() = runTest {
        fakeFriendsRepository.friends = listOf(sampleFriend(7))

        val viewModel = createViewModel(preselectedFriendId = 7)
        subscribeUiState(viewModel)
        viewModel.goToNextStep()
        viewModel.missionInput()

        viewModel.goToPreviousStep()

        assertEquals(listOf(7L), viewModel.friendPick().selectedFriendIds)
    }

    @Test
    fun `미리 고를 친구가 목록에 없으면 선택 없이 친구 선택 단계로 시작한다`() = runTest {
        fakeFriendsRepository.friends = listOf(sampleFriend(1))

        val viewModel = createViewModel(preselectedFriendId = 99)
        subscribeUiState(viewModel)

        val state = viewModel.friendPick()
        assertEquals(emptyList<Long>(), state.selectedFriendIds)
        assertEquals(listOf(1L), state.friends.map { it.userId })
    }

    @Test
    fun `미리 선택 없는 진입은 친구 로드 후 첫 상태가 빈 선택의 친구 선택이다`() = runTest {
        fakeFriendsRepository.friends = listOf(sampleFriend(7))

        val viewModel = createViewModel(preselectedFriendId = null)
        val history = recordUiStates(viewModel)

        assertTrue(history.none { it is ChallengeCreateUiState.MissionInput })
        assertEquals(emptyList<Long>(), viewModel.friendPick().selectedFriendIds)
    }

    @Test
    fun `맹세 단계는 1명이면 대결 상대 행이고 1대1 규칙을 보인다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.fillMissionAndGoToOath(listOf(sampleFriend(1, "민수")))

        val state = viewModel.oath()
        assertEquals("대결 상대", state.partyLabel)
        assertEquals("민수", state.partyText)
        assertFalse(state.isGroup)
    }

    @Test
    fun `맹세 단계는 2명 이상이면 함께하는 사람을 고른 순서로 잇고 그룹 규칙을 보인다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.fillMissionAndGoToOath(listOf(sampleFriend(1, "민수"), sampleFriend(2, "지연"), sampleFriend(3, "현우")))

        val state = viewModel.oath()
        assertEquals("함께하는 사람", state.partyLabel)
        assertEquals("민수·지연·현우", state.partyText)
        assertTrue(state.isGroup)
    }

    @Test
    fun `서명이 비어 있으면 제출할 수 없고 획을 하나 그으면 제출할 수 있다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.fillMissionAndGoToOath()

        assertFalse(viewModel.oath().canSubmit)

        viewModel.updateSignature(sampleSignature())

        assertTrue(viewModel.oath().canSubmit)
    }

    @Test
    fun `clearSignature 후에는 제출할 수 없다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.fillMissionAndGoToOath()
        viewModel.updateSignature(sampleSignature())
        assertTrue(viewModel.oath().canSubmit)

        viewModel.clearSignature()

        val state = viewModel.oath()
        assertTrue(state.signature.isEmpty)
        assertFalse(state.canSubmit)
    }

    @Test
    fun `서명이 비어 있으면 submit 해도 생성 요청이 나가지 않는다`() = runTest {
        fakeFriendsRepository.friends = listOf(sampleFriend(9))

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.fillMissionAndGoToOath()

        viewModel.submit()

        assertTrue(fakeChallengeRepository.createCalls.isEmpty())
        assertFalse(viewModel.oath().isSubmitting)
    }

    @Test
    fun `updateMyMission 은 100자를 넘는 입력을 잘라낸다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(7))

        viewModel.updateMyMission("가".repeat(101))

        assertEquals(100, viewModel.missionInput().myMission.length)
    }

    @Test
    fun `마감 기본값은 오늘이고 오늘 카드가 선택된다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToDeadlineStep(listOf(sampleFriend(7)))

        val state = viewModel.deadlineInput()
        assertEquals(LocalDate(2026, 11, 16), state.challengeDate)
        assertEquals(DeadlineOption.TODAY, state.selectedDeadlineOption)
        assertEquals("11/16(월) 24:00", state.deadlineText)
    }

    @Test
    fun `빠른 선택으로 내일을 고르면 내일 카드가 선택된다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToDeadlineStep(listOf(sampleFriend(7)))

        viewModel.selectChallengeDate(viewModel.deadlineInput().tomorrow)

        val state = viewModel.deadlineInput()
        assertEquals(LocalDate(2026, 11, 17), state.challengeDate)
        assertEquals(DeadlineOption.TOMORROW, state.selectedDeadlineOption)
    }

    @Test
    fun `캘린더로 그 외 날짜를 고르면 날짜 선택 카드가 선택되고 그 날짜를 표시한다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToDeadlineStep(listOf(sampleFriend(7)))
        viewModel.openDeadlineCalendar()

        viewModel.selectChallengeDate(LocalDate(2026, 11, 26))

        val state = viewModel.deadlineInput()
        assertEquals(LocalDate(2026, 11, 26), state.challengeDate)
        assertEquals(DeadlineOption.CUSTOM, state.selectedDeadlineOption)
        assertEquals("11/26(목) 24:00", state.deadlineText)
        assertEquals(ChallengeCreateModalEffect.Hidden, viewModel.modalEffect.value)
    }

    @Test
    fun `선택 가능 범위는 오늘부터 3개월 뒤까지이고 말일은 clamp 된다`() = runTest {
        currentNow = LocalDateTime(2026, 11, 30, 12, 0, 0)

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToDeadlineStep(listOf(sampleFriend(7)))

        val range = viewModel.deadlineInput().selectableDates
        assertEquals(LocalDate(2026, 11, 30), range.start)
        assertEquals(LocalDate(2027, 2, 28), range.endInclusive)
    }

    @Test
    fun `자정이 지나 submit 해도 화면에 보여준 날짜를 그대로 보낸다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.fillMissionAndGoToOath()
        viewModel.updateSignature(sampleSignature())

        currentNow = LocalDateTime(2026, 11, 17, 0, 0, 1)
        viewModel.submit()

        assertEquals(LocalDate(2026, 11, 16), fakeChallengeRepository.createCalls.single().challengeDate)
    }

    @Test
    fun `submit 실패 시 오늘 기준을 다시 잡아 내일로 골랐던 날짜는 오늘 카드로 강조된다`() = runTest {
        fakeChallengeRepository.createError = "이미 같은 날짜에 챌린지가 있어요"

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToDeadlineStep(listOf(sampleFriend(9)))
        viewModel.selectChallengeDate(LocalDate(2026, 11, 17))
        viewModel.goToNextStep()
        viewModel.updateSignature(sampleSignature())

        currentNow = LocalDateTime(2026, 11, 17, 0, 0, 1)
        viewModel.submit()
        viewModel.goToPreviousStep()

        val state = viewModel.deadlineInput()
        assertEquals(LocalDate(2026, 11, 17), state.today)
        assertEquals(LocalDate(2026, 11, 17), state.challengeDate)
        assertEquals(DeadlineOption.TODAY, state.selectedDeadlineOption)
    }

    @Test
    fun `submit 실패 시 선택한 날짜가 새 범위 밖이면 새 오늘로 되돌린다`() = runTest {
        fakeChallengeRepository.createError = "오늘부터 3개월 안의 날짜를 골라주세요"

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.fillMissionAndGoToOath()
        viewModel.updateSignature(sampleSignature())

        currentNow = LocalDateTime(2026, 11, 17, 0, 0, 1)
        viewModel.submit()

        assertEquals(LocalDate(2026, 11, 16), fakeChallengeRepository.createCalls.single().challengeDate)
        viewModel.goToPreviousStep()
        assertEquals(LocalDate(2026, 11, 17), viewModel.deadlineInput().challengeDate)
    }

    @Test
    fun `submit 성공 시 입력값 그대로 생성 요청하고 NavigateBack 을 발행한다`() = runTest {
        fakeFriendsRepository.friends = listOf(sampleFriend(9))

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToDeadlineStep(listOf(sampleFriend(9)))
        viewModel.selectChallengeDate(LocalDate(2026, 12, 31))
        viewModel.goToNextStep()
        viewModel.updateSignature(sampleSignature())
        assertEquals("12/31 24:00", viewModel.oath().deadlineText)

        viewModel.uiEffect.test {
            viewModel.submit()
            assertEquals(ChallengeCreateUiEffect.NavigateBack, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(1, fakeChallengeRepository.createCalls.size)
        val input = fakeChallengeRepository.createCalls.first()
        assertEquals(listOf(9L), input.opponentIds)
        assertEquals("오늘 운동 1시간 하기", input.myMission)
        assertEquals(Bet.Text("커피 사기"), input.bet)
        assertEquals(LocalDate(2026, 12, 31), input.challengeDate)
        assertEquals(sampleSignature(), input.signature)
    }

    @Test
    fun `submit 실패 시 메시지를 노출하고 제출 상태와 입력값을 되돌린다`() = runTest {
        fakeFriendsRepository.friends = listOf(sampleFriend(9))
        fakeChallengeRepository.createError = "친구가 아닌 사용자입니다."

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.fillMissionAndGoToOath()
        viewModel.updateSignature(sampleSignature())

        viewModel.uiEffect.test {
            viewModel.submit()
            val effect = awaitItem()
            assertIs<ChallengeCreateUiEffect.ShowMessage>(effect)
            assertEquals("친구가 아닌 사용자입니다.", effect.message)
            cancelAndIgnoreRemainingEvents()
        }

        val state = viewModel.oath()
        assertFalse(state.isSubmitting)
        assertEquals("오늘 운동 1시간 하기", state.myMission)
        assertEquals(Bet.Text("커피 사기"), state.bet)
    }

    @Test
    fun `제출 중에는 뒤로가기로 이전 단계로 돌아가지 않는다`() = runTest {
        fakeChallengeRepository.createGate = CompletableDeferred()

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.fillMissionAndGoToOath()
        viewModel.updateSignature(sampleSignature())
        viewModel.submit()
        assertTrue(viewModel.oath().isSubmitting)

        viewModel.goToPreviousStep()

        assertTrue(viewModel.oath().isSubmitting)
        fakeChallengeRepository.createGate?.complete(Unit)
    }

    @Test
    fun `submit 을 연속 호출해도 생성 요청은 1회만 나간다`() = runTest {
        fakeFriendsRepository.friends = listOf(sampleFriend(9))

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.fillMissionAndGoToOath()
        viewModel.updateSignature(sampleSignature())

        viewModel.submit()
        viewModel.submit()

        assertEquals(1, fakeChallengeRepository.createCalls.size)
    }

    @Test
    fun `submit 은 고른 순서대로 opponentIds 를 보낸다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.fillMissionAndGoToOath(listOf(sampleFriend(3), sampleFriend(1), sampleFriend(2)))
        viewModel.updateSignature(sampleSignature())

        viewModel.submit()

        assertEquals(listOf(3L, 1L, 2L), fakeChallengeRepository.createCalls.single().opponentIds)
    }

    @Test
    fun `내기 종류 기본값은 포인트이고 금액이 비어 있어 바로 넘어갈 수 없다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))

        val bet = viewModel.betInput()
        assertEquals(BetType.POINT, bet.betType)
        assertEquals("", bet.betPointInput)
        assertFalse(bet.canProceed)
    }

    @Test
    fun `토글 순서는 포인트 걸기 다음 직접 적기다`() {
        assertEquals(listOf(BetType.POINT, BetType.TEXT), BetType.entries)
    }

    @Test
    fun `잔액과 같은 금액은 받고 넘는 키 입력은 거절하고 피드백 상태를 켠다`() = runTest {
        fakeUserInfoRepository.points = 5_000
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))

        viewModel.typeBetPoint("5000")
        assertTrue(viewModel.betInput().canProceed)

        viewModel.appendBetPointDigit(1)

        val state = viewModel.betInput()
        assertEquals("5000", state.betPointInput)
        assertTrue(state.canProceed)
        assertTrue(state.isOverflowFeedback)
        assertTrue(state.overflowFeedbackKey > 0)
    }

    @Test
    fun `포인트 금액이 비었거나 0 이면 안내 없이 비활성이다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.selectBetType(BetType.POINT)

        assertFalse(viewModel.betInput().canProceed)
        viewModel.typeBetPoint("0")
        assertFalse(viewModel.betInput().canProceed)
    }

    @Test
    fun `잔액 조회에 실패하면 잔액을 대시로 두고 금액이 1 이상이면 넘어간다`() = runTest {
        fakeUserInfoRepository.points = null
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.selectBetType(BetType.POINT)
        viewModel.typeBetPoint("99999999")

        val state = viewModel.betInput()
        assertEquals("—", state.myPointsText)
        assertTrue(state.canProceed)
    }

    @Test
    fun `내기 종류를 바꿔도 반대쪽 입력을 기억하고 고른 쪽만 보낸다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.updatePenalty("커피 사기")
        viewModel.selectBetType(BetType.POINT)
        viewModel.typeBetPoint("10000")
        viewModel.selectBetType(BetType.TEXT)
        assertEquals("커피 사기", viewModel.betInput().penalty)
        viewModel.selectBetType(BetType.POINT)
        assertEquals("10000", viewModel.betInput().betPointInput)

        viewModel.goToNextStep()
        viewModel.goToNextStep()
        assertEquals("1인당 10,000 포인트", viewModel.oath().betText)
        viewModel.updateSignature(sampleSignature())
        viewModel.submit()

        assertEquals(Bet.Point(10_000), fakeChallengeRepository.createCalls.single().bet)
    }

    @Test
    fun `신청에 실패하면 잔액을 다시 조회한다`() = runTest {
        fakeChallengeRepository.createError = "포인트가 부족해요"
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.fillMissionAndGoToOath()
        viewModel.updateSignature(sampleSignature())
        val callsBeforeSubmit = fakeUserInfoRepository.getMyPointsCallCount

        viewModel.submit()

        assertEquals(callsBeforeSubmit + 1, fakeUserInfoRepository.getMyPointsCallCount)
    }

    @Test
    fun `키패드 숫자는 뒤에 붙고 지우기는 마지막 한 자리를 뺀다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.selectBetType(BetType.POINT)

        viewModel.appendBetPointDigit(0)
        assertEquals("", viewModel.betInput().betPointInput)
        listOf(1, 0, 0).forEach(viewModel::appendBetPointDigit)
        assertEquals("100", viewModel.betInput().betPointInput)

        viewModel.deleteBetPointDigit()
        assertEquals("10", viewModel.betInput().betPointInput)
        viewModel.deleteBetPointDigit()
        viewModel.deleteBetPointDigit()
        viewModel.deleteBetPointDigit()
        assertEquals("", viewModel.betInput().betPointInput)
    }

    @Test
    fun `키패드는 9자리를 넘겨 받지 않는다`() = runTest {
        // 자릿수 상한만 보려고 잔액 상한(S12)을 끈다
        fakeUserInfoRepository.points = null
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.selectBetType(BetType.POINT)

        repeat(10) { viewModel.appendBetPointDigit(9) }

        assertEquals("999999999", viewModel.betInput().betPointInput)
    }

    @Test
    fun `더하기 버튼은 지금 금액에 더하고 9자리 최대값에서 멈춘다`() = runTest {
        // 자릿수 상한만 보려고 잔액 상한(S12)을 끈다
        fakeUserInfoRepository.points = null
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.selectBetType(BetType.POINT)

        viewModel.addBetPoint(10_000)
        viewModel.addBetPoint(1_000)
        viewModel.addBetPoint(100)
        assertEquals("11100", viewModel.betInput().betPointInput)

        viewModel.typeBetPoint("999999990")
        viewModel.addBetPoint(100)
        assertEquals("999999999", viewModel.betInput().betPointInput)
    }

    @Test
    fun `초기화는 금액을 비운다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.selectBetType(BetType.POINT)
        viewModel.addBetPoint(10_000)

        viewModel.clearBetPoint()

        assertEquals("", viewModel.betInput().betPointInput)
        assertFalse(viewModel.betInput().canProceed)
    }

    @Test
    fun `잔액을 넘게 만드는 더하기는 금액을 바꾸지 않고 피드백 상태를 켠다`() = runTest {
        fakeUserInfoRepository.points = 15_000
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.addBetPoint(10_000)

        val keyBefore = viewModel.betInput().overflowFeedbackKey
        viewModel.addBetPoint(10_000)

        val state = viewModel.betInput()
        assertEquals("10000", state.betPointInput)
        assertTrue(state.isOverflowFeedback)
        assertTrue(state.overflowFeedbackKey > keyBefore)

        repeat(5) { viewModel.addBetPoint(1_000) }
        val exact = viewModel.betInput()
        assertEquals("15000", exact.betPointInput)
        assertTrue(exact.canProceed)
    }

    @Test
    fun `잔액 조회에 실패하면 더하기도 상한 없이 받는다`() = runTest {
        fakeUserInfoRepository.points = null
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))

        repeat(3) { viewModel.addBetPoint(10_000) }
        assertFalse(viewModel.betInput().isOverflowFeedback)
        assertEquals("30000", viewModel.betInput().betPointInput)
    }

    @Test
    fun `친구 상한에 닿으면 하단 바에 경고 안내가 붙는다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        (1L..3L).forEach { viewModel.toggleFriend(sampleFriend(it)) }
        assertEquals(emptyList<CtaNotice>(), viewModel.friendPick().notices)

        viewModel.toggleFriend(sampleFriend(4))

        assertEquals(
            listOf(CtaNotice("더 고를 수 없어요", CtaNoticeTone.WARNING)),
            viewModel.friendPick().notices,
        )
    }

    @Test
    fun `잔액은 내기 단계에 새로 들어올 때만 조회한다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(1))
        viewModel.updateMyMission("오늘 운동 1시간 하기")
        assertEquals(0, fakeUserInfoRepository.getMyPointsCallCount)

        viewModel.goToNextStep()
        assertEquals(1, fakeUserInfoRepository.getMyPointsCallCount)

        viewModel.goToNextStep()
        assertEquals(1, fakeUserInfoRepository.getMyPointsCallCount, "막힌 다음 누르기는 다시 조회하지 않는다")

        viewModel.typeBetPoint("1000")
        viewModel.goToNextStep()
        viewModel.goToPreviousStep()
        assertEquals(2, fakeUserInfoRepository.getMyPointsCallCount)
    }

    @Test
    fun `남는 포인트는 잔액에서 입력 금액을 뺀 값이고 음수가 되지 않는다`() = runTest {
        fakeUserInfoRepository.points = 15_000
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))

        assertEquals(15_000L, viewModel.betInput().remainingPoints)
        viewModel.addBetPoint(10_000)
        assertEquals(5_000L, viewModel.betInput().remainingPoints)
        viewModel.addBetPoint(10_000)
        assertEquals(5_000L, viewModel.betInput().remainingPoints, "넘는 입력은 거절돼 음수가 되지 않는다")
    }

    @Test
    fun `잔액 조회에 실패하면 남는 포인트는 null 이다`() = runTest {
        fakeUserInfoRepository.points = null
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.addBetPoint(1_000)

        assertNull(viewModel.betInput().remainingPoints)
    }

    @Test
    fun `초과 피드백 연달아 발생 시 key 가 계속 올라간다`() = runTest {
        fakeUserInfoRepository.points = 5_000
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))

        val key0 = viewModel.betInput().overflowFeedbackKey

        viewModel.addBetPoint(10_000)
        val key1 = viewModel.betInput().overflowFeedbackKey
        assertTrue(key1 > key0)

        viewModel.addBetPoint(10_000)
        val key2 = viewModel.betInput().overflowFeedbackKey
        assertTrue(key2 > key1)

        assertTrue(viewModel.betInput().isOverflowFeedback)
        assertEquals("", viewModel.betInput().betPointInput)
    }

    @Test
    fun `초과 피드백은 2초 후 꺼진다`() = runTest {
        fakeUserInfoRepository.points = 5_000
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))

        viewModel.addBetPoint(10_000)
        assertTrue(viewModel.betInput().isOverflowFeedback)

        advanceTimeBy(2_100)

        assertFalse(viewModel.betInput().isOverflowFeedback)
    }

    @Test
    fun `연속 초과 시 2초 타이머가 재시작된다`() = runTest {
        fakeUserInfoRepository.points = 5_000
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))

        viewModel.addBetPoint(10_000)
        advanceTimeBy(1_500)
        assertTrue(viewModel.betInput().isOverflowFeedback, "1.5초 뒤에도 아직 켜져 있다")

        viewModel.addBetPoint(10_000)
        advanceTimeBy(1_500)
        assertTrue(viewModel.betInput().isOverflowFeedback, "재시작 후 1.5초라 아직 켜져 있다")

        advanceTimeBy(600)
        assertFalse(viewModel.betInput().isOverflowFeedback, "재시작 후 2초가 지나 꺼졌다")
    }

    @Test
    fun `내기 단계에 다시 들어왔을 때 잔액이 기억한 금액보다 적으면 금액을 비우고 피드백을 낸다`() = runTest {
        fakeUserInfoRepository.points = 20_000
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.addBetPoint(10_000)
        viewModel.goToNextStep()
        viewModel.deadlineInput()

        fakeUserInfoRepository.points = 5_000
        viewModel.goToPreviousStep()

        val state = viewModel.betInput()
        assertEquals("", state.betPointInput)
        assertEquals(5_000L, state.remainingPoints)
        assertTrue(state.isOverflowFeedback)
    }

    @Test
    fun `내기 단계에 다시 들어왔을 때 잔액이 충분하면 금액을 그대로 둔다`() = runTest {
        fakeUserInfoRepository.points = 20_000
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.addBetPoint(10_000)
        viewModel.goToNextStep()

        viewModel.goToPreviousStep()

        assertEquals("10000", viewModel.betInput().betPointInput)
    }

    @Test
    fun `남는 포인트 표기는 잔액을 모르면 대시다`() = runTest {
        fakeUserInfoRepository.points = 15_000
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.addBetPoint(1_000)
        assertEquals("14,000", viewModel.betInput().remainingPointsText)

        fakeUserInfoRepository.points = null
        val unknown = createViewModel()
        subscribeUiState(unknown)
        unknown.goToBetStep(listOf(sampleFriend(1)))
        assertEquals("—", unknown.betInput().remainingPointsText)
    }

    @Test
    fun `포인트 모드 제목은 얼마씩 걸까요이고 텍스트 모드 제목은 진 사람은 뭘 할까요다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))

        assertEquals("얼마씩 걸까요? 😈", viewModel.betInput().title)

        viewModel.selectBetType(BetType.TEXT)
        assertEquals("진 사람은 뭘 할까요? 😈", viewModel.betInput().title)
    }

    @Test
    fun `계약서 단계 하단 안내는 포인트 내기일 때만 나온다`() = runTest {
        fakeUserInfoRepository.points = 100_000
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.typeBetPoint("10000")
        viewModel.goToNextStep()
        viewModel.goToNextStep()

        val oath = viewModel.oath()
        assertEquals(listOf("내 포인트 100,000", "신청하면 10,000 포인트가 바로 빠져요"), oath.notices.map { it.text })
        assertTrue(oath.notices.all { it.tone == CtaNoticeTone.SECONDARY })
    }

    @Test
    fun `계약서 안내는 직접 적기면 비어 있다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.fillMissionAndGoToOath()

        assertTrue(viewModel.oath().notices.isEmpty())
    }

    @Test
    fun `계약서 안내에서 잔액 조회 실패면 내 포인트 줄이 빠진다`() = runTest {
        fakeUserInfoRepository.points = null
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.typeBetPoint("5000")
        viewModel.goToNextStep()
        viewModel.goToNextStep()

        val notice = viewModel.oath().notices.single()
        assertEquals("신청하면 5,000 포인트가 바로 빠져요", notice.text)
    }

    @Test
    fun `건 비율 막대는 잔액 대비 금액의 비율이다`() = runTest {
        fakeUserInfoRepository.points = 10_000
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))

        assertEquals(0f, viewModel.betInput().barRatio)

        viewModel.addBetPoint(1_000)
        assertEquals(0.1f, viewModel.betInput().barRatio)

        viewModel.typeBetPoint("10000")
        assertEquals(1f, viewModel.betInput().barRatio)
    }

    @Test
    fun `잔액 미확인이면 막대 비율은 0이다`() = runTest {
        fakeUserInfoRepository.points = null
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.addBetPoint(5_000)

        assertEquals(0f, viewModel.betInput().barRatio)
    }

    @Test
    fun `금액 단계 다음에서 고른 금액과 친구 순서대로 걸 수 있는지 조회한다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(3), sampleFriend(1)))
        viewModel.typeBetPoint("10000")

        viewModel.goToNextStep()

        assertEquals(listOf(10_000L to listOf(3L, 1L)), fakeChallengeRepository.betEligibilityCalls)
    }

    @Test
    fun `키패드 입력만으로는 조회하지 않는다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))

        viewModel.typeBetPoint("10000")
        viewModel.addBetPoint(5_000)

        assertTrue(fakeChallengeRepository.betEligibilityCalls.isEmpty())
    }

    @Test
    fun `전원 걸 수 있으면 마감 단계로 넘어간다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1), sampleFriend(2)))
        viewModel.typeBetPoint("10000")

        viewModel.goToNextStep()

        viewModel.deadlineInput()
        assertIs<ChallengeCreateModalEffect.Hidden>(viewModel.modalEffect.value)
    }

    @Test
    fun `1대1 상대가 걸 수 없으면 금액 바꾸기 하나뿐인 시트를 띄우고 금액 단계에 머문다`() = runTest {
        fakeChallengeRepository.betEligibility = ineligibleFor(1)
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1, "민수")))
        viewModel.typeBetPoint("10000")

        viewModel.goToNextStep()

        viewModel.betInput()
        val sheet = viewModel.betIneligibleSheet()
        assertFalse(sheet.isGroup)
        assertFalse(sheet.canExclude)
        assertEquals("민수님은 이 금액을 걸 수 없어요", sheet.title)
        assertEquals("금액을 낮추면 보낼 수 있어요", sheet.subtitle)
    }

    @Test
    fun `금액 바꾸기는 시트를 닫고 입력한 금액 그대로 금액 단계에 머문다`() = runTest {
        fakeChallengeRepository.betEligibility = ineligibleFor(1)
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.typeBetPoint("10000")
        viewModel.goToNextStep()

        viewModel.changeBetAmount()

        assertIs<ChallengeCreateModalEffect.Hidden>(viewModel.modalEffect.value)
        assertEquals("10000", viewModel.betInput().betPointInput)
    }

    @Test
    fun `그룹 시트는 걸 수 없는 친구를 먼저 보이고 뺄 인원수를 버튼에 쓴다`() = runTest {
        fakeChallengeRepository.betEligibility = ineligibleFor(2)
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1), sampleFriend(2), sampleFriend(3)))
        viewModel.typeBetPoint("10000")

        viewModel.goToNextStep()

        val sheet = viewModel.betIneligibleSheet()
        assertTrue(sheet.isGroup)
        assertEquals(listOf(2L, 1L, 3L), sheet.friends.map { it.userId })
        assertFalse(sheet.canBet(sampleFriend(2)))
        assertTrue(sheet.canBet(sampleFriend(1)))
        assertTrue(sheet.canExclude)
        assertEquals("1명 빼고 계속", sheet.excludeButtonText)
        assertEquals("이 금액을 걸 수 없는 친구가 있어요", sheet.title)
        viewModel.betInput()
    }

    @Test
    fun `그룹에서 빼고 계속하면 남은 친구로 다시 조회하고 마감 단계로 넘어간다`() = runTest {
        fakeChallengeRepository.betEligibility = ineligibleFor(2)
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1), sampleFriend(2), sampleFriend(3)))
        viewModel.typeBetPoint("10000")
        viewModel.goToNextStep()

        viewModel.excludeIneligibleFriends()

        assertEquals(10_000L to listOf(1L, 3L), fakeChallengeRepository.betEligibilityCalls.last())
        assertEquals(2, fakeChallengeRepository.betEligibilityCalls.size)
        viewModel.deadlineInput()
        viewModel.goToNextStep()
        assertEquals(listOf(1L, 3L), viewModel.oath().opponents.map { it.userId })
    }

    @Test
    fun `빼고 다시 조회했는데 또 걸 수 없는 친구가 있으면 시트를 다시 띄운다`() = runTest {
        fakeChallengeRepository.betEligibility = ineligibleFor(2)
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1), sampleFriend(2), sampleFriend(3)))
        viewModel.typeBetPoint("10000")
        viewModel.goToNextStep()
        fakeChallengeRepository.betEligibility = ineligibleFor(3)

        viewModel.excludeIneligibleFriends()

        viewModel.betInput()
        val sheet = viewModel.betIneligibleSheet()
        assertEquals(listOf(3L), sheet.ineligibleFriendIds)
        assertEquals(listOf(3L, 1L), sheet.friends.map { it.userId })
    }

    @Test
    fun `그룹 전원이 걸 수 없으면 빼고 계속을 두지 않는다`() = runTest {
        fakeChallengeRepository.betEligibility = ineligibleFor(1, 2)
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1), sampleFriend(2)))
        viewModel.typeBetPoint("10000")
        viewModel.goToNextStep()

        assertFalse(viewModel.betIneligibleSheet().canExclude)
        viewModel.excludeIneligibleFriends()
        assertEquals(1, fakeChallengeRepository.betEligibilityCalls.size)
        viewModel.betIneligibleSheet()
    }

    @Test
    fun `조회가 700 으로 실패하면 문구 없이 다음 단계로 넘어간다`() = runTest {
        fakeChallengeRepository.betEligibilityError = "친구에게만 챌린지를 걸 수 있어요"
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.typeBetPoint("10000")

        viewModel.uiEffect.test {
            viewModel.goToNextStep()
            expectNoEvents()
        }

        viewModel.deadlineInput()
        assertIs<ChallengeCreateModalEffect.Hidden>(viewModel.modalEffect.value)
    }

    @Test
    fun `조회가 네트워크 오류로 실패해도 문구 없이 다음 단계로 넘어간다`() = runTest {
        fakeChallengeRepository.betEligibilityError = "네트워크 오류가 발생하였습니다."
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.typeBetPoint("10000")

        viewModel.uiEffect.test {
            viewModel.goToNextStep()
            expectNoEvents()
        }

        viewModel.deadlineInput()
    }

    @Test
    fun `조회 중에는 다음 버튼이 로딩이고 다시 눌러도 조회는 한 번만 나간다`() = runTest {
        val gate = CompletableDeferred<Unit>()
        fakeChallengeRepository.betEligibilityGate = gate
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.typeBetPoint("10000")

        viewModel.goToNextStep()
        viewModel.goToNextStep()

        assertTrue(viewModel.betInput().isCheckingEligibility)
        assertFalse(viewModel.betInput().canProceed)
        assertEquals(1, fakeChallengeRepository.betEligibilityCalls.size)

        gate.complete(Unit)
        viewModel.deadlineInput()
    }

    @Test
    fun `조회 중 금액을 바꾸면 늦게 온 응답은 버리고 단계를 넘기지 않는다`() = runTest {
        val gate = CompletableDeferred<Unit>()
        fakeChallengeRepository.betEligibilityGate = gate
        fakeChallengeRepository.betEligibility = ineligibleFor(1)
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.typeBetPoint("10000")
        viewModel.goToNextStep()

        viewModel.appendBetPointDigit(0)
        gate.complete(Unit)

        val state = viewModel.betInput()
        assertEquals("100000", state.betPointInput)
        assertFalse(state.isCheckingEligibility)
        assertIs<ChallengeCreateModalEffect.Hidden>(viewModel.modalEffect.value)
    }

    @Test
    fun `응답 금액이 요청 금액과 다르면 버린다`() = runTest {
        fakeChallengeRepository.betEligibility = { betPoint, ids ->
            BetEligibility(betPoint + 1, ids.map { BetEligibility.Item(userId = it, canBet = false) })
        }
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.typeBetPoint("10000")

        viewModel.goToNextStep()

        assertFalse(viewModel.betInput().isCheckingEligibility)
        assertIs<ChallengeCreateModalEffect.Hidden>(viewModel.modalEffect.value)
    }

    @Test
    fun `조회 중 뒤로 가면 조회를 접고 다시 와도 로딩이 남지 않는다`() = runTest {
        fakeChallengeRepository.betEligibilityGate = CompletableDeferred()
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1)))
        viewModel.typeBetPoint("10000")
        viewModel.goToNextStep()

        viewModel.goToPreviousStep()
        viewModel.missionInput()
        fakeChallengeRepository.betEligibilityGate?.complete(Unit)
        viewModel.goToNextStep()

        assertFalse(viewModel.betInput().isCheckingEligibility)
    }

    @Test
    fun `금액 단계 조회가 실패했으면 제출 직전에 다시 조회한다`() = runTest {
        fakeChallengeRepository.betEligibilityError = "네트워크 오류가 발생하였습니다."
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToPointOathStep(listOf(sampleFriend(1)))
        fakeChallengeRepository.betEligibilityError = null

        viewModel.submit()

        assertEquals(2, fakeChallengeRepository.betEligibilityCalls.size)
        assertEquals(10_000L to listOf(1L), fakeChallengeRepository.betEligibilityCalls.last())
        assertEquals(1, fakeChallengeRepository.createCalls.size)
    }

    @Test
    fun `금액 단계에서 전원 걸 수 있다고 확인된 조합이면 제출 직전에 다시 묻지 않는다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToPointOathStep(listOf(sampleFriend(1)))

        viewModel.submit()

        assertEquals(1, fakeChallengeRepository.betEligibilityCalls.size)
        assertEquals(1, fakeChallengeRepository.createCalls.size)
    }

    @Test
    fun `제출 직전 조회에서 걸 수 없으면 신청하지 않고 금액 바꾸기로 금액 단계에 돌아간다`() = runTest {
        fakeChallengeRepository.betEligibilityError = "네트워크 오류가 발생하였습니다."
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToPointOathStep(listOf(sampleFriend(1)))
        fakeChallengeRepository.betEligibilityError = null
        fakeChallengeRepository.betEligibility = ineligibleFor(1)

        viewModel.submit()

        assertTrue(fakeChallengeRepository.createCalls.isEmpty())
        assertFalse(viewModel.oath().isBusy)
        viewModel.betIneligibleSheet()

        viewModel.changeBetAmount()

        assertEquals("10000", viewModel.betInput().betPointInput)
        assertIs<ChallengeCreateModalEffect.Hidden>(viewModel.modalEffect.value)
    }

    @Test
    fun `제출 직전 조회 중에는 제출할 수 없고 연속 호출해도 조회는 한 번이다`() = runTest {
        fakeChallengeRepository.betEligibilityError = "네트워크 오류가 발생하였습니다."
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToPointOathStep(listOf(sampleFriend(1)))
        fakeChallengeRepository.betEligibilityError = null
        val gate = CompletableDeferred<Unit>()
        fakeChallengeRepository.betEligibilityGate = gate

        viewModel.submit()
        viewModel.submit()

        assertTrue(viewModel.oath().isBusy)
        assertFalse(viewModel.oath().canSubmit)
        assertEquals(2, fakeChallengeRepository.betEligibilityCalls.size)
        gate.complete(Unit)
        assertEquals(1, fakeChallengeRepository.createCalls.size)
    }

    @Test
    fun `계약서 단계에서 빼고 계속하면 다시 조회하고 신청하지 않은 채 계약서에 머문다`() = runTest {
        fakeChallengeRepository.betEligibilityError = "네트워크 오류가 발생하였습니다."
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToPointOathStep(listOf(sampleFriend(1), sampleFriend(2)))
        fakeChallengeRepository.betEligibilityError = null
        fakeChallengeRepository.betEligibility = ineligibleFor(2)
        viewModel.submit()

        viewModel.excludeIneligibleFriends()

        assertEquals(10_000L to listOf(1L), fakeChallengeRepository.betEligibilityCalls.last())
        assertEquals(listOf(1L), viewModel.oath().opponents.map { it.userId })
        assertTrue(fakeChallengeRepository.createCalls.isEmpty())

        viewModel.submit()

        assertEquals(listOf(1L), fakeChallengeRepository.createCalls.single().opponentIds)
    }

    @Test
    fun `포인트 신청이 서버 700 으로 거부되면 서버 문구를 띄우고 다시 조회해 시트로 알린다`() = runTest {
        fakeChallengeRepository.createError = "지연님의 포인트가 부족해서 걸 수 없어요"
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToPointOathStep(listOf(sampleFriend(1, "지연")))
        fakeChallengeRepository.betEligibility = ineligibleFor(1)
        val pointCallsBeforeSubmit = fakeUserInfoRepository.getMyPointsCallCount

        viewModel.uiEffect.test {
            viewModel.submit()
            val effect = assertIs<ChallengeCreateUiEffect.ShowMessage>(awaitItem())
            assertEquals("지연님의 포인트가 부족해서 걸 수 없어요", effect.message)
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(2, fakeChallengeRepository.betEligibilityCalls.size)
        assertEquals(pointCallsBeforeSubmit + 1, fakeUserInfoRepository.getMyPointsCallCount)
        assertEquals("지연님은 이 금액을 걸 수 없어요", viewModel.betIneligibleSheet().title)
        assertFalse(viewModel.oath().isBusy)
    }

    @Test
    fun `직접 적기 내기는 다음과 제출 어디서도 조회하지 않는다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.fillMissionAndGoToOath(listOf(sampleFriend(1)))
        viewModel.updateSignature(sampleSignature())

        viewModel.submit()

        assertTrue(fakeChallengeRepository.betEligibilityCalls.isEmpty())
        assertEquals(1, fakeChallengeRepository.createCalls.size)
    }

    private fun ChallengeCreateViewModel.nonFriendPairsSheet(): ChallengeCreateModalEffect.NonFriendPairs =
        assertIs<ChallengeCreateModalEffect.NonFriendPairs>(modalEffect.value)

    private fun nonFriendPairs(
        vararg pairs: Pair<Long, Long>,
        ineligible: List<Long> = emptyList(),
    ): (Long, List<Long>) -> BetEligibility = { betPoint, ids ->
        BetEligibility(
            betPoint = betPoint,
            items = ids.map { BetEligibility.Item(userId = it, canBet = it !in ineligible) },
            nonFriendPairs = pairs.map { (a, b) -> BetEligibility.NonFriendPair(firstUserId = a, secondUserId = b) },
        )
    }

    @Test
    fun `서로 친구가 아닌 쌍이 있으면 쌍 시트를 띄우고 금액 단계에 머문다`() = runTest {
        fakeChallengeRepository.betEligibility = nonFriendPairs(2L to 3L)
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1), sampleFriend(2, "현우"), sampleFriend(3, "지연")))
        viewModel.typeBetPoint("10000")

        viewModel.goToNextStep()

        val pair = viewModel.nonFriendPairsSheet().pairs.single()
        assertEquals("현우" to "지연", pair.first.nickname to pair.second.nickname)
        viewModel.betInput()
    }

    @Test
    fun `서로 친구가 아닌 쌍이 없으면 쌍 시트 없이 마감 단계로 넘어간다`() = runTest {
        fakeChallengeRepository.betEligibility = nonFriendPairs()
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1), sampleFriend(2)))
        viewModel.typeBetPoint("10000")

        viewModel.goToNextStep()

        viewModel.deadlineInput()
        assertIs<ChallengeCreateModalEffect.Hidden>(viewModel.modalEffect.value)
    }

    @Test
    fun `쌍 시트는 포인트 부족 시트보다 먼저 뜬다`() = runTest {
        fakeChallengeRepository.betEligibility = nonFriendPairs(1L to 2L, ineligible = listOf(2L))
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1), sampleFriend(2)))
        viewModel.typeBetPoint("10000")

        viewModel.goToNextStep()

        viewModel.nonFriendPairsSheet()
    }

    @Test
    fun `쌍 시트는 서버가 준 초대 순서대로 쌍을 보인다`() = runTest {
        fakeChallengeRepository.betEligibility = nonFriendPairs(3L to 1L, 2L to 3L)
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(3), sampleFriend(1), sampleFriend(2)))
        viewModel.typeBetPoint("10000")

        viewModel.goToNextStep()

        val pairs = viewModel.nonFriendPairsSheet().pairs.map { it.first.userId to it.second.userId }
        assertEquals(listOf(3L to 1L, 2L to 3L), pairs)
    }

    @Test
    fun `직접 적기로 걸기는 시트를 닫고 내기 종류를 직접 적기로 바꿔 금액 단계에 머문다`() = runTest {
        fakeChallengeRepository.betEligibility = nonFriendPairs(1L to 2L)
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1), sampleFriend(2)))
        viewModel.typeBetPoint("10000")
        viewModel.goToNextStep()

        viewModel.switchToTextBet()

        assertIs<ChallengeCreateModalEffect.Hidden>(viewModel.modalEffect.value)
        assertEquals(BetType.TEXT, viewModel.betInput().betType)
    }

    @Test
    fun `계약서 단계에서 뜬 쌍 시트의 직접 적기로 걸기는 금액 단계로 돌려보내고 신청하지 않는다`() = runTest {
        fakeChallengeRepository.betEligibilityError = "네트워크 오류가 발생하였습니다."
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToPointOathStep(listOf(sampleFriend(1), sampleFriend(2)))
        fakeChallengeRepository.betEligibilityError = null
        fakeChallengeRepository.betEligibility = nonFriendPairs(1L to 2L)

        viewModel.submit()
        viewModel.nonFriendPairsSheet()
        viewModel.switchToTextBet()

        assertTrue(fakeChallengeRepository.createCalls.isEmpty())
        assertEquals(BetType.TEXT, viewModel.betInput().betType)
    }

    @Test
    fun `친구 다시 고르기는 시트를 닫고 고른 친구를 둔 채 친구 선택 단계로 간다`() = runTest {
        fakeChallengeRepository.betEligibility = nonFriendPairs(1L to 2L)
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1), sampleFriend(2)))
        viewModel.typeBetPoint("10000")
        viewModel.goToNextStep()

        viewModel.reselectFriends()

        assertIs<ChallengeCreateModalEffect.Hidden>(viewModel.modalEffect.value)
        assertEquals(listOf(1L, 2L), viewModel.friendPick().selectedFriendIds)
    }

    @Test
    fun `쌍 조회 중 금액을 바꾸면 늦게 온 쌍 응답은 버린다`() = runTest {
        fakeChallengeRepository.betEligibility = nonFriendPairs(1L to 2L)
        val gate = CompletableDeferred<Unit>()
        fakeChallengeRepository.betEligibilityGate = gate
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep(listOf(sampleFriend(1), sampleFriend(2)))
        viewModel.typeBetPoint("10000")
        viewModel.goToNextStep()

        viewModel.typeBetPoint("5000")
        gate.complete(Unit)

        assertIs<ChallengeCreateModalEffect.Hidden>(viewModel.modalEffect.value)
        viewModel.betInput()
    }

    @Test
    fun `잔액이 0 이면 포인트 걸기에서 부족 카드 상태이고 다음이 비활성이다`() = runTest {
        fakeUserInfoRepository.points = 0
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep()

        val state = viewModel.betInput()
        assertTrue(state.isPointBalanceExhausted)
        assertEquals("0", state.myPointsText)
        assertFalse(state.canProceed)
    }

    @Test
    fun `잔액이 음수면 부족 카드에 진짜 마이너스 기호로 잔액을 쓰고 다음이 비활성이다`() = runTest {
        fakeUserInfoRepository.points = -20_000
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep()

        viewModel.typeBetPoint("1000")

        val state = viewModel.betInput()
        assertTrue(state.isPointBalanceExhausted)
        assertEquals("\u221220,000", state.myPointsText)
        assertFalse(state.canProceed)
        viewModel.goToNextStep()
        viewModel.betInput()
    }

    @Test
    fun `잔액이 1 이상이면 부족 카드 없이 기존 키패드 상태다`() = runTest {
        fakeUserInfoRepository.points = 1
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep()

        assertFalse(viewModel.betInput().isPointBalanceExhausted)
    }

    @Test
    fun `잔액이 0 이하여도 직접 적기를 고르면 부족 카드가 아니다`() = runTest {
        fakeUserInfoRepository.points = -20_000
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.goToBetStep()

        viewModel.selectBetType(BetType.TEXT)

        assertFalse(viewModel.betInput().isPointBalanceExhausted)
    }
}
