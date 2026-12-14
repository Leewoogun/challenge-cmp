package com.lwg.challenge.feature.challenge.detail.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.lwg.challenge.domain.model.VerificationStatus
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeDetail
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.domain.model.challenge.ChallengeParticipant
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.ui.components.contractText
import com.lwg.challenge.ui.components.formatPoint
import com.lwg.challenge.ui.components.payoutText
import com.lwg.challenge.utils.datetime.deadlineAbsoluteText
import kotlinx.datetime.LocalDateTime

internal const val MY_LABEL = "나"

internal const val MY_MISSION_LABEL = "나의 미션"

internal const val OTHER_MISSION_SUFFIX = "의 미션"

/** 인증 진입점이 열리는 유일한 챌린지 상태. */
internal const val STATUS_IN_PROGRESS = "IN_PROGRESS"

/** 시작 대기 — 참가 현황·응답 pill 이 이 상태에서만 나온다. */
internal const val STATUS_PENDING = "PENDING"

internal const val STATUS_COMPLETED = "COMPLETED"

/** 1:1 거절 / 그룹 서명 2명 미만으로 파기(G29). */
internal const val STATUS_REJECTED = "REJECTED"

/** 시작 전 그대로 마감이 지나 만료. 판정 없음(challenge-result). */
internal const val STATUS_EXPIRED = "EXPIRED"

/** 이 인원부터 VS 대신 아바타 한 줄로 그리고, 남의 기권을 헤더가 아닌 미션 카드가 말한다. */
internal const val GROUP_LAYOUT_MIN_PARTIES = 3

internal const val FORFEIT_DIALOG_TITLE = "정말 기권하시겠어요?"

/** 기권 취소 기능이 없으므로 되돌릴 수 없다는 것을 반드시 말한다. */
internal const val FORFEIT_DIALOG_MESSAGE = "기권하면 이 챌린지는 바로 끝나고, 상대가 이겨요. 되돌릴 수 없어요."

/** 기권자 몫은 돌려받지 못한다(P10). 누르는 순간에 다시 말해 준다. */
internal const val FORFEIT_POINT_SUFFIX = " 걸었던 포인트는 돌려받지 못해요."

internal const val FORFEIT_CONFIRM_LABEL = "기권하기"

internal const val FORFEIT_ENTRY_TEXT = "기권하기"

internal const val FORFEIT_BY_ME_TEXT = "내가 기권했어요"

internal const val FORFEIT_BY_OTHER_SUFFIX = "님이 기권했어요"

/** 스펙 원문은 합쇼체지만 화면의 다른 문구에 맞춰 해요체로 쓴다. */
internal const val VERIFICATION_REJECTED_PREFIX = "인증이 인정되지 않았어요: "

internal const val START_CONDITION_CHALLENGER_TEXT = "모두 응답하면 시작돼요. 기다리지 않고 지금 시작할 수도 있어요."

internal const val NO_WINNER_BET_TEXT = "이긴 사람이 없어 내기를 주고받지 않아요"

internal const val PENDING_MISSION_TEXT = "수락하면 정해져요"

internal const val REJECTED_MISSION_TEXT = "참여하지 않아요"

internal const val PARTICIPATION_TITLE = "참가 현황"

internal const val GROUP_PARTICIPANTS_TITLE = "함께하는 사람"

internal const val OPPONENT_TITLE = "상대"

internal const val MY_PHOTO_DESCRIPTION = "내 인증 사진"

internal const val CANCELLED_LABEL_PREFIX = "시작되지 않은 도전장 · "

internal const val EXPIRED_LABEL_PREFIX = CANCELLED_LABEL_PREFIX

internal const val UNKNOWN_ENDED_LABEL = "끝난 도전장"

internal const val CANCELLED_1V1_CHALLENGER_SUFFIX = "님이 도전장을 거절했어요"

internal const val CANCELLED_1V1_REJECTED_BY_ME = "도전장을 거절했어요"

internal const val CANCELLED_1V1_BODY = "챌린지가 시작되지 않았어요."

internal const val CANCELLED_GROUP_HEADLINE = "함께할 사람이 모이지 않았어요"

internal const val CANCELLED_GROUP_BODY = "서명한 사람이 2명보다 적어 시작되지 않았어요."

