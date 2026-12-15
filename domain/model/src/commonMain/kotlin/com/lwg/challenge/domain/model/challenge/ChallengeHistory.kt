package com.lwg.challenge.domain.model.challenge

import kotlinx.datetime.LocalDate

/**
 * 계약서 보관함에 쌓이는 종료된 챌린지 1건.
 *
 * @property challengeDate 챌린지 날짜(KST). 월 그룹 키이자 카드에 찍히는 날짜다 — 판정 시각으로
 *   묶으면 자정 배치 때문에 말일 챌린지가 다음 달 헤더 아래로 들어간다.
 * @property others `SIGNED` 인 나머지 전원. 1:1 은 1명이며 서버 순서를 보존한다
 * @property myResult **이미 내 시점**이다 — `ActiveChallenge.outcome` 과 같은 좌표계라
 *   앱이 "내가 challenger 인가" 를 알 필요가 없다.
 * @property myPayout 내가 받은 포인트(0 포함). 텍스트 내기면 null
 * @property myNetTransfer 이 판에서 내 장부 변화 합(+ = 받을 돈이 생김). 텍스트 내기거나 종료 전이면 null, 종료된 포인트 판은 0 포함
 */
data class ChallengeHistory(
    val challengeId: Long,
    val challengeDate: LocalDate,
    val myMission: String,
    val others: List<HistoryParticipant>,
    val bet: Bet,
    val myResult: ChallengeOutcome,
    val myPayout: Long?,
    val myNetTransfer: Long? = null,
)

/**
 * 보관함 카드의 다른 참가자 1명.
 *
 * @property nickname 탈퇴한 상대는 `"탈퇴한 사용자"` 로 온다
 */
data class HistoryParticipant(
    val nickname: String,
    val mission: String,
)
