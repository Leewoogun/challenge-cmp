package com.lwg.challenge.remote.model.friend

import com.lwg.challenge.remote.model.BaseResponse
import com.lwg.challenge.remote.model.challenge.BetTypeDto
import com.lwg.challenge.remote.model.challenge.ChallengeOutcomeDto
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

/** GET /api/v1/friends/{friendId}/challenges — `COMPLETED` 만, `id DESC` 키 기반 페이지네이션. */
@Serializable
data class FriendChallengesResponse(
    val data: FriendChallengesData = FriendChallengesData(),
) : BaseResponse()

/**
 * @property nextChallengeId **다음 쪽 첫 항목**의 id(이번 쪽 마지막 항목 id 가 아니다). 다음 요청에 그대로 싣는다
 * @property isPageEnd 기본값이 `true` 인 이유: 키가 빠진 응답에서 `false` 면 null 키로 첫 쪽을 반복 요청한다
 */
@Serializable
data class FriendChallengesData(
    val challenges: List<FriendPastChallengeDto> = emptyList(),
    val nextChallengeId: Long? = null,
    val isPageEnd: Boolean = true,
)

@Serializable
data class FriendPastChallengeDto(
    val challengeId: Long = 0L,
    /** "yyyy-MM-dd" (KST). */
    val challengeDate: LocalDate,
    val myMission: String = "",
    val friendMission: String = "",
    val betType: BetTypeDto,
    /** `TEXT` 면 non-null, `POINT` 면 null. */
    val betContent: String? = null,
    /** `POINT` 면 1인당 금액(1 이상), `TEXT` 면 null. */
    val betPoint: Long? = null,
    /** 나와 이 친구 둘만 놓고 다시 판정한 쌍 결과다. 그룹 결과가 아니다. */
    val myResult: ChallengeOutcomeDto,
    /** 그 판의 `SIGNED` 인원. */
    val participantCount: Int,
    /** 이 판에서 내 장부 변화 합(+ = 받을 돈이 생김). `TEXT`·종료 전이면 null, 종료된 포인트 판은 0 포함. */
    val myNetTransfer: Long? = null,
)
