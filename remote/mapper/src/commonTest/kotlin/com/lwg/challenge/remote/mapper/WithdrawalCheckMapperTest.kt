package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.user.ActivePointChallenge
import com.lwg.challenge.domain.model.user.ActivePointChallengeStatus
import com.lwg.challenge.domain.model.user.FriendAmount
import com.lwg.challenge.domain.model.user.WithdrawalBlocker
import com.lwg.challenge.remote.model.friend.FriendRecordFriendDto
import com.lwg.challenge.remote.model.user.ActivePointChallengeDto
import com.lwg.challenge.remote.model.user.FriendAmountDto
import com.lwg.challenge.remote.model.user.WithdrawalCheckData
import com.lwg.challenge.remote.model.user.WithdrawalCheckResponse
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WithdrawalCheckMapperTest {

    private val minsu = FriendRecordFriendDto(userId = 42L, nickname = "민수", profileImageUrl = null)
    private val jiyeon = FriendRecordFriendDto(userId = 43L, nickname = "지연", profileImageUrl = "https://cdn/u/43.jpg")

    @Test
    fun `사유와 줄 돈과 판과 받을 돈을 서버 순서 그대로 옮긴다`() {
        val check = WithdrawalCheckResponse(
            WithdrawalCheckData(
                canWithdraw = false,
                blockers = listOf("PAYABLE", "POINT_GAME_IN_PROGRESS"),
                payables = listOf(FriendAmountDto(minsu, 5_000L)),
                activePointChallenges = listOf(
                    ActivePointChallengeDto(13L, "책 30쪽", "PENDING"),
                    ActivePointChallengeDto(12L, "운동 1시간", "IN_PROGRESS"),
                ),
                receivables = listOf(FriendAmountDto(jiyeon, 30_000L), FriendAmountDto(minsu, 2_000L)),
                receivableTotal = 32_000L,
            ),
        ).toWithdrawalCheck()

        assertFalse(check.canWithdraw)
        assertEquals(listOf(WithdrawalBlocker.PAYABLE, WithdrawalBlocker.POINT_GAME_IN_PROGRESS), check.blockers)
        assertEquals(listOf(FriendAmount(UserBrief(42L, "민수", null), 5_000L)), check.payables)
        assertEquals(
            listOf(
                ActivePointChallenge(13L, "책 30쪽", ActivePointChallengeStatus.PENDING),
                ActivePointChallenge(12L, "운동 1시간", ActivePointChallengeStatus.IN_PROGRESS),
            ),
            check.activePointChallenges,
        )
        assertEquals(listOf(43L, 42L), check.receivables.map { it.friend.userId })
        assertEquals("https://cdn/u/43.jpg", check.receivables.first().friend.profileImageUrl)
        assertEquals(32_000L, check.receivableTotal)
    }

    /** 합계를 목록 합과 다르게 심어 앱이 더하면 깨진다. */
    @Test
    fun `canWithdraw 와 receivableTotal 은 목록으로 다시 계산하지 않는다`() {
        val check = WithdrawalCheckResponse(
            WithdrawalCheckData(
                canWithdraw = true,
                receivables = listOf(FriendAmountDto(jiyeon, 30_000L)),
                receivableTotal = 1L,
            ),
        ).toWithdrawalCheck()

        assertTrue(check.canWithdraw)
        assertEquals(1L, check.receivableTotal)
    }

    @Test
    fun `모르는 사유와 상태는 UNKNOWN 이고 항목은 버리지 않는다`() {
        val check = WithdrawalCheckResponse(
            WithdrawalCheckData(
                blockers = listOf("NEW_REASON"),
                activePointChallenges = listOf(ActivePointChallengeDto(12L, "운동 1시간", "SOMETHING")),
            ),
        ).toWithdrawalCheck()

        assertEquals(listOf(WithdrawalBlocker.UNKNOWN), check.blockers)
        assertEquals(ActivePointChallengeStatus.UNKNOWN, check.activePointChallenges.single().status)
    }
}
