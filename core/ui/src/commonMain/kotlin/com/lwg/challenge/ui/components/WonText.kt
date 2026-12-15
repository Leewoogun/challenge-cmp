package com.lwg.challenge.ui.components

/** 진짜 마이너스 기호(U+2212). 하이픈(`-`)은 낭독기가 "하이픈"으로 읽고 폭이 좁아 `+` 와 줄이 맞지 않는다. */
const val MINUS_SIGN = "\u2212"

/** 장부 금액 `30,000원`. 부호 없이 크기만 쓴다 — 받을/줄 방향은 곁의 라벨이 말하는 자리에 쓴다. */
fun formatWon(amount: Long): String = "${formatPoint(amount).removePrefix("-")}원"

/** 음수일 수 있는 포인트 잔액 `−20,000`. */
fun formatPointBalance(amount: Long): String =
    if (amount < 0) "$MINUS_SIGN${formatPoint(amount).removePrefix("-")}" else formatPoint(amount)

/** 라벨 없이 금액만 놓이는 자리의 장부 금액. `+30,000원` / `−5,000원` / `0원`. */
fun formatSignedWon(amount: Long): String = when {
    amount > 0 -> "+${formatWon(amount)}"
    amount < 0 -> "$MINUS_SIGN${formatWon(amount)}"
    else -> formatWon(amount)
}
