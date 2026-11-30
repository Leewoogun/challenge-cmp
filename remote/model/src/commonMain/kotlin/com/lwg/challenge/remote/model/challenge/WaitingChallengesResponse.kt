package com.lwg.challenge.remote.model.challenge

import com.lwg.challenge.remote.model.BaseResponse
import com.lwg.challenge.remote.model.serializer.WireLocalDateTimeSerializer
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

/**
 * GET /api/v1/challenges/waiting
 *
 * 내가 서명한 `PENDING` ∧ 마감 전 챌린지 전체. `id DESC` 로 오며 페이지네이션이 없다.
 */
@Serializable
data class WaitingChallengesResponse(
    val data: WaitingChallengesData = WaitingChallengesData(),
) : BaseResponse()

@Serializable
data class WaitingChallengesData(
    val challenges: List<WaitingChallengeDto> = emptyList(),
)

@Serializable
data class WaitingChallengeDto(
    val challengeId: Long = 0L,
    val sentByMe: Boolean,
    val rejectRule: RejectRuleDto,
    val canStartNow: Boolean = false,
    val myMission: String = "",
    val bet: String = "",
    /** "yyyy-MM-dd HH:mm:ss" (KST). 포맷이 어긋나면 null. */
    @Serializable(with = WireLocalDateTimeSerializer::class)
    val deadline: LocalDateTime? = null,
    /** 나를 뺀 전원(거절자 포함). 신청자가 남이면 맨 앞. */
    val members: List<MemberDto> = emptyList(),
)
