package com.lwg.challenge.feature.ledger.list

import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.ledger.LedgerItem

internal fun previewLedgerItem(
    nickname: String,
    balance: Long,
    sentAmount: Long? = null,
    confirmAmount: Long? = null,
    remainingAfterConfirm: Long? = null,
) = LedgerItem(
    friend = UserBrief(userId = nickname.hashCode().toLong(), nickname = nickname, profileImageUrl = null),
    balance = balance,
    sentAmount = sentAmount,
    sentAt = null,
    confirmAmount = confirmAmount,
    remainingAfterConfirm = remainingAfterConfirm,
)

internal val PreviewLedger = Ledger(
    receivableTotal = 32_000,
    payableTotal = 6_000,
    items = listOf(
        previewLedgerItem("민수", balance = 30_000, sentAmount = 25_000, confirmAmount = 25_000, remainingAfterConfirm = 5_000),
        previewLedgerItem("소영", balance = -1_000, sentAmount = 1_000),
        previewLedgerItem("현우", balance = -5_000),
        previewLedgerItem("지연", balance = 2_000, confirmAmount = 2_000, remainingAfterConfirm = 0),
    ),
)
