package com.lwg.challenge.ui.components.ledger

import com.lwg.challenge.domain.model.ledger.LedgerItem
import com.lwg.challenge.ui.components.formatWon

/** 장부 한 쪽에서 지금 누군가 해야 할 일. 없으면 null 로 다룬다. */
enum class LedgerTodo(val text: String) {
    /** 받을 쪽인데 상대가 "보냈어요" 했다. */
    SENT_TO_ME("보냈대요"),

    /** 줄 쪽인데 내가 "보냈어요" 했다. */
    AWAITING_CONFIRM("확인 대기"),
}

// 누가 보냈는지는 balance 부호로 정해진다 — 금액 계산이 아니라 방향 판정이다.
fun ledgerTodoOf(balance: Long, sentAmount: Long?): LedgerTodo? = when {
    sentAmount == null -> null
    balance > 0 -> LedgerTodo.SENT_TO_ME
    balance < 0 -> LedgerTodo.AWAITING_CONFIRM
    else -> null
}

val LedgerItem.todo: LedgerTodo? get() = ledgerTodoOf(balance, sentAmount)

/** 라벨이 방향을 말하는 자리의 라벨. 부호 대신 쓴다. */
fun ledgerDirectionText(balance: Long): String = if (balance < 0) "줄 돈" else "받을 돈"

/** 낭독용 `받을 돈 30,000원`. 부호(`플러스`·`마이너스`)가 읽히지 않게 방향을 말로 한다. */
fun ledgerAmountDescription(balance: Long): String = "${ledgerDirectionText(balance)} ${formatWon(balance)}"

/** 장부 목록 행 낭독 `민수, 받을 돈 30,000원, 보냈대요`. */
val LedgerItem.rowDescription: String
    get() = listOfNotNull(friend.nickname, ledgerAmountDescription(balance), todo?.text).joinToString(", ")
