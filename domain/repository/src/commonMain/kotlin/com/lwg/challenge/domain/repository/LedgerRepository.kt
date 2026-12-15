package com.lwg.challenge.domain.repository

import com.lwg.challenge.domain.model.ledger.FriendLedgerPage
import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.ledger.SettlementConfirmed
import com.lwg.challenge.domain.model.ledger.SettlementSent
import kotlinx.coroutines.flow.Flow

/** 친구 간 포인트 장부. 금액은 전부 서버 계산값이다. */
interface LedgerRepository {

    fun getLedger(
        onError: (String) -> Unit,
    ): Flow<Ledger>

    /**
     * @param nextLedgerEntryId 직전 응답의 [FriendLedgerPage.nextLedgerEntryId] 를 그대로 넘긴다. null 이면 맨 앞부터
     * @param size 한 번에 받을 개수. `1..50` 밖은 서버가 거부한다
     */
    fun getFriendLedger(
        friendId: Long,
        nextLedgerEntryId: Long?,
        size: Int,
        onError: (String) -> Unit,
    ): Flow<FriendLedgerPage>

    /** 그 시점 줄 돈 전액을 "보냈어요" 로 기록한다. 줄 돈이 없으면 [onError]. */
    fun sendSettlement(
        friendId: Long,
        onError: (String) -> Unit,
    ): Flow<SettlementSent>

    /**
     * @param expectedAmount 장부의 `confirmAmount` 그대로
     * @param onConflict 금액이 바뀌어 거부됐다. 장부를 다시 불러야 한다 — 다른 실패([onError])와 구분된다
     */
    fun confirmSettlement(
        friendId: Long,
        expectedAmount: Long,
        onError: (String) -> Unit,
        onConflict: (String) -> Unit,
    ): Flow<SettlementConfirmed>
}
