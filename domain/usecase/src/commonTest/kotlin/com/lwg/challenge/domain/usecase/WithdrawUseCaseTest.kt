package com.lwg.challenge.domain.usecase

import app.cash.turbine.test
import com.lwg.challenge.domain.model.AuthTokens
import com.lwg.challenge.domain.model.LoginResult
import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.user.CacheStrategy
import com.lwg.challenge.domain.model.user.FriendAmount
import com.lwg.challenge.domain.model.user.UserInfo
import com.lwg.challenge.domain.model.user.WithdrawalBlocker
import com.lwg.challenge.domain.model.user.WithdrawalCheck
import com.lwg.challenge.domain.repository.LoginRepository
import com.lwg.challenge.domain.repository.UserInfoRepository
import com.lwg.challenge.domain.repository.WithdrawRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WithdrawUseCaseTest {

    private val fakeWithdraw = FakeWithdrawRepository()
    private val fakeLogin = FakeLoginRepository()
    private val withdrawUseCase = WithdrawUseCase(fakeWithdraw, LogoutUseCase(fakeLogin, FakeUserInfoRepository()))
    private val getWithdrawalCheck = GetWithdrawalCheckUseCase(fakeWithdraw)

    private val check = WithdrawalCheck(
        canWithdraw = false,
        blockers = listOf(WithdrawalBlocker.PAYABLE),
        payables = listOf(FriendAmount(UserBrief(42L, "민수", null), 5_000L)),
        activePointChallenges = emptyList(),
        receivables = emptyList(),
        receivableTotal = 0L,
    )

    @Test
    fun `탈퇴 전 확인은 서버 결과를 그대로 흘린다`() = runTest {
        fakeWithdraw.check = check

        getWithdrawalCheck(onError = {}).test {
            assertEquals(check, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `기존 호출처럼 인자 없이 부르면 받을 돈을 포기하지 않는다`() = runTest {
        withdrawUseCase(onSuccess = {}, onError = {})

        assertEquals(listOf(false), fakeWithdraw.forfeitRequests)
    }

    @Test
    fun `포기에 동의하면 forfeitReceivables true 로 탈퇴하고 로컬을 정리한다`() = runTest {
        var succeeded = false

        withdrawUseCase(onSuccess = { succeeded = true }, onError = {}, forfeitReceivables = true)

        assertEquals(listOf(true), fakeWithdraw.forfeitRequests)
        assertTrue(succeeded)
        assertTrue(fakeLogin.clearTokensCalled)
    }

    @Test
    fun `상태가 바뀐 705 면 onConflict 로만 오고 로컬을 남긴다`() = runTest {
        fakeWithdraw.conflict = "정산 후 탈퇴할 수 있어요"
        val errors = mutableListOf<String>()
        val conflicts = mutableListOf<String>()
        var succeeded = false

        withdrawUseCase(
            onSuccess = { succeeded = true },
            onError = { errors += it },
            onConflict = { conflicts += it },
        )

        assertEquals(listOf("정산 후 탈퇴할 수 있어요"), conflicts)
        assertEquals(emptyList(), errors)
        assertFalse(succeeded)
        assertFalse(fakeLogin.clearTokensCalled)
    }

    @Test
    fun `onConflict 를 넘기지 않으면 705 문구가 onError 로 간다`() = runTest {
        fakeWithdraw.conflict = "받을 돈을 포기해야 탈퇴할 수 있어요"
        val errors = mutableListOf<String>()

        withdrawUseCase(onSuccess = {}, onError = { errors += it })

        assertEquals(listOf("받을 돈을 포기해야 탈퇴할 수 있어요"), errors)
        assertFalse(fakeLogin.clearTokensCalled)
    }

    private class FakeWithdrawRepository : WithdrawRepository {

        var check: WithdrawalCheck? = null
        var conflict: String? = null
        val forfeitRequests = mutableListOf<Boolean>()

        override fun getWithdrawalCheck(onError: (String) -> Unit): Flow<WithdrawalCheck> = flow {
            check?.let { emit(it) }
        }

        override suspend fun withdraw(
            forfeitReceivables: Boolean,
            onSuccess: () -> Unit,
            onError: (String) -> Unit,
            onConflict: (String) -> Unit,
        ) {
            forfeitRequests += forfeitReceivables
            val currentConflict = conflict
            if (currentConflict != null) onConflict(currentConflict) else onSuccess()
        }
    }

    private class FakeLoginRepository : LoginRepository {

        var clearTokensCalled = false
            private set

        override fun loginWithKakao(kakaoAccessToken: String, onError: (String) -> Unit): Flow<LoginResult> = emptyFlow()

        override fun loginWithTestAccount(
            testUserNo: Int,
            onError: (String) -> Unit,
            onUnsupported: () -> Unit,
        ): Flow<LoginResult> = emptyFlow()

        override suspend fun getStoredTokens(): AuthTokens = AuthTokens.Empty

        override suspend fun logout() = Unit

        override suspend fun clearTokens() {
            clearTokensCalled = true
        }
    }

    private class FakeUserInfoRepository : UserInfoRepository {

        override fun getUserInfo(onError: (String) -> Unit, cacheStrategy: CacheStrategy): Flow<UserInfo> = emptyFlow()

        override fun getMyPoints(onError: (String) -> Unit): Flow<Long> = emptyFlow()

        override suspend fun clearUserInfoCache() = Unit
    }
}
