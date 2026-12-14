package com.lwg.challenge.feature.challenge.detail

import androidx.lifecycle.ViewModelStore
import com.lwg.challenge.domain.model.VerificationStatus
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeDetail
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.domain.model.challenge.ChallengeParticipant
import com.lwg.challenge.domain.model.challenge.Contract
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.challenge.SignatureSlotState
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.domain.model.signature.SignaturePoint
import com.lwg.challenge.domain.model.signature.SignatureStroke
import com.lwg.challenge.domain.model.verification.VerificationResult
import com.lwg.challenge.domain.usecase.GetChallengeDetailDataUseCase
import com.lwg.challenge.feature.challenge.detail.contract.ChallengeDetailModalEffect
import com.lwg.challenge.feature.challenge.detail.contract.ChallengeDetailUiEffect
import com.lwg.challenge.feature.challenge.detail.contract.ChallengeDetailUiState
import com.lwg.challenge.feature.challenge.detail.contract.DetailHeroPhase
import com.lwg.challenge.feature.challenge.detail.contract.DetailPrimaryAction
import com.lwg.challenge.feature.challenge.detail.contract.DEADLINE_AWAITING_JUDGEMENT_TEXT
import com.lwg.challenge.feature.challenge.detail.contract.DEADLINE_REMAINING_PREFIX
import com.lwg.challenge.feature.challenge.detail.contract.FORFEIT_BY_ME_TEXT
import com.lwg.challenge.feature.challenge.detail.contract.FORFEIT_BY_OTHER_SUFFIX
import com.lwg.challenge.feature.challenge.detail.contract.FORFEIT_DIALOG_MESSAGE
import com.lwg.challenge.feature.challenge.detail.contract.CANCELLED_1V1_BODY
import com.lwg.challenge.feature.challenge.detail.contract.CANCELLED_1V1_CHALLENGER_SUFFIX
import com.lwg.challenge.feature.challenge.detail.contract.CANCELLED_1V1_REJECTED_BY_ME
import com.lwg.challenge.feature.challenge.detail.contract.CANCELLED_GROUP_BODY
import com.lwg.challenge.feature.challenge.detail.contract.CANCELLED_GROUP_HEADLINE
import com.lwg.challenge.feature.challenge.detail.contract.CANCELLED_LABEL_PREFIX
import com.lwg.challenge.feature.challenge.detail.contract.EXPIRED_BODY
import com.lwg.challenge.feature.challenge.detail.contract.EXPIRED_HEADLINE
import com.lwg.challenge.feature.challenge.detail.contract.REFUND_SUFFIX
import com.lwg.challenge.feature.challenge.detail.contract.STATUS_EXPIRED
import com.lwg.challenge.feature.challenge.detail.contract.STATUS_REJECTED
import com.lwg.challenge.feature.challenge.detail.contract.UNKNOWN_ENDED_HEADLINE
import com.lwg.challenge.feature.challenge.detail.contract.UNKNOWN_ENDED_LABEL
import com.lwg.challenge.feature.challenge.detail.contract.GROUP_PARTICIPANTS_TITLE
import com.lwg.challenge.feature.challenge.detail.contract.GroupResultSplit
import com.lwg.challenge.feature.challenge.detail.contract.HeadlineTone
import com.lwg.challenge.feature.challenge.detail.contract.MY_LABEL
import com.lwg.challenge.feature.challenge.detail.contract.MY_MISSION_LABEL
import com.lwg.challenge.feature.challenge.detail.contract.MY_PHOTO_DESCRIPTION
import com.lwg.challenge.feature.challenge.detail.contract.MissionPill
import com.lwg.challenge.feature.challenge.detail.contract.MyMissionSlot
import com.lwg.challenge.feature.challenge.detail.contract.MyProgressChip
import com.lwg.challenge.feature.challenge.detail.contract.NO_WINNER_BET_TEXT
import com.lwg.challenge.feature.challenge.detail.contract.OPPONENT_TITLE
import com.lwg.challenge.feature.challenge.detail.contract.PARTICIPATION_TITLE
import com.lwg.challenge.feature.challenge.detail.contract.PENDING_MISSION_TEXT
import com.lwg.challenge.feature.challenge.detail.contract.REJECTED_MISSION_TEXT
import com.lwg.challenge.feature.challenge.detail.contract.START_CONDITION_CHALLENGER_TEXT
import com.lwg.challenge.feature.challenge.detail.contract.VERIFICATION_REJECTED_PREFIX
import com.lwg.challenge.feature.challenge.detail.contract.headlineDisplay
import com.lwg.challenge.ui.components.RESULT_ALL_LOSE_TEXT
import com.lwg.challenge.ui.components.RESULT_BOTH_LOSE_TEXT
import com.lwg.challenge.ui.components.RESULT_DRAW_TEXT
import com.lwg.challenge.ui.components.RESULT_LOSE_TEXT
import com.lwg.challenge.ui.components.RESULT_WIN_TEXT
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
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
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val CHALLENGE_ID = 42L

private const val MY_USER_ID = 1L
private const val OPPONENT_USER_ID = 2L

private const val MY_NICKNAME = "우건"
private const val OPPONENT_NICKNAME = "지민"
private const val MY_MISSION = "오늘 운동 1시간 하기"
private const val OPPONENT_MISSION = "책 30페이지 읽기"

private val PAST_DEADLINE = LocalDateTime.parse("2026-01-01T00:00:00")

private val CHALLENGE_DATE = LocalDate.parse("2026-01-01")

private val EXCLUSIVE_END_DEADLINE = LocalDateTime.parse("2026-01-02T00:00:00")

private val ONE_MINUTE_BEFORE_EXCLUSIVE_END = LocalDateTime.parse("2026-01-01T23:59:00")

private val FUTURE_DEADLINE = LocalDateTime.parse("2099-12-31T23:59:00")

private const val VIEW_MODEL_KEY = "detail"

private val VERIFIED_AT = LocalDateTime.parse("2026-01-01T09:30:00")

private val REPLACED_VERIFIED_AT = LocalDateTime.parse("2026-01-01T11:05:00")

private const val MY_PHOTO_URL = "/api/v1/challenges/42/photos/1"
private const val OPPONENT_PHOTO_URL = "/api/v1/challenges/42/photos/2"

private val SAMPLE_SIGNATURE = Signature(
    strokes = listOf(SignatureStroke(listOf(SignaturePoint(1, 2), SignaturePoint(3, 4)))),
)

private const val AI_REASON = "책상 위 커피잔 사진으로 미션 수행 증거로 보기 어렵습니다."
private const val OPPONENT_AI_REASON = "사진에서 미션 수행 장면을 확인할 수 없습니다."

@OptIn(ExperimentalCoroutinesApi::class)
class ChallengeDetailViewModelTest {

    private lateinit var fakeChallengeRepository: FakeChallengeRepository

