package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.user.ActivePointChallenge
import com.lwg.challenge.domain.model.user.ActivePointChallengeStatus
import com.lwg.challenge.domain.model.user.FriendAmount
import com.lwg.challenge.domain.model.user.WithdrawalBlocker
import com.lwg.challenge.domain.model.user.WithdrawalCheck
import com.lwg.challenge.remote.model.user.ActivePointChallengeDto
import com.lwg.challenge.remote.model.user.FriendAmountDto
import com.lwg.challenge.remote.model.user.WithdrawalCheckResponse

/** 탈퇴 가능 여부·합계·순서는 서버 값 그대로 옮긴다. 앱이 목록으로 다시 판정하지 않는다. */
fun WithdrawalCheckResponse.toWithdrawalCheck(): WithdrawalCheck = WithdrawalCheck(
    canWithdraw = data.canWithdraw,
    blockers = data.blockers.map(WithdrawalBlocker::fromCode),
    payables = data.payables.map(FriendAmountDto::toFriendAmount),
    activePointChallenges = data.activePointChallenges.map(ActivePointChallengeDto::toActivePointChallenge),
    receivables = data.receivables.map(FriendAmountDto::toFriendAmount),
    receivableTotal = data.receivableTotal,
)

private fun FriendAmountDto.toFriendAmount(): FriendAmount = FriendAmount(
    friend = friend.toUserBrief(),
    amount = amount,
)

private fun ActivePointChallengeDto.toActivePointChallenge(): ActivePointChallenge = ActivePointChallenge(
    challengeId = challengeId,
    title = title,
    status = ActivePointChallengeStatus.fromCode(status),
)
