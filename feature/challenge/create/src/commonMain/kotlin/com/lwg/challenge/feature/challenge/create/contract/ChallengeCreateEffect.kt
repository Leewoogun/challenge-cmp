package com.lwg.challenge.feature.challenge.create.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.lwg.challenge.domain.model.friend.Friend

@Stable
sealed interface ChallengeCreateModalEffect {

    @Immutable
    data object Hidden : ChallengeCreateModalEffect

    @Immutable
    data object DeadlineCalendar : ChallengeCreateModalEffect

    /**
     * 고른 금액을 걸 수 없는 친구가 있을 때 시트.
     *
     * @property friends 고른 친구 전부. 걸 수 없는 친구가 먼저 온다
     * @property ineligibleFriendIds 서버가 `canBet = false` 로 판정한 친구
     */
    @Immutable
    data class BetIneligible(
        val friends: List<Friend>,
        val ineligibleFriendIds: List<Long>,
    ) : ChallengeCreateModalEffect {

        val isGroup: Boolean get() = friends.size >= 2

        val title: String
            get() = if (isGroup) {
                "이 금액을 걸 수 없는 친구가 있어요"
            } else {
                "${friends.firstOrNull()?.nickname.orEmpty()}님은 이 금액을 걸 수 없어요"
            }

        val subtitle: String
            get() = if (isGroup) "금액을 낮추거나 그 친구를 빼면 보낼 수 있어요" else "금액을 낮추면 보낼 수 있어요"

        // 모두 걸 수 없으면 빼고 남는 사람이 없다
        val canExclude: Boolean get() = isGroup && ineligibleFriendIds.size < friends.size

        val excludeButtonText: String get() = "${ineligibleFriendIds.size}명 빼고 계속"

        fun canBet(friend: Friend): Boolean = friend.userId !in ineligibleFriendIds
    }

    /**
     * 그룹 포인트 판에 서로 친구가 아닌 초대자가 있을 때 시트. 금액을 낮춰도 풀리지 않아 [BetIneligible] 보다 먼저 띄운다.
     *
     * @property pairs 서로 친구가 아닌 쌍, 초대 순
     */
    @Immutable
    data class NonFriendPairs(
        val pairs: List<FriendPair>,
    ) : ChallengeCreateModalEffect
}

/** 서로 친구가 아닌 초대자 한 쌍. [first] 가 먼저 초대된 쪽이다. */
@Immutable
data class FriendPair(
    val first: Friend,
    val second: Friend,
)

@Stable
sealed interface ChallengeCreateUiEffect {

    @Immutable
    data class ShowMessage(val message: String) : ChallengeCreateUiEffect

    @Immutable
    data object NavigateBack : ChallengeCreateUiEffect
}
