package com.lwg.challenge.feature.ledger.friend

import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.ledger.LedgerChallenge
import com.lwg.challenge.domain.model.ledger.LedgerEntry
import com.lwg.challenge.domain.model.ledger.LedgerEntryType
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

internal val PreviewFriend = UserBrief(userId = 42, nickname = "민수", profileImageUrl = null)

internal val PreviewLedgerEntries = listOf(
    LedgerEntry(
        ledgerEntryId = 903,
        type = LedgerEntryType.CHALLENGE,
        amount = 10_000,
        createdAt = LocalDateTime(2026, 12, 14, 0, 5),
        challenge = LedgerChallenge(
            challengeId = 12,
            title = "매일 30분 걷기",
            challengeDate = LocalDate(2026, 12, 13),
            betPoint = 10_000,
            myOutcome = ChallengeOutcome.WIN,
        ),
    ),
    LedgerEntry(
        ledgerEntryId = 901,
        type = LedgerEntryType.SETTLE,
        amount = -15_000,
        createdAt = LocalDateTime(2026, 12, 12, 15, 30),
        challenge = null,
    ),
    LedgerEntry(
        ledgerEntryId = 880,
        type = LedgerEntryType.CHALLENGE,
        amount = -5_000,
        createdAt = LocalDateTime(2026, 12, 10, 0, 5),
        challenge = LedgerChallenge(
            challengeId = 9,
            title = "아침 7시 전에 일어나서 물 한 잔 마시고 스트레칭 10분 하기",
            challengeDate = LocalDate(2026, 12, 9),
            betPoint = 5_000,
            myOutcome = ChallengeOutcome.LOSE,
        ),
    ),
    LedgerEntry(
        ledgerEntryId = 870,
        type = LedgerEntryType.FORFEIT,
        amount = 5_000,
        createdAt = LocalDateTime(2026, 12, 8, 10, 0),
        challenge = null,
    ),
)