internal const val EXPIRED_HEADLINE = "시작되지 못하고 마감됐어요"

internal const val EXPIRED_BODY = "마감까지 모두 응답하지 않았어요."

internal const val UNKNOWN_ENDED_HEADLINE = "진행되지 않은 챌린지예요"

internal const val REFUND_SUFFIX = " 포인트는 돌려받았어요"

@Stable
sealed interface ChallengeDetailUiState {

    @Immutable
    data object Loading : ChallengeDetailUiState

    @Immutable
    data class Error(val message: String) : ChallengeDetailUiState

    /**
     * @property headline 시간에 따라 바뀌어 ViewModel 티커가 갱신한다.
     * @property isForfeiting 진입점만 잠근다. 전체 로딩으로 덮으면 보던 계약서가 사라진다.
     * @property isStarting [isForfeiting] 과 같은 이유로 "지금 시작" 버튼만 잠근다.
     */
    @Immutable
    data class Data(
        val detail: ChallengeDetail,
        val headline: HeadlineDisplay,
        val isForfeiting: Boolean,
        val isStarting: Boolean,
    ) : ChallengeDetailUiState {

        /** 헤더·미션 카드·서명자 명단의 대상. 리스트라 getter 로 두면 매번 새 인스턴스가 나간다. */
        val parties: List<ChallengeParticipant> = detail.parties()

        val rejectedNicknames: List<String> = detail.participants
            .filter { it.response == ParticipantResponse.REJECTED }
            .map { it.nickname }

        /** 시작 뒤 내 카드 아래 압축 행으로 그리는 다른 당사자. */
        val otherParties: List<ChallengeParticipant> = parties.filterNot { it.isMe }

        /** 시작 전(대기·파기·만료)엔 나·거절자 포함 전원이 참가 현황이 된다. */
        val participantRows: List<ChallengeParticipant> =
            if (detail.status == STATUS_PENDING || detail.status == STATUS_REJECTED || detail.status == STATUS_EXPIRED) {
                detail.participants
            } else {
                otherParties
            }

        /** "지금 시작" 시트의 `함께 시작` 명단. */
        val signedParticipants: List<ChallengeParticipant> =
            detail.participants.filter { it.response == ParticipantResponse.SIGNED }

        /** "지금 시작" 시트의 `빠지는 사람` 명단 — 시작하면 거절로 처리된다. */
        val waitingParticipants: List<ChallengeParticipant> =
            detail.participants.filter { it.response == ParticipantResponse.WAITING }

        /** 판정 결과의 표시 분류일 뿐 판정이 아니다 — 서버 `outcome` 만 본다. */
        val groupResult: GroupResult? =
            if (isGroupLayoutOf(parties) && detail.status == STATUS_COMPLETED && detail.me.outcome != null) {
                groupResultOf(parties, detail.bet, detail.pot)
            } else {
                null
            }

        val isGroupLayout: Boolean get() = isGroupLayoutOf(parties)

        val betText: String get() = detail.bet.contractText

        val isPointBet: Boolean get() = detail.bet is Bet.Point

        /** 마감은 히어로가 말해서 요약에서 뺀다. 환불된 파기·만료는 판돈이 의미 없어 뺀다. */
        val contractSummaryText: String
            get() = when (val bet = detail.bet) {
                is Bet.Text -> "진 사람이 ${bet.content}"
                is Bet.Point -> if (isEndedBeforeStart) {
                    betText
                } else {
                    potText?.let { "$betText · ${if (isPending) "지금 판돈" else "판돈"} $it" } ?: betText
                }
            }

        /** 시작 대기엔 서명이 늘수록 커지는 값이라 라벨이 그 뜻을 말한다. */
        val potLabelText: String get() = if (isPending) "지금 판돈 · 서명한 사람 몫" else "판돈"

        val potText: String? get() = detail.pot?.let { "${formatPoint(it)} 포인트" }

        /** 정산 후에만 non-null. 진 사람에게 잃은 액수를 쓰지 않는다 — 건 포인트는 서명 때 이미 빠졌다. */
        val myPayoutText: String? get() = me.payout?.let(::payoutText)

        val isMyPayoutPositive: Boolean get() = (me.payout ?: 0) > 0

        /** 받은 사람만 이름 옆에 붙인다. 0 을 붙이면 진 사람 칸이 `0` 으로 도배된다. */
        fun groupPayoutTextOf(participant: ChallengeParticipant): String? =
            participant.payout?.takeIf { it > 0 }?.let(::payoutText)

        val isPending: Boolean get() = detail.status == STATUS_PENDING

        /** 앱이 조건을 다시 세우지 않는다 — 서버 값 그대로. */
        val canStartNow: Boolean get() = detail.canStartNow

        /** 분모는 거절자를 포함한 전원이다. */
        val participationCountText: String
            get() = "${signedParticipants.size}/${detail.participants.size}명 서명"

        val signedCountText: String
            get() = "${signedParticipants.size}/${detail.participants.size}"

        /** 파기·만료는 거절자가 대부분이라 전체 인원으로 그룹을 가린다. */
        private val isGroupBeforeStart: Boolean
            get() = detail.participants.size >= GROUP_LAYOUT_MIN_PARTIES

        val heroLabelText: String
            get() {
                if (isEndedBeforeStart && heroPhase != DetailHeroPhase.UNKNOWN_ENDED) {
                    val who = if (isGroupBeforeStart) "${detail.participants.size}명" else "나 vs ${versusOpponent.nickname}"
                    return CANCELLED_LABEL_PREFIX + who
                }
                if (heroPhase == DetailHeroPhase.UNKNOWN_ENDED) return UNKNOWN_ENDED_LABEL
                val who = if (isGroupLayout) "${parties.size}명이 함께해요" else "나 vs ${versusOpponent.nickname}"
                return if (isPending) "시작 전 · $who" else who
            }

        val heroDeadlineText: String get() = "마감 $deadlineAbsoluteText"

        /** 파기 히어로 큰 줄. 1:1 에서만 거절한 사람 이름이 나온다. */
        val cancelledHeadlineText: String
            get() = when {
                isCancelled && !isGroupBeforeStart -> {
                    val rejector = detail.participants.firstOrNull {
                        !it.isMe && it.response == ParticipantResponse.REJECTED
                    }
                    if (rejector != null) "${rejector.nickname}$CANCELLED_1V1_CHALLENGER_SUFFIX"
                    else CANCELLED_1V1_REJECTED_BY_ME
                }
                isCancelled && isGroupBeforeStart -> CANCELLED_GROUP_HEADLINE
                isExpired -> EXPIRED_HEADLINE
                else -> UNKNOWN_ENDED_HEADLINE
            }

        /** 파기·만료 히어로 아래 줄. 알 수 없는 상태는 null. */
        val cancelledBodyText: String?
            get() = when {
                isCancelled && !isGroupBeforeStart -> CANCELLED_1V1_BODY
                isCancelled && isGroupBeforeStart -> CANCELLED_GROUP_BODY
                isExpired -> EXPIRED_BODY
                else -> null
            }

        /** 포인트 내기이고 내가 서명했을 때만 환불 줄을 보여 준다. */
        val refundText: String?
            get() {
                if (!isEndedBeforeStart) return null
                val amount = (detail.bet as? Bet.Point)?.amount ?: return null
                if (me.response != ParticipantResponse.SIGNED) return null
                return "건 ${formatPoint(amount)}$REFUND_SUFFIX"
            }

        /** 규칙 보기 진입점. 판정이 없는 챌린지(파기·만료)에서는 숨긴다. */
        val isRulesEntryVisible: Boolean get() = !isEndedBeforeStart

        /** 시작 전 챌린지(대기·파기·만료)에선 내 카드를 그리지 않는다. */
        val isMyMissionVisible: Boolean get() = !isPending && !isEndedBeforeStart

        val participantRowsTitle: String
            get() = when {
                isPending || isEndedBeforeStart -> PARTICIPATION_TITLE
                isGroupLayout -> GROUP_PARTICIPANTS_TITLE
                else -> OPPONENT_TITLE
            }

        val participantRowsCountText: String?
            get() = participationCountText.takeIf { isPending || isEndedBeforeStart }

        /** 1:1 에서 상대가 거절해 나만 남으면 그릴 행이 없다. */
        val isParticipantRowsVisible: Boolean get() = participantRows.isNotEmpty()

        val startConditionText: String
            get() = if (me.isChallenger) {
                START_CONDITION_CHALLENGER_TEXT
            } else {
                "모두 응답하거나 ${challengerNickname}님이 시작하면 시작돼요."
            }

        private val challengerNickname: String
            get() = detail.participants.first { it.isChallenger }.nickname

        val startNowSummaryText: String
            get() = "${signedParticipants.size}명 모임 · ${waitingParticipants.size}명 응답 대기"

        val startNowButtonText: String get() = "지금 ${signedParticipants.size}명으로 시작"

        val me: ChallengeParticipant get() = detail.me

        /** 1:1 에서 상대가 거절하면 [parties] 에 나만 남아도 VS 카드는 그 상대로 그린다. */
        val versusOpponent: ChallengeParticipant
            get() = parties.firstOrNull { !it.isMe } ?: detail.participants.first { !it.isMe }

        val deadlineAbsoluteText: String get() = deadlineAbsoluteText(detail.challengeDate, detail.deadline)

        /** 사진 교체가 허용돼 내 인증 상태는 보지 않는다. 기권자는 서버가 인증을 거부한다. */
        val canVerify: Boolean get() = detail.status == STATUS_IN_PROGRESS && !me.forfeited

        val forfeitNoticeText: String?
            get() = when {
                me.forfeited -> FORFEIT_BY_ME_TEXT
                isGroupLayout -> null
                else -> parties.firstOrNull { !it.isMe && it.forfeited }
                    ?.let { "${it.nickname}$FORFEIT_BY_OTHER_SUFFIX" }
            }

        val forfeitDialogMessage: String
            get() {
                val remaining = parties.count {
                    it.response == ParticipantResponse.SIGNED && !it.forfeited && !it.isMe
                }
                val message = if (remaining >= 2) {
                    "기권하면 나는 바로 패배로 확정되고, 나머지 ${remaining}명은 계속 진행해요. 되돌릴 수 없어요."
                } else {
                    FORFEIT_DIALOG_MESSAGE
                }
                return if (detail.bet is Bet.Point) message + FORFEIT_POINT_SUFFIX else message
            }

        private val myVerification get() = me.verification

        /** 이미 인증했으면 인증 화면을 사진 교체로 연다. */
        val isMyVerified: Boolean get() = myVerification?.status == VerificationStatus.VERIFIED

        val myPhotoDeleted: Boolean get() = photoDeletedOf(me)

        val myAiReasonText: String? get() = aiReasonTextOf(me)

        val myPhotoCacheKey: String? get() = photoCacheKeyOf(me)

        /** 인증·다시 찍기 버튼은 하단 바로 옮겼고 내 카드엔 낸 사진만 남는다. */
        val isMyPhotoVisible: Boolean
            get() = myMissionSlot == MyMissionSlot.MY_PHOTO || myMissionSlot == MyMissionSlot.MY_PHOTO_WITH_RETAKE

        /**
         * `FAILED` 를 [canVerify] 보다 먼저 본다 — 진행 중이어도 실패한 인증엔 시킬 것이 없다.
         * AI 반려로 `FAILED` 가 되면 이미 마감 뒤라 사진만 남기고 다시 찍기는 두지 않는다.
         */
        val myMissionSlot: MyMissionSlot
            get() = when {
                isMyVerified ->
                    if (canVerify) MyMissionSlot.MY_PHOTO_WITH_RETAKE else MyMissionSlot.MY_PHOTO

                myVerification?.status == VerificationStatus.FAILED ->
                    if (myVerification?.photoUrl != null) MyMissionSlot.MY_PHOTO else MyMissionSlot.NONE

                canVerify -> MyMissionSlot.VERIFY_CTA
                else -> MyMissionSlot.NONE
            }

        /** 인증 CTA 와 같은 조건이라 [myMissionSlot] 에서 파생해 다시 찍기와 동시에 보이지 않게 한다. */
        val canForfeit: Boolean get() = myMissionSlot == MyMissionSlot.VERIFY_CTA

        val isDeadlinePassed: Boolean get() = headline.isDeadlinePassed

        val isCancelled: Boolean get() = detail.status == STATUS_REJECTED

        val isExpired: Boolean get() = detail.status == STATUS_EXPIRED

        /** 시작되지 않은 챌린지(파기·만료·알 수 없는 상태). 규칙 진입점·내 카드가 없다. */
        val isEndedBeforeStart: Boolean get() = heroPhase == DetailHeroPhase.CANCELLED ||
            heroPhase == DetailHeroPhase.EXPIRED || heroPhase == DetailHeroPhase.UNKNOWN_ENDED

        /** 결과가 먼저 나와도(그룹 진행 중 기권자 = `LOSE`) 진행 중이면 결과가 아니라 진행 상태를 말한다. */
        val heroPhase: DetailHeroPhase
            get() = when {
                isPending -> DetailHeroPhase.PENDING
                isCancelled -> DetailHeroPhase.CANCELLED
                isExpired -> DetailHeroPhase.EXPIRED
                detail.status == STATUS_IN_PROGRESS ->
                    if (isDeadlinePassed) DetailHeroPhase.AWAITING_JUDGEMENT else DetailHeroPhase.IN_PROGRESS
                me.outcome != null -> DetailHeroPhase.RESULT
                detail.status == STATUS_COMPLETED -> DetailHeroPhase.AWAITING_JUDGEMENT
                else -> DetailHeroPhase.UNKNOWN_ENDED
            }

        /** [DetailHeroPhase.IN_PROGRESS] 에서만 non-null. */
        val heroRemainingText: String?
            get() = headline.remainingText.takeIf { heroPhase == DetailHeroPhase.IN_PROGRESS }

        /** 진행 중(마감 뒤 판정 대기 포함)에만 나온다. 기권은 인증보다 먼저 본다. */
        val myProgressChip: MyProgressChip?
            get() = when {
                detail.status != STATUS_IN_PROGRESS -> null
                me.forfeited -> MyProgressChip.FORFEITED
                else -> when (myVerification?.status) {
                    VerificationStatus.VERIFIED -> MyProgressChip.VERIFIED
                    VerificationStatus.FAILED ->
                        if (myVerification?.photoUrl != null) MyProgressChip.REJECTED else MyProgressChip.FAILED
                    VerificationStatus.PENDING, null -> MyProgressChip.NOT_VERIFIED
                }
            }

        /** 서버가 진행 중 그룹 기권자에게 바로 `LOSE` 를 주지만 "패배" 는 판정 완료 때 보여 준다. */
        val isMyForfeitedInGroup: Boolean
            get() = detail.status == STATUS_IN_PROGRESS && isGroupLayout && me.forfeited

        /** 서버가 마감 뒤 인증·기권을 거부하므로 헤드라인과 같은 시계로 걷는다. 기권은 바에 넣지 않는다. */
        val primaryAction: DetailPrimaryAction?
            get() = when {
                isPending -> DetailPrimaryAction.START_NOW.takeIf { canStartNow }
                isDeadlinePassed -> null
                myMissionSlot == MyMissionSlot.VERIFY_CTA -> DetailPrimaryAction.VERIFY
                myMissionSlot == MyMissionSlot.MY_PHOTO_WITH_RETAKE -> DetailPrimaryAction.RETAKE
                else -> null
            }

        val isVerifyVisible: Boolean
            get() = primaryAction == DetailPrimaryAction.VERIFY || primaryAction == DetailPrimaryAction.RETAKE

        val isForfeitVisible: Boolean get() = canForfeit && !isDeadlinePassed

        /** 사진이 없는 행(미인증·기권·시작 전)은 펼칠 것이 없다. */
        fun isParticipantExpandable(participant: ChallengeParticipant): Boolean =
            !participant.isMe && showPhotoSlotOf(participant) &&
                (participant.verification?.photoUrl != null || photoDeletedOf(participant))

        fun displayNameOf(participant: ChallengeParticipant): String = participant.displayName()

        fun isRejected(participant: ChallengeParticipant): Boolean =
            participant.response == ParticipantResponse.REJECTED

        fun isAvatarDimmed(participant: ChallengeParticipant): Boolean =
            isRejected(participant) || participant.forfeited

        fun rowMissionTextOf(participant: ChallengeParticipant): String = when {
            isRejected(participant) -> REJECTED_MISSION_TEXT
            else -> participant.mission ?: PENDING_MISSION_TEXT
        }

        fun photoDescriptionOf(participant: ChallengeParticipant): String =
            if (participant.isMe) MY_PHOTO_DESCRIPTION else "${participant.nickname}의 인증 사진"

        fun missionLabelOf(participant: ChallengeParticipant): String =
            if (participant.isMe) MY_MISSION_LABEL else "${participant.nickname}$OTHER_MISSION_SUFFIX"

        /**
         * 시작 대기 → 응답, 그 뒤엔 기권 → 인증 순. 기권자의 `PENDING` 은 할 일이 남았다는 뜻이 아니다.
         */
        fun missionPillOf(participant: ChallengeParticipant): MissionPill? = when {
            isPending || isEndedBeforeStart -> MissionPill.Response(participant.response, participant.isChallenger)
            participant.forfeited -> MissionPill.Forfeited
            else -> participant.verification?.status?.let(MissionPill::Verification)
        }

        /** 다른 사람 카드의 사진 슬롯. 인증 행이 없거나(시작 전) 기권했으면 슬롯을 비운다. */
        fun showPhotoSlotOf(participant: ChallengeParticipant): Boolean =
            !participant.forfeited && participant.verification != null

        /** 현황을 모르면 삭제라고 단정하지 않는다. */
        fun photoDeletedOf(participant: ChallengeParticipant): Boolean =
            participant.verification?.photoDeleted == true

        fun aiReasonTextOf(participant: ChallengeParticipant): String? =
            participant.verification?.aiReason?.let { "$VERIFICATION_REJECTED_PREFIX$it" }

        /** 사진을 교체해도 URL 이 같아 Coil 캐시가 옛 사진을 그리므로 제출 시각으로 키를 가른다. */
        fun photoCacheKeyOf(participant: ChallengeParticipant): String? =
            photoCacheKey(participant.verification?.photoUrl, participant.verification?.verifiedAt)
    }
}

