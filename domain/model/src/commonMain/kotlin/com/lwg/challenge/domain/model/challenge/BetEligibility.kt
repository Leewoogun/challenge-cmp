package com.lwg.challenge.domain.model.challenge

/**
 * 초대하려는 친구들이 [betPoint] 포인트 내기를 걸 수 있는지. 판정은 서버 값이다.
 *
 * @property betPoint 판정에 쓴 금액 — 늦게 온 응답을 현재 입력 금액과 대조해 버리는 데 쓴다
 * @property items 요청한 `userIds` 순서 그대로
 * @property nonFriendPairs 초대자끼리 서로 친구가 아닌 쌍, 초대 순. 포인트 그룹 판은 이런 쌍이 있으면 만들 수 없다
 */
data class BetEligibility(
    val betPoint: Long,
    val items: List<Item>,
    val nonFriendPairs: List<NonFriendPair> = emptyList(),
) {

    /** @property canBet 조회 시점의 판정. 생성 요청에서 서버가 다시 검사한다 */
    data class Item(
        val userId: Long,
        val canBet: Boolean,
    )

    data class NonFriendPair(
        val firstUserId: Long,
        val secondUserId: Long,
    )
}
