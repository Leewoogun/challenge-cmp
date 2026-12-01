package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.challenge.ChallengeDetail
import com.lwg.challenge.domain.model.challenge.ChallengeParticipant
import com.lwg.challenge.domain.model.challenge.Contract
import com.lwg.challenge.remote.model.challenge.ChallengeDetailResponse
import com.lwg.challenge.remote.model.challenge.ContractDto
import com.lwg.challenge.remote.model.challenge.ParticipantDto

/**
 * 챌린지 상세 응답 DTO → Domain 매핑. 참가자는 서버가 준 순서를 그대로 보존한다.
 *
 * `deadline` 이 null(포맷 불일치) 이거나 참가자 역할(나 1명·신청자 1명·상대 1명 이상)이 어긋나면
 * 계약서를 그릴 수 없어 전체를 null 로 돌린다.
 *
 * 서명 문자열 디코드 실패는 `signedAt` 은 남기고 `signature` 만 null 로 둔다 —
 * `ChallengeParticipant` 가 이 조합을 `UNREADABLE` 로 판정해 '서명 대기 중' 과 구분한다.
 */
fun ChallengeDetailResponse.toChallengeDetail(baseUrl: String): ChallengeDetail? {
    val deadline = data.deadline ?: return null
    if (!data.participants.hasValidRoles()) return null
    return ChallengeDetail(
        challengeId = data.challengeId,
        status = data.status,
        challengeDate = data.challengeDate,
        deadline = deadline,
        betContent = data.betContent,
        rejectRule = data.rejectRule.toDomain(),
        ruleSentence = data.ruleSentence,
        canStartNow = data.canStartNow,
        participants = data.participants.map { it.toChallengeParticipant(baseUrl) },
        contract = data.contract?.toContract(),
    )
}

private fun List<ParticipantDto>.hasValidRoles(): Boolean =
    count { it.isMe } == 1 && count { it.isChallenger } == 1 && size >= 2

private fun ParticipantDto.toChallengeParticipant(baseUrl: String): ChallengeParticipant = ChallengeParticipant(
    userId = userId,
    nickname = nickname,
    profileImageUrl = profileImageUrl,
    isMe = isMe,
    isChallenger = isChallenger,
    response = response.toDomain(),
    mission = mission,
    signature = signature?.let(SignatureCodec::decode),
    signedAt = signedAt,
    forfeited = forfeited,
    outcome = outcome?.toDomain(),
    verification = verification?.toVerificationResult(baseUrl),
)

private fun ContractDto.toContract(): Contract = Contract(
    content = content,
    isFinalized = isFinalized,
)
