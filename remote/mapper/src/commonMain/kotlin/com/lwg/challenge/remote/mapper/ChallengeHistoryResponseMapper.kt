package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.challenge.ChallengeArchive
import com.lwg.challenge.domain.model.challenge.ChallengeHistory
import com.lwg.challenge.domain.model.challenge.HistoryParticipant
import com.lwg.challenge.remote.model.challenge.ChallengeHistoryDto
import com.lwg.challenge.remote.model.challenge.ChallengeHistoryResponse

/**
 * 서버가 준 순서(`challengeDate DESC`, `others` 참가자 순)를 그대로 보존한다 — 정렬은 서버 책임이다.
 * `others` 가 비었거나 내기 필드 조합이 어긋난 기록은 카드를 그릴 수 없어 제외한다.
 */
fun ChallengeHistoryResponse.toChallengeArchive(): ChallengeArchive = ChallengeArchive(
    firstArchivedMonth = data.firstArchivedMonth,
    histories = data.histories.mapNotNull(ChallengeHistoryDto::toChallengeHistory),
)

private fun ChallengeHistoryDto.toChallengeHistory(): ChallengeHistory? {
    if (others.isEmpty()) return null
    val bet = betOf(betType, betContent, betPoint) ?: return null
    return ChallengeHistory(
        challengeId = challengeId,
        challengeDate = challengeDate,
        myMission = myMission,
        others = others.map { HistoryParticipant(nickname = it.nickname, mission = it.mission) },
        bet = bet,
        myResult = myResult.toDomain(),
        myPayout = myPayout,
        myNetTransfer = myNetTransfer,
    )
}
