package com.lwg.challenge.remote.model.challenge

import com.lwg.challenge.remote.model.BaseResponse
import com.lwg.challenge.remote.model.friend.FriendRecordFriendDto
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
    val betType: BetTypeDto,
    /** `TEXT` 면 non-null, `POINT` 면 null. */
    val betContent: String? = null,
    /** `POINT` 면 1인당 금액(1 이상), `TEXT` 면 null. */
    val betPoint: Long? = null,
    /** `POINT` 면 지금 판돈, `TEXT` 면 null. */
    val pot: Long? = null,
    /** 계약서 본문에 실린 거절 규칙 문장. 본문에 문장이 없으면 null. */
    val ruleSentence: String? = null,
    /** 계약서 본문에 실린 정산 규칙 문장. `POINT` 면 non-null, `TEXT` 면 null. */
    val settlementSentence: String? = null,
    val canStartNow: Boolean = false,
    /** 나 → 신청자 → 초대 순. 거절자 포함 전원이다. */
    val participants: List<ParticipantDto>,
    /** soul-oath 도입 이전에 만들어진 챌린지는 계약서가 없다. */
    val contract: ContractDto? = null,
    /** 포인트 판 종료 후에만 찬다. 키가 없는 옛 응답도 빈 목록으로 읽는다. */
    val myTransfers: List<PointTransferDto> = emptyList(),
)

@Serializable
data class PointTransferDto(
    val user: FriendRecordFriendDto = FriendRecordFriendDto(),
    /** 내 관점 ±. */
    val amount: Long = 0L,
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
    /** 정산된 판의 `SIGNED` 는 non-null(0 포함). `TEXT`·정산 전·미서명은 null. */
    val payout: Long? = null,
)

@Serializable
data class ContractDto(
    val content: String = "",
    val isFinalized: Boolean = false,
)
