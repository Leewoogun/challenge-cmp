package com.lwg.challenge.feature.home

import com.lwg.challenge.domain.model.UserRecord
import com.lwg.challenge.domain.repository.RecordRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakeRecordRepository : RecordRepository {

    var record: UserRecord? = null
    var error: String? = null

    /** non-null 이면 응답을 이 gate 가 열릴 때까지 미룬다 — 재조회 중 Loading 을 관찰할 때 쓴다. */
    var gate: CompletableDeferred<Unit>? = null

    var callCount: Int = 0
        private set

    override fun getMyRecord(onError: (String) -> Unit): Flow<UserRecord> = flow {
        callCount += 1
        gate?.await()
        val current = record
        val currentError = error
        when {
            current != null -> emit(current)
            currentError != null -> onError(currentError)
        }
    }
}
