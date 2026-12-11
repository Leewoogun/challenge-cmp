package com.lwg.challenge.domain.model.challenge

/**
 * 챌린지 내기. 텍스트와 포인트 중 하나다.
 */
sealed interface Bet {

    /** @property content 진 쪽이 해야 하는 것 (예: "커피 사기 ☕") */
    data class Text(val content: String) : Bet

    /** @property amount 1인당 건 포인트. 1 이상 */
    data class Point(val amount: Long) : Bet
}
