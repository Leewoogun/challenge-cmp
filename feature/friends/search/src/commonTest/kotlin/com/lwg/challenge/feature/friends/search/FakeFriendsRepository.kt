package com.lwg.challenge.feature.friends.search

import com.lwg.challenge.domain.model.friend.Friend
import com.lwg.challenge.domain.model.friend.FriendChallengePage
import com.lwg.challenge.domain.model.friend.FriendRecord
import com.lwg.challenge.domain.model.friend.FriendRequest
import com.lwg.challenge.domain.model.friend.UserSearchResult
import com.lwg.challenge.domain.repository.FriendsRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow

/**
 * 테스트용 [FriendsRepository] 페이크.
 *
 * - `getFriendList` / `getReceivedRequestList` / `searchUsers` 는 StateFlow 백킹 → 외부에서 emit 변경 가능.
 * - `searchInitialError` / 각 mutation 의 `*Result` 로 성공/실패 시나리오 주입.
 * - mutation 호출 시 인자 기록 (호출 검증용).
 */
class FakeFriendsRepository : FriendsRepository {

    val friendsFlow = MutableStateFlow<List<Friend>>(emptyList())
    val receivedRequestsFlow = MutableStateFlow<List<FriendRequest>>(emptyList())
    val searchResultsFlow = MutableStateFlow<List<UserSearchResult>>(emptyList())

    /** non-null 이면 searchUsers 가 onError 를 부르고 아무것도 내지 않고 끝난다(원격 실패와 같은 모양). */
    var searchInitialError: String? = null

    /** non-null 이면 searchUsers 가 이 gate 가 열릴 때까지 응답하지 않는다 — Searching 을 관찰할 때 쓴다. */
    var searchGate: CompletableDeferred<Unit>? = null

    /** 다음 mutation 에러 메시지. null 이면 성공(onSuccess). */
    var sendRequestError: String? = null
    var acceptRequestError: String? = null
    var rejectRequestError: String? = null
    var cancelRequestError: String? = null

    /** sendRequest 성공 시 넘겨 줄 requestId. */
    var sentRequestId: Long = 9000L

    /** non-null 이면 mutation 이 이 gate 가 열릴 때까지 응답하지 않는다 — 요청 중 상태를 관찰할 때 쓴다. */
    var mutationGate: CompletableDeferred<Unit>? = null

    val sendRequestCalls = mutableListOf<Long>()
    val acceptRequestCalls = mutableListOf<Long>()
    val rejectRequestCalls = mutableListOf<Long>()
    val cancelRequestCalls = mutableListOf<Long>()

    val searchCalls = mutableListOf<String>()

    override fun searchUsers(
        nickname: String,
        onError: (String) -> Unit,
    ): Flow<List<UserSearchResult>> {
        searchCalls += nickname
        return flow {
            searchGate?.await()
            val error = searchInitialError
            if (error != null) onError(error) else emitAll(searchResultsFlow)
        }
    }

    override fun getFriendList(onError: (String) -> Unit): Flow<List<Friend>> =
        friendsFlow.asStateFlow()

    override fun getReceivedRequestList(onError: (String) -> Unit): Flow<List<FriendRequest>> =
        receivedRequestsFlow.asStateFlow()

    override suspend fun sendRequest(
        receiverId: Long,
        onSuccess: (requestId: Long) -> Unit,
        onError: (String) -> Unit,
    ) {
        sendRequestCalls += receiverId
        mutationGate?.await()
        sendRequestError.let { if (it == null) onSuccess(sentRequestId) else onError(it) }
    }

    override suspend fun acceptRequest(
        requestId: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        acceptRequestCalls += requestId
        mutationGate?.await()
        acceptRequestError.let { if (it == null) onSuccess() else onError(it) }
    }

    override suspend fun rejectRequest(
        requestId: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        rejectRequestCalls += requestId
        rejectRequestError.let { if (it == null) onSuccess() else onError(it) }
    }

    override suspend fun cancelRequest(
        requestId: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        cancelRequestCalls += requestId
        mutationGate?.await()
        cancelRequestError.let { if (it == null) onSuccess() else onError(it) }
    }

    override fun getFriendRecord(friendId: Long, onError: (String) -> Unit): Flow<FriendRecord> = emptyFlow()

    override fun getFriendChallenges(
        friendId: Long,
        nextChallengeId: Long?,
        size: Int,
        onError: (String) -> Unit,
    ): Flow<FriendChallengePage> = emptyFlow()
}
