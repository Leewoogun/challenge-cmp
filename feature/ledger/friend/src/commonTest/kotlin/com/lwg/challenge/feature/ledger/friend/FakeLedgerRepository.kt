package com.lwg.challenge.feature.ledger.friend

import com.lwg.challenge.domain.model.ledger.FriendLedgerPage
import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.ledger.SettlementConfirmed
import com.lwg.challenge.domain.model.ledger.SettlementSent
import com.lwg.challenge.domain.repository.LedgerRepository
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow

/**
 * 장부 화면용 [LedgerRepository] 페이크.
 *
 * 응답을 큐로 받는다 — 재시도·다음 쪽·정산 뒤 재조회는 호출 순서마다 다른 응답이 와야 검증이 성립한다.
 * 실패는 emit 없이 onError(또는 onConflict) 만 부른다 — 실제 RemoteDataSource 와 같은 계약이다.
 */
class FakeLedgerRepository : LedgerRepository {

    sealed interface Outcome<out T> {
        data class Success<T>(val value: T) : Outcome<T>
        data class Failure(val message: String) : Outcome<Nothing>
        data class Conflict(val message: String) : Outcome<Nothing>

        /** 응답이 오지 않는다. 요청 중 상태를 들여다볼 때 쓴다. */
        data object Pending : Outcome<Nothing>
    }

    private val ledgerOutcomes = ArrayDeque<Outcome<Ledger>>()
    private val pageOutcomes = ArrayDeque<Outcome<FriendLedgerPage>>()
    private val sendOutcomes = ArrayDeque<Outcome<SettlementSent>>()
    private val confirmOutcomes = ArrayDeque<Outcome<SettlementConfirmed>>()

    var getLedgerCallCount: Int = 0
        private set
    var sendCallCount: Int = 0
        private set
    var confirmCallCount: Int = 0
        private set

    /** 요청에 실려 나간 nextLedgerEntryId. 서버가 준 값을 그대로 되돌려 보내는지 여기서 본다. */
    val requestedNextLedgerEntryIds = mutableListOf<Long?>()

    /** 확정 요청에 실려 나간 expectedAmount. 앱이 계산하지 않고 confirmAmount 를 그대로 보내는지 본다. */
    val requestedExpectedAmounts = mutableListOf<Long>()

    fun enqueueLedger(outcome: Outcome<Ledger>) {
        ledgerOutcomes += outcome
    }

    fun enqueuePage(outcome: Outcome<FriendLedgerPage>) {
        pageOutcomes += outcome
    }

    fun enqueueSend(outcome: Outcome<SettlementSent>) {
        sendOutcomes += outcome
    }

    fun enqueueConfirm(outcome: Outcome<SettlementConfirmed>) {
        confirmOutcomes += outcome
    }

    override fun getLedger(onError: (String) -> Unit): Flow<Ledger> = flow {
        getLedgerCallCount += 1
        emitOutcome(checkNotNull(ledgerOutcomes.removeFirstOrNull()) { "enqueueLedger 로 응답을 먼저 심어야 한다" }, onError)
    }

    override fun getFriendLedger(
        friendId: Long,
        nextLedgerEntryId: Long?,
        size: Int,
        onError: (String) -> Unit,
    ): Flow<FriendLedgerPage> = flow {
        requestedNextLedgerEntryIds += nextLedgerEntryId
        emitOutcome(checkNotNull(pageOutcomes.removeFirstOrNull()) { "enqueuePage 로 응답을 먼저 심어야 한다" }, onError)
    }

    override fun sendSettlement(friendId: Long, onError: (String) -> Unit): Flow<SettlementSent> = flow {
        sendCallCount += 1
        emitOutcome(checkNotNull(sendOutcomes.removeFirstOrNull()) { "enqueueSend 로 응답을 먼저 심어야 한다" }, onError)
    }

    override fun confirmSettlement(
        friendId: Long,
        expectedAmount: Long,
        onError: (String) -> Unit,
        onConflict: (String) -> Unit,
    ): Flow<SettlementConfirmed> = flow {
        confirmCallCount += 1
        requestedExpectedAmounts += expectedAmount
        val outcome = checkNotNull(confirmOutcomes.removeFirstOrNull()) { "enqueueConfirm 으로 응답을 먼저 심어야 한다" }
        emitOutcome(outcome, onError, onConflict)
    }

    private suspend fun <T> FlowCollector<T>.emitOutcome(
        outcome: Outcome<T>,
        onError: (String) -> Unit,
        onConflict: (String) -> Unit = onError,
    ) {
        when (outcome) {
            is Outcome.Success -> emit(outcome.value)
            is Outcome.Failure -> onError(outcome.message)
            is Outcome.Conflict -> onConflict(outcome.message)
            Outcome.Pending -> awaitCancellation()
        }
    }
}