/** 거절자는 계약 당사자가 아니다. 서버 순서를 그대로 둔다. */
private fun ChallengeDetail.parties(): List<ChallengeParticipant> =
    participants.filter { it.response != ParticipantResponse.REJECTED }

/** 헤드라인 문구도 이 값으로 갈려 Data 가 만들어지기 전 ViewModel 이 같은 기준을 쓴다. */
internal fun ChallengeDetail.isGroupLayout(): Boolean = isGroupLayoutOf(parties())

private fun isGroupLayoutOf(parties: List<ChallengeParticipant>): Boolean =
    parties.size >= GROUP_LAYOUT_MIN_PARTIES

internal fun ChallengeParticipant.displayName(): String = if (isMe) MY_LABEL else nickname

private fun List<ChallengeParticipant>.joinedNames(): String = joinToString("·") { it.displayName() }

/** 진 사람에는 기권자도 들어간다(기권자 = `LOSE`). 이긴 사람이 없으면 기권자도 면제된다. */
private fun groupResultOf(parties: List<ChallengeParticipant>, bet: Bet, pot: Long?): GroupResult {
    val winners = parties.filter { it.outcome == ChallengeOutcome.WIN }
    val losers = parties.filter { it.outcome == ChallengeOutcome.LOSE || it.outcome == ChallengeOutcome.BOTH_LOSE }
    val drawn = parties.filter { it.outcome == ChallengeOutcome.DRAW }
    val forfeiters = losers.filter { it.forfeited }

    val split = when {
        winners.isNotEmpty() -> GroupResultSplit.WinLose(winners = winners, losers = losers)
        drawn.isNotEmpty() -> GroupResultSplit.Draw(drawn = drawn, forfeiters = forfeiters)
        else -> GroupResultSplit.AllLose(losers = losers.filterNot { it.forfeited }, forfeiters = forfeiters)
    }
    val betDirectionText = when (bet) {
        is Bet.Text -> if (winners.isNotEmpty()) {
            "${losers.joinedNames()} → ${winners.joinedNames()} · ${bet.content}"
        } else {
            NO_WINNER_BET_TEXT
        }
        // 받은 사람이 있는지는 서버 payout 만 본다 — outcome 으로 정산 규칙을 다시 세우지 않는다
        is Bet.Point -> pot?.let { amount ->
            val potText = "${formatPoint(amount)} 포인트"
            if (parties.any { (it.payout ?: 0L) > 0L }) {
                "판돈 ${potText}를 나눠 가졌어요"
            } else {
                "받을 사람이 없어 판돈 ${potText}가 사라졌어요"
            }
        }
    }
    return GroupResult(split = split, betDirectionText = betDirectionText)
}

