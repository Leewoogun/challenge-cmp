package com.lwg.challenge.feature.challenge.oath

import app.cash.turbine.test
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeDetail
import com.lwg.challenge.domain.model.challenge.ChallengeParticipant
import com.lwg.challenge.domain.model.challenge.Contract
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.domain.model.signature.SignaturePoint
import com.lwg.challenge.domain.model.signature.SignatureStroke
import com.lwg.challenge.feature.challenge.oath.contract.OathModalEffect
import com.lwg.challenge.feature.challenge.oath.contract.OathUiEffect
import com.lwg.challenge.feature.challenge.oath.contract.OathUiState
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val CHALLENGE_ID = 42L

@OptIn(ExperimentalCoroutinesApi::class)
class OathViewModelTest {

    private lateinit var fakeChallengeRepository: FakeChallengeRepository
    private lateinit var fakeUserInfoRepository: FakeUserInfoRepository

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        fakeChallengeRepository = FakeChallengeRepository()
        fakeChallengeRepository.detail = sampleDetail()
        fakeUserInfoRepository = FakeUserInfoRepository()
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.createViewModel(): OathViewModel =
        OathViewModel(
            challengeId = CHALLENGE_ID,
            challengeRepository = fakeChallengeRepository,
            userInfoRepository = fakeUserInfoRepository,
        ).also { viewModel ->
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect { } }
        }

    private fun OathViewModel.data(): OathUiState.Data =
        assertIs<OathUiState.Data>(uiState.value)

    private fun sampleSignature() = Signature(
        strokes = listOf(
            SignatureStroke(listOf(SignaturePoint(10, 20), SignaturePoint(30, 40))),
        ),
    )

    private fun participant(
        userId: Long,
        nickname: String,
        response: ParticipantResponse,
        isMe: Boolean = false,
        isChallenger: Boolean = false,
        mission: String? = null,
    ): ChallengeParticipant {
        val signed = response == ParticipantResponse.SIGNED
        return ChallengeParticipant(
            userId = userId,
            nickname = nickname,
            profileImageUrl = null,
            isMe = isMe,
            isChallenger = isChallenger,
            response = response,
            mission = mission,
            signature = if (signed) {
                Signature(strokes = listOf(SignatureStroke(listOf(SignaturePoint(1, 2), SignaturePoint(3, 4)))))
            } else {
                null
            },
            signedAt = if (signed) LocalDateTime.parse("2026-01-01T00:00:00") else null,
            forfeited = false,
            outcome = null,
            verification = null,
            payout = null,
        )
    }

    private val me = participant(1, "나", ParticipantResponse.WAITING, isMe = true)

    private val challenger = participant(
        userId = 2,
        nickname = "우건",
        response = ParticipantResponse.SIGNED,
        isChallenger = true,
        mission = "오늘 운동 1시간 하기",
    )

    private fun sampleDetail(
        participants: List<ChallengeParticipant> = listOf(me, challenger),
        status: String = "PENDING",
        ruleSentence: String? = null,
        bet: Bet = Bet.Text("커피 사기"),
        settlementSentence: String? = null,
    ) = ChallengeDetail(
        challengeId = CHALLENGE_ID,
        status = status,
        challengeDate = LocalDate.parse("2026-01-01"),
        // 상대 시간 문자열은 실행 시점 시계에 의존한다. 이미 지난 마감으로 고정해 결과를 결정론적으로 만든다.
        deadline = LocalDateTime.parse("2026-01-01T00:00:00"),
        bet = bet,
        pot = null,
        ruleSentence = ruleSentence,
        settlementSentence = settlementSentence,
        canStartNow = false,
        participants = participants,
        contract = Contract(content = "영혼의 맹세", isFinalized = false),
    )

    /** 나 → 신청자 → 초대 순 5명 중 소영은 거절, 지연은 서명, 현우는 대기. */
    private fun groupDetail(
        ruleSentence: String? = "미리보기 문장 — 서버 값이 들어간다",
    ) = sampleDetail(
        participants = listOf(
            me,
            challenger,
            participant(3, "지연", ParticipantResponse.SIGNED, mission = "물 2리터 마시기"),
            participant(4, "소영", ParticipantResponse.REJECTED),
            participant(5, "현우", ParticipantResponse.WAITING),
        ),
        ruleSentence = ruleSentence,
    )

    @Test
    fun `구독 시 상세를 조회해 그대로 담는다`() = runTest {
        val viewModel = createViewModel()

        assertEquals(1, fakeChallengeRepository.detailCallCount)
        val state = viewModel.data()
        assertEquals(sampleDetail(), state.detail)
        assertEquals("마감", state.deadlineText)
        assertEquals("", state.myMission)
        assertTrue(state.signature.isEmpty)
        assertFalse(state.isSubmitting)
        assertEquals(OathModalEffect.Hidden, viewModel.modalEffect.value)
    }

    @Test
    fun `상세 조회에 실패하면 Error 로 전이한다`() = runTest {
        fakeChallengeRepository.detailError = "네트워크 오류가 발생하였습니다."

        val viewModel = createViewModel()

        val state = assertIs<OathUiState.Error>(viewModel.uiState.value)
        assertEquals("네트워크 오류가 발생하였습니다.", state.message)
    }

    @Test
    fun `retry 는 상세를 재조회한다`() = runTest {
        fakeChallengeRepository.detailError = "네트워크 오류가 발생하였습니다."
        val viewModel = createViewModel()
        assertIs<OathUiState.Error>(viewModel.uiState.value)

        fakeChallengeRepository.detailError = null
        viewModel.retry()

        assertEquals(2, fakeChallengeRepository.detailCallCount)
        assertEquals(sampleDetail(), viewModel.data().detail)
    }

    @Test
    fun `Data 상태에서 재조회가 실패하면 Error 로 덮지 않고 메시지만 낸다`() = runTest {
        val viewModel = createViewModel()
        viewModel.updateMyMission("책 30페이지 읽기")
        fakeChallengeRepository.detailError = "네트워크 오류가 발생하였습니다."

        viewModel.uiEffect.test {
            viewModel.retry()

            val effect = assertIs<OathUiEffect.ShowMessage>(awaitItem())
            assertEquals("네트워크 오류가 발생하였습니다.", effect.message)
            expectNoEvents()
        }

        val state = viewModel.data()
        assertEquals("책 30페이지 읽기", state.myMission)
    }

    @Test
    fun `재조회에 성공해도 사용자가 입력한 미션과 서명은 보존된다`() = runTest {
        val viewModel = createViewModel()
        viewModel.updateMyMission("책 30페이지 읽기")
        viewModel.updateSignature(sampleSignature())

        viewModel.retry()

        val state = viewModel.data()
        assertEquals("책 30페이지 읽기", state.myMission)
        assertEquals(sampleSignature(), state.signature)
    }

    @Test
    fun `미션만 있으면 제출할 수 없고 서명까지 있어야 제출할 수 있다`() = runTest {
        val viewModel = createViewModel()

        viewModel.updateMyMission("책 30페이지 읽기")
        assertFalse(viewModel.data().canSubmit)

        viewModel.updateSignature(sampleSignature())
        assertTrue(viewModel.data().canSubmit)
    }

    @Test
    fun `submit 은 trim 된 미션과 서명으로 수락을 요청한다`() = runTest {
        val viewModel = createViewModel()
        viewModel.updateMyMission("  책 30페이지 읽기  ")
        viewModel.updateSignature(sampleSignature())

        viewModel.submit()

        assertEquals(1, fakeChallengeRepository.acceptCalls.size)
        val call = fakeChallengeRepository.acceptCalls.first()
        assertEquals(CHALLENGE_ID, call.challengeId)
        assertEquals("책 30페이지 읽기", call.myMission)
        assertEquals(sampleSignature(), call.signature)
    }

    @Test
    fun `submit 을 연속 호출해도 수락 요청은 1회만 나간다`() = runTest {
        val viewModel = createViewModel()
        viewModel.updateMyMission("책 30페이지 읽기")
        viewModel.updateSignature(sampleSignature())

        viewModel.submit()
        viewModel.submit()

        assertEquals(1, fakeChallengeRepository.acceptCalls.size)
    }

    @Test
    fun `제출에 실패하면 화면을 닫지 않고 미션과 서명을 보존한다`() = runTest {
        fakeChallengeRepository.acceptError = "이미 응답한 챌린지입니다."
        val viewModel = createViewModel()
        viewModel.updateMyMission("책 30페이지 읽기")
        viewModel.updateSignature(sampleSignature())

        viewModel.uiEffect.test {
            viewModel.submit()

            val effect = assertIs<OathUiEffect.ShowMessage>(awaitItem())
            assertEquals("이미 응답한 챌린지입니다.", effect.message)
            expectNoEvents()
        }

        val state = viewModel.data()
        assertFalse(state.isSubmitting)
        assertEquals("책 30페이지 읽기", state.myMission)
        assertEquals(sampleSignature(), state.signature)
    }

    @Test
    fun `포인트 내기는 계약서 내기 행에 1인당 금액을 쓰고 포인트 규칙 창을 고른다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(bet = Bet.Point(10_000))

        val state = createViewModel().data()

        assertEquals("1인당 10,000 포인트", state.betText)
        assertTrue(state.isPointBet)
    }

    @Test
    fun `텍스트 내기는 텍스트 규칙 창을 고른다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(bet = Bet.Text("커피 사기"))

        assertFalse(createViewModel().data().isPointBet)
    }

    @Test
    fun `포인트 내기에 잔액이 충분하면 CTA 위에 잔액과 빠질 금액을 안내한다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(bet = Bet.Point(10_000))
        fakeUserInfoRepository.points = 1_000_000

        val viewModel = createViewModel()
        viewModel.updateMyMission("책 30페이지 읽기")
        viewModel.updateSignature(sampleSignature())

        val state = viewModel.data()
        assertFalse(state.isPointShort)
        assertEquals("내 포인트 1,000,000", state.pointBalanceNoticeText)
        assertEquals("서명하면 10,000 포인트가 바로 빠져요", state.pointDeductionNoticeText)
        assertTrue(state.canSubmit)
    }

    @Test
    fun `포인트 내기에 잔액이 모자라면 미션과 서명이 있어도 제출할 수 없다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(bet = Bet.Point(10_000))
        fakeUserInfoRepository.points = 5_000

        val viewModel = createViewModel()
        viewModel.updateMyMission("책 30페이지 읽기")
        viewModel.updateSignature(sampleSignature())

        val state = viewModel.data()
        assertTrue(state.isPointShort)
        assertEquals("10,000", state.requiredPointsText)
        assertEquals("5,000", state.myPointsText)
        assertFalse(state.canSubmit)
    }

    @Test
    fun `잔액이 음수면 기존 부족 상태 그대로이고 잔액은 진짜 마이너스 기호로 쓴다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(bet = Bet.Point(10_000))
        fakeUserInfoRepository.points = -20_000

        val viewModel = createViewModel()
        viewModel.updateMyMission("책 30페이지 읽기")
        viewModel.updateSignature(sampleSignature())

        val state = viewModel.data()
        assertTrue(state.isPointShort)
        assertEquals("−20,000", state.myPointsText)
        assertFalse(state.canSubmit)
    }

    @Test
    fun `잔액 조회에 실패하면 부족 판정을 서버에 맡기고 차감 안내만 남긴다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(bet = Bet.Point(10_000))
        fakeUserInfoRepository.points = null

        val state = createViewModel().data()

        assertFalse(state.isPointShort)
        assertNull(state.pointBalanceNoticeText)
        assertEquals("서명하면 10,000 포인트가 바로 빠져요", state.pointDeductionNoticeText)
    }

    @Test
    fun `텍스트 내기는 잔액 안내가 없다`() = runTest {
        val state = createViewModel().data()

        assertFalse(state.isPointShort)
        assertNull(state.pointBalanceNoticeText)
        assertNull(state.pointDeductionNoticeText)
        assertEquals("커피 사기", state.betText)
    }

    @Test
    fun `수락에 실패하면 잔액을 다시 조회한다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(bet = Bet.Point(10_000))
        fakeChallengeRepository.acceptError = "포인트가 부족해요"
        val viewModel = createViewModel()
        viewModel.updateMyMission("책 30페이지 읽기")
        viewModel.updateSignature(sampleSignature())
        val callsBeforeSubmit = fakeUserInfoRepository.getMyPointsCallCount
        fakeUserInfoRepository.points = 5_000

        viewModel.submit()

        assertEquals(callsBeforeSubmit + 1, fakeUserInfoRepository.getMyPointsCallCount)
        assertTrue(viewModel.data().isPointShort)
    }

    @Test
    fun `제출에 성공하면 완료 메시지를 낸 뒤 화면을 닫는다`() = runTest {
        val viewModel = createViewModel()
        viewModel.updateMyMission("책 30페이지 읽기")
        viewModel.updateSignature(sampleSignature())

        viewModel.uiEffect.test {
            viewModel.submit()

            val effect = assertIs<OathUiEffect.ShowMessage>(awaitItem())
            assertEquals("맹세가 완료됐어요 🔥", effect.message)
            assertEquals(OathUiEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `아무것도 쓰지 않았으면 requestExit 은 확인 없이 바로 화면을 닫는다`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiEffect.test {
            viewModel.requestExit()

            assertEquals(OathUiEffect.NavigateBack, awaitItem())
        }

        assertEquals(OathModalEffect.Hidden, viewModel.modalEffect.value)
    }

    @Test
    fun `미션만 입력한 상태의 requestExit 은 확인을 띄우고 화면을 닫지 않는다`() = runTest {
        val viewModel = createViewModel()
        viewModel.updateMyMission("책 30페이지 읽기")

        viewModel.uiEffect.test {
            viewModel.requestExit()

            expectNoEvents()
        }

        assertEquals(OathModalEffect.ExitConfirm, viewModel.modalEffect.value)
    }

    @Test
    fun `서명만 그린 상태의 requestExit 도 확인을 띄우고 화면을 닫지 않는다`() = runTest {
        val viewModel = createViewModel()
        viewModel.updateSignature(sampleSignature())

        viewModel.uiEffect.test {
            viewModel.requestExit()

            expectNoEvents()
        }

        assertEquals(OathModalEffect.ExitConfirm, viewModel.modalEffect.value)
    }

    // Data 가 아닌 상태에서도 뒤로가기는 막히지 않아야 한다. 계약서를 못 불러온 화면에 갇히면
    // 사용자가 앱을 종료하는 것 말고는 빠져나갈 방법이 없다.
    @Test
    fun `Error 상태의 requestExit 은 확인 없이 바로 화면을 닫는다`() = runTest {
        fakeChallengeRepository.detailError = "네트워크 오류가 발생하였습니다."
        val viewModel = createViewModel()
        assertIs<OathUiState.Error>(viewModel.uiState.value)

        viewModel.uiEffect.test {
            viewModel.requestExit()

            assertEquals(OathUiEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `confirmExit 은 화면을 닫고 dismiss 는 모달을 내린다`() = runTest {
        val viewModel = createViewModel()
        viewModel.updateMyMission("책 30페이지 읽기")
        viewModel.requestExit()
        assertEquals(OathModalEffect.ExitConfirm, viewModel.modalEffect.value)

        viewModel.dismiss()
        assertEquals(OathModalEffect.Hidden, viewModel.modalEffect.value)

        viewModel.uiEffect.test {
            viewModel.confirmExit()

            assertEquals(OathUiEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `제출 중에는 requestExit 이 아무 일도 하지 않는다`() = runTest {
        fakeChallengeRepository.acceptPending = true
        val viewModel = createViewModel()
        viewModel.updateMyMission("책 30페이지 읽기")
        viewModel.updateSignature(sampleSignature())
        viewModel.submit()
        assertTrue(viewModel.data().isSubmitting)

        viewModel.uiEffect.test {
            viewModel.requestExit()

            expectNoEvents()
        }

        assertEquals(OathModalEffect.Hidden, viewModel.modalEffect.value)
    }

    @Test
    fun `2명이면 대결 상대에 신청자만 두고 신청자 행·왕관·안내를 그리지 않는다`() = runTest {
        val viewModel = createViewModel()

        val state = viewModel.data()
        assertFalse(state.isGroupLayout)
        assertEquals("대결 상대", state.partyLabel)
        assertEquals("우건", state.partyText)
        assertNull(state.challengerNickname)
        assertEquals(listOf("우건의 미션" to "오늘 운동 1시간 하기"), state.missionRows)
        assertEquals(listOf(challenger), state.signers)
        assertEquals(emptyList<String>(), state.rejectedNicknames)
        assertNull(state.startNoticeText)
    }

    @Test
    fun `3명 이상이면 거절자를 뺀 사람을 서버 순서대로 잇고 끝에 나를 붙인다`() = runTest {
        fakeChallengeRepository.detail = groupDetail()

        val viewModel = createViewModel()

        val state = viewModel.data()
        assertTrue(state.isGroupLayout)
        assertEquals("함께하는 사람", state.partyLabel)
        assertEquals("우건·지연·현우·나", state.partyText)
        assertEquals("우건", state.challengerNickname)
    }

    @Test
    fun `미션 행은 거절자를 빼고 서버 순서를 지키며 미응답자는 null 로 둔다`() = runTest {
        fakeChallengeRepository.detail = groupDetail()

        val viewModel = createViewModel()

        assertEquals(
            listOf(
                "우건의 미션" to "오늘 운동 1시간 하기",
                "지연의 미션" to "물 2리터 마시기",
                "현우의 미션" to null,
            ),
            viewModel.data().missionRows,
        )
    }

    @Test
    fun `서명자 명단은 나와 거절자를 빼고 거절자는 닉네임 줄로만 남긴다`() = runTest {
        fakeChallengeRepository.detail = groupDetail()

        val viewModel = createViewModel()

        val state = viewModel.data()
        assertEquals(listOf("우건", "지연", "현우"), state.signers.map { it.nickname })
        assertEquals(listOf("소영"), state.rejectedNicknames)
    }

    @Test
    fun `3명 중 1명이 거절하면 1대1 모양으로 돌아가도 규칙 문장은 그대로 넘긴다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            participants = listOf(me, challenger, participant(3, "소영", ParticipantResponse.REJECTED)),
            ruleSentence = "미리보기 문장 — 서버 값이 들어간다",
        )

        val viewModel = createViewModel()

        val state = viewModel.data()
        assertFalse(state.isGroupLayout)
        assertEquals("우건", state.partyText)
        assertEquals(listOf("소영"), state.rejectedNicknames)
        assertNull(state.startNoticeText)
        assertEquals("미리보기 문장 — 서버 값이 들어간다", state.detail.ruleSentence)
    }

    @Test
    fun `그룹에 미응답자가 있으면 미응답 인원만 안내한다`() = runTest {
        fakeChallengeRepository.detail = groupDetail()

        val viewModel = createViewModel()

        assertEquals(
            "아직 1명이 응답하지 않았어요",
            viewModel.data().startNoticeText,
        )
    }

    @Test
    fun `나를 뺀 미응답자가 없으면 그룹이어도 안내하지 않는다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            participants = listOf(
                me,
                challenger,
                participant(3, "지연", ParticipantResponse.SIGNED, mission = "물 2리터 마시기"),
            ),
        )

        val viewModel = createViewModel()

        val state = viewModel.data()
        assertTrue(state.isGroupLayout)
        assertNull(state.startNoticeText)
    }

    @Test
    fun `규칙 문장은 서버 값을 그대로 담는다`() = runTest {
        fakeChallengeRepository.detail = groupDetail(ruleSentence = "서버가 준 문장")

        val viewModel = createViewModel()

        assertEquals("서버가 준 문장", viewModel.data().detail.ruleSentence)
    }

    // region 거절

    private fun OathViewModel.fillForm() {
        updateMyMission("책 30페이지 읽기")
        updateSignature(sampleSignature())
    }

    @Test
    fun `포인트가 부족해 서명할 수 없어도 거절은 할 수 있다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(bet = Bet.Point(10_000))
        fakeUserInfoRepository.points = 5_000

        val state = createViewModel().data()

        assertTrue(state.isPointShort)
        assertFalse(state.canSubmit)
        assertTrue(state.canReject)
    }

    @Test
    fun `거절을 누르면 1대1 은 신청자 이름으로 확인을 띄우고 요청은 보내지 않는다`() = runTest {
        val viewModel = createViewModel()

        viewModel.requestReject()

        assertEquals(OathModalEffect.RejectConfirm(counterpartNickname = "우건"), viewModel.modalEffect.value)
        assertTrue(fakeChallengeRepository.rejectCalls.isEmpty())
    }

    @Test
    fun `그룹의 거절 확인은 상대 이름 없이 띄운다`() = runTest {
        fakeChallengeRepository.detail = groupDetail()
        val viewModel = createViewModel()

        viewModel.requestReject()

        assertEquals(OathModalEffect.RejectConfirm(counterpartNickname = null), viewModel.modalEffect.value)
    }

    @Test
    fun `거절을 확인해 성공하면 거절 스낵바를 낸 뒤 화면을 닫는다`() = runTest {
        val viewModel = createViewModel()
        viewModel.requestReject()

        viewModel.uiEffect.test {
            viewModel.confirmReject()

            val effect = assertIs<OathUiEffect.ShowMessage>(awaitItem())
            assertEquals("도전장을 거절했어요", effect.message)
            assertEquals(OathUiEffect.NavigateBack, awaitItem())
        }
        assertEquals(listOf(CHALLENGE_ID), fakeChallengeRepository.rejectCalls)
        assertEquals(OathModalEffect.Hidden, viewModel.modalEffect.value)
    }

    @Test
    fun `거절이 실패하면 서버 문구만 띄우고 화면과 입력을 유지한다`() = runTest {
        fakeChallengeRepository.rejectError = "네트워크 연결을 확인해 주세요"
        val viewModel = createViewModel()
        viewModel.fillForm()
        viewModel.requestReject()

        viewModel.uiEffect.test {
            viewModel.confirmReject()

            val effect = assertIs<OathUiEffect.ShowMessage>(awaitItem())
            assertEquals("네트워크 연결을 확인해 주세요", effect.message)
            expectNoEvents()
        }

        val state = viewModel.data()
        assertFalse(state.isRejecting)
        assertTrue(state.canReject)
        assertEquals("책 30페이지 읽기", state.myMission)
        assertEquals(OathModalEffect.Hidden, viewModel.modalEffect.value)
    }

    @Test
    fun `거절 중에는 서명도 다시 거절도 이탈도 막는다`() = runTest {
        fakeChallengeRepository.rejectPending = true
        val viewModel = createViewModel()
        viewModel.fillForm()
        viewModel.requestReject()
        viewModel.confirmReject()

        val state = viewModel.data()
        assertTrue(state.isRejecting)
        assertFalse(state.canSubmit)
        assertFalse(state.canReject)

        viewModel.submit()
        viewModel.requestReject()
        viewModel.uiEffect.test {
            viewModel.requestExit()
            expectNoEvents()
        }

        assertTrue(fakeChallengeRepository.acceptCalls.isEmpty())
        assertEquals(1, fakeChallengeRepository.rejectCalls.size)
    }

    @Test
    fun `거절 요청 중에는 다이얼로그를 연 채 로딩으로 두고 닫기를 막는다`() = runTest {
        fakeChallengeRepository.rejectPending = true
        val viewModel = createViewModel()
        viewModel.requestReject()

        viewModel.confirmReject()
        viewModel.dismiss()

        assertEquals(
            OathModalEffect.RejectConfirm(counterpartNickname = "우건", isLoading = true),
            viewModel.modalEffect.value,
        )
        assertTrue(viewModel.data().isRejecting)
    }

    @Test
    fun `서명 중에는 거절을 막는다`() = runTest {
        fakeChallengeRepository.acceptPending = true
        val viewModel = createViewModel()
        viewModel.fillForm()
        viewModel.submit()

        assertFalse(viewModel.data().canReject)
        viewModel.requestReject()

        assertEquals(OathModalEffect.Hidden, viewModel.modalEffect.value)
        assertTrue(fakeChallengeRepository.rejectCalls.isEmpty())
    }

    // endregion

    // region 이미 처리된 도전장 (N5)

    @Test
    fun `내가 이미 서명한 도전장이면 폼 대신 상세로 교체할 상태가 된다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            participants = listOf(participant(1, "나", ParticipantResponse.SIGNED, isMe = true), challenger),
        )

        assertEquals(
            OathUiState.Unanswerable(challengeId = CHALLENGE_ID, message = "이미 서명한 도전장이에요"),
            createViewModel().uiState.value,
        )
    }

    @Test
    fun `내가 이미 거절한 도전장이면 상세로 교체할 상태가 된다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            participants = listOf(participant(1, "나", ParticipantResponse.REJECTED, isMe = true), challenger),
        )

        assertEquals(
            OathUiState.Unanswerable(challengeId = CHALLENGE_ID, message = "이미 거절한 도전장이에요"),
            createViewModel().uiState.value,
        )
    }

    @Test
    fun `대기 중이 아닌 도전장이면 응답할 수 없다는 문구로 교체한다`() = runTest {
        listOf("EXPIRED", "ACTIVE", "CANCELLED").forEach { status ->
            fakeChallengeRepository.detail = sampleDetail(status = status)

            assertEquals(
                OathUiState.Unanswerable(challengeId = CHALLENGE_ID, message = "더 이상 응답할 수 없는 도전장이에요"),
                createViewModel().uiState.value,
                status,
            )
        }
    }

    @Test
    fun `서명이 거부된 뒤 다시 보니 이미 처리됐으면 서버 문구 없이 상세로 교체한다`() = runTest {
        fakeChallengeRepository.acceptError = "이미 응답한 챌린지입니다."
        val viewModel = createViewModel()
        viewModel.fillForm()
        fakeChallengeRepository.detail = sampleDetail(status = "EXPIRED")

        viewModel.uiEffect.test {
            viewModel.submit()
            expectNoEvents()
        }

        assertEquals(
            OathUiState.Unanswerable(challengeId = CHALLENGE_ID, message = "더 이상 응답할 수 없는 도전장이에요"),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `거절이 거부된 뒤 다시 보니 이미 처리됐으면 서버 문구 없이 상세로 교체한다`() = runTest {
        fakeChallengeRepository.rejectError = "이미 응답한 챌린지입니다."
        val viewModel = createViewModel()
        viewModel.requestReject()
        fakeChallengeRepository.detail = sampleDetail(
            participants = listOf(participant(1, "나", ParticipantResponse.SIGNED, isMe = true), challenger),
        )

        viewModel.uiEffect.test {
            viewModel.confirmReject()
            expectNoEvents()
        }

        assertEquals(
            OathUiState.Unanswerable(challengeId = CHALLENGE_ID, message = "이미 서명한 도전장이에요"),
            viewModel.uiState.value,
        )
    }

    // endregion
}
