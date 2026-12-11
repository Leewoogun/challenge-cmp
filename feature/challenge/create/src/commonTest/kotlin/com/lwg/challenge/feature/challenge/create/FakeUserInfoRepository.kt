package com.lwg.challenge.feature.challenge.create

import com.lwg.challenge.domain.model.user.CacheStrategy
import com.lwg.challenge.domain.model.user.UserInfo
import com.lwg.challenge.domain.repository.UserInfoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow

/** 잔액 조회만 쓰는 페이크. [points] 가 null 이면 조회 실패로 emit 없이 끝난다. */
class FakeUserInfoRepository : UserInfoRepository {

    var points: Long? = 1_000_000L

    var getMyPointsCallCount: Int = 0
        private set

    override fun getUserInfo(onError: (String) -> Unit, cacheStrategy: CacheStrategy): Flow<UserInfo> = emptyFlow()

    override fun getMyPoints(onError: (String) -> Unit): Flow<Long> = flow {
        getMyPointsCallCount += 1
        points?.let { emit(it) }
    }

    override suspend fun clearUserInfoCache() = Unit
}
