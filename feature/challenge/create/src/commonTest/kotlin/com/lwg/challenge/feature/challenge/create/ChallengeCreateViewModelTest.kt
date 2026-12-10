package com.lwg.challenge.feature.challenge.create

import app.cash.turbine.test
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.friend.Friend
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.domain.model.signature.SignaturePoint
import com.lwg.challenge.domain.model.signature.SignatureStroke
import com.lwg.challenge.domain.usecase.CreateChallengeUseCase
import com.lwg.challenge.feature.challenge.create.contract.BetType
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateModalEffect
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateUiEffect
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateUiState
import com.lwg.challenge.feature.challenge.create.contract.DeadlineOption
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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

    private fun ChallengeCreateViewModel.oath(): ChallengeCreateUiState.Oath =
        assertIs<ChallengeCreateUiState.Oath>(uiState.value)

    private fun ChallengeCreateViewModel.pickFriends(vararg friends: Friend) {
        friends.forEach { toggleFriend(it) }
        goToMissionInputStep()
    }

    private fun ChallengeCreateViewModel.fillMissionAndGoToOath(friends: List<Friend> = listOf(sampleFriend(9))) {
        pickFriends(*friends.toTypedArray())
        updateMyMission("오늘 운동 1시간 하기")
        updatePenalty("커피 사기")
        goToOathStep()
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
    fun `goToMissionInputStep 은 한 명 이상 골랐을 때만 미션 입력 단계로 넘어간다`() = runTest {
        fakeFriendsRepository.friends = listOf(sampleFriend(7))

        val viewModel = createViewModel()
        subscribeUiState(viewModel)

        viewModel.goToMissionInputStep()
        viewModel.friendPick()

        viewModel.toggleFriend(sampleFriend(7))
        viewModel.goToMissionInputStep()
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
        assertEquals("친구를 골라", none.ctaText)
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
    fun `미션이 공백뿐이면 맹세 단계로 넘어갈 수 없다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(7))

        viewModel.updateMyMission("   ")
        viewModel.updatePenalty("커피 사기")

        assertFalse(viewModel.missionInput().canProceedToOath)
    }

    @Test
    fun `내기를 입력하지 않으면 맹세 단계로 넘어갈 수 없다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(7))

        viewModel.updateMyMission("오늘 운동 1시간 하기")

        assertFalse(viewModel.missionInput().canProceedToOath)
    }

    @Test
    fun `미션과 내기가 모두 유효하면 맹세 단계로 넘어갈 수 있다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(7))

        viewModel.updateMyMission("오늘 운동 1시간 하기")
        viewModel.updatePenalty("커피 사기")

        assertTrue(viewModel.missionInput().canProceedToOath)
    }

    @Test
    fun `goToOathStep 은 미션과 내기가 유효할 때만 맹세 단계로 넘어간다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(7))

        viewModel.updateMyMission("오늘 운동 1시간 하기")
        viewModel.goToOathStep()
        viewModel.missionInput()

        viewModel.updatePenalty("커피 사기")
        viewModel.goToOathStep()
        assertEquals(listOf(7L), viewModel.oath().opponents.map { it.userId })
    }

    @Test
    fun `goToPreviousStep 은 맹세에서 미션 입력 그리고 상대 선택으로 한 단계씩 내려간다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.fillMissionAndGoToOath()
        viewModel.oath()

        viewModel.goToPreviousStep()
        val missionInput = viewModel.missionInput()
        assertEquals("오늘 운동 1시간 하기", missionInput.myMission)
        assertEquals("커피 사기", missionInput.penalty)

        viewModel.goToPreviousStep()
        viewModel.friendPick()

        // 첫 단계에서는 더 내려갈 곳이 없다 — 화면을 벗어나는 건 Route 의 popBackStack 책임이다.
        viewModel.goToPreviousStep()
        viewModel.friendPick()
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
        viewModel.goToMissionInputStep()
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
    fun `맹세 단계는 1명이면 대결 상대 행이고 규칙 행이 없다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.fillMissionAndGoToOath(listOf(sampleFriend(1, "민수")))

        val state = viewModel.oath()
        assertEquals("대결 상대", state.partyLabel)
        assertEquals("민수", state.partyText)
        assertEquals(null, state.rejectRuleLabel)
    }

    @Test
    fun `맹세 단계는 2명 이상이면 함께하는 사람을 고른 순서로 잇고 규칙 라벨을 보인다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(1, "민수"), sampleFriend(2, "지연"), sampleFriend(3, "현우"))
        viewModel.updateMyMission("오늘 운동 1시간 하기")
        viewModel.updatePenalty("커피 사기")
        viewModel.goToOathStep()

        val state = viewModel.oath()
        assertEquals("함께하는 사람", state.partyLabel)
        assertEquals("민수·지연·현우", state.partyText)
        assertEquals("남은 사람끼리 진행", state.rejectRuleLabel)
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
        viewModel.pickFriends(sampleFriend(7))

        val state = viewModel.missionInput()
        assertEquals(LocalDate(2026, 11, 16), state.challengeDate)
        assertEquals(DeadlineOption.TODAY, state.selectedDeadlineOption)
        assertEquals("11/16(월) 24:00", state.todayHintText)
        assertEquals("11/17(화) 24:00", state.tomorrowHintText)
    }

    @Test
    fun `빠른 선택으로 내일을 고르면 내일 카드가 선택된다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(7))

        viewModel.selectChallengeDate(viewModel.missionInput().tomorrow)

        val state = viewModel.missionInput()
        assertEquals(LocalDate(2026, 11, 17), state.challengeDate)
        assertEquals(DeadlineOption.TOMORROW, state.selectedDeadlineOption)
    }

    @Test
    fun `캘린더로 그 외 날짜를 고르면 날짜 선택 카드가 선택되고 그 날짜를 표시한다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(7))
        viewModel.openDeadlineCalendar()

        viewModel.selectChallengeDate(LocalDate(2026, 11, 26))

        val state = viewModel.missionInput()
        assertEquals(LocalDate(2026, 11, 26), state.challengeDate)
        assertEquals(DeadlineOption.CUSTOM, state.selectedDeadlineOption)
        assertEquals("11/26(목) 24:00", state.customHintText)
        assertEquals(ChallengeCreateModalEffect.Hidden, viewModel.modalEffect.value)
    }

    @Test
    fun `선택 가능 범위는 오늘부터 3개월 뒤까지이고 말일은 clamp 된다`() = runTest {
        currentNow = LocalDateTime(2026, 11, 30, 12, 0, 0)

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(7))

        val range = viewModel.missionInput().selectableDates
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
        viewModel.pickFriends(sampleFriend(9))
        viewModel.updateMyMission("오늘 운동 1시간 하기")
        viewModel.updatePenalty("커피 사기")
        viewModel.selectChallengeDate(LocalDate(2026, 11, 17))
        viewModel.goToOathStep()
        viewModel.updateSignature(sampleSignature())

        currentNow = LocalDateTime(2026, 11, 17, 0, 0, 1)
        viewModel.submit()
        viewModel.goToPreviousStep()

        val state = viewModel.missionInput()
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
        assertEquals(LocalDate(2026, 11, 17), viewModel.missionInput().challengeDate)
    }

    @Test
    fun `submit 성공 시 입력값 그대로 생성 요청하고 NavigateBack 을 발행한다`() = runTest {
        fakeFriendsRepository.friends = listOf(sampleFriend(9))

        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(9))
        viewModel.updateMyMission("오늘 운동 1시간 하기")
        viewModel.updatePenalty("커피 사기")
        viewModel.selectChallengeDate(LocalDate(2026, 12, 31))
        viewModel.goToOathStep()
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
    fun `내기 종류 기본값은 텍스트다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(1))

        assertEquals(BetType.TEXT, viewModel.missionInput().betType)
    }

    @Test
    fun `포인트 입력은 숫자만 남기고 앞자리 0 을 지우고 9자리까지 받는다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(1))
        viewModel.selectBetType(BetType.POINT)

        viewModel.updateBetPoint("0012,3a45 ")
        assertEquals("12345", viewModel.missionInput().betPointInput)

        viewModel.updateBetPoint("12345678901")
        assertEquals("123456789", viewModel.missionInput().betPointInput)
    }

    @Test
    fun `포인트 금액이 잔액 이하면 다음으로 넘어갈 수 있고 넘으면 막고 안내한다`() = runTest {
        fakeUserInfoRepository.points = 5_000
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(1))
        viewModel.updateMyMission("오늘 운동 1시간 하기")
        viewModel.selectBetType(BetType.POINT)

        viewModel.updateBetPoint("5000")
        assertTrue(viewModel.missionInput().canProceedToOath)
        assertFalse(viewModel.missionInput().isPointOverBalance)

        viewModel.updateBetPoint("5001")
        val over = viewModel.missionInput()
        assertFalse(over.canProceedToOath)
        assertTrue(over.isPointOverBalance)
        assertEquals("포인트가 부족해요. 내 포인트까지만 걸 수 있어요", over.pointHintText)

        viewModel.goToOathStep()
        assertIs<ChallengeCreateUiState.MissionInput>(viewModel.uiState.value)
    }

    @Test
    fun `포인트 금액이 비었거나 0 이면 안내 없이 비활성이다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(1))
        viewModel.updateMyMission("오늘 운동 1시간 하기")
        viewModel.selectBetType(BetType.POINT)

        assertFalse(viewModel.missionInput().canProceedToOath)
        viewModel.updateBetPoint("0")
        assertFalse(viewModel.missionInput().canProceedToOath)
        assertFalse(viewModel.missionInput().isPointOverBalance)
    }

    @Test
    fun `잔액 조회에 실패하면 잔액을 대시로 두고 금액이 1 이상이면 넘어간다`() = runTest {
        fakeUserInfoRepository.points = null
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(1))
        viewModel.updateMyMission("오늘 운동 1시간 하기")
        viewModel.selectBetType(BetType.POINT)
        viewModel.updateBetPoint("99999999")

        val state = viewModel.missionInput()
        assertEquals("—", state.myPointsText)
        assertTrue(state.canProceedToOath)
    }

    @Test
    fun `내기 종류를 바꿔도 반대쪽 입력을 기억하고 고른 쪽만 보낸다`() = runTest {
        val viewModel = createViewModel()
        subscribeUiState(viewModel)
        viewModel.pickFriends(sampleFriend(1))
        viewModel.updateMyMission("오늘 운동 1시간 하기")
        viewModel.updatePenalty("커피 사기")
        viewModel.selectBetType(BetType.POINT)
        viewModel.updateBetPoint("10000")
        viewModel.selectBetType(BetType.TEXT)
        assertEquals("커피 사기", viewModel.missionInput().penalty)
        viewModel.selectBetType(BetType.POINT)
        assertEquals("10000", viewModel.missionInput().betPointInput)

        viewModel.goToOathStep()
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
}
