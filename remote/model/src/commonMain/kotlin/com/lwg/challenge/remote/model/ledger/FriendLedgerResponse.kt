package com.lwg.challenge.remote.model.ledger

import com.lwg.challenge.remote.model.BaseResponse
import com.lwg.challenge.remote.model.challenge.ChallengeOutcomeDto
import com.lwg.challenge.remote.model.friend.FriendRecordFriendDto
import com.lwg.challenge.remote.model.serializer.WireLocalDateSerializer
import com.lwg.challenge.remote.model.serializer.WireLocalDateTimeSerializer
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

/** GET /api/v1/friends/{friendId}/ledger — `ledgerEntryId DESC` 키 기반 페이지네이션. */
@Serializable
data class FriendLedgerResponse(
    val data: FriendLedgerData = FriendLedgerData(),
) : BaseResponse()

/**
 * @property nextLedgerEntryId **다음 쪽 첫 항목**의 id(이번 쪽 마지막 항목 id 가 아니다). 다음 요청에 그대로 싣는다
 * @property isPageEnd 기본값이 `true` 인 이유: 키가 빠진 응답에서 `false` 면 null 키로 첫 쪽을 반복 요청한다
 */
@Serializable
data class FriendLedgerData(
    val friend: FriendRecordFriendDto = FriendRecordFriendDto(),
    val balance: Long = 0L,
    val sentAmount: Long? = null,
    /** "yyyy-MM-dd HH:mm:ss" (KST). 포맷이 어긋나면 null. */
    @Serializable(with = WireLocalDateTimeSerializer::class)
    val sentAt: LocalDateTime? = null,
    val confirmAmount: Long? = null,
    val remainingAfterConfirm: Long? = null,
    /** 확정 뒤 내 포인트 잔액. 음수일 수 있다. 받을 쪽이 아니면 null. */
    val pointsAfterConfirm: Long? = null,
    val entries: List<LedgerEntryDto> = emptyList(),
    val nextLedgerEntryId: Long? = null,
    val isPageEnd: Boolean = true,
)

@Serializable
data class LedgerEntryDto(
    val ledgerEntryId: Long = 0L,
    /** 새 종류가 붙어도 응답 전체가 깨지지 않게 enum 이 아닌 String 으로 받는다. */
    val type: String = "",
    /** 내 관점 ±. */
    val amount: Long = 0L,
    /** "yyyy-MM-dd HH:mm:ss" (KST). 포맷이 어긋나면 null. */
    @Serializable(with = WireLocalDateTimeSerializer::class)
    val createdAt: LocalDateTime? = null,
    /** `CHALLENGE` 일 때만 non-null. */
    val challenge: LedgerChallengeDto? = null,
)

@Serializable
data class LedgerChallengeDto(
    val challengeId: Long = 0L,
    /** 내 미션 그대로. 서버가 자르지 않는다. */
    val title: String = "",
    /** "yyyy-MM-dd" (KST). 포맷이 어긋나면 null. */
    @Serializable(with = WireLocalDateSerializer::class)
    val challengeDate: LocalDate? = null,
    val betPoint: Long = 0L,
    val myOutcome: ChallengeOutcomeDto,
)
