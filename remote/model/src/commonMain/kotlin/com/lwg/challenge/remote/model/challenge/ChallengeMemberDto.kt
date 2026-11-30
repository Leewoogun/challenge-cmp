package com.lwg.challenge.remote.model.challenge

import kotlinx.serialization.Serializable

/** 받은 도전장·시작 대기 카드가 함께 쓰는 다른 참가자 1명. */
@Serializable
data class MemberDto(
    val userId: Long = 0L,
    val nickname: String = "",
    /** 카카오 프로필 미설정 시 null. */
    val profileImageUrl: String? = null,
    val isChallenger: Boolean,
    val response: ParticipantResponseDto,
)

/** 참가자 응답. 계약상 닫힌 집합이다. */
@Serializable
enum class ParticipantResponseDto {
    SIGNED,
    WAITING,
    REJECTED,
}

/** 거절 규칙. 계약상 닫힌 집합이다. */
@Serializable
enum class RejectRuleDto {
    CANCEL_ALL,
    CONTINUE,
}
