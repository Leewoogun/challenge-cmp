package com.lwg.challenge.domain.model

import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import kotlinx.datetime.LocalDateTime

/**
 * 홈 화면에 노출되는 챌린지 1건 (진행 중 + 최근 판정된 건).
 *
 * @property challengeId 챌린지 식별자 (카드 탭 시 상세로 전달)
 * @property me 내 미션 · 인증 상태
 * @property others `SIGNED` 인 나머지 전원. 1:1 은 1명이며 서버 순서를 보존한다
 * @property deadline 마감 시각 (KST). 상대 시간 텍스트는 표시 시점에 변환.
 * @property status 홈 카드가 남은 시간을 그릴지 결과를 그릴지 가르는 값
 * @property outcome 판정 결과.
 *   [ActiveChallengeStatus.IN_PROGRESS] 면 null.
 * @property myPayout 내가 받은 포인트. 텍스트 내기거나 정산 전이면 null, 정산 후엔 0 포함
 * @property myNetTransfer 이 판에서 내 장부 변화 합(+ = 받을 돈이 생김). 텍스트 내기거나 종료 전이면 null, 종료된 포인트 판은 0 포함
 */
data class ActiveChallenge(
    val challengeId: Long,
    val me: MyChallengeInfo,
    val others: List<OtherChallengeInfo>,
    val deadline: LocalDateTime,
    val bet: Bet,
    val status: ActiveChallengeStatus,
    val outcome: ChallengeOutcome?,
    val myPayout: Long?,
    val myNetTransfer: Long? = null,
)

/**
 * 챌린지에서 내 몫.
 *
 * @property mission 내 미션 (예: "오늘 운동 1시간 하기")
 * @property verificationStatus 내 인증 상태
 */
data class MyChallengeInfo(
    val mission: String,
    val verificationStatus: VerificationStatus,
)

/**
 * 챌린지에서 다른 참가자 1명의 몫.
 *
 * @property profileImageUrl 카카오 프로필 미설정 시 null
 * @property verificationStatus 이 참가자의 인증 상태
 * @property forfeited 기권했는가
 */
data class OtherChallengeInfo(
    val userId: Long,
    val nickname: String,
    val profileImageUrl: String?,
    val mission: String,
    val verificationStatus: VerificationStatus,
    val forfeited: Boolean,
)
