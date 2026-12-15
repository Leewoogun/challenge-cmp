package com.lwg.challenge.remote.model.challenge

import com.lwg.challenge.remote.model.BaseResponse
import com.lwg.challenge.remote.model.serializer.WireLocalDateTimeSerializer
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

/**
 * GET /api/v1/challenges/active
 *
 * 이름과 달리 `COMPLETED` 항목도 섞여 온다 — 홈의 "최근 결과" 카드가 이 목록을 같이 쓰기
 * 때문이다. 정렬도 서버가 하므로 앱은 재정렬하지 않는다.
 */
@Serializable
data class ActiveChallengeResponse(
    val data: ActiveChallengeListData = ActiveChallengeListData(),
) : BaseResponse()

@Serializable
data class ActiveChallengeListData(
    val activeChallenges: List<ActiveChallengeDto> = emptyList(),
)

@Serializable
data class ActiveChallengeDto(
    val challengeId: Long = 0L,
    /** "yyyy-MM-dd HH:mm:ss" (KST) (예: "2026-05-26 00:00:00"). 포맷이 어긋나면 null. */
    @Serializable(with = WireLocalDateTimeSerializer::class)
    val deadline: LocalDateTime? = null,
    val betType: BetTypeDto,
    /** `TEXT` 면 non-null, `POINT` 면 null. */
    val betContent: String? = null,
    /** `POINT` 면 1인당 금액(1 이상), `TEXT` 면 null. */
    val betPoint: Long? = null,
    /** 이 목록에는 `IN_PROGRESS` / `COMPLETED` 만 온다. */
    val status: ActiveChallengeStatusDto,
    /** 내 시점 판정 결과. `IN_PROGRESS` 면 null. */
    val myResult: ChallengeOutcomeDto? = null,
    val me: ActiveChallengeMeDto,
    /** `SIGNED` 인 나머지 전원. 1:1 은 1명. */
    val others: List<ActiveChallengeOtherDto>,
    /** 내가 받은 포인트. `TEXT`·정산 전이면 null. */
    val myPayout: Long? = null,
    /** 이 판에서 내 장부 변화 합(+ = 받을 돈이 생김). `TEXT`·종료 전이면 null, 종료된 포인트 판은 0 포함. */
    val myNetTransfer: Long? = null,
)

@Serializable
data class ActiveChallengeMeDto(
    val mission: String = "",
    val verificationStatus: VerificationStatusDto = VerificationStatusDto.PENDING,
)

@Serializable
data class ActiveChallengeOtherDto(
    val userId: Long = 0L,
    val nickname: String = "",
    /** 카카오 프로필 미설정 시 null. */
    val profileImageUrl: String? = null,
    val mission: String = "",
    val verificationStatus: VerificationStatusDto = VerificationStatusDto.PENDING,
    val forfeited: Boolean = false,
)

@Serializable
enum class VerificationStatusDto {
    PENDING,
    VERIFIED,
    FAILED,
}

@Serializable
enum class ActiveChallengeStatusDto {
    IN_PROGRESS,
    COMPLETED,
}

@Serializable
enum class ChallengeOutcomeDto {
    WIN,
    LOSE,
    DRAW,
    BOTH_LOSE,
}