/** URL 에 쿼리를 붙이지 않고 캐시 키만 제출 시각으로 가른다. */
private fun photoCacheKey(photoUrl: String?, verifiedAt: LocalDateTime?): String? {
    val url = photoUrl ?: return null
    return if (verifiedAt == null) url else "$url|$verifiedAt"
}

/** 미션 카드 오른쪽 pill. */
@Immutable
sealed interface MissionPill {

    @Immutable
    data class Response(val response: ParticipantResponse, val isChallenger: Boolean) : MissionPill

    @Immutable
    data object Forfeited : MissionPill

    @Immutable
    data class Verification(val status: VerificationStatus) : MissionPill
}

/** 내 미션 카드 하단 슬롯의 종류. */
enum class MyMissionSlot {

    /** 아직 인증하지 않았고, 지금 인증할 수 있다. */
    VERIFY_CTA,

    /** 마감이 지나 내가 낸 사진만 남는다. 인정·반려 여부는 뱃지가 보여준다. */
    MY_PHOTO,

    /** 인증을 마쳤지만 아직 진행 중이라 다시 찍을 수 있다. */
    MY_PHOTO_WITH_RETAKE,

    /** 할 것도 보여줄 것도 없다. */
    NONE,
}

/** 상세 히어로가 말하는 상태. */
enum class DetailHeroPhase {

