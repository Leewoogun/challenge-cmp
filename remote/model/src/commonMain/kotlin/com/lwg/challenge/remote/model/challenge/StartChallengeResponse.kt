package com.lwg.challenge.remote.model.challenge

import com.lwg.challenge.remote.model.BaseResponse
import kotlinx.serialization.Serializable

/**
 * POST /api/v1/challenges/{id}/start 성공 응답.
 */
@Serializable
data class StartChallengeResponse(
    val data: StartChallengeData = StartChallengeData(),
) : BaseResponse()

@Serializable
data class StartChallengeData(
    val challengeId: Long = 0L,
    /** 항상 `IN_PROGRESS`. */
    val status: String = "",
)
