package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.challenge.ChallengeMember
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.challenge.WaitingChallenge
import com.lwg.challenge.remote.model.challenge.MemberDto
import com.lwg.challenge.remote.model.challenge.ParticipantResponseDto
import com.lwg.challenge.remote.model.challenge.WaitingChallengeDto
import com.lwg.challenge.remote.model.challenge.WaitingChallengesResponse

/** `deadline` 을 못 읽었거나 `members` 가 비었거나 내기 필드 조합이 어긋난 항목은 제외하고 [MappedList.droppedCount] 에 집계한다. 서버 순서(`id DESC`)를 보존한다. */
fun WaitingChallengesResponse.toWaitingChallenges(): MappedList<WaitingChallenge> {
    val mapped = data.challenges.map(WaitingChallengeDto::toWaitingChallenge)
    return MappedList(mapped.filterNotNull(), mapped.count { it == null })
}

private fun WaitingChallengeDto.toWaitingChallenge(): WaitingChallenge? {
    val deadline = deadline ?: return null
    if (members.isEmpty()) return null
    val bet = betOf(betType, betContent, betPoint) ?: return null
    return WaitingChallenge(
        challengeId = challengeId,
        sentByMe = sentByMe,
        canStartNow = canStartNow,
        myMission = myMission,
        bet = bet,
        deadline = deadline,
        members = members.map(MemberDto::toChallengeMember),
    )
}

internal fun MemberDto.toChallengeMember(): ChallengeMember = ChallengeMember(
    userId = userId,
    nickname = nickname,
    profileImageUrl = profileImageUrl,
    isChallenger = isChallenger,
    response = response.toDomain(),
)

internal fun ParticipantResponseDto.toDomain(): ParticipantResponse = when (this) {
    ParticipantResponseDto.SIGNED -> ParticipantResponse.SIGNED
    ParticipantResponseDto.WAITING -> ParticipantResponse.WAITING
    ParticipantResponseDto.REJECTED -> ParticipantResponse.REJECTED
}
