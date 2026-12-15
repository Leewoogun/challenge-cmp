package com.lwg.challenge.feature.mypage.mypage

import com.lwg.challenge.domain.model.user.WithdrawalCheck
import com.lwg.challenge.domain.repository.WithdrawRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakeWithdrawRepository : WithdrawRepository {

    var error: String? = null

    /** non-null 이면 [withdraw] 가 사전 확인 뒤 상태가 바뀌었다며(705) 이 문구로 거부한다. */
    var conflict: String? = null

    /** 설정하면 [withdraw] 가 완료될 때까지 멈춘다 — '진행 중' 상태를 붙잡아 두기 위한 스위치. */
    var gate: CompletableDeferred<Unit>? = null

    /** 차례로 꺼내 쓰는 탈퇴 전 확인 응답. 비면 [defaultCheck]. null 원소는 조회 실패다. */
    val checks = ArrayDeque<WithdrawalCheck?>()

    var defaultCheck: WithdrawalCheck = CLEAR_CHECK

    /** 설정하면 탈퇴 전 확인 응답이 이 gate 가 열릴 때까지 멈춘다. */
    var checkGate: CompletableDeferred<Unit>? = null

    var checkError: String = "탈퇴할 수 있는지 확인하지 못했어요"

    var callCount: Int = 0
        private set

    var checkCallCount: Int = 0
        private set

    val forfeitReceivablesArgs = mutableListOf<Boolean>()

    override fun getWithdrawalCheck(onError: (String) -> Unit): Flow<WithdrawalCheck> = flow {
        checkCallCount += 1
        checkGate?.await()
        val check = if (checks.isEmpty()) defaultCheck else checks.removeFirst()
        if (check == null) onError(checkError) else emit(check)
    }

    override suspend fun withdraw(
        forfeitReceivables: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        onConflict: (String) -> Unit,
    ) {
        callCount += 1
        forfeitReceivablesArgs += forfeitReceivables
        gate?.await()

        val currentConflict = conflict
        val currentError = error
        when {
            currentConflict != null -> onConflict(currentConflict)
            currentError != null -> onError(currentError)
            else -> onSuccess()
        }
    }

    companion object {
        val CLEAR_CHECK = WithdrawalCheck(
            canWithdraw = true,
            blockers = emptyList(),
            payables = emptyList(),
            activePointChallenges = emptyList(),
            receivables = emptyList(),
            receivableTotal = 0,
        )
    }
}
