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
    val betContent: String,
    /** "yyyy-MM-dd" */
    val challengeDate: String,
    /** 챌린저 서명. `SignatureCodec.encode` 출력 문자열 그대로다. */
    val signature: String,
    /** 2명 챌린지는 무엇을 보내도 서버가 `CANCEL_ALL` 로 저장한다. */
    val rejectRule: RejectRuleDto,
)
