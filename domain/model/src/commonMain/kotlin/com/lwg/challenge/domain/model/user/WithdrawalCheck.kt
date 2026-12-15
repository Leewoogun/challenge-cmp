package com.lwg.challenge.domain.model.user

import com.lwg.challenge.domain.model.friend.UserBrief

/**
 * 탈퇴 전 확인. 화면 분기(줄 돈 차단 / 진행 중 포인트 판 차단 / 받을 돈 포기 확인 / 일반 확인)는 이 값으로만 정한다.
 *
 * @property canWithdraw [blockers] 가 비었는가. 서버 값 그대로
 * @property blockers 차단 사유. 둘 다 올 수 있다. 받을 돈은 차단이 아니라 여기 없다
 * @property payables 내가 줄 돈 (친구별, 금액은 0 보다 크다)
 * @property activePointChallenges 내가 서명한 대기·진행 중 포인트 판. `id DESC`
 * @property receivables 탈퇴하면 포기하게 될 받을 돈 (친구별)
 * @property receivableTotal [receivables] 합계. 서버 값 그대로
 */
data class WithdrawalCheck(
    val canWithdraw: Boolean,
    val blockers: List<WithdrawalBlocker>,
    val payables: List<FriendAmount>,
    val activePointChallenges: List<ActivePointChallenge>,
    val receivables: List<FriendAmount>,
    val receivableTotal: Long,
)

data class FriendAmount(
    val friend: UserBrief,
    val amount: Long,
)

/** @property title 내 미션 그대로. 서버가 자르지 않는다 */
data class ActivePointChallenge(
    val challengeId: Long,
    val title: String,
    val status: ActivePointChallengeStatus,
)

/**
 * 탈퇴 차단 사유.
 *
 * | 값 | 뜻 |
 * |---|---|
 * | [PAYABLE] | 줄 돈이 남았다 |
 * | [POINT_GAME_IN_PROGRESS] | 서명한 포인트 판이 대기·진행 중이다 |
 * | [UNKNOWN] | 앱이 모르는 값 |
 */
enum class WithdrawalBlocker {
    PAYABLE,
    POINT_GAME_IN_PROGRESS,
    UNKNOWN,
    ;

    companion object {
        fun fromCode(code: String): WithdrawalBlocker =
            entries.find { it != UNKNOWN && it.name == code } ?: UNKNOWN
    }
}

/** [UNKNOWN] = 앱이 모르는 값. 판은 버리지 않는다. */
enum class ActivePointChallengeStatus {
    PENDING,
    IN_PROGRESS,
    UNKNOWN,
    ;

    companion object {
        fun fromCode(code: String): ActivePointChallengeStatus =
            entries.find { it != UNKNOWN && it.name == code } ?: UNKNOWN
    }
}
