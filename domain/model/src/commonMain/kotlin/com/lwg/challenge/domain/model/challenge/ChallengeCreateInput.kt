package com.lwg.challenge.domain.model.challenge

import com.lwg.challenge.domain.model.signature.Signature
import kotlinx.datetime.LocalDate

/**
 * 챌린지 신청 입력값.
 *
 * @property opponentIds 도전장을 받을 친구 1~4명의 사용자 식별자. 순서가 계약서·상세의 참가자 순서가 된다
 * @property myMission 내가 수행할 미션 (1~100자)
 * @property penalty 내기 내용 (1~100자)
 * @property challengeDate 마감 날짜(KST). 이 날짜가 끝나는 순간이 마감이며, 날짜만 보내고 마감 순간은 서버가 만든다
 * @property signature 챌린저(나)의 영혼의 맹세 서명. 빈 서명은 저장 시도 전에 거부된다
 * @property rejectRule 거절 규칙. 2명 챌린지는 무엇을 보내도 서버가 [RejectRule.CANCEL_ALL] 로 저장한다
 */
data class ChallengeCreateInput(
    val opponentIds: List<Long>,
    val myMission: String,
    val penalty: String,
    val challengeDate: LocalDate,
    val signature: Signature,
    val rejectRule: RejectRule,
)
