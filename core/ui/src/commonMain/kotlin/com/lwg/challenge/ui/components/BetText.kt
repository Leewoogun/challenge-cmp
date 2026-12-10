package com.lwg.challenge.ui.components

import com.lwg.challenge.domain.model.challenge.Bet

/** 포인트 숫자의 천 단위 쉼표 표기를 화면마다 만들지 않도록 여기 한 곳에만 둔다. */
fun formatPoint(amount: Long): String {
    val digits = amount.toString().removePrefix("-")
    val grouped = digits.reversed().chunked(3).joinToString(",").reversed()
    return if (amount < 0) "-$grouped" else grouped
}

/** 카드 내기 띠 값. 텍스트 내기는 입력한 문구 그대로, 포인트 내기는 `10,000 포인트`. */
val Bet.text: String
    get() = when (this) {
        is Bet.Text -> content
        is Bet.Point -> "${formatPoint(amount)} 포인트"
    }

/** 계약서 `내기` 행 값. 그룹에서 금액만 쓰면 판돈 전체로 읽혀 `1인당` 을 붙인다. */
val Bet.contractText: String
    get() = when (this) {
        is Bet.Text -> content
        is Bet.Point -> "1인당 ${formatPoint(amount)} 포인트"
    }

/** 받은 포인트. 0 은 부호 없이 `0`. */
fun payoutText(payout: Long): String = if (payout > 0) "+${formatPoint(payout)}" else formatPoint(payout)
