package com.lwg.challenge.feature.mypage.mypage

import com.lwg.challenge.domain.model.user.CacheStrategy
import com.lwg.challenge.domain.model.user.UserInfo
import com.lwg.challenge.domain.repository.UserInfoRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow

class FakeUserInfoRepository : UserInfoRepository {

    private val cache = MutableStateFlow<UserInfo?>(null)

    // 캐시 없을 때 getUserInfo가 fetch해서 저장/emit할 값
    var fetchResult: UserInfo? = null
    var error: String? = null

    /** non-null 이면 getUserInfo 응답을 이 gate 가 열릴 때까지 미룬다 — 재조회 중 Loading 을 관찰할 때 쓴다. */
    var gate: CompletableDeferred<Unit>? = null

    /** null 이면 잔액 조회 실패로 emit 없이 끝난다. */
    var points: Long? = null

    var getUserInfoCallCount: Int = 0
        private set

    var clearUserInfoCacheCalled = false
        private set

    fun seedCache(userInfo: UserInfo?) {
        cache.value = userInfo
    }

    override fun getUserInfo(
        onError: (String) -> Unit,
        cacheStrategy: CacheStrategy,
    ): Flow<UserInfo> = flow {
        getUserInfoCallCount += 1
        gate?.await()
        val currentError = error
        if (currentError != null) {
            onError(currentError)
            return@flow
        }
        val cached = cache.value
        if (cacheStrategy == CacheStrategy.CACHE_FIRST && cached != null) {
            emit(cached)
        } else {
            val fetched = fetchResult
            if (fetched != null) {
                cache.value = fetched
                emit(fetched)
            }
        }
    }

    override fun getMyPoints(onError: (String) -> Unit): Flow<Long> = flow {
        points?.let { emit(it) }
    }

    override suspend fun clearUserInfoCache() {
        clearUserInfoCacheCalled = true
        cache.value = null
    }
}
