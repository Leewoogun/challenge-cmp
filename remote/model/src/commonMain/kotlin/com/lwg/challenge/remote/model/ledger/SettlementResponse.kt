package com.lwg.challenge.remote.model.ledger

import com.lwg.challenge.remote.model.BaseResponse
import com.lwg.challenge.remote.model.serializer.WireLocalDateTimeSerializer
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

/** POST /api/v1/friends/{friendId}/settlement/sent — 요청 본문 없음. */
@Serializable
data class SettlementSentResponse(
    val data: SettlementSentData = SettlementSentData(),
) : BaseResponse()

@Serializable
data class SettlementSentData(
    val balance: Long = 0L,
    val sentAmount: Long? = null,
    /** "yyyy-MM-dd HH:mm:ss" (KST). 포맷이 어긋나면 null. */
    @Serializable(with = WireLocalDateTimeSerializer::class)
    val sentAt: LocalDateTime? = null,
)

/** POST /api/v1/friends/{friendId}/settlement/confirm 요청 body. */
@Serializable
data class SettlementConfirmRequest(
    /** 장부 응답의 `confirmAmount` 그대로. 서버 금액과 다르면 705. */
    val expectedAmount: Long,
)

/** POST /api/v1/friends/{friendId}/settlement/confirm — 확정 뒤 상태. */
@Serializable
data class SettlementConfirmResponse(
    val data: SettlementConfirmData = SettlementConfirmData(),
) : BaseResponse()

@Serializable
data class SettlementConfirmData(
    val settledAmount: Long = 0L,
    val balance: Long = 0L,
    val sentAmount: Long? = null,
    @Serializable(with = WireLocalDateTimeSerializer::class)
    val sentAt: LocalDateTime? = null,
    val confirmAmount: Long? = null,
    /** 남은 장부를 다시 "받았어요" 로 확정하면 될 내 포인트 잔액. 음수일 수 있다. 받을 돈이 없으면 null. */
    val pointsAfterConfirm: Long? = null,
)
