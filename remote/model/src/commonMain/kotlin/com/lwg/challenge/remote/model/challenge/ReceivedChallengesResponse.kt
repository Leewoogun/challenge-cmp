package com.lwg.challenge.remote.model.challenge

import com.lwg.challenge.remote.model.BaseResponse
import com.lwg.challenge.remote.model.serializer.WireLocalDateSerializer
import com.lwg.challenge.remote.model.serializer.WireLocalDateTimeSerializer
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

/**
 * GET /api/v1/challenges/received
 *
 * 정렬된 채로 도착하므로 앱이 재정렬하지 않는다.
 */
@Serializable
data class ReceivedChallengesResponse(
    val data: ReceivedChallengesData = ReceivedChallengesData(),
) : BaseResponse()

@Serializable
data class ReceivedChallengesData(
    val challenges: List<ReceivedChallengeDto> = emptyList(),
)

@Serializable
data class ReceivedChallengeDto(
    val challengeId: Long = 0L,
    val betType: BetTypeDto,
    /** `TEXT` 면 non-null, `POINT` 면 null. */
    val betContent: String? = null,
    /** `POINT` 면 1인당 금액(1 이상), `TEXT` 면 null. */
    val betPoint: Long? = null,
    /** "yyyy-MM-dd" (예: "2026-07-28"). 매핑하지 않고 버린다. */
    @Serializable(with = WireLocalDateSerializer::class)
    val challengeDate: LocalDate? = null,
    /** "yyyy-MM-dd HH:mm:ss" (KST). 포맷이 어긋나면 null. */
    @Serializable(with = WireLocalDateTimeSerializer::class)
    val deadline: LocalDateTime? = null,
    /** "yyyy-MM-dd HH:mm:ss" (KST). 포맷이 어긋나면 null. */
    @Serializable(with = WireLocalDateTimeSerializer::class)
    val createdAt: LocalDateTime? = null,
    /** 이름은 opponent 지만 뜻은 **신청자**다. */
    val opponent: ReceivedChallengeOpponentDto,
    /** 나 포함, `REJECTED` 제외 인원. 1:1 = 2. */
    val participantCount: Int,
    /** 신청자·나·`REJECTED` 를 뺀 다른 초대자. 1:1 = 빈 목록. */
    val members: List<MemberDto> = emptyList(),
)

@Serializable
data class ReceivedChallengeOpponentDto(
    val id: Long = 0L,
    val nickname: String = "",
    /** 카카오 프로필 미설정 시 null. */
    val profileImageUrl: String? = null,
    val mission: String = "",
)
