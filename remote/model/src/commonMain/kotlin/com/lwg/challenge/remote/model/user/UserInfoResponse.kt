package com.lwg.challenge.remote.model.user

import com.lwg.challenge.remote.model.BaseResponse
import kotlinx.serialization.Serializable

/** GET /api/v1/users/me */
@Serializable
data class UserInfoResponse(
    val data: UserInfoData = UserInfoData(),
) : BaseResponse()

@Serializable
data class UserInfoData(
    val id: Long = 0L,
    val kakaoId: Long = 0L,
    val nickname: String = "",
    val profileImageUrl: String? = null,
    /** 잔액. 빠지면 null 로 받아 잔액 조회만 실패시키고 프로필은 살린다. */
    val points: Long? = null,
)
