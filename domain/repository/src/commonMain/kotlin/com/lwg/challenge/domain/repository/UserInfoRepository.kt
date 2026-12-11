package com.lwg.challenge.domain.repository

import com.lwg.challenge.domain.model.user.CacheStrategy
import com.lwg.challenge.domain.model.user.UserInfo
import kotlinx.coroutines.flow.Flow

interface UserInfoRepository {
    fun getUserInfo(
        onError: (String) -> Unit,
        cacheStrategy: CacheStrategy = CacheStrategy.CACHE_FIRST,
    ): Flow<UserInfo>

    /** 잔액은 다른 기기·자정 정산으로 바뀌므로 캐시하지 않고 매번 서버에서 받는다. */
    fun getMyPoints(onError: (String) -> Unit): Flow<Long>

    suspend fun clearUserInfoCache()
}
