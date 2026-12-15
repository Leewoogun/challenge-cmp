package com.lwg.challenge.domain.usecase

import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.ledger.LedgerEntry
import com.lwg.challenge.domain.repository.LedgerRepository
import com.lwg.challenge.domain.usecase.paging.PaginatedUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDateTime

private const val PAGE_SIZE = 20

class GetFriendLedgerUseCase(
    private val ledgerRepository: LedgerRepository,
) : PaginatedUseCase<Long, LedgerEntry>() {

    operator fun invoke(friendId: Long, onError: (String) -> Unit): Flow<FriendLedgerResult> =
        pagingSource.flow(
            key = friendId,
            fetch = { nextLedgerEntryId ->
                ledgerRepository.getFriendLedger(
                    friendId = friendId,
                    nextLedgerEntryId = nextLedgerEntryId,
                    size = PAGE_SIZE,
                    onError = onError,
                )
            },
            getItems = { it.entries },
            getNextKey = { it.nextLedgerEntryId },
            getIsPageEnd = { it.isPageEnd },
            keySelector = { it.ledgerEntryId },
        ).map { pagingResult ->
            // 잔액·보냈어요·확정 금액은 쪽마다 다시 계산돼 오므로 가장 최근 응답 값을 쓴다
            val latest = pagingResult.response
            FriendLedgerResult(
                friend = latest.friend,
                balance = latest.balance,
                sentAmount = latest.sentAmount,
                sentAt = latest.sentAt,
                confirmAmount = latest.confirmAmount,
                remainingAfterConfirm = latest.remainingAfterConfirm,
                pointsAfterConfirm = latest.pointsAfterConfirm,
                entries = pagingResult.items,
                isPageEnd = pagingResult.isPageEnd,
            )
        }
}

data class FriendLedgerResult(
    val friend: UserBrief,
    val balance: Long,
    val sentAmount: Long?,
    val sentAt: LocalDateTime?,
    val confirmAmount: Long?,
    val remainingAfterConfirm: Long?,
    val pointsAfterConfirm: Long?,
    val entries: List<LedgerEntry>,
    val isPageEnd: Boolean,
)
