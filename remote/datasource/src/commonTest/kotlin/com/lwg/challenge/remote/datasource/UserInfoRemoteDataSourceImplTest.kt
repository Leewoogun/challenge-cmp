package com.lwg.challenge.remote.datasource

import com.lwg.challenge.remote.api.UserApi
import com.lwg.challenge.remote.model.user.FcmTokenRequest
import com.lwg.challenge.remote.model.user.FcmTokenResponse
import com.lwg.challenge.remote.model.user.UserInfoData
import com.lwg.challenge.remote.model.user.UserInfoResponse
import com.lwg.challenge.remote.model.user.WithdrawResponse
import com.lwg.challenge.remote.model.user.WithdrawalCheckResponse
import com.lwg.challenge.remote.network.util.ApiResult
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class UserInfoRemoteDataSourceImplTest {

    private fun meResult(points: Long?) = ApiResult.Success(
        UserInfoResponse(data = UserInfoData(id = 1L, nickname = "이우건", points = points)),
    )

    @Test
    fun `getMyPoints 성공 - 잔액을 emit 한다`() = runTest {
        val dataSource = UserInfoRemoteDataSourceImpl(FakeUserApi(meResult(1_000_000L)))
        val errors = mutableListOf<String>()

        val emitted = dataSource.getMyPoints(onError = { errors.add(it) }).toList()

        assertEquals(listOf(1_000_000L), emitted)
        assertEquals(emptyList(), errors)
    }

    @Test
    fun `getMyPoints 잔액 키 누락 - emit 없이 onError`() = runTest {
        val dataSource = UserInfoRemoteDataSourceImpl(FakeUserApi(meResult(null)))
        val errors = mutableListOf<String>()

        val emitted = dataSource.getMyPoints(onError = { errors.add(it) }).toList()

        assertEquals(emptyList(), emitted)
        assertEquals(listOf("포인트를 불러오지 못했어요"), errors)
    }

    @Test
    fun `getMyPoints 실패 - 서버 message 로 onError`() = runTest {
        val dataSource = UserInfoRemoteDataSourceImpl(FakeUserApi(ApiResult.Failure.CustomError(code = 700, message = "잘못된 요청")))
        val errors = mutableListOf<String>()

        val emitted = dataSource.getMyPoints(onError = { errors.add(it) }).toList()

        assertEquals(emptyList(), emitted)
        assertEquals(listOf("잘못된 요청"), errors)
    }

    @Test
    fun `getUserInfo 는 잔액 키가 없어도 프로필을 emit 한다`() = runTest {
        val dataSource = UserInfoRemoteDataSourceImpl(FakeUserApi(meResult(null)))

        val emitted = dataSource.getUserInfo(onError = {}).toList()

        assertEquals(listOf("이우건"), emitted.map { it.nickname })
    }
}

private class FakeUserApi(
    private val meResult: ApiResult<UserInfoResponse>,
) : UserApi {

    override suspend fun getMe(): ApiResult<UserInfoResponse> = meResult

    override suspend fun updateFcmToken(body: FcmTokenRequest): ApiResult<FcmTokenResponse> = error("not used")

    override suspend fun getWithdrawalCheck(): ApiResult<WithdrawalCheckResponse> = error("not used")

    override suspend fun withdraw(forfeitReceivables: Boolean): ApiResult<WithdrawResponse> = error("not used")
}
