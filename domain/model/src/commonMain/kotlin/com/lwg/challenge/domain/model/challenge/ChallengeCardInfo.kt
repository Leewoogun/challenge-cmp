package com.lwg.challenge.domain.model.challenge

import com.lwg.challenge.domain.model.ActiveChallenge
import com.lwg.challenge.domain.model.OtherChallengeInfo
import com.lwg.challenge.domain.model.VerificationStatus
import kotlinx.datetime.LocalDate

/**
 * 홈·보관함이 함께 그리는 챌린지 카드 1장.
 *
 * @property others 나를 뺀 참가자. 서버 순서를 보존하며 1명이면 1:1 카드다
 * @property outcome 판정 결과. 진행 중이면 null.
 * @property challengeDate 챌린지 날짜. 보관함 카드에만 있다.
 * @property myVerification 내 인증 상태. 홈 카드에만 있다.
 * @property myPayout 내가 받은 포인트. 텍스트 내기거나 정산 전이면 null
 * @property myNetTransfer 이 판에서 내 장부 변화 합(+ = 받을 돈이 생김). 텍스트 내기거나 종료 전이면 null, 종료된 포인트 판은 0 포함
 */
data class ChallengeCardInfo(
    val myMission: String,
    val others: List<ChallengeCardParticipant>,
    val bet: Bet,
    val outcome: ChallengeOutcome?,
    val challengeDate: LocalDate?,
    val myVerification: VerificationStatus?,
    val myPayout: Long?,
    val myNetTransfer: Long? = null,
) {

    constructor(challenge: ActiveChallenge) : this(
        myMission = challenge.me.mission,
        others = challenge.others.map(::ChallengeCardParticipant),
        bet = challenge.bet,
        outcome = challenge.outcome,
        challengeDate = null,
        myVerification = challenge.me.verificationStatus,
        myPayout = challenge.myPayout,
        myNetTransfer = challenge.myNetTransfer,
    )

    constructor(history: ChallengeHistory) : this(
        myMission = history.myMission,
        others = history.others.map(::ChallengeCardParticipant),
        bet = history.bet,
        outcome = history.myResult,
        challengeDate = history.challengeDate,
        myVerification = null,
        myPayout = history.myPayout,
        myNetTransfer = history.myNetTransfer,
    )

    val isGroup: Boolean get() = others.size >= 2

    val firstOther: ChallengeCardParticipant get() = others.first()

    /** 첫 줄 `vs 민수` 뒤에 붙는 나머지 인원. 1:1 이면 null. */
    val moreOthersText: String? get() = if (isGroup) "외 ${others.size - 1}명" else null

    /** 홈 그룹 카드는 인증 점 스택, 보관함 그룹 카드는 이름 나열로 다른 사람을 그린다. */
    val showsOthersStack: Boolean get() = isGroup && myVerification != null

    val showsOthersNames: Boolean get() = isGroup && myVerification == null

    val othersNicknamesText: String get() = others.joinToString("·") { it.nickname }

    /** 셈은 스택에 그려진 다른 사람만 — 나는 `나의 미션` 행의 pill 이 따로 말한다. */
    val othersVerificationSummaryText: String
        get() {
            val active = others.filterNot { it.forfeited }
            val verified = active.count { it.verification == VerificationStatus.VERIFIED }
            return "${active.size}명 중 ${verified}명 인증"
        }

    /** 요약 뒤 꼬리 표식. 기권자가 없으면 null. */
    val othersForfeitedTagText: String?
        get() = others.count { it.forfeited }.takeIf { it > 0 }?.let { "기권 $it" }
}

/**
 * 챌린지 카드의 다른 참가자 1명.
 *
 * @property profileImageUrl 보관함 카드에는 없다
 * @property verification 인증 상태. 홈 카드에만 있다
 */
data class ChallengeCardParticipant(
    val nickname: String,
    val profileImageUrl: String?,
    val mission: String,
    val verification: VerificationStatus?,
    val forfeited: Boolean,
) {

    constructor(other: OtherChallengeInfo) : this(
        nickname = other.nickname,
        profileImageUrl = other.profileImageUrl,
        mission = other.mission,
        verification = other.verificationStatus,
        forfeited = other.forfeited,
    )

    constructor(participant: HistoryParticipant) : this(
        nickname = participant.nickname,
        profileImageUrl = null,
        mission = participant.mission,
        verification = null,
        forfeited = false,
    )
}
