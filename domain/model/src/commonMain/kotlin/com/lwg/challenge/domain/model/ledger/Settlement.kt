package com.lwg.challenge.domain.model.ledger

import kotlinx.datetime.LocalDateTime

/**
 * "보냈어요" 뒤 이 친구와의 장부 (내 관점).
 *
 * @property balance 줄 돈이라 음수다. 기록된 금액은 `|balance|` 이다
 * @property sentAmount 기록된 미확정 금액
 * @property sentAt 기록 시각 (KST). 포맷이 어긋나면 null
 */
data class SettlementSent(
    val balance: Long,
    val sentAmount: Long?,
    val sentAt: LocalDateTime?,
)

/**
 * "받았어요" 확정 뒤 이 친구와의 장부 (내 관점). 재조회 없이 이 값으로 화면을 갱신한다.
 *
 * @property settledAmount 이번에 확정된 금액
 * @property balance 확정 뒤 남은 장부
 * @property sentAmount 미확정 "보냈어요" 는 확정되므로 null 로 온다
 * @property sentAt [sentAmount] 와 함께 null
 * @property confirmAmount 확정 뒤 다시 "받았어요" 로 확정될 금액. 받을 돈이 없으면 null
 * @property pointsAfterConfirm [confirmAmount] 를 다시 확정하면 될 내 포인트 잔액. 음수일 수 있다. 받을 돈이 없으면 null
 */
data class SettlementConfirmed(
    val settledAmount: Long,
    val balance: Long,
    val sentAmount: Long?,
    val sentAt: LocalDateTime?,
    val confirmAmount: Long?,
    val pointsAfterConfirm: Long? = null,
)
