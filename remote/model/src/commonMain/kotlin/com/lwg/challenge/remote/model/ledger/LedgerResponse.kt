package com.lwg.challenge.remote.model.ledger

import com.lwg.challenge.remote.model.BaseResponse
import com.lwg.challenge.remote.model.friend.FriendRecordFriendDto
import com.lwg.challenge.remote.model.serializer.WireLocalDateTimeSerializer
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

/** GET /api/v1/ledger — 페이지 없음. 정렬된 채로 도착하므로 앱이 재정렬하지 않는다. */
@Serializable
data class LedgerResponse(
    val data: LedgerData = LedgerData(),
) : BaseResponse()

@Serializable
data class LedgerData(
    val receivableTotal: Long = 0L,
    /** Σ |음수 balance|. 부호 없이 0 이상이다. */
    val payableTotal: Long = 0L,
    val items: List<LedgerItemDto> = emptyList(),
)

@Serializable
data class LedgerItemDto(
    val friend: FriendRecordFriendDto = FriendRecordFriendDto(),
    /** 양수 = 받을 돈, 음수 = 줄 돈. 0 은 오지 않는다. */
    val balance: Long = 0L,
    /** 줄 쪽이 "보냈어요" 한 미확정 금액. 없으면 [sentAt] 과 함께 null. */
    val sentAmount: Long? = null,
    /** "yyyy-MM-dd HH:mm:ss" (KST). 포맷이 어긋나면 null. */
    @Serializable(with = WireLocalDateTimeSerializer::class)
    val sentAt: LocalDateTime? = null,
    /** "받았어요" 로 확정될 금액. 받을 돈이 없으면 null. */
    val confirmAmount: Long? = null,
    /** 확정 뒤 남는 금액(0 이상). [confirmAmount] 가 null 이면 null. */
    val remainingAfterConfirm: Long? = null,
    /** 확정 뒤 내 포인트 잔액. 음수일 수 있다. 받을 쪽이 아니면 null. */
    val pointsAfterConfirm: Long? = null,
)
