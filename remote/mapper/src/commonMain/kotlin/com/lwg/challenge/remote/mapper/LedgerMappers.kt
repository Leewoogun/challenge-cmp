package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.ledger.FriendLedgerPage
import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.ledger.LedgerChallenge
import com.lwg.challenge.domain.model.ledger.LedgerEntry
import com.lwg.challenge.domain.model.ledger.LedgerEntryType
import com.lwg.challenge.domain.model.ledger.LedgerItem
import com.lwg.challenge.domain.model.ledger.SettlementConfirmed
import com.lwg.challenge.domain.model.ledger.SettlementSent
import com.lwg.challenge.remote.model.ledger.FriendLedgerResponse
import com.lwg.challenge.remote.model.ledger.LedgerChallengeDto
import com.lwg.challenge.remote.model.ledger.LedgerEntryDto
import com.lwg.challenge.remote.model.ledger.LedgerItemDto
import com.lwg.challenge.remote.model.ledger.LedgerResponse
import com.lwg.challenge.remote.model.ledger.SettlementConfirmResponse
import com.lwg.challenge.remote.model.ledger.SettlementSentResponse

/** 금액·합계·순서는 서버 값을 그대로 옮긴다. 앱은 다시 계산하거나 재정렬하지 않는다. */
fun LedgerResponse.toLedger(): Ledger = Ledger(
    receivableTotal = data.receivableTotal,
    payableTotal = data.payableTotal,
    items = data.items.map(LedgerItemDto::toLedgerItem),
)

private fun LedgerItemDto.toLedgerItem(): LedgerItem = LedgerItem(
    friend = friend.toUserBrief(),
    balance = balance,
    sentAmount = sentAmount,
    sentAt = sentAt,
    confirmAmount = confirmAmount,
    remainingAfterConfirm = remainingAfterConfirm,
    pointsAfterConfirm = pointsAfterConfirm,
)

/**
 * [FriendLedgerPage.nextLedgerEntryId]·[FriendLedgerPage.isPageEnd] 는 행이 걸러져도 서버 값 그대로 둔다.
 * `createdAt` 을 못 읽은 행만 버린다 — 알림 목록과 같은 판단(wire 포맷 위반).
 */
fun FriendLedgerResponse.toFriendLedgerPage(): FriendLedgerPage = FriendLedgerPage(
    friend = data.friend.toUserBrief(),
    balance = data.balance,
    sentAmount = data.sentAmount,
    sentAt = data.sentAt,
    confirmAmount = data.confirmAmount,
    remainingAfterConfirm = data.remainingAfterConfirm,
    entries = data.entries.mapNotNull(LedgerEntryDto::toLedgerEntryOrNull),
    nextLedgerEntryId = data.nextLedgerEntryId,
    isPageEnd = data.isPageEnd,
    pointsAfterConfirm = data.pointsAfterConfirm,
)

private fun LedgerEntryDto.toLedgerEntryOrNull(): LedgerEntry? {
    val createdAt = createdAt ?: return null
    return LedgerEntry(
        ledgerEntryId = ledgerEntryId,
        type = LedgerEntryType.fromCode(type),
        amount = amount,
        createdAt = createdAt,
        challenge = challenge?.toLedgerChallenge(),
    )
}

private fun LedgerChallengeDto.toLedgerChallenge(): LedgerChallenge = LedgerChallenge(
    challengeId = challengeId,
    title = title,
    challengeDate = challengeDate,
    betPoint = betPoint,
    myOutcome = myOutcome.toDomain(),
)

fun SettlementSentResponse.toSettlementSent(): SettlementSent = SettlementSent(
    balance = data.balance,
    sentAmount = data.sentAmount,
    sentAt = data.sentAt,
)

fun SettlementConfirmResponse.toSettlementConfirmed(): SettlementConfirmed = SettlementConfirmed(
    settledAmount = data.settledAmount,
    balance = data.balance,
    sentAmount = data.sentAmount,
    sentAt = data.sentAt,
    confirmAmount = data.confirmAmount,
    pointsAfterConfirm = data.pointsAfterConfirm,
)
