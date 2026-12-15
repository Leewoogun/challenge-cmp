package com.lwg.challenge.feature.ledger.friend.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.ledger.LedgerEntry
import com.lwg.challenge.domain.model.ledger.LedgerEntryType
import com.lwg.challenge.navigation.Route
import com.lwg.challenge.ui.components.formatPointBalance
import com.lwg.challenge.ui.components.formatSignedWon
import com.lwg.challenge.ui.components.formatWon
import com.lwg.challenge.ui.components.ledger.ledgerDirectionText
import kotlinx.datetime.number
import kotlin.math.absoluteValue

private const val DEFAULT_TITLE = "친구별 장부"

/** 정산 단계(design §3-1). 금액 비교는 서버 값끼리의 상태 판정일 뿐 금액을 만들지 않는다. */
enum class SettlementStage {
    /** 0원. 바 없음. */
    NONE,

    /** 줄 돈, 아직 "보냈어요" 안 함. */
    PAYABLE,

    /** 줄 돈, 지금 금액 그대로 "보냈어요" 함 — 상대 확인을 기다린다. */
    PAYABLE_SENT,

    /** 줄 돈, "보냈어요" 뒤 금액이 바뀜(판이 더 끝남) — 지금 금액으로 다시 보낼 수 있다. */
    PAYABLE_SENT_OUTDATED,

    /** 받을 돈, 상대가 아직 "보냈어요" 안 함. */
    RECEIVABLE,

    /** 받을 돈, 상대가 "보냈어요" 함. */
    RECEIVABLE_SENT_TO_ME,
}

/** 하단 바 버튼 종류. */
enum class FriendLedgerCta {
    SEND,
    CONFIRM,
    WAITING,
}

@Stable
sealed interface FriendLedgerUiState {

    val titleText: String

    @Immutable
    data object Loading : FriendLedgerUiState {
        override val titleText: String get() = DEFAULT_TITLE
    }

    @Immutable
    data class Error(val message: String) : FriendLedgerUiState {
        override val titleText: String get() = DEFAULT_TITLE
    }

