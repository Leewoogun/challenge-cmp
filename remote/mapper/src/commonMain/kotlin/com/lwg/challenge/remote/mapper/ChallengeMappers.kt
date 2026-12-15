package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeCreateInput
import com.lwg.challenge.domain.model.challenge.ReceivedChallenge
import com.lwg.challenge.domain.model.challenge.ReceivedOpponentInfo
import com.lwg.challenge.remote.model.challenge.ChallengeCreateBody
import com.lwg.challenge.remote.model.challenge.MemberDto
import com.lwg.challenge.remote.model.challenge.ReceivedChallengeDto
import com.lwg.challenge.remote.model.challenge.ReceivedChallengesResponse

/**
 * 챌린지 신청 / 응답 DTO ↔ Domain 매핑.
 *
 * 시간 파싱은 DTO 직렬화기(WireLocalDateTimeSerializer)가 하고, 실패는 null 로 도착한다.
 * `deadline` 이 null 이거나 내기 필드 조합이 어긋나면 해당 항목 제외([MappedList.droppedCount]에 집계),
 * `createdAt` null 은 그대로 통과 — 카드 UI 가 deadline 하나에 걸려 있어 중요도가 갈린다.
 *
 * `challengeDate` 는 도메인으로 넘기지 않는다 — 카운트다운이 `deadline` 기준이라 UI 가 쓰지 않는다.
 */

fun ReceivedChallengesResponse.toReceivedChallenges(): MappedList<ReceivedChallenge> {
    val mapped = data.challenges.map(ReceivedChallengeDto::toReceivedChallenge)
    return MappedList(mapped.filterNotNull(), mapped.count { it == null })
}

fun ReceivedChallengeDto.toReceivedChallenge(): ReceivedChallenge? {
    val deadline = deadline ?: return null
    val bet = betOf(betType, betContent, betPoint) ?: return null
    return ReceivedChallenge(
        challengeId = challengeId,
        opponent = ReceivedOpponentInfo(
            id = opponent.id,
            nickname = opponent.nickname,
            profileImageUrl = opponent.profileImageUrl,
            mission = opponent.mission,
        ),
        bet = bet,
        deadline = deadline,
        createdAt = createdAt,
        participantCount = participantCount,
        members = members.map(MemberDto::toChallengeMember),
    )
}

fun ChallengeCreateInput.toBody(): ChallengeCreateBody = ChallengeCreateBody(
    opponentIds = opponentIds,
    myMission = myMission,
    betType = bet.toBetTypeDto(),
    betContent = (bet as? Bet.Text)?.content,
    betPoint = (bet as? Bet.Point)?.amount,
    challengeDate = challengeDate.toString(),
    signature = SignatureCodec.encode(signature),
)
