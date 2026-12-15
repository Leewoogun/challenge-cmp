package com.lwg.challenge.remote.model.user

import com.lwg.challenge.remote.model.BaseResponse
import com.lwg.challenge.remote.model.friend.FriendRecordFriendDto
import kotlinx.serialization.Serializable

/** GET /api/v1/users/me/withdrawal-check */
@Serializable
data class WithdrawalCheckResponse(
    val data: WithdrawalCheckData = WithdrawalCheckData(),
) : BaseResponse()

/** [canWithdraw] 기본값이 false 인 이유: 키가 빠진 응답으로 탈퇴 확인을 건너뛰지 않게 한다. */
@Serializable
data class WithdrawalCheckData(
    val canWithdraw: Boolean = false,
    /** 새 사유가 붙어도 응답 전체가 깨지지 않게 enum 이 아닌 String 으로 받는다. */
    val blockers: List<String> = emptyList(),
    val payables: List<FriendAmountDto> = emptyList(),
    val activePointChallenges: List<ActivePointChallengeDto> = emptyList(),
    val receivables: List<FriendAmountDto> = emptyList(),
    val receivableTotal: Long = 0L,
)

@Serializable
data class FriendAmountDto(
    val friend: FriendRecordFriendDto = FriendRecordFriendDto(),
    val amount: Long = 0L,
)

@Serializable
data class ActivePointChallengeDto(
    val challengeId: Long = 0L,
    val title: String = "",
    val status: String = "",
)
