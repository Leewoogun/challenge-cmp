package com.lwg.challenge.domain.repository

import com.lwg.challenge.domain.model.user.WithdrawalCheck
import kotlinx.coroutines.flow.Flow

interface WithdrawRepository {

    fun getWithdrawalCheck(onError: (String) -> Unit): Flow<WithdrawalCheck>

    /**
     * 계정을 탈퇴시킨다. 이미 탈퇴한 계정으로 다시 불러도 성공한다(서버가 멱등하다).
     *
     * 로그아웃과 달리 실패를 삼키지 않는다 — 카카오 연결 해제가 이행되지 않았는데 성공이라고
     * 답하면 안 되고, 그 실패는 재시도로 풀린다. 그래서 [onSuccess] 와 [onError] 가 갈린다.
     *
     * 로컬 토큰·캐시는 건드리지 않는다 — 정리 책임은 호출자(WithdrawUseCase)에 있다.
     *
     * @param forfeitReceivables 받을 돈을 포기한다. 받을 돈이 남았는데 false 면 [onConflict]
     * @param onConflict 사전 확인 뒤 상태가 바뀌어 거부됐다. 탈퇴 전 확인을 다시 불러야 한다
     */
    suspend fun withdraw(
        forfeitReceivables: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        onConflict: (String) -> Unit,
    )
}
