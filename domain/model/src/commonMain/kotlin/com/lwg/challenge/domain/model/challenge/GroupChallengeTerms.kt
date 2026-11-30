package com.lwg.challenge.domain.model.challenge

/**
 * 거절 규칙.
 *
 * - [CANCEL_ALL] : 한 명이라도 거절하면 파기 (기본)
 * - [CONTINUE] : 남은 사람끼리 진행 (최소 2명)
 */
enum class RejectRule {
    CANCEL_ALL,
    CONTINUE,
}

/**
 * 참가자 응답. 계약 당사자는 [SIGNED] 인 사람뿐이다.
 *
 * - [SIGNED] : 수락 = 서명 완료. 신청자는 항상 [SIGNED]
 * - [WAITING] : 아직 응답 안 함. 시작 전에만 존재한다
 * - [REJECTED] : 거절했거나 "지금 시작" 으로 빠졌다
 */
enum class ParticipantResponse {
    SIGNED,
    WAITING,
    REJECTED,
}

/**
 * 받은 도전장·시작 대기 카드의 다른 참가자 1명.
 *
 * @property profileImageUrl 카카오 프로필 미설정 시 null
 */
data class ChallengeMember(
    val userId: Long,
    val nickname: String,
    val profileImageUrl: String?,
    val isChallenger: Boolean,
    val response: ParticipantResponse,
)
