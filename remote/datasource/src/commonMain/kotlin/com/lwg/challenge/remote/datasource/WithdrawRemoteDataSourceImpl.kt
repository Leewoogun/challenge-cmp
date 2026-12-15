package com.lwg.challenge.remote.datasource

import com.lwg.challenge.data.datasource.remote.WithdrawRemoteDataSource
import com.lwg.challenge.domain.model.user.WithdrawalCheck
import com.lwg.challenge.remote.api.UserApi
import com.lwg.challenge.remote.datasource.util.suspendOnFailureWithConflict
import com.lwg.challenge.remote.mapper.toWithdrawalCheck
import com.lwg.challenge.remote.network.util.suspendOnFailureWithErrorHandling
import com.lwg.challenge.remote.network.util.suspendOnSuccess
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single

@Single(binds = [WithdrawRemoteDataSource::class])
class WithdrawRemoteDataSourceImpl(
    private val userApi: UserApi,
) : WithdrawRemoteDataSource {

    override fun getWithdrawalCheck(onError: (String) -> Unit): Flow<WithdrawalCheck> = flow {
        userApi.getWithdrawalCheck()
            .suspendOnSuccess { this@flow.emit(response.toWithdrawalCheck()) }
            .suspendOnFailureWithErrorHandling(onError)
    }

    override suspend fun withdraw(
        forfeitReceivables: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        onConflict: (String) -> Unit,
    ) {
        userApi.withdraw(forfeitReceivables)
            .suspendOnSuccess { onSuccess() }
            // 701·705 모두 envelope 에러라 서버 message 가 그대로 실린다. 원인별 문구를 서버가 쥔다.
            .suspendOnFailureWithConflict(onConflict = onConflict, onError = onError)
    }
}
