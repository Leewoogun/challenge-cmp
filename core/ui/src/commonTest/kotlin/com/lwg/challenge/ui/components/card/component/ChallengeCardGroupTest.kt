package com.lwg.challenge.ui.components.card.component

import com.lwg.challenge.domain.model.VerificationStatus
import com.lwg.challenge.domain.model.challenge.ChallengeCardParticipant
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.ui.components.RESULT_ALL_LOSE_TEXT
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ChallengeCardGroupTest {

    @Test
    fun `BOTH_LOSE 는 3명 이상이면 전원 패배로 바뀐다`() {
        assertEquals(RESULT_ALL_LOSE_TEXT, groupOutcomeLabelOf(ChallengeOutcome.BOTH_LOSE, isGroup = true))
    }

    @Test
    fun `BOTH_LOSE 는 2명이면 기본 라벨인 양측 패배를 그대로 쓴다`() {
        assertNull(groupOutcomeLabelOf(ChallengeOutcome.BOTH_LOSE, isGroup = false))
    }

    @Test
    fun `BOTH_LOSE 가 아닌 결과는 그룹이어도 기본 라벨이다`() {
        listOf(ChallengeOutcome.WIN, ChallengeOutcome.LOSE, ChallengeOutcome.DRAW, null).forEach { outcome ->
            assertNull(groupOutcomeLabelOf(outcome, isGroup = true))
        }
    }

    private fun participant(verification: VerificationStatus?, forfeited: Boolean = false) =
        ChallengeCardParticipant(
            nickname = "민수",
            profileImageUrl = null,
            mission = "책 30쪽",
            verification = verification,
            forfeited = forfeited,
        )

    @Test
    fun `인증 점 - 인증은 success 대기는 warning 실패는 error`() {
        assertEquals(MemberAvatarDot.SUCCESS, verificationAvatarOf(participant(VerificationStatus.VERIFIED)).dot)
        assertEquals(MemberAvatarDot.WARNING, verificationAvatarOf(participant(VerificationStatus.PENDING)).dot)
        assertEquals(MemberAvatarDot.ERROR, verificationAvatarOf(participant(VerificationStatus.FAILED)).dot)
    }

    @Test
    fun `기권자는 인증 상태와 무관하게 error 점이고 흐리게 그린다`() {
        val avatar = verificationAvatarOf(participant(VerificationStatus.PENDING, forfeited = true))

        assertEquals(MemberAvatarDot.ERROR, avatar.dot)
        assertTrue(avatar.dimmed)
        assertFalse(verificationAvatarOf(participant(VerificationStatus.PENDING)).dimmed)
    }
}