    /** 시작 전. 마감까지 세지 않는다 — 시작하지 않은 챌린지에 카운트다운은 진행 중으로 읽힌다. */
    PENDING,

    /** 진행 중이고 마감 전. */
    IN_PROGRESS,

    /** 마감이 지났거나 끝났는데 내 결과가 아직 없다. */
    AWAITING_JUDGEMENT,

    /** 내 결과가 나왔다. */
    RESULT,

    /** 파기: 1:1 거절 / 그룹 서명 2명 미만(G29). */
    CANCELLED,

    /** 만료: 시작 전 그대로 마감이 지남. */
    EXPIRED,

    /** 서버가 보낸 알 수 없는 status — 보수적으로 끝난 도전장이라고만 말한다. */
    UNKNOWN_ENDED,
}

/** 진행 중 히어로의 내 상태 칩. */
enum class MyProgressChip {

    NOT_VERIFIED,

    VERIFIED,

    /** 사진을 냈지만 AI 가 반려했다. */
    REJECTED,

    /** 사진 없이 실패로 끝났다. */
    FAILED,

    FORFEITED,
}

/** 하단 고정 주 버튼. 상태마다 하나뿐이다. */
enum class DetailPrimaryAction {

    START_NOW,

    VERIFY,

    RETAKE,
}

