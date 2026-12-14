package com.lwg.challenge.domain.usecase

import app.cash.turbine.test
import com.lwg.challenge.domain.model.challenge.BetEligibility
import com.lwg.challenge.domain.model.challenge.ChallengeArchive
import com.lwg.challenge.domain.model.challenge.ChallengeCreateInput
import com.lwg.challenge.domain.model.challenge.ChallengeDetail
import com.lwg.challenge.domain.model.challenge.ReceivedChallenge
import com.lwg.challenge.domain.model.challenge.WaitingChallenge
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.domain.repository.ChallengeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals

class CheckBetEligibilityUseCaseTest {

    private val fakeRepository = FakeChallengeRepository()
    private val useCase = CheckBetEligibilityUseCase(fakeRepository)

    private val eligibility = BetEligibility(
        betPoint = 10_000,
        items = listOf(
            BetEligibility.Item(userId = 12, canBet = true),
            BetEligibility.Item(userId = 15, canBet = false),
        ),
    )

    @Test
    fun `성공이면 Repository 결과를 그대로 1회 emit 하고 onError 는 부르지 않는다`() = runTest {
        fakeRepository.result = eligibility
        val errors = mutableListOf<String>()

        useCase(betPoint = 10_000, userIds = listOf(12, 15), onError = { errors += it }).test {
            assertEquals(eligibility, awaitItem())
            awaitComplete()
        }

        assertEquals(emptyList(), errors)
    }

    @Test
    fun `betPoint 와 userIds 를 순서 그대로 Repository 에 넘긴다`() = runTest {
        fakeRepository.result = eligibility

        useCase(betPoint = 10_000, userIds = listOf(15, 12), onError = {}).test {
            awaitItem()
            awaitComplete()
        }

        assertEquals(listOf(10_000L to listOf(15L, 12L)), fakeRepository.calls)
    }

    @Test
    fun `code 700 이면 서버 message 를 onError 로 전달하고 emit 하지 않는다`() = runTest {
        fakeRepository.error = "같은 친구를 두 번 고를 수 없어요"
        val errors = mutableListOf<String>()

        useCase(betPoint = 10_000, userIds = listOf(12, 12), onError = { errors += it }).test {
            awaitComplete()
        }

        assertEquals(listOf("같은 친구를 두 번 고를 수 없어요"), errors)
    }

    @Test
    fun `네트워크 실패도 같은 onError 경로로 전달되고 emit 하지 않는다`() = runTest {
        fakeRepository.error = "네트워크 오류가 발생하였습니다. 네트워크를 확인하여 주세요."
        val errors = mutableListOf<String>()

        useCase(betPoint = 10_000, userIds = listOf(12), onError = { errors += it }).test {
            awaitComplete()
        }

        assertEquals(listOf("네트워크 오류가 발생하였습니다. 네트워크를 확인하여 주세요."), errors)
    }

    private class FakeChallengeRepository : ChallengeRepository {

        var result: BetEligibility? = null
        var error: String? = null
        val calls = mutableListOf<Pair<Long, List<Long>>>()

        override fun getBetEligibility(
            betPoint: Long,
            userIds: List<Long>,
            onError: (String) -> Unit,
        ): Flow<BetEligibility> = flow {
            calls += betPoint to userIds
            error?.let(onError) ?: result?.let { emit(it) }
        }

        override fun getReceivedChallenges(onError: (String) -> Unit): Flow<List<ReceivedChallenge>> = emptyFlow()

        override fun getWaitingChallenges(onError: (String) -> Unit): Flow<List<WaitingChallenge>> = emptyFlow()

        override fun getChallengeArchive(month: YearMonth, onError: (String) -> Unit): Flow<ChallengeArchive> =
            emptyFlow()

        override suspend fun createChallenge(
            input: ChallengeCreateInput,
            onSuccess: (challengeId: Long) -> Unit,
            onError: (String) -> Unit,
        ) = Unit

        override fun getChallengeDetail(challengeId: Long, onError: (String) -> Unit): Flow<ChallengeDetail> =
            emptyFlow()

        override suspend fun acceptChallenge(
            challengeId: Long,
            myMission: String,
            signature: Signature,
            onSuccess: () -> Unit,
            onError: (String) -> Unit,
        ) = Unit

        override suspend fun rejectChallenge(challengeId: Long, onSuccess: () -> Unit, onError: (String) -> Unit) = Unit

        override suspend fun startChallenge(challengeId: Long, onSuccess: () -> Unit, onError: (String) -> Unit) = Unit

        override suspend fun forfeitChallenge(challengeId: Long, onSuccess: () -> Unit, onError: (String) -> Unit) =
            Unit

        override suspend fun cancelChallenge(challengeId: Long, onSuccess: () -> Unit, onError: (String) -> Unit) = Unit
    }
}
