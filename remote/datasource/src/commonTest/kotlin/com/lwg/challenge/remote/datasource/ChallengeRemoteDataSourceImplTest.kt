package com.lwg.challenge.remote.datasource

import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.BetEligibility
import com.lwg.challenge.domain.model.challenge.ChallengeArchive
import com.lwg.challenge.domain.model.challenge.ChallengeCreateInput
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.challenge.ReceivedChallenge
import com.lwg.challenge.domain.model.challenge.ReceivedOpponentInfo
import com.lwg.challenge.domain.model.challenge.SignatureSlotState
import com.lwg.challenge.domain.model.challenge.WaitingChallenge
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.domain.model.signature.SignaturePoint
import com.lwg.challenge.domain.model.signature.SignatureStroke
import com.lwg.challenge.remote.api.ChallengeApi
import com.lwg.challenge.remote.api.createChallengeApi
import com.lwg.challenge.remote.mapper.SignatureCodec
import com.lwg.challenge.remote.model.challenge.AcceptChallengeBody
import com.lwg.challenge.remote.model.challenge.AcceptChallengeData
import com.lwg.challenge.remote.model.challenge.AcceptChallengeResponse
import com.lwg.challenge.remote.model.challenge.BetEligibilityData
import com.lwg.challenge.remote.model.challenge.BetEligibilityItemDto
import com.lwg.challenge.remote.model.challenge.BetEligibilityResponse
import com.lwg.challenge.remote.model.challenge.BetTypeDto
import com.lwg.challenge.remote.model.challenge.CancelChallengeData
import com.lwg.challenge.remote.model.challenge.CancelChallengeResponse
import com.lwg.challenge.remote.model.challenge.ChallengeCreateBody
import com.lwg.challenge.remote.model.challenge.ChallengeCreateData
import com.lwg.challenge.remote.model.challenge.ChallengeCreateResponse
import com.lwg.challenge.remote.model.challenge.ChallengeDetailData
import com.lwg.challenge.remote.model.challenge.ChallengeDetailResponse
import com.lwg.challenge.remote.model.challenge.ChallengeHistoryDto
import com.lwg.challenge.remote.model.challenge.ChallengeHistoryListData
import com.lwg.challenge.remote.model.challenge.ChallengeHistoryOtherDto
import com.lwg.challenge.remote.model.challenge.ChallengeHistoryResponse
import com.lwg.challenge.remote.model.challenge.ChallengeOutcomeDto
import com.lwg.challenge.remote.model.challenge.ContractDto
import com.lwg.challenge.remote.model.challenge.ForfeitChallengeData
import com.lwg.challenge.remote.model.challenge.ForfeitChallengeResponse
import com.lwg.challenge.remote.model.challenge.MemberDto
import com.lwg.challenge.remote.model.challenge.ParticipantDto
import com.lwg.challenge.remote.model.challenge.ParticipantResponseDto
import com.lwg.challenge.remote.model.challenge.ReceivedChallengeDto
import com.lwg.challenge.remote.model.challenge.ReceivedChallengeOpponentDto
import com.lwg.challenge.remote.model.challenge.ReceivedChallengesData
import com.lwg.challenge.remote.model.challenge.ReceivedChallengesResponse
import com.lwg.challenge.remote.model.challenge.RejectChallengeData
import com.lwg.challenge.remote.model.challenge.RejectChallengeResponse
import com.lwg.challenge.remote.model.challenge.StartChallengeData
import com.lwg.challenge.remote.model.challenge.StartChallengeResponse
import com.lwg.challenge.remote.model.challenge.WaitingChallengeDto
import com.lwg.challenge.remote.model.challenge.WaitingChallengesData
import com.lwg.challenge.remote.model.challenge.WaitingChallengesResponse
import com.lwg.challenge.remote.network.di.KtorfitModule
import com.lwg.challenge.remote.network.util.ApiResult
import com.lwg.challenge.remote.network.util.ApiResultConverterFactory
import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.YearMonth
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ChallengeRemoteDataSourceImplTest {

    private val receivedDto = ReceivedChallengeDto(
        challengeId = 7L,
        betType = BetTypeDto.TEXT,
        betContent = "커피 사기",
        challengeDate = LocalDate(2026, 7, 28),
        deadline = LocalDateTime(2026, 7, 28, 15, 0, 0),
        createdAt = LocalDateTime(2026, 7, 28, 2, 11, 0),
        opponent = ReceivedChallengeOpponentDto(
            id = 42L,
            nickname = "민수",
            profileImageUrl = null,
            mission = "오늘 운동 1시간 하기",
        ),
        participantCount = 2,
        members = emptyList(),
    )

    private val expectedReceived = ReceivedChallenge(
        challengeId = 7L,
        opponent = ReceivedOpponentInfo(
            id = 42L,
            nickname = "민수",
            profileImageUrl = null,
            mission = "오늘 운동 1시간 하기",
        ),
        bet = Bet.Text("커피 사기"),
        deadline = LocalDateTime(2026, 7, 28, 15, 0, 0),
        createdAt = LocalDateTime(2026, 7, 28, 2, 11, 0),
        participantCount = 2,
        members = emptyList(),
    )

    private val signature = Signature(
        listOf(SignatureStroke(listOf(SignaturePoint(123, 456), SignaturePoint(130, 460)))),
    )

    private val encodedSignature = SignatureCodec.encode(signature)

    private val createInput = ChallengeCreateInput(
        opponentIds = listOf(42L, 43L),
        myMission = "오늘 운동 1시간 하기",
        bet = Bet.Text("커피 사기"),
        challengeDate = LocalDate(2026, 11, 20),
        signature = signature,
    )

    private val detailData = ChallengeDetailData(
        challengeId = 7L,
        status = "IN_PROGRESS",
        challengeDate = LocalDate(2026, 8, 3),
        deadline = LocalDateTime(2026, 8, 4, 0, 0, 0),
        betType = BetTypeDto.TEXT,
        betContent = "커피 사기",
        participants = listOf(
            ParticipantDto(
                userId = 1L,
                nickname = "이우건",
                isMe = true,
                isChallenger = true,
                response = ParticipantResponseDto.SIGNED,
                mission = "운동 1시간",
                signature = SignatureCodec.encode(
                    Signature(listOf(SignatureStroke(listOf(SignaturePoint(123, 456))))),
                ),
                signedAt = LocalDateTime(2026, 8, 3, 11, 20, 0),
            ),
            ParticipantDto(
                userId = 14L,
                nickname = "테스터1",
                isMe = false,
                isChallenger = false,
                response = ParticipantResponseDto.WAITING,
            ),
        ),
        contract = ContractDto(content = "계약서 본문", isFinalized = false),
    )

    private val waitingDto = WaitingChallengeDto(
        challengeId = 24L,
        sentByMe = true,
        canStartNow = true,
        myMission = "운동 1시간",
        betType = BetTypeDto.TEXT,
        betContent = "치킨 사기",
        deadline = LocalDateTime(2026, 11, 21, 0, 0, 0),
        members = listOf(
            MemberDto(userId = 42L, nickname = "민수", isChallenger = false, response = ParticipantResponseDto.SIGNED),
            MemberDto(userId = 44L, nickname = "소영", isChallenger = false, response = ParticipantResponseDto.REJECTED),
        ),
    )

    private val historyDto = ChallengeHistoryDto(
        challengeId = 42L,
        challengeDate = LocalDate(2026, 8, 14),
        myMission = "헬스장 가기",
        others = listOf(ChallengeHistoryOtherDto(nickname = "준혁", mission = "금주")),
        betType = BetTypeDto.TEXT,
        betContent = "치킨 한 마리",
        myResult = ChallengeOutcomeDto.WIN,
    )

    private fun receivedSuccess(vararg dto: ReceivedChallengeDto) = ApiResult.Success(
        ReceivedChallengesResponse(ReceivedChallengesData(challenges = dto.toList())),
    )

    private fun waitingSuccess(vararg dto: WaitingChallengeDto) = ApiResult.Success(
        WaitingChallengesResponse(WaitingChallengesData(challenges = dto.toList())),
    )

    private fun historySuccess(
        firstArchivedMonth: YearMonth? = YearMonth(2026, 3),
        histories: List<ChallengeHistoryDto> = listOf(historyDto),
    ) = ApiResult.Success(
        ChallengeHistoryResponse(ChallengeHistoryListData(firstArchivedMonth, histories)),
    )

    private val eligibilitySuccess = ApiResult.Success(
        BetEligibilityResponse(
            BetEligibilityData(
                betPoint = 10_000,
                items = listOf(
                    BetEligibilityItemDto(userId = 15, canBet = false),
                    BetEligibilityItemDto(userId = 12, canBet = true),
                ),
            ),
        ),
    )

    @Test
    fun `getBetEligibility 성공 - 도메인으로 매핑돼 1회 emit`() = runTest {
        val api = FakeChallengeApi(eligibilityResult = eligibilitySuccess)
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        val errors = mutableListOf<String>()
        val emitted = dataSource.getBetEligibility(10_000, listOf(15, 12), onError = { errors += it }).toList()

        assertEquals(
            listOf(
                BetEligibility(
                    betPoint = 10_000,
                    items = listOf(
                        BetEligibility.Item(userId = 15, canBet = false),
                        BetEligibility.Item(userId = 12, canBet = true),
                    ),
                ),
            ),
            emitted,
        )
        assertEquals(emptyList(), errors)
    }

    @Test
    fun `getBetEligibility - userIds 는 요청 순서대로 쉼표로 이어 API 에 전달된다`() = runTest {
        val api = FakeChallengeApi(eligibilityResult = eligibilitySuccess)

        ChallengeRemoteDataSourceImpl(api).getBetEligibility(10_000, listOf(15, 12), onError = {}).toList()

        assertEquals(10_000L to "15,12", api.capturedEligibilityQuery)
    }

    @Test
    fun `getBetEligibility code 700 - 서버 message 로 onError 1회 · emit 0건`() = runTest {
        val api = FakeChallengeApi(
            eligibilityResult = ApiResult.Failure.CustomError(code = 700, message = "친구에게만 챌린지를 걸 수 있어요"),
        )

        val errors = mutableListOf<String>()
        val emitted = ChallengeRemoteDataSourceImpl(api)
            .getBetEligibility(10_000, listOf(12), onError = { errors += it })
            .toList()

        assertEquals(emptyList<BetEligibility>(), emitted)
        assertEquals(listOf("친구에게만 챌린지를 걸 수 있어요"), errors)
    }

    @Test
    fun `getBetEligibility 네트워크 실패 - 공통 문구로 onError 1회 · emit 0건`() = runTest {
        val api = FakeChallengeApi(eligibilityResult = ApiResult.Failure.NetworkError(message = "timeout"))

        val errors = mutableListOf<String>()
        val emitted = ChallengeRemoteDataSourceImpl(api)
            .getBetEligibility(10_000, listOf(12), onError = { errors += it })
            .toList()

        assertEquals(emptyList<BetEligibility>(), emitted)
        assertEquals(listOf("네트워크 오류가 발생하였습니다. 네트워크를 확인하여 주세요."), errors)
    }

    /** Ktorfit 이 쉼표를 `%2C` 로 바꾸거나 반복형으로 펼치지 않는지 실제 요청 URL 로 고정한다. */
    @Test
    fun `getBetEligibility 실요청 - userIds 는 쉼표로 이어 인코딩 없이 나간다`() = runTest {
        val requests = mutableListOf<HttpRequestData>()
        val wire =
            """{"error":false,"code":200,"message":"","data":{"betPoint":10000,"items":[{"userId":12,"canBet":true},{"userId":15,"canBet":false}]}}"""
        val client = HttpClient(
            MockEngine { request ->
                requests.add(request)
                respond(
                    content = wire,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            },
        ) {
            install(ContentNegotiation) { json(KtorfitModule().provideJson()) }
        }
        val api = Ktorfit.Builder()
            .httpClient(client)
            .baseUrl("http://localhost:8080/")
            .converterFactories(ApiResultConverterFactory())
            .build()
            .createChallengeApi()

        val emitted = ChallengeRemoteDataSourceImpl(api)
            .getBetEligibility(10_000, listOf(12, 15), onError = {})
            .toList()

        val url = requests.single().url
        assertEquals("/api/v1/challenges/bet-eligibility", url.encodedPath)
        assertEquals("betPoint=10000&userIds=12,15", url.encodedQuery)
        assertEquals(listOf(true, false), emitted.single().items.map { it.canBet })
    }

    @Test
    fun `getReceivedChallenges 성공 - DTO 가 도메인으로 매핑돼 1회 emit`() = runTest {
        val api = FakeChallengeApi(receivedResult = receivedSuccess(receivedDto))
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        val errors = mutableListOf<String>()
        val emitted = dataSource.getReceivedChallenges(onError = { errors.add(it) }).toList()

        assertEquals(listOf(listOf(expectedReceived)), emitted)
        assertNull(emitted.single().single().opponent.profileImageUrl)
        assertEquals(emptyList(), errors)
        assertEquals(1, api.getReceivedCallCount)
    }

    @Test
    fun `getReceivedChallenges 실패 - onError 1회 · emit 0건`() = runTest {
        val api = FakeChallengeApi(
            receivedResult = ApiResult.Failure.CustomError(code = 700, message = "챌린지를 찾을 수 없어요"),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        val errors = mutableListOf<String>()
        val emitted = dataSource.getReceivedChallenges(onError = { errors.add(it) }).toList()

        assertEquals(emptyList(), emitted)
        assertEquals(listOf("챌린지를 찾을 수 없어요"), errors)
    }

    @Test
    fun `getReceivedChallenges 빈 배열 - emptyList emit`() = runTest {
        val api = FakeChallengeApi(receivedResult = receivedSuccess())
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        val emitted = dataSource.getReceivedChallenges(onError = {}).toList()

        assertEquals(listOf(emptyList<ReceivedChallenge>()), emitted)
    }

    @Test
    fun `getReceivedChallenges - deadline 이 null 인 항목은 제외되고 onError 1회`() = runTest {
        val api = FakeChallengeApi(
            receivedResult = receivedSuccess(
                receivedDto,
                receivedDto.copy(challengeId = 8L, deadline = null),
            ),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        val errors = mutableListOf<String>()
        val emitted = dataSource.getReceivedChallenges(onError = { errors.add(it) }).toList()

        assertEquals(listOf(listOf(expectedReceived)), emitted)
        assertEquals(listOf("일부 항목을 불러오지 못했어요"), errors)
    }

    @Test
    fun `getReceivedChallenges - createdAt 이 null 이어도 항목 유지하고 onError 미발화`() = runTest {
        val api = FakeChallengeApi(
            receivedResult = receivedSuccess(receivedDto.copy(createdAt = null)),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        val errors = mutableListOf<String>()
        val emitted = dataSource.getReceivedChallenges(onError = { errors.add(it) }).toList()

        val challenge = emitted.single().single()
        assertNull(challenge.createdAt)
        assertEquals(expectedReceived.deadline, challenge.deadline)
        assertEquals(emptyList(), errors)
    }

    @Test
    fun `getWaitingChallenges 성공 - 거절자 포함 members 가 도메인으로 매핑돼 1회 emit`() = runTest {
        val api = FakeChallengeApi(waitingResult = waitingSuccess(waitingDto))
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        val errors = mutableListOf<String>()
        val emitted = dataSource.getWaitingChallenges(onError = { errors.add(it) }).toList()

        val waiting = emitted.single().single()
        assertEquals(24L, waiting.challengeId)
        assertTrue(waiting.canStartNow)
        assertEquals(listOf(ParticipantResponse.SIGNED, ParticipantResponse.REJECTED), waiting.members.map { it.response })
        assertEquals(emptyList(), errors)
        assertEquals(1, api.getWaitingCallCount)
    }

    @Test
    fun `getWaitingChallenges - deadline 이 null 인 항목은 제외되고 onError 1회`() = runTest {
        val api = FakeChallengeApi(
            waitingResult = waitingSuccess(waitingDto, waitingDto.copy(challengeId = 25L, deadline = null)),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        val errors = mutableListOf<String>()
        val emitted = dataSource.getWaitingChallenges(onError = { errors.add(it) }).toList()

        assertEquals(listOf(24L), emitted.single().map { it.challengeId })
        assertEquals(listOf("일부 항목을 불러오지 못했어요"), errors)
    }

    @Test
    fun `getWaitingChallenges 실패 - onError 1회 emit 0건`() = runTest {
        val api = FakeChallengeApi(
            waitingResult = ApiResult.Failure.CustomError(code = 700, message = "요청을 처리하지 못했어요"),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        val errors = mutableListOf<String>()
        val emitted = dataSource.getWaitingChallenges(onError = { errors.add(it) }).toList()

        assertEquals(emptyList<List<WaitingChallenge>>(), emitted)
        assertEquals(listOf("요청을 처리하지 못했어요"), errors)
    }

    @Test
    fun `getChallengeArchive 성공 - 달 정보와 항목이 함께 1회 emit`() = runTest {
        val api = FakeChallengeApi(historiesResult = historySuccess())
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        val errors = mutableListOf<String>()
        val emitted = dataSource.getChallengeArchive(YearMonth(2026, 8), onError = { errors.add(it) }).toList()

        val archive = emitted.single()
        assertEquals(YearMonth(2026, 3), archive.firstArchivedMonth)
        assertEquals(listOf(42L), archive.histories.map { it.challengeId })
        assertEquals(ChallengeOutcome.WIN, archive.histories.single().myResult)
        assertEquals(emptyList(), errors)
    }

    /** `YearMonth.toString()` 이 곧 wire 포맷이라는 것을 고정한다 — zero-padding 이 빠지면 서버가 700 으로 거부한다. */
    @Test
    fun `getChallengeArchive - month 는 zero-padded yyyy-MM 문자열로 API 에 전달된다`() = runTest {
        val api = FakeChallengeApi(historiesResult = historySuccess())
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        dataSource.getChallengeArchive(YearMonth(2026, 3), onError = {}).toList()

        assertEquals("2026-03", api.capturedHistoryMonth)
    }

    /** `null` 은 결측이 아니라 "종료한 챌린지가 하나도 없다" 는 뜻이라, 그대로 화면까지 전달돼야 한다. */
    @Test
    fun `getChallengeArchive - firstArchivedMonth 가 null 이면 그대로 emit 된다`() = runTest {
        val api = FakeChallengeApi(
            historiesResult = historySuccess(firstArchivedMonth = null, histories = emptyList()),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        val errors = mutableListOf<String>()
        val emitted = dataSource.getChallengeArchive(YearMonth(2026, 8), onError = { errors.add(it) }).toList()

        val archive = emitted.single()
        assertNull(archive.firstArchivedMonth)
        assertTrue(archive.histories.isEmpty())
        assertEquals(emptyList(), errors)
    }

    @Test
    fun `getChallengeArchive 실패 - onError 1회 · emit 0건`() = runTest {
        val api = FakeChallengeApi(
            historiesResult = ApiResult.Failure.CustomError(code = 700, message = "잘못된 월 형식이에요"),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        val errors = mutableListOf<String>()
        val emitted = dataSource.getChallengeArchive(YearMonth(2027, 1), onError = { errors.add(it) }).toList()

        assertEquals(emptyList<ChallengeArchive>(), emitted)
        assertEquals(listOf("잘못된 월 형식이에요"), errors)
    }

    @Test
    fun `createChallenge 성공 - 서버가 준 challengeId 를 onSuccess 로 전달`() = runTest {
        val api = FakeChallengeApi(
            createResult = ApiResult.Success(
                ChallengeCreateResponse(
                    ChallengeCreateData(
                        challengeId = 7L,
                        status = "PENDING",
                        challengeDate = LocalDate(2026, 7, 28),
                        deadline = LocalDateTime(2026, 7, 28, 15, 0, 0),
                    ),
                ),
            ),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        val successIds = mutableListOf<Long>()
        val errors = mutableListOf<String>()
        dataSource.createChallenge(createInput, onSuccess = { successIds.add(it) }, onError = { errors.add(it) })

        assertEquals(listOf(7L), successIds)
        assertEquals(emptyList(), errors)
        assertEquals(
            ChallengeCreateBody(
                opponentIds = listOf(42L, 43L),
                myMission = "오늘 운동 1시간 하기",
                betType = BetTypeDto.TEXT,
                betContent = "커피 사기",
                betPoint = null,
                challengeDate = "2026-11-20",
                signature = encodedSignature,
            ),
            api.capturedCreateBody,
        )
    }

    /** 앱의 실제 Json 설정으로 인코딩한 와이어를 고정한다 — 키가 하나라도 더 실리면 서버 계약과 어긋난다. */
    @Test
    fun `createChallenge - body 와이어는 계약의 7개 키뿐이고 challengeDate 는 yyyy-MM-dd 다`() = runTest {
        val api = FakeChallengeApi()
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        dataSource.createChallenge(createInput, onSuccess = {}, onError = {})

        val json = KtorfitModule().provideJson()
        val wire = json.parseToJsonElement(json.encodeToString(assertNotNull(api.capturedCreateBody))).jsonObject
        assertEquals("2026-11-20", wire.getValue("challengeDate").jsonPrimitive.content)
        assertEquals(
            setOf("opponentIds", "myMission", "betType", "betContent", "betPoint", "challengeDate", "signature"),
            wire.keys,
        )
    }

    @Test
    fun `createChallenge 실패 - onError 호출 · onSuccess 미호출`() = runTest {
        val api = FakeChallengeApi(
            createResult = ApiResult.Failure.CustomError(code = 700, message = "친구에게만 챌린지를 걸 수 있어요"),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        var successCalled = false
        val errors = mutableListOf<String>()
        dataSource.createChallenge(createInput, onSuccess = { successCalled = true }, onError = { errors.add(it) })

        assertTrue(!successCalled)
        assertEquals(listOf("친구에게만 챌린지를 걸 수 있어요"), errors)
    }

    @Test
    fun `acceptChallenge 성공 - onSuccess 호출 · myMission 과 서명이 body 로 전달`() = runTest {
        val api = FakeChallengeApi(
            acceptResult = ApiResult.Success(
                AcceptChallengeResponse(AcceptChallengeData(challengeId = 7L, status = "IN_PROGRESS")),
            ),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        var successCount = 0
        dataSource.acceptChallenge(7L, "책 30페이지 읽기", signature, onSuccess = { successCount++ }, onError = {})

        assertEquals(1, successCount)
        assertEquals(7L, api.capturedAcceptId)
        assertEquals(AcceptChallengeBody("책 30페이지 읽기", encodedSignature), api.capturedAcceptBody)
    }

    @Test
    fun `acceptChallenge 실패 - onError 호출 · onSuccess 미호출`() = runTest {
        val api = FakeChallengeApi(
            acceptResult = ApiResult.Failure.CustomError(code = 705, message = "이미 처리된 챌린지예요"),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        var successCalled = false
        val errors = mutableListOf<String>()
        dataSource.acceptChallenge(
            challengeId = 7L,
            myMission = "책 30페이지 읽기",
            signature = signature,
            onSuccess = { successCalled = true },
            onError = { errors.add(it) },
        )

        assertTrue(!successCalled)
        assertEquals(listOf("이미 처리된 챌린지예요"), errors)
    }

    @Test
    fun `getChallengeDetail 성공 - 도메인으로 매핑돼 emit`() = runTest {
        val api = FakeChallengeApi(detailResult = ApiResult.Success(ChallengeDetailResponse(detailData)))
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        val errors = mutableListOf<String>()
        val details = dataSource.getChallengeDetail(7L, onError = { errors.add(it) }).toList()

        assertEquals(7L, api.capturedDetailId)
        assertEquals(emptyList(), errors)
        val detail = details.single()
        assertEquals(7L, detail.challengeId)
        assertEquals(listOf("이우건", "테스터1"), detail.participants.map { it.nickname })
        assertEquals(LocalDateTime(2026, 8, 3, 11, 20, 0), detail.me.signedAt)
        assertEquals(SignatureSlotState.NOT_SIGNED, detail.participants[1].signatureState)
        assertEquals("계약서 본문", assertNotNull(detail.contract).content)
    }

    @Test
    fun `getChallengeDetail - deadline 이 null 이면 onError 호출하고 emit 없음`() = runTest {
        val api = FakeChallengeApi(
            detailResult = ApiResult.Success(ChallengeDetailResponse(detailData.copy(deadline = null))),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        val errors = mutableListOf<String>()
        val details = dataSource.getChallengeDetail(7L, onError = { errors.add(it) }).toList()

        assertEquals(emptyList(), details)
        assertEquals(listOf("챌린지 정보를 불러오지 못했어요"), errors)
    }

    @Test
    fun `getChallengeDetail 실패 - onError 호출 · emit 없음`() = runTest {
        val api = FakeChallengeApi(
            detailResult = ApiResult.Failure.CustomError(code = 700, message = "챌린지를 찾을 수 없어요"),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        val errors = mutableListOf<String>()
        val details = dataSource.getChallengeDetail(7L, onError = { errors.add(it) }).toList()

        assertEquals(emptyList(), details)
        assertEquals(listOf("챌린지를 찾을 수 없어요"), errors)
    }

    @Test
    fun `rejectChallenge 성공 - onSuccess 호출`() = runTest {
        val api = FakeChallengeApi(
            rejectResult = ApiResult.Success(
                RejectChallengeResponse(RejectChallengeData(challengeId = 7L, status = "REJECTED")),
            ),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        var successCount = 0
        dataSource.rejectChallenge(7L, onSuccess = { successCount++ }, onError = {})

        assertEquals(1, successCount)
        assertEquals(7L, api.capturedRejectId)
    }

    @Test
    fun `rejectChallenge 실패 - onError 호출 · onSuccess 미호출`() = runTest {
        val api = FakeChallengeApi(
            rejectResult = ApiResult.Failure.CustomError(code = 705, message = "마감이 지난 챌린지예요"),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        var successCalled = false
        val errors = mutableListOf<String>()
        dataSource.rejectChallenge(7L, onSuccess = { successCalled = true }, onError = { errors.add(it) })

        assertTrue(!successCalled)
        assertEquals(listOf("마감이 지난 챌린지예요"), errors)
    }

    @Test
    fun `startChallenge 성공 - onSuccess 호출`() = runTest {
        val api = FakeChallengeApi(
            startResult = ApiResult.Success(
                StartChallengeResponse(StartChallengeData(challengeId = 24L, status = "IN_PROGRESS")),
            ),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        var successCount = 0
        dataSource.startChallenge(24L, onSuccess = { successCount++ }, onError = {})

        assertEquals(1, successCount)
        assertEquals(24L, api.capturedStartId)
    }

    @Test
    fun `startChallenge 실패 - onError 호출하고 onSuccess 미호출`() = runTest {
        val api = FakeChallengeApi(
            startResult = ApiResult.Failure.CustomError(code = 705, message = "지금 시작할 수 없는 챌린지예요"),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        var successCalled = false
        val errors = mutableListOf<String>()
        dataSource.startChallenge(24L, onSuccess = { successCalled = true }, onError = { errors.add(it) })

        assertTrue(!successCalled)
        assertEquals(listOf("지금 시작할 수 없는 챌린지예요"), errors)
    }

    @Test
    fun `forfeitChallenge 성공 - onSuccess 호출`() = runTest {
        val api = FakeChallengeApi(
            forfeitResult = ApiResult.Success(
                ForfeitChallengeResponse(
                    ForfeitChallengeData(
                        challengeId = 7L,
                        status = "COMPLETED",
                        myResult = "LOSE",
                        completedAt = LocalDateTime(2026, 9, 5, 14, 23, 11),
                    ),
                ),
            ),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        var successCount = 0
        dataSource.forfeitChallenge(7L, onSuccess = { successCount++ }, onError = {})

        assertEquals(1, successCount)
        assertEquals(7L, api.capturedForfeitId)
    }

    @Test
    fun `forfeitChallenge 실패 - onError 를 호출하고 onSuccess 는 부르지 않는다`() = runTest {
        val api = FakeChallengeApi(
            forfeitResult = ApiResult.Failure.CustomError(code = 705, message = "이미 인증해서 기권할 수 없어요"),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        var successCalled = false
        val errors = mutableListOf<String>()
        dataSource.forfeitChallenge(7L, onSuccess = { successCalled = true }, onError = { errors.add(it) })

        assertTrue(!successCalled)
        assertEquals(listOf("이미 인증해서 기권할 수 없어요"), errors)
    }

    @Test
    fun `cancelChallenge 성공 - onSuccess 호출`() = runTest {
        val api = FakeChallengeApi(
            cancelResult = ApiResult.Success(CancelChallengeResponse(CancelChallengeData(challengeId = 7L))),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        var successCount = 0
        dataSource.cancelChallenge(7L, onSuccess = { successCount++ }, onError = {})

        assertEquals(1, successCount)
        assertEquals(7L, api.capturedCancelId)
    }

    @Test
    fun `cancelChallenge 실패 - onError 호출 · onSuccess 미호출`() = runTest {
        val api = FakeChallengeApi(
            cancelResult = ApiResult.Failure.CustomError(code = 700, message = "내가 보낸 도전장이 아니에요"),
        )
        val dataSource = ChallengeRemoteDataSourceImpl(api)

        var successCalled = false
        val errors = mutableListOf<String>()
        dataSource.cancelChallenge(7L, onSuccess = { successCalled = true }, onError = { errors.add(it) })

        assertTrue(!successCalled)
        assertEquals(listOf("내가 보낸 도전장이 아니에요"), errors)
    }
}

private class FakeChallengeApi(
    private val createResult: ApiResult<ChallengeCreateResponse> = ApiResult.Success(ChallengeCreateResponse()),
    private val receivedResult: ApiResult<ReceivedChallengesResponse> = ApiResult.Success(ReceivedChallengesResponse()),
    private val detailResult: ApiResult<ChallengeDetailResponse> = ApiResult.Success(
        ChallengeDetailResponse(
            ChallengeDetailData(betType = BetTypeDto.TEXT, participants = emptyList()),
        ),
    ),
    private val waitingResult: ApiResult<WaitingChallengesResponse> = ApiResult.Success(WaitingChallengesResponse()),
    private val startResult: ApiResult<StartChallengeResponse> = ApiResult.Success(StartChallengeResponse()),
    private val historiesResult: ApiResult<ChallengeHistoryResponse> = ApiResult.Success(ChallengeHistoryResponse()),
    private val acceptResult: ApiResult<AcceptChallengeResponse> = ApiResult.Success(AcceptChallengeResponse()),
    private val rejectResult: ApiResult<RejectChallengeResponse> = ApiResult.Success(RejectChallengeResponse()),
    private val forfeitResult: ApiResult<ForfeitChallengeResponse> = ApiResult.Success(ForfeitChallengeResponse()),
    private val cancelResult: ApiResult<CancelChallengeResponse> = ApiResult.Success(CancelChallengeResponse()),
    private val eligibilityResult: ApiResult<BetEligibilityResponse> = ApiResult.Success(BetEligibilityResponse()),
) : ChallengeApi {

    var capturedEligibilityQuery: Pair<Long, String>? = null
        private set

    var getReceivedCallCount = 0
        private set
    var capturedHistoryMonth: String? = null
        private set
    var capturedCreateBody: ChallengeCreateBody? = null
        private set
    var capturedDetailId: Long? = null
        private set
    var capturedAcceptId: Long? = null
        private set
    var capturedAcceptBody: AcceptChallengeBody? = null
        private set
    var capturedRejectId: Long? = null
        private set
    var getWaitingCallCount = 0
        private set
    var capturedStartId: Long? = null
        private set
    var capturedForfeitId: Long? = null
        private set
    var capturedCancelId: Long? = null
        private set

    override suspend fun createChallenge(body: ChallengeCreateBody): ApiResult<ChallengeCreateResponse> {
        capturedCreateBody = body
        return createResult
    }

    override suspend fun getReceivedChallenges(): ApiResult<ReceivedChallengesResponse> {
        getReceivedCallCount++
        return receivedResult
    }

    override suspend fun getBetEligibility(betPoint: Long, userIds: String): ApiResult<BetEligibilityResponse> {
        capturedEligibilityQuery = betPoint to userIds
        return eligibilityResult
    }

    override suspend fun getChallengeDetail(challengeId: Long): ApiResult<ChallengeDetailResponse> {
        capturedDetailId = challengeId
        return detailResult
    }

    override suspend fun getChallengeHistories(month: String): ApiResult<ChallengeHistoryResponse> {
        capturedHistoryMonth = month
        return historiesResult
    }

    override suspend fun acceptChallenge(
        challengeId: Long,
        body: AcceptChallengeBody,
    ): ApiResult<AcceptChallengeResponse> {
        capturedAcceptId = challengeId
        capturedAcceptBody = body
        return acceptResult
    }

    override suspend fun rejectChallenge(challengeId: Long): ApiResult<RejectChallengeResponse> {
        capturedRejectId = challengeId
        return rejectResult
    }

    override suspend fun getWaitingChallenges(): ApiResult<WaitingChallengesResponse> {
        getWaitingCallCount++
        return waitingResult
    }

    override suspend fun startChallenge(challengeId: Long): ApiResult<StartChallengeResponse> {
        capturedStartId = challengeId
        return startResult
    }

    override suspend fun forfeitChallenge(challengeId: Long): ApiResult<ForfeitChallengeResponse> {
        capturedForfeitId = challengeId
        return forfeitResult
    }

    override suspend fun cancelChallenge(challengeId: Long): ApiResult<CancelChallengeResponse> {
        capturedCancelId = challengeId
        return cancelResult
    }
}