/**
 * 그룹(3명+) 판정 완료 카드.
 *
 * @property betDirectionText 포인트 내기인데 서버 판돈이 없으면 null 이고 띠를 뺀다.
 */
@Immutable
data class GroupResult(
    val split: GroupResultSplit,
    val betDirectionText: String?,
)

/** 결과 카드 본문의 칸 나누기. `WIN` 이 있으면 2열, 없으면 한 칸 + 기권자 칸. */
@Immutable
sealed interface GroupResultSplit {

    /** @property losers `LOSE`·`BOTH_LOSE` 전원. 기권자 포함 */
    @Immutable
    data class WinLose(
        val winners: List<ChallengeParticipant>,
        val losers: List<ChallengeParticipant>,
    ) : GroupResultSplit {
        val winnersTitle: String get() = "이긴 사람 ${winners.size}"
        val losersTitle: String get() = "진 사람 ${losers.size}"
    }

    @Immutable
    data class Draw(
        val drawn: List<ChallengeParticipant>,
        val forfeiters: List<ChallengeParticipant>,
    ) : GroupResultSplit

    /** @property losers 기권자를 뺀 `BOTH_LOSE`·`LOSE` */
    @Immutable
    data class AllLose(
        val losers: List<ChallengeParticipant>,
        val forfeiters: List<ChallengeParticipant>,
    ) : GroupResultSplit
}

internal const val DRAW_RESULT_TITLE = "모두 인증 — 무승부"

internal const val ALL_LOSE_RESULT_TITLE = "모두 인증 못 함 — 전원 패배"

internal const val FORFEIT_RESULT_TITLE = "기권으로 패배"