    /**
     * 금액은 모두 서버 값이다. 정산 성공 응답으로 [balance]·[sentAmount]·[confirmAmount] 를 덮어쓴다.
     *
     * @property pointsAfterConfirm 확정 뒤 내 포인트 잔액(서버 값, 음수 가능)
     * @property entries 지금까지 받은 내역 쪽의 누적. 서버 순서 그대로다
     */
    @Immutable
    data class Data(
        val friend: UserBrief,
        val balance: Long,
        val sentAmount: Long?,
        val confirmAmount: Long?,
        val remainingAfterConfirm: Long?,
        val pointsAfterConfirm: Long?,
        val entries: List<LedgerEntry>,
        val isPageEnd: Boolean,
    ) : FriendLedgerUiState {

        override val titleText: String get() = "${friend.nickname}님과의 장부"

        val stage: SettlementStage
            get() = when {
                balance < 0 && sentAmount == null -> SettlementStage.PAYABLE
                balance < 0 && sentAmount == balance.absoluteValue -> SettlementStage.PAYABLE_SENT
                balance < 0 -> SettlementStage.PAYABLE_SENT_OUTDATED
                balance > 0 && confirmAmount == null -> SettlementStage.NONE
                balance > 0 && sentAmount != null -> SettlementStage.RECEIVABLE_SENT_TO_ME
                balance > 0 -> SettlementStage.RECEIVABLE
                else -> SettlementStage.NONE
            }

        val isSettled: Boolean get() = balance == 0L
        val isReceivable: Boolean get() = balance > 0

        val amountLabelText: String get() = "${friend.nickname}님에게 ${ledgerDirectionText(balance)}"
        val amountText: String get() = formatWon(balance)

        val statusText: String?
            get() = when (stage) {
                SettlementStage.PAYABLE_SENT -> "${friend.nickname}님이 확인하면 장부에서 지워져요"
                SettlementStage.PAYABLE_SENT_OUTDATED -> sentAmount?.let { "${formatWon(it)}은 보냈다고 알렸어요" }
                SettlementStage.RECEIVABLE_SENT_TO_ME ->
                    sentAmount?.let { "${friend.nickname}님이 ${formatWon(it)}을 보냈대요" }
                SettlementStage.NONE, SettlementStage.PAYABLE, SettlementStage.RECEIVABLE -> null
            }

        val isStatusWarning: Boolean get() = stage == SettlementStage.RECEIVABLE_SENT_TO_ME

        val cta: FriendLedgerCta?
            get() = when (stage) {
                SettlementStage.PAYABLE, SettlementStage.PAYABLE_SENT_OUTDATED -> FriendLedgerCta.SEND
                SettlementStage.PAYABLE_SENT -> FriendLedgerCta.WAITING
                SettlementStage.RECEIVABLE, SettlementStage.RECEIVABLE_SENT_TO_ME -> FriendLedgerCta.CONFIRM
                SettlementStage.NONE -> null
            }

        /** "보냈어요" 로 기록되는 금액은 그 시점 줄 돈 전액이라 크기를 그대로 보인다. */
        val sendAmount: Long get() = balance.absoluteValue

        val ctaText: String
            get() = when (cta) {
                FriendLedgerCta.SEND -> "${formatWon(sendAmount)} 보냈어요"
                FriendLedgerCta.CONFIRM -> "${confirmAmount?.let(::formatWon).orEmpty()} 받았어요"
                FriendLedgerCta.WAITING -> "확인 기다리는 중"
                null -> ""
            }

        val isCtaEnabled: Boolean get() = cta == FriendLedgerCta.SEND || cta == FriendLedgerCta.CONFIRM

        /** 받았어요로 잔액이 음수가 되면 확인 다이얼로그 끝에 미리 알린다. 부호만 보고 숫자는 서버 값이다. */
        val negativePointsNoticeText: String?
            get() = pointsAfterConfirm?.takeIf { it < 0 }?.let {
                "내 포인트가 ${formatPointBalance(it)}이 돼요. 0보다 적은 동안은 포인트 내기를 할 수 없어요."
            }

        val isEntriesEmpty: Boolean get() = entries.isEmpty()
        val hasNextPage: Boolean get() = !isPageEnd

        fun entryTitleOf(entry: LedgerEntry): String = when (entry.type) {
            LedgerEntryType.CHALLENGE -> entry.challenge?.title ?: "포인트 내기"
            LedgerEntryType.SETTLE -> "정산했어요"
            LedgerEntryType.FORFEIT -> "${friend.nickname}님 탈퇴로 정리됐어요"
            LedgerEntryType.UNKNOWN -> "장부 기록"
        }

        /** 판 행만 `12/13 이겼어요`. 정산·탈퇴 행은 제목이 전부다. */
        fun entrySubtitleOf(entry: LedgerEntry): String? {
            val challenge = entry.challenge ?: return null
            val date = challenge.challengeDate ?: entry.createdAt.date
            return "${date.month.number}/${date.day} ${outcomeTextOf(challenge.myOutcome)}"
        }

        fun entryAmountTextOf(entry: LedgerEntry): String = formatSignedWon(entry.amount)

        /**
         * `매일 30분 걷기, 이겼어요, 10,000원 받을 돈`. 부호 대신 방향을 말로 읽는다.
         * 정산·탈퇴 행의 −는 받을 돈이 생긴 게 아니라 지워진 것이라 방향 말 없이 제목이 뜻을 말한다.
         */
        fun entryDescriptionOf(entry: LedgerEntry): String {
            val challenge = entry.challenge
                ?: return "${entryTitleOf(entry)}, ${formatWon(entry.amount)}"
            return "${entryTitleOf(entry)}, ${outcomeTextOf(challenge.myOutcome)}, " +
                "${formatWon(entry.amount)} ${ledgerDirectionText(entry.amount)}"
        }

        /** 판 행만 그 판 상세로 간다. */
        fun routeOf(entry: LedgerEntry): Route? = entry.challenge
            ?.takeIf { entry.type == LedgerEntryType.CHALLENGE }
            ?.let { Route.Challenge.Detail(it.challengeId) }

        private fun outcomeTextOf(outcome: ChallengeOutcome): String = when (outcome) {
            ChallengeOutcome.WIN -> "이겼어요"
            ChallengeOutcome.LOSE -> "졌어요"
            ChallengeOutcome.DRAW -> "비겼어요"
            ChallengeOutcome.BOTH_LOSE -> "모두 졌어요"
        }
    }
}
