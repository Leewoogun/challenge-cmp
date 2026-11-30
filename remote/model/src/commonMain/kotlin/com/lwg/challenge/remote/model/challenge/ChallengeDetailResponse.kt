package com.lwg.challenge.remote.model.challenge

import com.lwg.challenge.remote.model.BaseResponse
import com.lwg.challenge.remote.model.serializer.WireLocalDateSerializer
import com.lwg.challenge.remote.model.serializer.WireLocalDateTimeSerializer
import com.lwg.challenge.remote.model.verification.VerificationResultDto
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

/**
 * GET /api/v1/challenges/{id}
 */
@Serializable
data class ChallengeDetailResponse(
    val data: ChallengeDetailData,
) : BaseResponse()

@Serializable
data class ChallengeDetailData(
    val challengeId: Long = 0L,
    val status: String = "",
    /** "yyyy-MM-dd" (예: "2026-08-03"). 포맷이 어긋나면 null. */
    @Serializable(with = WireLocalDateSerializer::class)
    val challengeDate: LocalDate? = null,
    /** "yyyy-MM-dd HH:mm:ss" (KST). 포맷이 어긋나면 null. */
    @Serializable(with = WireLocalDateTimeSerializer::class)
    val deadline: LocalDateTime? = null,
    val betContent: String = "",
    val rejectRule: RejectRuleDto,
    /** 계약서 본문에 실린 거절 규칙 문장. 본문에 문장이 없으면 null. */
    val ruleSentence: String? = null,
    val canStartNow: Boolean = false,
    /** 나 → 신청자 → 초대 순. 거절자 포함 전원이다. */
    val participants: List<ParticipantDto>,
    /** soul-oath 도입 이전에 만들어진 챌린지는 계약서가 없다. */
    val contract: ContractDto? = null,
)

@Serializable
data class ParticipantDto(
    val userId: Long = 0L,
    val nickname: String = "",
    /** 카카오 프로필 미설정 시 null. */
    val profileImageUrl: String? = null,
    val isMe: Boolean,
    val isChallenger: Boolean,
    val response: ParticipantResponseDto,
    /** `SIGNED` 가 아니면 null. */
    val mission: String? = null,
    /** `SignatureCodec` 저장 포맷 문자열. `SIGNED` 가 아니면 null. */
    val signature: String? = null,
    /** "yyyy-MM-dd HH:mm:ss" (KST). `SIGNED` 가 아니면 null. */
    @Serializable(with = WireLocalDateTimeSerializer::class)
    val signedAt: LocalDateTime? = null,
    val forfeited: Boolean = false,
    /** 판정 전 null. 진행 중 그룹의 기권자는 즉시 `LOSE`. */
    val outcome: ChallengeOutcomeDto? = null,
    /** 인증 행이 있는 참가자만 non-null. */
    val verification: VerificationResultDto? = null,
)

@Serializable
data class ContractDto(
    val content: String = "",
    val isFinalized: Boolean = false,
)
