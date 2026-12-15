package com.lwg.challenge.domain.model.ledger

import com.lwg.challenge.domain.model.friend.UserBrief
import kotlinx.datetime.LocalDateTime

/**
 * 친구별 장부 목록. 금액은 전부 서버 계산값이다.
 *
 * @property receivableTotal 받을 돈 합계 (0 이상)
 * @property payableTotal 줄 돈 합계. 부호 없이 0 이상으로 온다
 * @property items 서버 정렬 그대로(할 일 있는 줄 → |balance| 큰 순 → userId). 장부가 0 인 친구는 없다
 */
data class Ledger(
    val receivableTotal: Long,
    val payableTotal: Long,
    val items: List<LedgerItem>,
)

/**
 * 친구 1명과의 장부.
 *
 * @property balance 내 관점. 양수 = 받을 돈, 음수 = 줄 돈
 * @property sentAmount 줄 쪽이 "보냈어요" 한 미확정 금액. 받을 쪽·줄 쪽 모두에게 실린다. 없으면 null
 * @property sentAt "보냈어요" 시각 (KST). 없거나 포맷이 어긋나면 null
 * @property confirmAmount "받았어요" 로 확정될 금액. 버튼 표시와 확정 요청의 `expectedAmount` 에 그대로 쓴다. 받을 돈이 없으면 null
 * @property remainingAfterConfirm 확정 뒤 장부에 남는 금액 (0 이상). [confirmAmount] 가 null 이면 null
 * @property pointsAfterConfirm 확정 뒤 내 포인트 잔액. 음수일 수 있다. 받을 쪽이 아니면 null
 */
data class LedgerItem(
    val friend: UserBrief,
    val balance: Long,
    val sentAmount: Long?,
    val sentAt: LocalDateTime?,
    val confirmAmount: Long?,
    val remainingAfterConfirm: Long?,
    val pointsAfterConfirm: Long? = null,
)
