package com.lwg.challenge.domain.model.challenge

import kotlinx.datetime.LocalDateTime

/**
 * 내가 서명하고 시작을 기다리는 챌린지 1건. 1:1 보낸 도전장도 포함된다.
 *
 * @property canStartNow "지금 시작" 가능 여부. 상세와 같은 서버 판정값이다
 * @property bet 진 쪽이 해야 하는 벌칙
 * @property deadline 마감 시각 (KST)
 * @property members 나를 뺀 전원(거절자 포함). 신청자가 남이면 맨 앞이며 서버 순서를 보존한다
 */
data class WaitingChallenge(
    val challengeId: Long,
    val sentByMe: Boolean,
    val rejectRule: RejectRule,
    val canStartNow: Boolean,
    val myMission: String,
    val bet: String,
    val deadline: LocalDateTime,
    val members: List<ChallengeMember>,
)
