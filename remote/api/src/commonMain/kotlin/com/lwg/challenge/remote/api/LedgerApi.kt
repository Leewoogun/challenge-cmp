package com.lwg.challenge.remote.api

import com.lwg.challenge.remote.model.ledger.FriendLedgerResponse
import com.lwg.challenge.remote.model.ledger.LedgerResponse
import com.lwg.challenge.remote.model.ledger.SettlementConfirmRequest
import com.lwg.challenge.remote.model.ledger.SettlementConfirmResponse
import com.lwg.challenge.remote.model.ledger.SettlementSentResponse
import com.lwg.challenge.remote.network.util.ApiResult
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.Path
import de.jensklingenberg.ktorfit.http.Query

/** 친구 간 포인트 장부 API. 금액은 전부 서버 계산값이다. */
interface LedgerApi {

    /** GET /api/v1/ledger — 장부가 0 이 아닌 친구 전부. 페이지 없음. */
    @GET("api/v1/ledger")
    suspend fun getLedger(): ApiResult<LedgerResponse>

    /**
     * GET /api/v1/friends/{friendId}/ledger — 이 친구가 상대방인 내 원장 행. `ledgerEntryId DESC`, 키 기반 페이지네이션.
     *
     * @param nextLedgerEntryId 직전 응답의 `nextLedgerEntryId` 를 그대로 보낸다. null 이면 쿼리가 빠져 맨 앞부터 온다
     * @param size `1..50`. 범위 밖은 서버가 code 700 으로 거부한다
     */
    @GET("api/v1/friends/{friendId}/ledger")
    suspend fun getFriendLedger(
        @Path("friendId") friendId: Long,
        @Query("nextLedgerEntryId") nextLedgerEntryId: Long?,
        @Query("size") size: Int,
    ): ApiResult<FriendLedgerResponse>

    /** 줄 돈 전액을 "보냈어요" 로 기록한다. 같은 금액으로 다시 불러도 200 이고 알림은 다시 가지 않는다. */
    @POST("api/v1/friends/{friendId}/settlement/sent")
    suspend fun sendSettlement(
        @Path("friendId") friendId: Long,
    ): ApiResult<SettlementSentResponse>

    /** `expectedAmount` 가 서버 금액과 다르면 code 705 다. */
    @POST("api/v1/friends/{friendId}/settlement/confirm")
    suspend fun confirmSettlement(
        @Path("friendId") friendId: Long,
        @Body body: SettlementConfirmRequest,
    ): ApiResult<SettlementConfirmResponse>
}
