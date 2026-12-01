package com.lwg.challenge.domain.model.challenge

import com.lwg.challenge.domain.model.ActiveChallenge
import com.lwg.challenge.domain.model.OtherChallengeInfo
import com.lwg.challenge.domain.model.VerificationStatus
import kotlinx.datetime.LocalDate

/**
 * 홈·보관함이 함께 그리는 챌린지 카드 1장.
 *
 * @property others 나를 뺀 참가자. 서버 순서를 보존하며 1명이면 1:1 카드다
 * @property penalty 진 쪽이 해야 하는 벌칙 (예: "커피 사기 ☕")
 * @property outcome 판정 결과. 진행 중이면 null.
 * @property challengeDate 챌린지 날짜. 보관함 카드에만 있다.
 * @property myVerification 내 인증 상태. 홈 카드에만 있다.
 */
data class ChallengeCardInfo(
    val myMission: String,
    val others: List<ChallengeCardParticipant>,
    val penalty: String,
    val outcome: ChallengeOutcome?,
    val challengeDate: LocalDate?,
    val myVerification: VerificationStatus?,
) {

    constructor(challenge: ActiveChallenge) : this(
        myMission = challenge.me.mission,
        others = challenge.others.map(::ChallengeCardParticipant),
        penalty = challenge.penalty,
        outcome = challenge.outcome,
        challengeDate = null,
        myVerification = challenge.me.verificationStatus,
    )

    constructor(history: ChallengeHistory) : this(
        myMission = history.myMission,
        others = history.others.map(::ChallengeCardParticipant),
        penalty = history.bet,
        outcome = history.myResult,
        challengeDate = history.challengeDate,
        myVerification = null,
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
            val forfeited = others.size - active.size
            val base = "${active.size}명 중 ${verified}명 인증"
            return if (forfeited > 0) "$base · 기권 $forfeited" else base
        }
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