    private val viewModelStore = ViewModelStore()

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        fakeChallengeRepository = FakeChallengeRepository()
        fakeChallengeRepository.detail = sampleDetail()
    }

    @AfterTest
    fun tearDown() {
        viewModelStore.clear()
        Dispatchers.resetMain()
    }

    private fun TestScope.createViewModel(): ChallengeDetailViewModel =
        newViewModel().also { subscribeUiState(it) }

    private fun newViewModel(): ChallengeDetailViewModel =
        ChallengeDetailViewModel(
            challengeId = CHALLENGE_ID,
            getChallengeDetailDataUseCase = GetChallengeDetailDataUseCase(
                challengeRepository = fakeChallengeRepository,
            ),
            challengeRepository = fakeChallengeRepository,
        ).also { viewModelStore.put(VIEW_MODEL_KEY, it) }

    private fun TestScope.subscribeUiState(viewModel: ChallengeDetailViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
    }

    private fun ChallengeDetailViewModel.data(): ChallengeDetailUiState.Data =
        assertIs<ChallengeDetailUiState.Data>(uiState.value)

    private fun ChallengeDetailUiState.Data.participant(userId: Long): ChallengeParticipant =
        detail.participants.first { it.userId == userId }

    private fun sampleDetail(
        status: String = "IN_PROGRESS",
        challengeDate: LocalDate? = CHALLENGE_DATE,
        deadline: LocalDateTime = PAST_DEADLINE,
        participants: List<ChallengeParticipant> = listOf(me(), opponent()),
        ruleSentence: String? = null,
        contract: Contract? = Contract(content = "영혼의 맹세", isFinalized = true),
        canStartNow: Boolean = false,
        bet: Bet = Bet.Text("커피 사기"),
        pot: Long? = null,
        settlementSentence: String? = null,
    ) = ChallengeDetail(
        challengeId = CHALLENGE_ID,
        status = status,
        challengeDate = challengeDate,
        deadline = deadline,
        bet = bet,
        pot = pot,
        ruleSentence = ruleSentence,
        settlementSentence = settlementSentence,
        canStartNow = canStartNow,
        participants = participants,
        contract = contract,
    )

    private fun participant(
        userId: Long,
        nickname: String,
        isMe: Boolean = false,
        isChallenger: Boolean = false,
        response: ParticipantResponse = ParticipantResponse.SIGNED,
        mission: String? = "미션 $userId",
        signature: Signature? = SAMPLE_SIGNATURE,
        signedAt: LocalDateTime? = PAST_DEADLINE,
        forfeited: Boolean = false,
        outcome: ChallengeOutcome? = null,
        verification: VerificationResult? = verification(),
        payout: Long? = null,
    ) = ChallengeParticipant(
        userId = userId,
        nickname = nickname,
        profileImageUrl = null,
        isMe = isMe,
        isChallenger = isChallenger,
        response = response,
        mission = mission,
        signature = signature,
        signedAt = signedAt,
        forfeited = forfeited,
        outcome = outcome,
        verification = verification,
        payout = payout,
    )

    private fun me(
        verification: VerificationResult? = verification(),
        outcome: ChallengeOutcome? = null,
        forfeited: Boolean = false,
    ) = participant(
        userId = MY_USER_ID,
        nickname = MY_NICKNAME,
        isMe = true,
        mission = MY_MISSION,
        verification = verification,
        outcome = outcome,
        forfeited = forfeited,
    )

    private fun opponent(
        verification: VerificationResult? = verification(),
        response: ParticipantResponse = ParticipantResponse.SIGNED,
        forfeited: Boolean = false,
        signature: Signature? = SAMPLE_SIGNATURE,
        signedAt: LocalDateTime? = PAST_DEADLINE,
    ) = participant(
        userId = OPPONENT_USER_ID,
        nickname = OPPONENT_NICKNAME,
        isChallenger = true,
        response = response,
        mission = OPPONENT_MISSION,
        verification = verification,
        forfeited = forfeited,
        signature = signature,
        signedAt = signedAt,
    )

    /** 나 + 상대 + [extra] 명. 3명 이상이면 그룹 레이아웃이 된다. */
    private fun group(
        me: ChallengeParticipant = me(),
        extra: List<ChallengeParticipant> = emptyList(),
    ): List<ChallengeParticipant> = listOf(me, opponent()) + extra

    private fun verification(
        status: VerificationStatus = VerificationStatus.PENDING,
        photoUrl: String? = null,
        photoDeleted: Boolean = false,
        verifiedAt: LocalDateTime? = VERIFIED_AT,
        aiReason: String? = null,
    ) = VerificationResult(
        status = status,
        photoUrl = photoUrl,
        verifiedAt = verifiedAt.takeIf {
            status == VerificationStatus.VERIFIED || photoUrl != null || photoDeleted
        },
        photoDeleted = photoDeleted,
        aiReason = aiReason,
    )

    private fun detailWithMyVerification(
        verification: VerificationResult?,
        status: String = "IN_PROGRESS",
    ) = sampleDetail(status = status, participants = listOf(me(verification = verification), opponent()))

    private fun completedDetail(myResult: ChallengeOutcome, partyCount: Int = 2) = sampleDetail(
        status = "COMPLETED",
        participants = listOf(me(outcome = myResult), opponent()) +
            (3..partyCount).map { participant(userId = it.toLong(), nickname = "참가자$it") },
    )

    // region 조회·재조회

    @Test
    fun `구독이 끊겼다 다시 붙으면 재조회한다`() = runTest {
        val viewModel = newViewModel()

        val subscription = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
        assertEquals(1, fakeChallengeRepository.detailCallCount)

        subscription.cancelAndJoin()
        runCurrent()

        subscribeUiState(viewModel)
        runCurrent()

        assertEquals(2, fakeChallengeRepository.detailCallCount)
    }

    @Test
    fun `재구독 재조회 중에도 직전 Data 를 잃지 않는다`() = runTest {
        val viewModel = newViewModel()

        val subscription = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
        val before = viewModel.data()

        subscription.cancelAndJoin()
        runCurrent()

        fakeChallengeRepository.detailDelayMillis = 1_000
        subscribeUiState(viewModel)
        runCurrent()

        assertEquals(before, viewModel.data())
    }

    @Test
    fun `init 시 상세를 조회하고 Data 로 전이한다`() = runTest {
        val viewModel = createViewModel()

        assertEquals(1, fakeChallengeRepository.detailCallCount)
        val state = viewModel.data()
        assertEquals(Bet.Text("커피 사기"), state.detail.bet)
        assertEquals(MY_LABEL, state.displayNameOf(state.me))
        assertEquals(OPPONENT_NICKNAME, state.versusOpponent.nickname)
    }

    @Test
    fun `상세 조회에 실패하면 Error 로 전이하고 retry 가 재조회한다`() = runTest {
        fakeChallengeRepository.detailError = "네트워크 오류가 발생하였습니다."
        val viewModel = createViewModel()

        val error = assertIs<ChallengeDetailUiState.Error>(viewModel.uiState.value)
        assertEquals("네트워크 오류가 발생하였습니다.", error.message)

        fakeChallengeRepository.detailError = null
        viewModel.retry()

        assertEquals(2, fakeChallengeRepository.detailCallCount)
        assertEquals(OPPONENT_NICKNAME, viewModel.data().versusOpponent.nickname)
    }

    @Test
    fun `Error 에서 retry 하면 응답 전까지 Loading 이다`() = runTest {
        fakeChallengeRepository.detailError = "네트워크 오류가 발생하였습니다."
        val viewModel = createViewModel()
        assertIs<ChallengeDetailUiState.Error>(viewModel.uiState.value)

        fakeChallengeRepository.detailError = null
        fakeChallengeRepository.detailDelayMillis = 1_000
        viewModel.retry()
        runCurrent()

        assertIs<ChallengeDetailUiState.Loading>(viewModel.uiState.value)

        advanceTimeBy(1_000)
        runCurrent()

        assertEquals(OPPONENT_NICKNAME, viewModel.data().versusOpponent.nickname)
    }

    // endregion

    // region 참가자 구성

    @Test
    fun `거절자는 parties 에서 빠지고 rejectedNicknames 로만 남는다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            participants = group(
                extra = listOf(
                    participant(userId = 3, nickname = "소영", response = ParticipantResponse.REJECTED, mission = null),
                    participant(userId = 4, nickname = "현우"),
                ),
            ),
        )

        val state = createViewModel().data()

        assertEquals(listOf(MY_USER_ID, OPPONENT_USER_ID, 4L), state.parties.map { it.userId }, "서버 순서를 그대로 둔다")
        assertEquals(listOf("소영"), state.rejectedNicknames)
    }

    @Test
    fun `거절자가 없으면 rejectedNicknames 가 비어 있다`() = runTest {
        val state = createViewModel().data()

        assertEquals(2, state.parties.size)
        assertTrue(state.rejectedNicknames.isEmpty())
    }

    @Test
    fun `isGroupLayout 은 거절자를 뺀 인원이 3명 이상일 때만 참이다`() = runTest {
        assertFalse(createViewModel().data().isGroupLayout)

        fakeChallengeRepository.detail = sampleDetail(
            participants = group(extra = listOf(participant(userId = 3, nickname = "소영"))),
        )
        assertTrue(createViewModel().data().isGroupLayout)

        fakeChallengeRepository.detail = sampleDetail(
            participants = group(
                extra = listOf(
                    participant(userId = 3, nickname = "소영", response = ParticipantResponse.REJECTED, mission = null),
                ),
            ),
        )
        assertFalse(createViewModel().data().isGroupLayout, "거절자는 당사자가 아니라 2명으로 센다")
    }

    @Test
    fun `1대1 에서 상대가 거절해도 VS 카드 상대는 그 사람이다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            status = "REJECTED",
            participants = listOf(
                me(verification = null),
                opponent(verification = null, response = ParticipantResponse.REJECTED, signature = null, signedAt = null),
            ),
        )

        val state = createViewModel().data()

        assertEquals(listOf(MY_USER_ID), state.parties.map { it.userId })
        assertEquals(OPPONENT_USER_ID, state.versusOpponent.userId)
    }

    @Test
    fun `missionLabelOf 는 나면 나의 미션이고 아니면 닉네임의 미션이다`() = runTest {
        val state = createViewModel().data()

        assertEquals(MY_MISSION_LABEL, state.missionLabelOf(state.me))
        assertEquals("${OPPONENT_NICKNAME}의 미션", state.missionLabelOf(state.versusOpponent))
    }

    @Test
    fun `서명 상태는 참가자별로 실린다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            participants = listOf(me(), opponent(signature = null, signedAt = PAST_DEADLINE)),
        )

        val state = createViewModel().data()

        assertEquals(SignatureSlotState.SIGNED, state.me.signatureState)
        assertEquals(
            SignatureSlotState.UNREADABLE,
            state.versusOpponent.signatureState,
            "서명은 했는데 읽지 못한 칸을 미서명으로 뭉개지 않는다",
        )
    }

    @Test
    fun `계약서가 없어도 계약 조건은 그대로 나온다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(contract = null)

        val state = createViewModel().data()

        assertNull(state.detail.contract, "없는 맹세를 서명 대기로 그리지 않도록 묶음 자체가 없어야 한다")
        assertEquals(MY_MISSION, state.me.mission)
        assertEquals(OPPONENT_MISSION, state.versusOpponent.mission)
        assertEquals(Bet.Text("커피 사기"), state.detail.bet)
    }

    // endregion

    // region 헤드라인

    @Test
    fun `마감 전이면 남은 시간에 접두어가 붙고 톤이 URGENT 다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(deadline = FUTURE_DEADLINE)

        val state = createViewModel().data()

        assertTrue(
            state.headline.text.startsWith(DEADLINE_REMAINING_PREFIX),
            "접두어가 빠졌다: ${state.headline.text}",
        )
        assertEquals(HeadlineTone.URGENT, state.headline.tone)

        viewModelStore.clear()
    }

    @Test
    fun `마감 후면 판정 대기 중이고 톤이 NEUTRAL 이다`() = runTest {
        val state = createViewModel().data()

        assertEquals(DEADLINE_AWAITING_JUDGEMENT_TEXT, state.headline.text)
        assertEquals(HeadlineTone.NEUTRAL, state.headline.tone)
    }

    @Test
    fun `내 outcome 이 WIN 이면 승리로 나온다`() = runTest {
        fakeChallengeRepository.detail = completedDetail(ChallengeOutcome.WIN)

        val state = createViewModel().data()

        assertEquals(RESULT_WIN_TEXT, state.headline.text)
        assertEquals(HeadlineTone.WIN, state.headline.tone)
    }

    @Test
    fun `내 outcome 이 LOSE 면 패배로 나온다`() = runTest {
        fakeChallengeRepository.detail = completedDetail(ChallengeOutcome.LOSE)

        val state = createViewModel().data()

        assertEquals(RESULT_LOSE_TEXT, state.headline.text)
        assertEquals(HeadlineTone.LOSE, state.headline.tone)
    }

    @Test
    fun `DRAW 는 무승부로 나온다`() = runTest {
        fakeChallengeRepository.detail = completedDetail(ChallengeOutcome.DRAW)

        val state = createViewModel().data()

        assertEquals(RESULT_DRAW_TEXT, state.headline.text)
        assertEquals(HeadlineTone.DRAW, state.headline.tone)
    }

    @Test
    fun `2명의 BOTH_LOSE 는 양측 패배로 나오고 톤이 LOSE 다`() = runTest {
        fakeChallengeRepository.detail = completedDetail(ChallengeOutcome.BOTH_LOSE, partyCount = 2)

        val state = createViewModel().data()

        assertEquals(RESULT_BOTH_LOSE_TEXT, state.headline.text)
        assertEquals(HeadlineTone.LOSE, state.headline.tone)
    }

    @Test
    fun `3명의 BOTH_LOSE 는 전원 패배로 나오고 톤이 LOSE 다`() = runTest {
        fakeChallengeRepository.detail = completedDetail(ChallengeOutcome.BOTH_LOSE, partyCount = 3)

        val state = createViewModel().data()

        assertEquals(RESULT_ALL_LOSE_TEXT, state.headline.text)
        assertEquals(HeadlineTone.LOSE, state.headline.tone)
    }

    @Test
    fun `헤드라인 결과는 다른 사람이 아니라 내 outcome 을 따른다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            status = "COMPLETED",
            participants = listOf(
                me(outcome = ChallengeOutcome.LOSE),
                opponent(),
                participant(userId = 3, nickname = "소영", outcome = ChallengeOutcome.WIN),
            ),
        )

        assertEquals(RESULT_LOSE_TEXT, createViewModel().data().headline.text)
    }

    @Test
    fun `COMPLETED 인데 내 outcome 이 null 이면 판정 대기 중으로 남는다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(status = "COMPLETED")

        val state = createViewModel().data()

        assertEquals(DEADLINE_AWAITING_JUDGEMENT_TEXT, state.headline.text)
        assertEquals(HeadlineTone.NEUTRAL, state.headline.tone)
    }

    @Test
    fun `마감 전이라도 결과가 있으면 결과 표기가 이긴다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            status = "COMPLETED",
            deadline = FUTURE_DEADLINE,
            participants = listOf(me(outcome = ChallengeOutcome.WIN), opponent()),
        )

        val state = createViewModel().data()

        assertEquals(RESULT_WIN_TEXT, state.headline.text)
        assertEquals(HeadlineTone.WIN, state.headline.tone)

        viewModelStore.clear()
    }

    @Test
    fun `절대 마감 시각은 challengeDate 기준이라 하루 밀리지 않는다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(deadline = EXCLUSIVE_END_DEADLINE)

        assertEquals("1/1 24:00", createViewModel().data().deadlineAbsoluteText)
    }

    @Test
    fun `challengeDate 가 없으면 절대 마감 시각을 deadline 에서 역산한다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            challengeDate = null,
            deadline = EXCLUSIVE_END_DEADLINE,
        )

        assertEquals("1/1 24:00", createViewModel().data().deadlineAbsoluteText)
    }

    // endregion

    // region 인증 진입점·내 미션 슬롯

    @Test
    fun `마감 전 IN_PROGRESS 면 인증 진입점이 열린다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(deadline = FUTURE_DEADLINE)

        val state = createViewModel().data()

        assertTrue(state.canVerify)
        assertEquals(DetailPrimaryAction.VERIFY, state.primaryAction)

        viewModelStore.clear()
    }

    @Test
    fun `IN_PROGRESS 가 아니면 인증 진입점이 닫힌다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(status = "COMPLETED")
        assertFalse(createViewModel().data().canVerify)

        fakeChallengeRepository.detail = sampleDetail(status = "PENDING")
        assertFalse(createViewModel().data().canVerify)
    }

    @Test
    fun `진행 중이어도 내가 기권했으면 인증 진입점과 기권 진입점이 닫힌다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            participants = group(
                me = me(forfeited = true, outcome = ChallengeOutcome.LOSE),
                extra = listOf(participant(userId = 3, nickname = "소영")),
            ),
        )

        val state = createViewModel().data()

        assertFalse(state.canVerify, "기권자의 인증은 서버가 705 로 거부한다")
        assertEquals(MyMissionSlot.NONE, state.myMissionSlot)
        assertFalse(state.canForfeit)
        assertNull(state.primaryAction)
        assertFalse(state.isForfeitVisible)
    }

    @Test
    fun `마감 전이면 내가 이미 인증했어도 재촬영 진입점이 열린다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            deadline = FUTURE_DEADLINE,
            participants = listOf(
                me(verification = verification(status = VerificationStatus.VERIFIED, photoUrl = MY_PHOTO_URL)),
                opponent(),
            ),
        )

        val state = createViewModel().data()

        assertTrue(state.canVerify)
        assertTrue(state.isMyVerified)
        assertEquals(MyMissionSlot.MY_PHOTO_WITH_RETAKE, state.myMissionSlot)
        assertEquals(DetailPrimaryAction.RETAKE, state.primaryAction)

        viewModelStore.clear()
    }

    @Test
    fun `IN_PROGRESS 가 아니면 내 인증 상태와 무관하게 진입점이 닫힌다`() = runTest {
        fakeChallengeRepository.detail = detailWithMyVerification(verification(), status = "COMPLETED")
        val pendingState = createViewModel().data()
        assertFalse(pendingState.canVerify)
        assertEquals(MyMissionSlot.NONE, pendingState.myMissionSlot)

        fakeChallengeRepository.detail = detailWithMyVerification(
            verification(status = VerificationStatus.VERIFIED, photoUrl = MY_PHOTO_URL),
            status = "COMPLETED",
        )
        val verifiedState = createViewModel().data()
        assertFalse(verifiedState.canVerify)
        assertEquals(
            MyMissionSlot.MY_PHOTO,
            verifiedState.myMissionSlot,
            "마감 뒤에는 인증 완료 표시만 남고 재촬영은 붙지 않는다",
        )
    }

    @Test
    fun `내 미션 슬롯이 챌린지 상태와 me verification 의 조합으로 갈린다`() = runTest {
        fakeChallengeRepository.detail = detailWithMyVerification(verification())
        assertEquals(MyMissionSlot.VERIFY_CTA, createViewModel().data().myMissionSlot)

        fakeChallengeRepository.detail = detailWithMyVerification(
            verification(status = VerificationStatus.VERIFIED, photoUrl = MY_PHOTO_URL),
        )
        assertEquals(MyMissionSlot.MY_PHOTO_WITH_RETAKE, createViewModel().data().myMissionSlot)

        fakeChallengeRepository.detail = detailWithMyVerification(verification(status = VerificationStatus.FAILED))
        assertEquals(MyMissionSlot.NONE, createViewModel().data().myMissionSlot)

        fakeChallengeRepository.detail = detailWithMyVerification(
            verification(status = VerificationStatus.VERIFIED, photoUrl = MY_PHOTO_URL),
            status = "COMPLETED",
        )
        assertEquals(MyMissionSlot.MY_PHOTO, createViewModel().data().myMissionSlot)

        fakeChallengeRepository.detail = detailWithMyVerification(null, status = "PENDING")
        assertEquals(MyMissionSlot.NONE, createViewModel().data().myMissionSlot, "시작 전엔 인증 행이 없다")
    }

    @Test
    fun `AI 가 반려한 인증은 사진이 남아 내 카드에 그대로 그려진다`() = runTest {
        fakeChallengeRepository.detail = detailWithMyVerification(
            verification(status = VerificationStatus.FAILED, photoUrl = MY_PHOTO_URL, aiReason = AI_REASON),
            status = "COMPLETED",
        )

        val state = createViewModel().data()

        assertEquals(MyMissionSlot.MY_PHOTO, state.myMissionSlot)
        assertTrue(state.isMyPhotoVisible)
        assertEquals(MY_PHOTO_URL, state.me.verification?.photoUrl, "반려돼도 낸 사진은 남는다")
        assertFalse(state.canVerify, "판정은 마감 시점에 내려지므로 재촬영 창이 없다")
    }

    @Test
    fun `사진 없는 FAILED 는 미제출이라 슬롯이 비어 있다`() = runTest {
        fakeChallengeRepository.detail = detailWithMyVerification(
            verification(status = VerificationStatus.FAILED),
            status = "COMPLETED",
        )

        val state = createViewModel().data()

        assertEquals(MyMissionSlot.NONE, state.myMissionSlot)
        assertFalse(state.isMyPhotoVisible)
        assertNull(state.myPhotoCacheKey)
    }

    @Test
    fun `인증하기와 다시 찍기는 하단 바로 옮겨 내 카드엔 낸 사진만 남는다`() = runTest {
        assertFalse(createViewModel().data().isMyPhotoVisible, "인증 전엔 카드에 그릴 사진이 없다")

        fakeChallengeRepository.detail = detailWithMyVerification(
            verification(status = VerificationStatus.VERIFIED, photoUrl = MY_PHOTO_URL),
        )
        assertTrue(createViewModel().data().isMyPhotoVisible, "다시 찍을 수 있어도 낸 사진은 카드에 남는다")
    }

    // endregion

    // region 참가자별 pill·사진·사유

    @Test
    fun `기권자의 pill 은 인증 상태보다 기권이 먼저다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            participants = group(
                extra = listOf(participant(userId = 3, nickname = "소영", forfeited = true)),
            ),
        )

        val state = createViewModel().data()

        assertEquals(MissionPill.Forfeited, state.missionPillOf(state.participant(3)))
        assertEquals(
            MissionPill.Verification(VerificationStatus.PENDING),
            state.missionPillOf(state.participant(OPPONENT_USER_ID)),
        )
    }

    @Test
    fun `시작 뒤인데 인증 행이 없으면 pill 과 사진 슬롯이 없다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            status = "COMPLETED",
            participants = listOf(me(verification = null), opponent(verification = null)),
        )

        val state = createViewModel().data()

        assertNull(state.missionPillOf(state.versusOpponent))
        assertFalse(state.showPhotoSlotOf(state.versusOpponent))
    }

    @Test
    fun `기권자 카드에는 사진 슬롯이 없다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            participants = group(
                extra = listOf(participant(userId = 3, nickname = "소영", forfeited = true)),
            ),
        )

        val state = createViewModel().data()

        assertFalse(state.showPhotoSlotOf(state.participant(3)))
        assertTrue(state.showPhotoSlotOf(state.participant(OPPONENT_USER_ID)), "미인증이면 슬롯이 미인증 문구를 그린다")
    }

    @Test
    fun `AI 판정 사유는 사람별로 접두어가 붙은 표시 문구로 나온다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            status = "COMPLETED",
            participants = listOf(
                me(verification(status = VerificationStatus.FAILED, photoUrl = MY_PHOTO_URL, aiReason = AI_REASON)),
                opponent(
                    verification(
                        status = VerificationStatus.FAILED,
                        photoUrl = OPPONENT_PHOTO_URL,
                        aiReason = OPPONENT_AI_REASON,
                    ),
                ),
            ),
        )

        val state = createViewModel().data()

        assertEquals("$VERIFICATION_REJECTED_PREFIX$AI_REASON", state.myAiReasonText)
        assertEquals("$VERIFICATION_REJECTED_PREFIX$OPPONENT_AI_REASON", state.aiReasonTextOf(state.versusOpponent))
    }

    @Test
    fun `AI 판정 사유가 없으면 표시 문구도 null 이다`() = runTest {
        fakeChallengeRepository.detail = detailWithMyVerification(
            verification(status = VerificationStatus.VERIFIED, photoUrl = MY_PHOTO_URL),
        )

        val state = createViewModel().data()

        assertNull(state.myAiReasonText, "그릴 사유가 없으면 접두어만 남은 문구를 만들지 않는다")
        assertNull(state.aiReasonTextOf(state.versusOpponent))
    }

    @Test
    fun `탈퇴한 상대의 사진 삭제 표시가 그 사람 칸으로 실린다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            participants = listOf(
                me(verification(status = VerificationStatus.VERIFIED, photoUrl = MY_PHOTO_URL)),
                opponent(verification(status = VerificationStatus.VERIFIED, photoUrl = null, photoDeleted = true)),
            ),
        )

        val state = createViewModel().data()

        assertTrue(state.photoDeletedOf(state.versusOpponent))
        assertFalse(state.myPhotoDeleted)
    }

    @Test
    fun `인증했는데 URL 만 없는 칸은 삭제로 읽지 않는다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            participants = listOf(
                me(),
                opponent(verification(status = VerificationStatus.VERIFIED, photoUrl = null, photoDeleted = false)),
            ),
        )

        val state = createViewModel().data()

        assertFalse(state.photoDeletedOf(state.versusOpponent), "URL 유실은 탈퇴와 다른 신호로 남아야 한다")
    }

    @Test
    fun `인증 행이 없으면 사진이 삭제됐다고 단정하지 않는다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            status = "PENDING",
            participants = listOf(me(verification = null), opponent(verification = null)),
        )

        val state = createViewModel().data()

        assertFalse(state.myPhotoDeleted)
        assertFalse(state.photoDeletedOf(state.versusOpponent))
        assertNull(state.myPhotoCacheKey)
        assertNull(state.photoCacheKeyOf(state.versusOpponent))
    }

    // endregion

    // region 사진 캐시 키

    @Test
    fun `사진을 교체하면 URL 이 같아도 캐시 키가 달라진다`() = runTest {
        fakeChallengeRepository.detail = detailWithMyVerification(
            verification(status = VerificationStatus.VERIFIED, photoUrl = MY_PHOTO_URL, verifiedAt = VERIFIED_AT),
        )
        val viewModel = createViewModel()
        val before = viewModel.data().myPhotoCacheKey

        fakeChallengeRepository.detail = detailWithMyVerification(
            verification(status = VerificationStatus.VERIFIED, photoUrl = MY_PHOTO_URL, verifiedAt = REPLACED_VERIFIED_AT),
        )
        viewModel.retry()
        val replaced = viewModel.data()

        assertEquals(MY_PHOTO_URL, replaced.me.verification?.photoUrl, "교체돼도 사진 경로는 그대로다")
        assertNotEquals(before, replaced.myPhotoCacheKey, "경로가 같아도 키는 갈려야 한다")
    }

    @Test
    fun `인증 시각이 그대로면 캐시 키도 그대로다`() = runTest {
        fakeChallengeRepository.detail = detailWithMyVerification(
            verification(status = VerificationStatus.VERIFIED, photoUrl = MY_PHOTO_URL),
        )
        val viewModel = createViewModel()
        val before = viewModel.data().myPhotoCacheKey

        viewModel.retry()

        assertEquals(before, viewModel.data().myPhotoCacheKey, "안 바뀐 사진을 다시 받게 만들면 안 된다")
    }

    @Test
    fun `인증 시각이 없으면 캐시 키가 URL 로만 떨어진다`() = runTest {
        fakeChallengeRepository.detail = detailWithMyVerification(
            verification(status = VerificationStatus.VERIFIED, photoUrl = MY_PHOTO_URL, verifiedAt = null),
        )

        assertEquals(MY_PHOTO_URL, createViewModel().data().myPhotoCacheKey)
    }

    @Test
    fun `사진 URL 이 없으면 캐시 키도 null 이다`() = runTest {
        fakeChallengeRepository.detail = detailWithMyVerification(
            verification(status = VerificationStatus.VERIFIED, photoUrl = null, photoDeleted = true),
        )

        val state = createViewModel().data()

        assertNull(state.myPhotoCacheKey, "탈퇴로 지워진 사진에는 캐시에서 집을 대상이 없다")
        assertNull(state.photoCacheKeyOf(state.versusOpponent))
    }

    @Test
    fun `사람마다 캐시 키가 따로 갈리고 서로 섞이지 않는다`() = runTest {
        val thirdPhotoUrl = "/api/v1/challenges/42/photos/3"
        fakeChallengeRepository.detail = sampleDetail(
            participants = listOf(
                me(verification(status = VerificationStatus.VERIFIED, photoUrl = MY_PHOTO_URL, verifiedAt = VERIFIED_AT)),
                opponent(
                    verification(
                        status = VerificationStatus.VERIFIED,
                        photoUrl = OPPONENT_PHOTO_URL,
                        verifiedAt = REPLACED_VERIFIED_AT,
                    ),
                ),
                participant(
                    userId = 3,
                    nickname = "소영",
                    verification = verification(
                        status = VerificationStatus.VERIFIED,
                        photoUrl = thirdPhotoUrl,
                        verifiedAt = VERIFIED_AT,
                    ),
                ),
            ),
        )

        val state = createViewModel().data()

        assertEquals("$MY_PHOTO_URL|$VERIFIED_AT", state.myPhotoCacheKey)
        assertEquals("$MY_PHOTO_URL|$VERIFIED_AT", state.photoCacheKeyOf(state.me))
        assertEquals("$OPPONENT_PHOTO_URL|$REPLACED_VERIFIED_AT", state.photoCacheKeyOf(state.participant(OPPONENT_USER_ID)))
        assertEquals("$thirdPhotoUrl|$VERIFIED_AT", state.photoCacheKeyOf(state.participant(3)))
    }

    // endregion

    // region 기권

    @Test
    fun `마감 전 IN_PROGRESS 이고 내 인증이 없으면 기권 진입점이 열린다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(deadline = FUTURE_DEADLINE)

        val state = createViewModel().data()

        assertTrue(state.canForfeit)
        assertTrue(state.isForfeitVisible)
        assertEquals(MyMissionSlot.VERIFY_CTA, state.myMissionSlot)

        viewModelStore.clear()
    }

    @Test
    fun `마감 전 내가 인증하면 기권 진입점이 닫히고 그 자리가 다시 찍기로 바뀐다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            deadline = FUTURE_DEADLINE,
            participants = listOf(
                me(verification = verification(status = VerificationStatus.VERIFIED, photoUrl = MY_PHOTO_URL)),
                opponent(),
            ),
        )

        val state = createViewModel().data()

        assertFalse(state.canForfeit)
        assertFalse(state.isForfeitVisible)
        assertEquals(MyMissionSlot.MY_PHOTO_WITH_RETAKE, state.myMissionSlot)
        assertEquals(DetailPrimaryAction.RETAKE, state.primaryAction)

        viewModelStore.clear()
    }

    @Test
    fun `기권 진입점과 다시 찍기는 어떤 상태에서도 동시에 보이지 않는다`() = runTest {
        val myStatuses = listOf(
            VerificationStatus.PENDING,
            VerificationStatus.VERIFIED,
            VerificationStatus.FAILED,
            null,
        )

        for (challengeStatus in listOf("IN_PROGRESS", "COMPLETED")) {
            for (myStatus in myStatuses) {
                fakeChallengeRepository.detail = sampleDetail(
                    status = challengeStatus,
                    deadline = FUTURE_DEADLINE,
                    participants = listOf(
                        me(
                            verification = myStatus?.let {
                                verification(
                                    status = it,
                                    photoUrl = MY_PHOTO_URL.takeIf { _ -> it == VerificationStatus.VERIFIED },
                                )
                            },
                        ),
                        opponent(),
                    ),
                )

                val state = createViewModel().data()

                assertFalse(
                    state.isForfeitVisible && state.primaryAction == DetailPrimaryAction.RETAKE,
                    "challengeStatus=$challengeStatus / myStatus=$myStatus 에서 둘이 함께 열렸다",
                )
                viewModelStore.clear()
            }
        }
    }

    @Test
    fun `COMPLETED 면 기권 진입점이 닫힌다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(status = "COMPLETED")

        val state = createViewModel().data()
        assertFalse(state.canForfeit)
        assertFalse(state.isForfeitVisible)
    }

    @Test
    fun `남은 사람이 1명이면 기권 다이얼로그는 기존 문구다`() = runTest {
        val viewModel = createViewModel()

        assertEquals(FORFEIT_DIALOG_MESSAGE, viewModel.data().forfeitDialogMessage)
        assertEquals("기권하면 이 챌린지는 바로 끝나고, 상대가 이겨요. 되돌릴 수 없어요.", FORFEIT_DIALOG_MESSAGE)

        viewModel.requestForfeit()

        assertEquals(ChallengeDetailModalEffect.ConfirmForfeit(FORFEIT_DIALOG_MESSAGE), viewModel.modalEffect.value)
        assertEquals(0, fakeChallengeRepository.forfeitCallCount, "확인 전에는 요청이 나가지 않는다")
    }

    @Test
    fun `이미 기권한 사람을 빼고 남은 사람이 1명이면 기존 문구다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            participants = group(
                extra = listOf(
                    participant(userId = 3, nickname = "소영", forfeited = true, outcome = ChallengeOutcome.LOSE),
                ),
            ),
        )

        assertEquals(FORFEIT_DIALOG_MESSAGE, createViewModel().data().forfeitDialogMessage)
    }

    @Test
    fun `남은 사람이 2명 이상이면 나머지 인원을 말하는 문구다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            participants = group(
                extra = listOf(
                    participant(userId = 3, nickname = "소영"),
                    participant(userId = 4, nickname = "현우"),
                    participant(userId = 5, nickname = "태호", forfeited = true, outcome = ChallengeOutcome.LOSE),
                ),
            ),
        )
        val viewModel = createViewModel()
        val expected = "기권하면 나는 바로 패배로 확정되고, 나머지 3명은 계속 진행해요. 되돌릴 수 없어요."

        assertEquals(expected, viewModel.data().forfeitDialogMessage)

        viewModel.requestForfeit()

        assertEquals(ChallengeDetailModalEffect.ConfirmForfeit(expected), viewModel.modalEffect.value)
    }

    @Test
    fun `확인하면 기권 요청이 나가고 다이얼로그가 닫힌다`() = runTest {
        val viewModel = createViewModel()
        viewModel.requestForfeit()

        viewModel.forfeit()

        assertEquals(1, fakeChallengeRepository.forfeitCallCount)
        assertEquals(ChallengeDetailModalEffect.Hidden, viewModel.modalEffect.value)
    }

    @Test
    fun `다이얼로그를 닫으면 요청이 나가지 않는다`() = runTest {
        val viewModel = createViewModel()
        viewModel.requestForfeit()

        viewModel.dismiss()

        assertEquals(ChallengeDetailModalEffect.Hidden, viewModel.modalEffect.value)
        assertEquals(0, fakeChallengeRepository.forfeitCallCount)
    }

    @Test
    fun `요청이 나가 있는 동안 다시 확정해도 요청은 한 번만 나간다`() = runTest {
        fakeChallengeRepository.forfeitDelayMillis = 1_000
        val viewModel = createViewModel()

        viewModel.forfeit()
        viewModel.forfeit()

        assertEquals(1, fakeChallengeRepository.forfeitCallCount)
    }

    @Test
    fun `기권에 성공하면 상세를 다시 조회한다`() = runTest {
        val viewModel = createViewModel()
        assertEquals(1, fakeChallengeRepository.detailCallCount)

        viewModel.forfeit()

        assertEquals(2, fakeChallengeRepository.detailCallCount)
    }

    @Test
    fun `기권에 실패하면 메시지를 흘리고 그래도 상세를 다시 조회한다`() = runTest {
        fakeChallengeRepository.forfeitError = "이미 인증을 완료한 챌린지입니다."
        val viewModel = createViewModel()

        val messages = mutableListOf<String>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiEffect.collect { effect ->
                messages += assertIs<ChallengeDetailUiEffect.ShowMessage>(effect).message
            }
        }

        viewModel.forfeit()

        assertEquals(listOf("이미 인증을 완료한 챌린지입니다."), messages)
        assertEquals(2, fakeChallengeRepository.detailCallCount)
    }

    @Test
    fun `기권 요청이 나가 있는 동안 진입점이 잠긴다`() = runTest {
        fakeChallengeRepository.forfeitDelayMillis = 1_000
        val viewModel = createViewModel()

        viewModel.forfeit()

        val forfeiting = viewModel.data()
        assertTrue(forfeiting.isForfeiting)
        assertEquals(MY_MISSION, forfeiting.me.mission, "계약서는 그대로 보여야 한다")

        advanceUntilIdle()
        assertFalse(viewModel.data().isForfeiting)
    }

    @Test
    fun `내가 기권했으면 안내가 내 시점으로 나온다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            status = "COMPLETED",
            participants = listOf(me(outcome = ChallengeOutcome.LOSE, forfeited = true), opponent()),
        )

        assertEquals(FORFEIT_BY_ME_TEXT, createViewModel().data().forfeitNoticeText)
    }

    @Test
    fun `그룹에서도 내가 기권했으면 헤더 안내가 붙는다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            participants = group(
                me = me(outcome = ChallengeOutcome.LOSE, forfeited = true),
                extra = listOf(participant(userId = 3, nickname = "소영")),
            ),
        )

        assertEquals(FORFEIT_BY_ME_TEXT, createViewModel().data().forfeitNoticeText)
    }

    @Test
    fun `2명에서 상대가 기권했으면 안내가 상대 실명으로 나온다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            status = "COMPLETED",
            participants = listOf(me(outcome = ChallengeOutcome.WIN), opponent(forfeited = true)),
        )

        assertEquals(
            "$OPPONENT_NICKNAME$FORFEIT_BY_OTHER_SUFFIX",
            createViewModel().data().forfeitNoticeText,
        )
    }

    @Test
    fun `그룹에서 남이 기권하면 헤더 안내 없이 미션 카드 pill 이 말한다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            participants = group(
                extra = listOf(
                    participant(userId = 3, nickname = "소영", forfeited = true, outcome = ChallengeOutcome.LOSE),
                ),
            ),
        )

        val state = createViewModel().data()

        assertNull(state.forfeitNoticeText)
        assertEquals(MissionPill.Forfeited, state.missionPillOf(state.participant(3)))
    }

    @Test
    fun `기권이 아니면 안내가 붙지 않는다`() = runTest {
        fakeChallengeRepository.detail = completedDetail(ChallengeOutcome.WIN)

        assertNull(createViewModel().data().forfeitNoticeText)
    }

    // endregion

    // region 시작 대기 fixture

    private fun meAsChallenger() = participant(
        userId = MY_USER_ID,
        nickname = MY_NICKNAME,
        isMe = true,
        isChallenger = true,
        mission = MY_MISSION,
        verification = null,
    )

    private fun signedInvitee(userId: Long, nickname: String) =
        participant(userId = userId, nickname = nickname, verification = null)

    private fun waitingParticipant(userId: Long, nickname: String) = participant(
        userId = userId,
        nickname = nickname,
        response = ParticipantResponse.WAITING,
        mission = null,
        signature = null,
        signedAt = null,
        verification = null,
    )

    private fun rejectedParticipant(userId: Long, nickname: String) = participant(
        userId = userId,
        nickname = nickname,
        response = ParticipantResponse.REJECTED,
        mission = null,
        signature = null,
        signedAt = null,
        verification = null,
    )

    /** 신청자인 나 + 서명 민수 + 대기 지연·현우 + 거절 소영. */
    private fun challengerRoster() = listOf(
        meAsChallenger(),
        signedInvitee(3, "민수"),
        waitingParticipant(4, "지연"),
        waitingParticipant(5, "현우"),
        rejectedParticipant(6, "소영"),
    )

    private fun pendingDetail(
        participants: List<ChallengeParticipant> = challengerRoster(),
        canStartNow: Boolean = false,
    ) = sampleDetail(
        status = "PENDING",
        participants = participants,
        canStartNow = canStartNow,
        contract = Contract(content = "영혼의 맹세", isFinalized = false),
    )

    // endregion

    // region 응답 pill

    @Test
    fun `시작 대기면 미션 카드 pill 이 응답 pill 이고 신청자를 가른다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail()

        val state = createViewModel().data()

        assertEquals(
            MissionPill.Response(ParticipantResponse.SIGNED, isChallenger = true),
            state.missionPillOf(state.me),
        )
        assertEquals(
            MissionPill.Response(ParticipantResponse.SIGNED, isChallenger = false),
            state.missionPillOf(state.participant(3)),
        )
        assertEquals(
            MissionPill.Response(ParticipantResponse.WAITING, isChallenger = false),
            state.missionPillOf(state.participant(4)),
        )
    }

    @Test
    fun `시작 대기의 거절자 응답 pill 은 거절이다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail()

        val state = createViewModel().data()

        assertEquals(
            MissionPill.Response(ParticipantResponse.REJECTED, isChallenger = false),
            state.missionPillOf(state.participant(6)),
        )
    }

    @Test
    fun `시작 대기가 아니면 응답 pill 대신 인증 pill 이다`() = runTest {
        val state = createViewModel().data()

        assertEquals(
            MissionPill.Verification(VerificationStatus.PENDING),
            state.missionPillOf(state.versusOpponent),
        )
    }

    // endregion

    // region 참가 현황

    @Test
    fun `참가 현황은 시작 대기에서만 나온다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail()
        assertTrue(createViewModel().data().isPending)

        fakeChallengeRepository.detail = sampleDetail(status = "IN_PROGRESS")
        assertFalse(createViewModel().data().isPending)

        fakeChallengeRepository.detail = completedDetail(ChallengeOutcome.WIN)
        assertFalse(createViewModel().data().isPending)
    }

    @Test
    fun `참가 현황 서명 수의 분모는 거절자를 포함한 전원이다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail()

        assertEquals("2/5명 서명", createViewModel().data().participationCountText)
    }

    @Test
    fun `참가 현황에서 거절자만 거절 행으로 그린다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail()

        val state = createViewModel().data()

        assertEquals(
            listOf(6L),
            state.detail.participants.filter(state::isRejected).map { it.userId },
        )
        assertEquals(MY_LABEL, state.displayNameOf(state.me))
    }

    @Test
    fun `내가 신청자면 지금 시작할 수도 있다고 말한다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail()

        val state = createViewModel().data()

        assertEquals(START_CONDITION_CHALLENGER_TEXT, state.startConditionText)
    }

    @Test
    fun `내가 수락자면 신청자 이름으로 말한다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail(
            participants = listOf(me(verification = null), opponent(verification = null), waitingParticipant(3, "지연")),
        )

        assertEquals(
            "모두 응답하거나 ${OPPONENT_NICKNAME}님이 시작하면 시작돼요.",
            createViewModel().data().startConditionText,
        )
    }

    @Test
    fun `1대1 보낸 도전장도 그룹과 같은 시작 조건 문구를 쓴다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail(
            participants = listOf(meAsChallenger(), waitingParticipant(OPPONENT_USER_ID, OPPONENT_NICKNAME)),
        )

        val state = createViewModel().data()

        assertTrue(state.isPending)
        assertEquals("1/2명 서명", state.participationCountText)
        assertEquals(START_CONDITION_CHALLENGER_TEXT, state.startConditionText)
    }

    @Test
    fun `시작 대기 참가 행은 나와 거절자를 포함한 전원이고 서명 현황을 단다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail()

        val state = createViewModel().data()

        assertEquals(listOf(MY_USER_ID, 3L, 4L, 5L, 6L), state.participantRows.map { it.userId })
        assertEquals(PARTICIPATION_TITLE, state.participantRowsTitle)
        assertEquals("2/5명 서명", state.participantRowsCountText)
    }

    @Test
    fun `시작 대기 행의 미션 자리는 거절이면 참여하지 않아요이고 미수락이면 자리표시다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail()

        val state = createViewModel().data()

        assertEquals(MY_MISSION, state.rowMissionTextOf(state.me))
        assertEquals(PENDING_MISSION_TEXT, state.rowMissionTextOf(state.participant(4)))
        assertEquals(REJECTED_MISSION_TEXT, state.rowMissionTextOf(state.participant(6)))
        assertTrue(state.isAvatarDimmed(state.participant(6)))
        assertFalse(state.isAvatarDimmed(state.participant(4)))
    }

    @Test
    fun `시작 뒤 참가 행은 나와 거절자를 뺀 다른 당사자이고 1대1 은 상대라고 부른다`() = runTest {
        val oneOnOne = createViewModel().data()
        assertEquals(listOf(OPPONENT_USER_ID), oneOnOne.participantRows.map { it.userId })
        assertEquals(OPPONENT_TITLE, oneOnOne.participantRowsTitle)
        assertNull(oneOnOne.participantRowsCountText)

        fakeChallengeRepository.detail = sampleDetail(
            participants = group(
                extra = listOf(
                    participant(userId = 3, nickname = "소영", forfeited = true),
                    rejectedParticipant(4, "현우"),
                ),
            ),
        )
        val group = createViewModel().data()
        assertEquals(listOf(OPPONENT_USER_ID, 3L), group.participantRows.map { it.userId })
        assertEquals(GROUP_PARTICIPANTS_TITLE, group.participantRowsTitle)
        assertTrue(group.isAvatarDimmed(group.participant(3)), "기권자 아바타는 흐리다")
    }

    @Test
    fun `시작 대기 히어로는 시작 전과 서명 수와 마감 절대 시각을 말한다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail()
        val group = createViewModel().data()
        assertEquals("시작 전 · 4명이 함께해요", group.heroLabelText, "거절자는 함께하는 인원에서 빠진다")
        assertEquals("2/5", group.signedCountText)
        assertEquals("마감 1/1 24:00", group.heroDeadlineText)

        fakeChallengeRepository.detail = pendingDetail(
            participants = listOf(meAsChallenger(), waitingParticipant(OPPONENT_USER_ID, OPPONENT_NICKNAME)),
        )
        assertEquals("시작 전 · 나 vs $OPPONENT_NICKNAME", createViewModel().data().heroLabelText)
    }

    @Test
    fun `시작 뒤 히어로 라벨에는 시작 전이 붙지 않는다`() = runTest {
        assertEquals("나 vs $OPPONENT_NICKNAME", createViewModel().data().heroLabelText)

        fakeChallengeRepository.detail = sampleDetail(
            participants = group(extra = listOf(participant(userId = 3, nickname = "소영"))),
        )
        assertEquals("3명이 함께해요", createViewModel().data().heroLabelText)
    }

    // endregion

    // region 지금 시작

    @Test
    fun `지금 시작 바는 canStartNow 가 참이면 보인다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail(canStartNow = true)

        assertTrue(createViewModel().data().canStartNow)
    }

    @Test
    fun `조건상 가능해 보여도 canStartNow 가 거짓이면 바를 그리지 않는다`() = runTest {
        // 신청자 · 남은 사람끼리 · 시작 대기 · 서명 2명 · 대기 2명 — 앱이 조건을 세우면 참이 될 픽스처
        fakeChallengeRepository.detail = pendingDetail(canStartNow = false)

        assertFalse(createViewModel().data().canStartNow)
    }

    @Test
    fun `조건과 어긋나 보여도 canStartNow 가 참이면 바를 그린다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail(
            participants = listOf(me(verification = null), opponent(verification = null), waitingParticipant(3, "지연")),
            canStartNow = true,
        )

        assertTrue(createViewModel().data().canStartNow)
    }

    @Test
    fun `지금 시작 바 문구는 거절자를 빼고 서명 수와 대기 수로 만든다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail(canStartNow = true)

        val state = createViewModel().data()

        assertEquals("2명 모임 · 2명 응답 대기", state.startNowSummaryText)
        assertEquals("지금 2명으로 시작", state.startNowButtonText)
    }

    @Test
    fun `지금 시작을 누르면 함께 시작과 빠지는 사람 명단으로 시트를 띄운다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail(canStartNow = true)
        val viewModel = createViewModel()

        viewModel.requestStartNow()

        val sheet = assertIs<ChallengeDetailModalEffect.ConfirmStartNow>(viewModel.modalEffect.value)
        assertEquals(listOf(MY_USER_ID, 3L), sheet.starters.map { it.userId })
        assertEquals(listOf(4L, 5L), sheet.leavers.map { it.userId }, "거절자는 어느 쪽에도 없다")
        assertEquals("함께 시작 2명", sheet.startersTitle)
        assertEquals("빠지는 사람 2명", sheet.leaversTitle)
        assertEquals("2명으로 시작", sheet.confirmLabel)
        assertEquals(MY_LABEL, sheet.displayNameOf(sheet.starters.first()))
        assertEquals(0, fakeChallengeRepository.startCallCount, "확인 전에는 요청이 나가지 않는다")
    }

    @Test
    fun `시트를 닫으면 시작 요청이 나가지 않는다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail(canStartNow = true)
        val viewModel = createViewModel()
        viewModel.requestStartNow()

        viewModel.dismiss()

        assertEquals(ChallengeDetailModalEffect.Hidden, viewModel.modalEffect.value)
        assertEquals(0, fakeChallengeRepository.startCallCount)
    }

    @Test
    fun `확정하면 시작 요청이 나가고 시트가 닫힌다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail(canStartNow = true)
        val viewModel = createViewModel()
        viewModel.requestStartNow()

        viewModel.startNow()

        assertEquals(1, fakeChallengeRepository.startCallCount)
        assertEquals(ChallengeDetailModalEffect.Hidden, viewModel.modalEffect.value)
    }

    @Test
    fun `시작에 성공하면 상세를 다시 조회한다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail(canStartNow = true)
        val viewModel = createViewModel()
        assertEquals(1, fakeChallengeRepository.detailCallCount)

        viewModel.startNow()

        assertEquals(2, fakeChallengeRepository.detailCallCount)
    }

    @Test
    fun `시작에 실패하면 메시지를 흘리고 재조회로 낡은 바를 걷어 낸다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail(canStartNow = true)
        fakeChallengeRepository.startError = "지금 시작할 수 없는 챌린지예요"
        val viewModel = createViewModel()

        val messages = mutableListOf<String>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiEffect.collect { effect ->
                messages += assertIs<ChallengeDetailUiEffect.ShowMessage>(effect).message
            }
        }
        // 그사이 다른 사람이 응답해 서버가 더는 시작을 허용하지 않는다
        fakeChallengeRepository.detail = pendingDetail(canStartNow = false)

        viewModel.startNow()

        assertEquals(listOf("지금 시작할 수 없는 챌린지예요"), messages)
        assertEquals(2, fakeChallengeRepository.detailCallCount)
        assertFalse(viewModel.data().canStartNow)
    }

    @Test
    fun `시작 요청이 나가 있는 동안 다시 확정해도 요청은 한 번만 나가고 버튼이 잠긴다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail(canStartNow = true)
        fakeChallengeRepository.startDelayMillis = 1_000
        val viewModel = createViewModel()

        viewModel.startNow()
        viewModel.startNow()

        assertEquals(1, fakeChallengeRepository.startCallCount)
        assertTrue(viewModel.data().isStarting)

        advanceUntilIdle()
        assertFalse(viewModel.data().isStarting)
    }

    // endregion

    // region 포인트 내기

    @Test
    fun `포인트 내기 계약서는 1인당 금액과 판돈과 정산 문장을 그린다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(bet = Bet.Point(10_000), pot = 20_000, settlementSentence = "정산 문장")

        val state = createViewModel().data()

        assertEquals("1인당 10,000 포인트", state.betText)
        assertEquals("판돈", state.potLabelText)
        assertEquals("20,000 포인트", state.potText)
        assertEquals("정산 문장", state.detail.settlementSentence)
    }

    @Test
    fun `시작 대기 판돈 라벨은 서명한 사람 몫이라고 말한다`() = runTest {
        fakeChallengeRepository.detail = pendingDetail().copy(bet = Bet.Point(10_000), pot = 20_000)

        val state = createViewModel().data()

        assertEquals("지금 판돈 · 서명한 사람 몫", state.potLabelText)
        assertEquals("1인당 10,000 포인트 · 지금 판돈 20,000 포인트", state.contractSummaryText)
    }

    @Test
    fun `접힌 계약서 요약은 내기와 판돈만 말하고 새로 계산하지 않는다`() = runTest {
        assertEquals("진 사람이 커피 사기", createViewModel().data().contractSummaryText)

        fakeChallengeRepository.detail = sampleDetail(bet = Bet.Point(10_000), pot = 20_000)
        val point = createViewModel().data()
        assertEquals("1인당 10,000 포인트 · 판돈 20,000 포인트", point.contractSummaryText)
        assertTrue(point.isPointBet)

        fakeChallengeRepository.detail = sampleDetail(bet = Bet.Point(10_000), pot = null)
        assertEquals("1인당 10,000 포인트", createViewModel().data().contractSummaryText, "판돈이 없으면 지어내지 않는다")
    }

    @Test
    fun `텍스트 내기는 판돈과 받은 포인트가 없다`() = runTest {
        val state = createViewModel().data()

        assertEquals("커피 사기", state.betText)
        assertNull(state.potText)
        assertNull(state.myPayoutText)
    }

    @Test
    fun `정산 후 내가 받은 포인트는 양수면 부호를 붙이고 0 은 그대로다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            status = "COMPLETED",
            bet = Bet.Point(10_000),
            pot = 20_000,
            participants = listOf(me(outcome = ChallengeOutcome.WIN).copy(payout = 20_000), opponent().copy(payout = 0)),
        )
        val winner = createViewModel().data()
        assertEquals("+20,000", winner.myPayoutText)
        assertTrue(winner.isMyPayoutPositive)

        fakeChallengeRepository.detail = sampleDetail(
            status = "COMPLETED",
            bet = Bet.Point(10_000),
            pot = 20_000,
            participants = listOf(me(outcome = ChallengeOutcome.LOSE).copy(payout = 0), opponent().copy(payout = 20_000)),
        )
        val loser = createViewModel().data()
        assertEquals("0", loser.myPayoutText)
        assertFalse(loser.isMyPayoutPositive)
    }

    @Test
    fun `포인트 내기 기권 다이얼로그는 돌려받지 못한다는 문장을 덧붙인다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(bet = Bet.Point(10_000), pot = 20_000)

        assertEquals(
            "$FORFEIT_DIALOG_MESSAGE 걸었던 포인트는 돌려받지 못해요.",
            createViewModel().data().forfeitDialogMessage,
        )
    }

    @Test
    fun `포인트 그룹 결과는 받은 사람마다 서버 금액을 붙이고 띠는 판돈을 나눴다고 말한다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            status = "COMPLETED",
            bet = Bet.Point(1_000),
            pot = 5_000,
            participants = listOf(
                me(outcome = ChallengeOutcome.WIN).copy(payout = 1_668),
                opponent().copy(outcome = ChallengeOutcome.WIN, payout = 1_666),
                participant(userId = 3, nickname = "소영", outcome = ChallengeOutcome.WIN, payout = 1_666),
                participant(userId = 4, nickname = "현우", outcome = ChallengeOutcome.LOSE, payout = 0),
                participant(userId = 5, nickname = "태호", outcome = ChallengeOutcome.LOSE, forfeited = true, payout = 0),
            ),
        )

        val state = createViewModel().data()

        assertEquals("판돈 5,000 포인트를 나눠 가졌어요", state.groupResult?.betDirectionText)
        assertEquals(
            listOf("+1,668", "+1,666", "+1,666", null, null),
            state.parties.map(state::groupPayoutTextOf),
        )
    }

    @Test
    fun `포인트 그룹 결과에 받은 사람이 없으면 판돈이 사라졌다고 말한다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            status = "COMPLETED",
            bet = Bet.Point(10_000),
            pot = 30_000,
            participants = listOf(
                me(outcome = ChallengeOutcome.BOTH_LOSE).copy(payout = 0),
                opponent().copy(outcome = ChallengeOutcome.BOTH_LOSE, payout = 0),
                participant(userId = 3, nickname = "소영", outcome = ChallengeOutcome.BOTH_LOSE, payout = 0),
            ),
        )

        assertEquals("받을 사람이 없어 판돈 30,000 포인트가 사라졌어요", createViewModel().data().groupResult?.betDirectionText)
    }

    @Test
    fun `포인트 그룹 결과에 서버 판돈이 없으면 띠 문구를 빼고 0 으로 지어내지 않는다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            status = "COMPLETED",
            bet = Bet.Point(10_000),
            pot = null,
            participants = listOf(
                me(outcome = ChallengeOutcome.WIN).copy(payout = 15_000),
                opponent().copy(outcome = ChallengeOutcome.WIN, payout = 15_000),
                participant(userId = 3, nickname = "소영", outcome = ChallengeOutcome.LOSE, payout = 0),
            ),
        )

        val result = createViewModel().data().groupResult

        assertIs<GroupResultSplit.WinLose>(result?.split)
        assertNull(result?.betDirectionText)
    }

    // endregion

    // region 그룹 결과

    private fun completedGroupDetail(participants: List<ChallengeParticipant>) = sampleDetail(
        status = "COMPLETED",
        participants = participants,
        bet = Bet.Text("치킨 사기"),
    )

    @Test
    fun `이긴 사람이 있으면 2열이고 진 사람에 기권자가 들어간다`() = runTest {
        fakeChallengeRepository.detail = completedGroupDetail(
            listOf(
                me(outcome = ChallengeOutcome.WIN),
                opponent().copy(outcome = ChallengeOutcome.WIN),
                participant(userId = 3, nickname = "소영", outcome = ChallengeOutcome.LOSE),
                participant(userId = 4, nickname = "현우", outcome = ChallengeOutcome.LOSE, forfeited = true),
                rejectedParticipant(5, "태호"),
            ),
        )

        val result = createViewModel().data().groupResult
        val split = assertIs<GroupResultSplit.WinLose>(result?.split)

        assertEquals(listOf(MY_USER_ID, OPPONENT_USER_ID), split.winners.map { it.userId })
        assertEquals(listOf(3L, 4L), split.losers.map { it.userId }, "거절자는 결과에 없다")
        assertEquals("이긴 사람 2", split.winnersTitle)
        assertEquals("진 사람 2", split.losersTitle)
        assertTrue(split.losers.first { it.userId == 4L }.forfeited)
    }

    @Test
    fun `이긴 사람이 있으면 내기 방향은 진 사람들에서 이긴 사람들로 향한다`() = runTest {
        fakeChallengeRepository.detail = completedGroupDetail(
            listOf(
                me(outcome = ChallengeOutcome.WIN),
                opponent().copy(outcome = ChallengeOutcome.WIN),
                participant(userId = 3, nickname = "소영", outcome = ChallengeOutcome.LOSE),
                participant(userId = 4, nickname = "현우", outcome = ChallengeOutcome.LOSE, forfeited = true),
            ),
        )

        assertEquals(
            "소영·현우 → $MY_LABEL·$OPPONENT_NICKNAME · 치킨 사기",
            createViewModel().data().groupResult?.betDirectionText,
        )
    }

    @Test
    fun `이긴 사람 없이 무승부면 무승부 칸과 기권 칸으로 나뉘고 기권자도 내기를 면제받는다`() = runTest {
        fakeChallengeRepository.detail = completedGroupDetail(
            listOf(
                me(outcome = ChallengeOutcome.DRAW),
                opponent().copy(outcome = ChallengeOutcome.DRAW),
                participant(userId = 3, nickname = "소영", outcome = ChallengeOutcome.DRAW),
                participant(userId = 4, nickname = "현우", outcome = ChallengeOutcome.LOSE, forfeited = true),
            ),
        )

        val result = createViewModel().data().groupResult
        val split = assertIs<GroupResultSplit.Draw>(result?.split)

        assertEquals(listOf(MY_USER_ID, OPPONENT_USER_ID, 3L), split.drawn.map { it.userId })
        assertEquals(listOf(4L), split.forfeiters.map { it.userId })
        assertEquals(NO_WINNER_BET_TEXT, result?.betDirectionText)
    }

    @Test
    fun `전원 패배면 기권자를 뺀 명단과 기권 칸으로 나뉜다`() = runTest {
        fakeChallengeRepository.detail = completedGroupDetail(
            listOf(
                me(outcome = ChallengeOutcome.BOTH_LOSE),
                opponent().copy(outcome = ChallengeOutcome.BOTH_LOSE),
                participant(userId = 3, nickname = "소영", outcome = ChallengeOutcome.BOTH_LOSE),
                participant(userId = 4, nickname = "현우", outcome = ChallengeOutcome.LOSE, forfeited = true),
            ),
        )

        val result = createViewModel().data().groupResult
        val split = assertIs<GroupResultSplit.AllLose>(result?.split)

        assertEquals(listOf(MY_USER_ID, OPPONENT_USER_ID, 3L), split.losers.map { it.userId })
        assertEquals(listOf(4L), split.forfeiters.map { it.userId })
        assertEquals(NO_WINNER_BET_TEXT, result?.betDirectionText)
    }

    @Test
    fun `기권자가 없으면 기권 칸이 비어 있다`() = runTest {
        fakeChallengeRepository.detail = completedGroupDetail(
            listOf(
                me(outcome = ChallengeOutcome.DRAW),
                opponent().copy(outcome = ChallengeOutcome.DRAW),
                participant(userId = 3, nickname = "소영", outcome = ChallengeOutcome.DRAW),
            ),
        )

        val split = assertIs<GroupResultSplit.Draw>(createViewModel().data().groupResult?.split)

        assertTrue(split.forfeiters.isEmpty())
    }

    @Test
    fun `결과 카드는 1대1 에서 그리지 않는다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            status = "COMPLETED",
            participants = listOf(me(outcome = ChallengeOutcome.WIN), opponent().copy(outcome = ChallengeOutcome.LOSE)),
        )

        assertNull(createViewModel().data().groupResult)
    }

    @Test
    fun `결과 카드는 판정 전에는 그리지 않는다`() = runTest {
        val participants = group(
            extra = listOf(participant(userId = 3, nickname = "소영", outcome = ChallengeOutcome.LOSE, forfeited = true)),
        )

        fakeChallengeRepository.detail = sampleDetail(status = "IN_PROGRESS", participants = participants)
        assertNull(createViewModel().data().groupResult, "진행 중 기권자의 즉시 LOSE 만으로는 그리지 않는다")

        fakeChallengeRepository.detail = sampleDetail(status = "COMPLETED", participants = participants)
        assertNull(createViewModel().data().groupResult, "내 outcome 이 아직 없으면 그리지 않는다")
    }

    @Test
    fun `결과 칸은 인증 상태가 아니라 outcome 만 본다`() = runTest {
        fakeChallengeRepository.detail = completedGroupDetail(
            listOf(
                me(verification = verification(VerificationStatus.FAILED), outcome = ChallengeOutcome.WIN),
                opponent(verification = verification(VerificationStatus.VERIFIED, photoUrl = OPPONENT_PHOTO_URL))
                    .copy(outcome = ChallengeOutcome.LOSE),
                participant(
                    userId = 3,
                    nickname = "소영",
                    verification = verification(VerificationStatus.VERIFIED, photoUrl = "/api/v1/challenges/42/photos/3"),
                    outcome = ChallengeOutcome.LOSE,
                ),
            ),
        )

        val split = assertIs<GroupResultSplit.WinLose>(createViewModel().data().groupResult?.split)

        assertEquals(listOf(MY_USER_ID), split.winners.map { it.userId })
        assertEquals(listOf(OPPONENT_USER_ID, 3L), split.losers.map { it.userId })
    }

    // endregion

    // region 마감 경계

    @Test
    fun `마감 1분 전이면 마감 전으로 보고 남은 시간이 나온다`() {
        val headline = headlineDisplay(
            result = null,
            deadline = EXCLUSIVE_END_DEADLINE,
            now = ONE_MINUTE_BEFORE_EXCLUSIVE_END,
            isGroupLayout = false,
        )

        assertFalse(headline.isDeadlinePassed)
        assertEquals(HeadlineTone.URGENT, headline.tone)
        assertEquals(DEADLINE_REMAINING_PREFIX + headline.remainingText, headline.text)
    }

    @Test
    fun `마감 시각 정각이면 마감이 지난 것으로 본다`() {
        val headline = headlineDisplay(
            result = null,
            deadline = EXCLUSIVE_END_DEADLINE,
            now = EXCLUSIVE_END_DEADLINE,
            isGroupLayout = false,
        )

        assertTrue(headline.isDeadlinePassed)
        assertEquals(HeadlineTone.NEUTRAL, headline.tone)
        assertNull(headline.remainingText)
    }

    @Test
    fun `결과가 먼저 나와도 마감 여부와 남은 시간은 같은 시각으로 잰다`() {
        val before = headlineDisplay(
            result = ChallengeOutcome.LOSE,
            deadline = EXCLUSIVE_END_DEADLINE,
            now = ONE_MINUTE_BEFORE_EXCLUSIVE_END,
            isGroupLayout = true,
        )
        val after = headlineDisplay(
            result = ChallengeOutcome.LOSE,
            deadline = EXCLUSIVE_END_DEADLINE,
            now = EXCLUSIVE_END_DEADLINE,
            isGroupLayout = true,
        )

        assertEquals(RESULT_LOSE_TEXT, before.text)
        assertFalse(before.isDeadlinePassed)
        assertTrue(before.remainingText != null)
        assertTrue(after.isDeadlinePassed)
        assertNull(after.remainingText)
    }

    @Test
    fun `마감이 지나면 Data 의 마감 판단도 헤드라인과 같다`() = runTest {
        val state = createViewModel().data()

        assertTrue(state.isDeadlinePassed)
        assertEquals(DEADLINE_AWAITING_JUDGEMENT_TEXT, state.headline.text)
    }

    @Test
    fun `마감 전이면 Data 의 마감 판단도 헤드라인과 같다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(deadline = FUTURE_DEADLINE)

        val state = createViewModel().data()

        assertFalse(state.isDeadlinePassed)
        assertEquals(HeadlineTone.URGENT, state.headline.tone)

        viewModelStore.clear()
    }

    // endregion

    // region 히어로

    @Test
    fun `시작 대기면 히어로가 PENDING 이고 남은 시간을 세지 않는다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(status = "PENDING", deadline = FUTURE_DEADLINE)

        val state = createViewModel().data()

        assertEquals(DetailHeroPhase.PENDING, state.heroPhase)
        assertNull(state.heroRemainingText)
        assertNull(state.myProgressChip)

        viewModelStore.clear()
    }

    @Test
    fun `진행 중 마감 전이면 히어로가 IN_PROGRESS 이고 남은 시간이 나온다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(deadline = FUTURE_DEADLINE)

        val state = createViewModel().data()

        assertEquals(DetailHeroPhase.IN_PROGRESS, state.heroPhase)
        assertEquals(state.headline.remainingText, state.heroRemainingText)
        assertTrue(state.heroRemainingText != null)

        viewModelStore.clear()
    }

    @Test
    fun `진행 중인데 마감이 지나면 히어로가 판정 대기다`() = runTest {
        val state = createViewModel().data()

        assertEquals(DetailHeroPhase.AWAITING_JUDGEMENT, state.heroPhase)
        assertNull(state.heroRemainingText)
    }

    @Test
    fun `완료에 내 결과가 있으면 히어로가 RESULT 다`() = runTest {
        fakeChallengeRepository.detail = completedDetail(ChallengeOutcome.WIN)

        assertEquals(DetailHeroPhase.RESULT, createViewModel().data().heroPhase)
    }

    @Test
    fun `완료인데 내 결과가 없으면 히어로가 판정 대기다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(status = "COMPLETED")

        assertEquals(DetailHeroPhase.AWAITING_JUDGEMENT, createViewModel().data().heroPhase)
    }

    @Test
    fun `진행 중 인증 전이면 내 상태 칩이 NOT_VERIFIED 다`() = runTest {
        assertEquals(MyProgressChip.NOT_VERIFIED, createViewModel().data().myProgressChip)
    }

    @Test
    fun `진행 중 인증했으면 내 상태 칩이 VERIFIED 다`() = runTest {
        fakeChallengeRepository.detail = detailWithMyVerification(
            verification(status = VerificationStatus.VERIFIED, photoUrl = MY_PHOTO_URL),
        )

        assertEquals(MyProgressChip.VERIFIED, createViewModel().data().myProgressChip)
    }

    @Test
    fun `진행 중 사진이 반려됐으면 내 상태 칩이 REJECTED 다`() = runTest {
        fakeChallengeRepository.detail = detailWithMyVerification(
            verification(status = VerificationStatus.FAILED, photoUrl = MY_PHOTO_URL, aiReason = AI_REASON),
        )

        assertEquals(MyProgressChip.REJECTED, createViewModel().data().myProgressChip)
    }

    @Test
    fun `진행 중 사진 없이 실패했으면 내 상태 칩이 FAILED 다`() = runTest {
        fakeChallengeRepository.detail = detailWithMyVerification(verification(status = VerificationStatus.FAILED))

        assertEquals(MyProgressChip.FAILED, createViewModel().data().myProgressChip)
    }

    @Test
    fun `완료된 챌린지엔 내 상태 칩이 없다`() = runTest {
        fakeChallengeRepository.detail = completedDetail(ChallengeOutcome.LOSE)

        assertNull(createViewModel().data().myProgressChip)
    }

    // endregion

    // region 그룹 진행 중 기권

    @Test
    fun `그룹 진행 중 내가 기권하면 결과 대신 진행 중 히어로와 기권 칩이 나온다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            deadline = FUTURE_DEADLINE,
            participants = group(
                me = me(forfeited = true, outcome = ChallengeOutcome.LOSE),
                extra = listOf(participant(userId = 3, nickname = "소영")),
            ),
        )

        val state = createViewModel().data()

        assertTrue(state.isMyForfeitedInGroup)
        assertEquals(DetailHeroPhase.IN_PROGRESS, state.heroPhase)
        assertEquals(MyProgressChip.FORFEITED, state.myProgressChip)
        assertTrue(state.heroRemainingText != null, "결과가 먼저 와도 남은 시간을 보여 줘야 한다")
        assertNull(state.primaryAction)
        assertFalse(state.isForfeitVisible)

        viewModelStore.clear()
    }

    @Test
    fun `그룹 진행 중 기권자가 다른 사람이면 내 그룹 기권이 아니다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            participants = group(extra = listOf(participant(userId = 3, nickname = "소영", forfeited = true))),
        )

        assertFalse(createViewModel().data().isMyForfeitedInGroup)
    }

    @Test
    fun `1대1 에서 내 기권은 그룹 진행 중 기권으로 보지 않는다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            status = "COMPLETED",
            participants = listOf(me(forfeited = true, outcome = ChallengeOutcome.LOSE), opponent()),
        )

        val state = createViewModel().data()

        assertFalse(state.isMyForfeitedInGroup)
        assertEquals(DetailHeroPhase.RESULT, state.heroPhase)
    }

    @Test
    fun `그룹 판정이 끝난 뒤 내 기권은 결과로 보여 준다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            status = "COMPLETED",
            participants = group(
                me = me(forfeited = true, outcome = ChallengeOutcome.LOSE),
                extra = listOf(participant(userId = 3, nickname = "소영", outcome = ChallengeOutcome.WIN)),
            ),
        )

        val state = createViewModel().data()

        assertFalse(state.isMyForfeitedInGroup)
        assertEquals(DetailHeroPhase.RESULT, state.heroPhase)
    }

    // endregion

    // region 하단 주 버튼 · 마감 뒤 숨김

    @Test
    fun `마감 전 인증 전이면 주 버튼이 인증하기이고 기권이 보인다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(deadline = FUTURE_DEADLINE)

        val state = createViewModel().data()

        assertEquals(DetailPrimaryAction.VERIFY, state.primaryAction)
        assertTrue(state.isVerifyVisible)
        assertTrue(state.isForfeitVisible)

        viewModelStore.clear()
    }

    @Test
    fun `마감이 지나면 인증하기와 기권을 숨긴다`() = runTest {
        val state = createViewModel().data()

        assertNull(state.primaryAction)
        assertFalse(state.isVerifyVisible)
        assertFalse(state.isForfeitVisible)
    }

    @Test
    fun `마감 전 인증을 마쳤으면 주 버튼이 다시 찍기이고 기권은 숨긴다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            deadline = FUTURE_DEADLINE,
            participants = listOf(
                me(verification = verification(status = VerificationStatus.VERIFIED, photoUrl = MY_PHOTO_URL)),
                opponent(),
            ),
        )

        val state = createViewModel().data()

        assertEquals(DetailPrimaryAction.RETAKE, state.primaryAction)
        assertTrue(state.isVerifyVisible)
        assertFalse(state.isForfeitVisible)

        viewModelStore.clear()
    }

    @Test
    fun `마감이 지나면 다시 찍기도 숨긴다`() = runTest {
        fakeChallengeRepository.detail = detailWithMyVerification(
            verification(status = VerificationStatus.VERIFIED, photoUrl = MY_PHOTO_URL),
        )

        val state = createViewModel().data()

        assertNull(state.primaryAction)
        assertFalse(state.isVerifyVisible)
    }

    @Test
    fun `시작 대기에서 서버가 지금 시작을 허락하면 주 버튼이 지금 시작이다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(status = "PENDING", canStartNow = true)

        val state = createViewModel().data()

        assertEquals(DetailPrimaryAction.START_NOW, state.primaryAction)
        assertFalse(state.isVerifyVisible)
        assertFalse(state.isForfeitVisible)
    }

    @Test
    fun `시작 대기에서 지금 시작을 못 하면 주 버튼이 없다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(status = "PENDING", deadline = FUTURE_DEADLINE)

        assertNull(createViewModel().data().primaryAction)

        viewModelStore.clear()
    }

    @Test
    fun `완료된 챌린지엔 주 버튼이 없다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            status = "COMPLETED",
            deadline = FUTURE_DEADLINE,
            participants = listOf(me(outcome = ChallengeOutcome.WIN), opponent()),
        )

        val state = createViewModel().data()

        assertNull(state.primaryAction)
        assertFalse(state.isForfeitVisible)

        viewModelStore.clear()
    }

    // endregion

    // region 펼침

    private fun photoParticipant(userId: Long) = participant(
        userId = userId,
        nickname = "참가자$userId",
        verification = verification(status = VerificationStatus.VERIFIED, photoUrl = "/photos/$userId"),
    )

    private fun detailWithOtherPhotos() = sampleDetail(
        participants = listOf(
            me(),
            opponent(verification = verification(status = VerificationStatus.VERIFIED, photoUrl = OPPONENT_PHOTO_URL)),
            photoParticipant(3),
            participant(userId = 4, nickname = "미인증"),
        ),
    )

    @Test
    fun `사진을 낸 다른 참가자는 펼칠 수 있다`() = runTest {
        fakeChallengeRepository.detail = detailWithOtherPhotos()

        val state = createViewModel().data()

        assertTrue(state.isParticipantExpandable(state.participant(OPPONENT_USER_ID)))
        assertTrue(state.isParticipantExpandable(state.participant(3L)))
    }

    @Test
    fun `사진이 없는 참가자와 나는 펼칠 수 없다`() = runTest {
        fakeChallengeRepository.detail = detailWithOtherPhotos()

        val state = createViewModel().data()

        assertFalse(state.isParticipantExpandable(state.participant(4L)))
        assertFalse(state.isParticipantExpandable(state.me))
    }

    @Test
    fun `탈퇴로 사진이 삭제된 참가자도 펼쳐 삭제 문구를 보여 준다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            participants = listOf(
                me(),
                opponent(verification = verification(status = VerificationStatus.VERIFIED, photoDeleted = true)),
            ),
        )

        val state = createViewModel().data()

        assertTrue(state.isParticipantExpandable(state.participant(OPPONENT_USER_ID)))
    }

    @Test
    fun `기권한 참가자는 사진이 있어도 펼칠 수 없다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            participants = listOf(
                me(),
                opponent(
                    forfeited = true,
                    verification = verification(status = VerificationStatus.VERIFIED, photoUrl = OPPONENT_PHOTO_URL),
                ),
            ),
        )

        val state = createViewModel().data()

        assertFalse(state.isParticipantExpandable(state.participant(OPPONENT_USER_ID)))
    }

    @Test
    fun `인증 사진 이름은 나와 다른 사람을 가른다`() = runTest {
        val state = createViewModel().data()

        assertEquals(MY_PHOTO_DESCRIPTION, state.photoDescriptionOf(state.me))
        assertEquals("${OPPONENT_NICKNAME}의 인증 사진", state.photoDescriptionOf(state.versusOpponent))
    }

    // endregion

    // region 파기·만료 (§12-1)

    private fun cancelled1v1ChallengerDetail() = sampleDetail(
        status = STATUS_REJECTED,
        participants = listOf(
            me(verification = null).copy(isChallenger = true),
            opponent(verification = null, response = ParticipantResponse.REJECTED, signature = null, signedAt = null),
        ),
        contract = Contract(content = "영혼의 맹세", isFinalized = false),
    )

    private fun cancelled1v1RejectedByMeDetail() = sampleDetail(
        status = STATUS_REJECTED,
        participants = listOf(
            me(verification = null).copy(response = ParticipantResponse.REJECTED, signature = null, signedAt = null),
            opponent(verification = null).copy(isChallenger = true),
        ),
        contract = Contract(content = "영혼의 맹세", isFinalized = false),
    )

    private fun cancelledGroupDetail(bet: Bet = Bet.Text("커피 사기"), pot: Long? = null) = sampleDetail(
        status = STATUS_REJECTED,
        bet = bet,
        pot = pot,
        participants = listOf(
            me(verification = null),
            opponent(verification = null).copy(isChallenger = true),
            participant(userId = 3, nickname = "지연", verification = null, response = ParticipantResponse.REJECTED,
                mission = null, signature = null, signedAt = null),
            participant(userId = 4, nickname = "현우", verification = null, response = ParticipantResponse.REJECTED,
                mission = null, signature = null, signedAt = null),
        ),
        contract = Contract(content = "영혼의 맹세", isFinalized = false),
    )

    private fun expiredDetail(bet: Bet = Bet.Text("커피 사기"), pot: Long? = null) = sampleDetail(
        status = STATUS_EXPIRED,
        bet = bet,
        pot = pot,
        participants = listOf(
            me(verification = null).copy(isChallenger = true),
            opponent(verification = null, response = ParticipantResponse.WAITING, signature = null, signedAt = null),
        ),
        contract = Contract(content = "영혼의 맹세", isFinalized = false),
    )

    @Test
    fun `일대일 파기 · 신청자 시점이면 CANCELLED 히어로에 상대 이름이 나온다`() = runTest {
        fakeChallengeRepository.detail = cancelled1v1ChallengerDetail()

        val state = createViewModel().data()

        assertEquals(DetailHeroPhase.CANCELLED, state.heroPhase)
        assertNull(state.primaryAction)
        assertFalse(state.isForfeitVisible)
        assertFalse(state.isRulesEntryVisible)
        assertFalse(state.isMyMissionVisible)
        assertEquals("${CANCELLED_LABEL_PREFIX}나 vs $OPPONENT_NICKNAME", state.heroLabelText)
        assertEquals("$OPPONENT_NICKNAME$CANCELLED_1V1_CHALLENGER_SUFFIX", state.cancelledHeadlineText)
        assertEquals(CANCELLED_1V1_BODY, state.cancelledBodyText)
        assertNull(state.refundText)
        assertEquals(PARTICIPATION_TITLE, state.participantRowsTitle)
        assertEquals("1/2명 서명", state.participantRowsCountText)
    }

    @Test
    fun `일대일 파기 · 거절한 나 시점이면 이름 없이 거절 문구가 나온다`() = runTest {
        fakeChallengeRepository.detail = cancelled1v1RejectedByMeDetail()

        val state = createViewModel().data()

        assertEquals(DetailHeroPhase.CANCELLED, state.heroPhase)
        assertEquals(CANCELLED_1V1_REJECTED_BY_ME, state.cancelledHeadlineText)
        assertEquals(CANCELLED_1V1_BODY, state.cancelledBodyText)
        assertNull(state.primaryAction)
        assertFalse(state.isForfeitVisible)
    }

    @Test
    fun `그룹 파기면 함께할 사람이 모이지 않았다고 말한다`() = runTest {
        fakeChallengeRepository.detail = cancelledGroupDetail()

        val state = createViewModel().data()

        assertEquals(DetailHeroPhase.CANCELLED, state.heroPhase)
        assertEquals(CANCELLED_GROUP_HEADLINE, state.cancelledHeadlineText)
        assertEquals(CANCELLED_GROUP_BODY, state.cancelledBodyText)
        assertNull(state.primaryAction)
        assertFalse(state.isForfeitVisible)
        assertFalse(state.isRulesEntryVisible)
        assertEquals(PARTICIPATION_TITLE, state.participantRowsTitle)
    }

    @Test
    fun `그룹 포인트 파기 · 서명한 나면 환불 줄이 나온다`() = runTest {
        fakeChallengeRepository.detail = cancelledGroupDetail(bet = Bet.Point(10_000), pot = 20_000)

        val state = createViewModel().data()

        assertEquals("건 10,000$REFUND_SUFFIX", state.refundText)
    }

    @Test
    fun `파기 포인트 서명하지 않은 나면 환불 줄이 없다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            status = STATUS_REJECTED,
            bet = Bet.Point(10_000),
            pot = 10_000,
            participants = listOf(
                me(verification = null).copy(response = ParticipantResponse.REJECTED, signature = null, signedAt = null),
                opponent(verification = null).copy(isChallenger = true),
            ),
        )

        assertNull(createViewModel().data().refundText)
    }

    @Test
    fun `파기 텍스트 내기면 환불 줄이 없다`() = runTest {
        fakeChallengeRepository.detail = cancelled1v1ChallengerDetail()

        assertNull(createViewModel().data().refundText)
    }

    @Test
    fun `만료면 EXPIRED 히어로에 마감 문구가 나온다`() = runTest {
        fakeChallengeRepository.detail = expiredDetail()

        val state = createViewModel().data()

        assertEquals(DetailHeroPhase.EXPIRED, state.heroPhase)
        assertNull(state.primaryAction)
        assertFalse(state.isForfeitVisible)
        assertFalse(state.isRulesEntryVisible)
        assertFalse(state.isMyMissionVisible)
        assertEquals(EXPIRED_HEADLINE, state.cancelledHeadlineText)
        assertEquals(EXPIRED_BODY, state.cancelledBodyText)
    }

    @Test
    fun `만료 포인트 서명한 나면 환불 줄이 나온다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(
            status = STATUS_EXPIRED,
            bet = Bet.Point(5_000),
            pot = 5_000,
            participants = listOf(
                me(verification = null).copy(isChallenger = true),
                opponent(verification = null, response = ParticipantResponse.WAITING, signature = null, signedAt = null),
            ),
        )

        assertEquals("건 5,000$REFUND_SUFFIX", createViewModel().data().refundText)
    }

    @Test
    fun `파기와 만료 계약서 요약은 판돈을 생략한다`() = runTest {
        fakeChallengeRepository.detail = cancelledGroupDetail(bet = Bet.Point(10_000), pot = 20_000)
        assertEquals("1인당 10,000 포인트", createViewModel().data().contractSummaryText)

        fakeChallengeRepository.detail = cancelled1v1ChallengerDetail()
        assertEquals("진 사람이 커피 사기", createViewModel().data().contractSummaryText)
    }

    @Test
    fun `파기와 만료 참가 행은 대기처럼 전원이고 응답 pill 이다`() = runTest {
        fakeChallengeRepository.detail = cancelled1v1ChallengerDetail()
        val state = createViewModel().data()
        assertEquals(2, state.participantRows.size)
        assertTrue(state.participantRows.any { it.response == ParticipantResponse.REJECTED })

        val pill = state.missionPillOf(state.participantRows.first { it.response == ParticipantResponse.REJECTED })
        assertIs<MissionPill.Response>(pill)
    }

    @Test
    fun `알 수 없는 상태는 UNKNOWN_ENDED 히어로로 떨어진다`() = runTest {
        fakeChallengeRepository.detail = sampleDetail(status = "SOME_FUTURE_STATUS")

        val state = createViewModel().data()

        assertEquals(DetailHeroPhase.UNKNOWN_ENDED, state.heroPhase)
        assertNull(state.primaryAction)
        assertFalse(state.isForfeitVisible)
        assertEquals(UNKNOWN_ENDED_LABEL, state.heroLabelText)
        assertEquals(UNKNOWN_ENDED_HEADLINE, state.cancelledHeadlineText)
        assertNull(state.cancelledBodyText)
    }

    // endregion
}
