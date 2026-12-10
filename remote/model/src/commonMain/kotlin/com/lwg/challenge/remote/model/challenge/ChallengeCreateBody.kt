package com.lwg.challenge.remote.model.challenge

import kotlinx.serialization.Serializable

/**
 * POST /api/v1/challenges 요청 body.
 */
@Serializable
data class ChallengeCreateBody(
    /** 초대할 친구 1~4명. 순서가 계약서·상세의 참가자 순서가 된다. */
    val opponentIds: List<Long>,
    val myMission: String,
    val betType: BetTypeDto,
    /** `TEXT` 일 때만 값이 있다. */
    val betContent: String?,
    /** `POINT` 일 때만 값이 있다. */
    val betPoint: Long?,
    /** "yyyy-MM-dd" */
    val challengeDate: String,
    /** 챌린저 서명. `SignatureCodec.encode` 출력 문자열 그대로다. */
    val signature: String,
)
