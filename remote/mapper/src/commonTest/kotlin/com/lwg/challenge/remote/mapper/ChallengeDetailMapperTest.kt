package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.VerificationStatus
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.challenge.SignatureSlotState
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.domain.model.signature.SignaturePoint
import com.lwg.challenge.domain.model.signature.SignatureStroke
import com.lwg.challenge.remote.model.challenge.BetTypeDto
import com.lwg.challenge.remote.model.challenge.ChallengeDetailData
import com.lwg.challenge.remote.model.challenge.ChallengeDetailResponse
import com.lwg.challenge.remote.model.challenge.ChallengeOutcomeDto
import com.lwg.challenge.remote.model.challenge.ContractDto
import com.lwg.challenge.remote.model.challenge.ParticipantDto
import com.lwg.challenge.remote.model.challenge.ParticipantResponseDto
import com.lwg.challenge.remote.model.verification.VerificationResultDto
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ChallengeDetailMapperTest {

    private val mySignature = Signature(
        listOf(SignatureStroke(listOf(SignaturePoint(123, 456), SignaturePoint(130, 460)))),
    )

    private val friendSignature = Signature(
        listOf(SignatureStroke(listOf(SignaturePoint(700, 200), SignaturePoint(705, 210)))),
    )

    private val me = ParticipantDto(
        userId = 1L,
        nickname = "이우건",
        profileImageUrl = null,
        isMe = true,
        isChallenger = true,
        response = ParticipantResponseDto.SIGNED,
        mission = "운동 1시간",
        signature = SignatureCodec.encode(mySignature),
        signedAt = LocalDateTime(2026, 8, 3, 11, 20, 0),
    )

    private val signedFriend = ParticipantDto(
        userId = 42L,
        nickname = "민수",
        profileImageUrl = "https://example.com/profile.jpg",
        isMe = false,
        isChallenger = false,
        response = ParticipantResponseDto.SIGNED,
        mission = "책 30페이지",
        signature = SignatureCodec.encode(friendSignature),
        signedAt = LocalDateTime(2026, 8, 3, 12, 5, 0),
    )

    private val waitingFriend = ParticipantDto(
        userId = 43L,
        nickname = "지연",
        isMe = false,
        isChallenger = false,
        response = ParticipantResponseDto.WAITING,
    )

    private val rejectedFriend = ParticipantDto(
        userId = 44L,
        nickname = "소영",
        isMe = false,
        isChallenger = false,
        response = ParticipantResponseDto.REJECTED,
    )

    private val data = ChallengeDetailData(
        challengeId = 7L,
        status = "PENDING",
        challengeDate = LocalDate(2026, 8, 3),
        deadline = LocalDateTime(2026, 8, 4, 0, 0, 0),
        betType = BetTypeDto.TEXT,
        betContent = "커피 사기",
        ruleSentence = "거절하거나 시작 전까지 응답하지 않은 사람은 빠지고, 남은 사람끼리 맹세를 지킨다.",
        canStartNow = true,
        participants = listOf(me, signedFriend, waitingFriend, rejectedFriend),
        contract = ContractDto(content = "영혼의 맹세", isFinalized = false),
    )

    private fun response(data: ChallengeDetailData = this.data) = ChallengeDetailResponse(data)

    private fun map(data: ChallengeDetailData = this.data) = assertNotNull(response(data).toChallengeDetail(TEST_BASE_URL))

    @Test
    fun `상위 필드가 그대로 매핑된다`() {
        val detail = map()

        assertEquals(7L, detail.challengeId)
        assertEquals("PENDING", detail.status)
        assertEquals(LocalDate(2026, 8, 3), detail.challengeDate)
        assertEquals(LocalDateTime(2026, 8, 4, 0, 0, 0), detail.deadline)
        assertEquals(Bet.Text("커피 사기"), detail.bet)
        assertEquals(true, detail.canStartNow)
        assertEquals("영혼의 맹세", assertNotNull(detail.contract).content)
        assertEquals(false, assertNotNull(detail.contract).isFinalized)
    }

    @Test
    fun `참가자는 서버가 준 순서를 그대로 유지한다`() {
        val reordered = data.copy(participants = listOf(me, rejectedFriend, signedFriend, waitingFriend))

        assertEquals(listOf(1L, 44L, 42L, 43L), map(reordered).participants.map { it.userId })
    }

    @Test
    fun `참가자 필드가 그대로 매핑되고 me 는 isMe 인 사람이다`() {
        val detail = map()
        val friend = detail.participants[1]

        assertEquals(1L, detail.me.userId)
        assertEquals(true, detail.me.isChallenger)
        assertEquals("운동 1시간", detail.me.mission)
        assertEquals("민수", friend.nickname)
        assertEquals("https://example.com/profile.jpg", friend.profileImageUrl)
        assertEquals(false, friend.isMe)
        assertEquals(false, friend.isChallenger)
        assertEquals("책 30페이지", friend.mission)
        assertEquals(false, friend.forfeited)
    }

    @Test
    fun `response 3종이 각각 대응 ParticipantResponse 로 매핑된다`() {
        assertEquals(
            listOf(
                ParticipantResponse.SIGNED,
                ParticipantResponse.SIGNED,
                ParticipantResponse.WAITING,
                ParticipantResponse.REJECTED,
            ),
            map().participants.map { it.response },
        )
    }

    @Test
    fun `outcome 4종이 각각 대응 ChallengeOutcome 으로 매핑된다`() {
        val expected = mapOf(
            ChallengeOutcomeDto.WIN to ChallengeOutcome.WIN,
            ChallengeOutcomeDto.LOSE to ChallengeOutcome.LOSE,
            ChallengeOutcomeDto.DRAW to ChallengeOutcome.DRAW,
            ChallengeOutcomeDto.BOTH_LOSE to ChallengeOutcome.BOTH_LOSE,
        )

        expected.forEach { (dto, outcome) ->
            val detail = map(data.copy(status = "COMPLETED", participants = listOf(me.copy(outcome = dto), signedFriend)))

            assertEquals(outcome, detail.me.outcome)
        }
    }

    @Test
    fun `outcome 이 null 이면 도메인도 null 이다`() {
        assertNull(map().me.outcome)
    }

    @Test
    fun `기권자는 forfeited 와 서버 outcome 이 그대로 간다`() {
        val forfeitedFriend = signedFriend.copy(forfeited = true, outcome = ChallengeOutcomeDto.LOSE)
        val detail = map(data.copy(status = "IN_PROGRESS", participants = listOf(me, forfeitedFriend)))

        assertEquals(true, detail.participants[1].forfeited)
        assertEquals(ChallengeOutcome.LOSE, detail.participants[1].outcome)
        assertNull(detail.me.outcome)
    }

    @Test
    fun `서명자 슬롯은 SIGNED 이고 서명이 원본으로 복원된다`() {
        val detail = map()

        assertEquals(SignatureSlotState.SIGNED, detail.me.signatureState)
        assertEquals(SignatureSlotState.SIGNED, detail.participants[1].signatureState)
        assertEquals(mySignature, detail.me.signature)
        assertEquals(friendSignature, detail.participants[1].signature)
        assertEquals(LocalDateTime(2026, 8, 3, 12, 5, 0), detail.participants[1].signedAt)
    }

    @Test
    fun `대기자와 거절자 슬롯은 NOT_SIGNED 다`() {
        val detail = map()

        assertEquals(SignatureSlotState.NOT_SIGNED, detail.participants[2].signatureState)
        assertEquals(SignatureSlotState.NOT_SIGNED, detail.participants[3].signatureState)
        assertNull(detail.participants[2].mission)
    }

    @Test
    fun `서명 문자열이 깨진 참가자만 UNREADABLE 이고 signedAt 은 보존된다`() {
        val broken = signedFriend.copy(signature = "not-a-signature")
        val detail = map(data.copy(participants = listOf(me, broken)))
        val friend = detail.participants[1]

        assertEquals(SignatureSlotState.UNREADABLE, friend.signatureState)
        assertNull(friend.signature)
        assertEquals(LocalDateTime(2026, 8, 3, 12, 5, 0), friend.signedAt)
        assertEquals(SignatureSlotState.SIGNED, detail.me.signatureState)
    }

    @Test
    fun `서명 문자열이 빈 문자열 - 깨진 경우와 같은 UNREADABLE 경로`() {
        val detail = map(data.copy(participants = listOf(me, signedFriend.copy(signature = ""))))

        assertEquals(SignatureSlotState.UNREADABLE, detail.participants[1].signatureState)
        assertEquals(LocalDateTime(2026, 8, 3, 12, 5, 0), detail.participants[1].signedAt)
    }

    @Test
    fun `settlementSentence 가 있으면 그대로 오고 없으면 null 이다`() {
        val sentence = "판돈은 이기거나 비긴 사람이 나눠 갖고, 그런 사람이 없으면 사라진다. 기권하면 건 포인트를 돌려받지 못한다."

        assertEquals(sentence, map(data.copy(settlementSentence = sentence)).settlementSentence)
        assertNull(map().settlementSentence)
    }

    @Test
    fun `ruleSentence 가 있으면 그대로 오고 없으면 null 이다`() {
        assertEquals(
            "거절하거나 시작 전까지 응답하지 않은 사람은 빠지고, 남은 사람끼리 맹세를 지킨다.",
            map().ruleSentence,
        )
        assertNull(map(data.copy(ruleSentence = null)).ruleSentence)
    }

    @Test
    fun `verification 이 있으면 photoUrl 이 절대 URL 로 조인되고 없으면 null 이다`() {
        val verified = signedFriend.copy(
            verification = VerificationResultDto(
                status = "VERIFIED",
                photoUrl = "/api/v1/challenges/7/photos/42",
                verifiedAt = LocalDateTime(2026, 8, 3, 15, 32, 10),
            ),
        )
        val detail = map(data.copy(status = "IN_PROGRESS", participants = listOf(me, verified)))
        val verification = assertNotNull(detail.participants[1].verification)

        assertEquals(VerificationStatus.VERIFIED, verification.status)
        assertEquals("https://api.woo-challenge.shop/api/v1/challenges/7/photos/42", verification.photoUrl)
        assertEquals(LocalDateTime(2026, 8, 3, 15, 32, 10), verification.verifiedAt)
        assertNull(detail.me.verification)
    }

    @Test
    fun `deadline 이 null - 전체가 null`() {
        assertNull(response(data.copy(deadline = null)).toChallengeDetail(TEST_BASE_URL))
    }

    @Test
    fun `isMe 인 참가자가 없으면 전체가 null`() {
        val participants = listOf(me.copy(isMe = false), signedFriend)
        assertNull(response(data.copy(participants = participants)).toChallengeDetail(TEST_BASE_URL))
    }

    @Test
    fun `isMe 인 참가자가 둘이면 전체가 null`() {
        val participants = listOf(me, signedFriend.copy(isMe = true))
        assertNull(response(data.copy(participants = participants)).toChallengeDetail(TEST_BASE_URL))
    }

    @Test
    fun `신청자가 없으면 전체가 null`() {
        val participants = listOf(me.copy(isChallenger = false), signedFriend)
        assertNull(response(data.copy(participants = participants)).toChallengeDetail(TEST_BASE_URL))
    }

    @Test
    fun `나 말고 참가자가 없으면 전체가 null`() {
        assertNull(response(data.copy(participants = listOf(me))).toChallengeDetail(TEST_BASE_URL))
    }

    @Test
    fun `신청자가 남이어도 역할이 맞으면 매핑된다`() {
        val participants = listOf(me.copy(isChallenger = false), signedFriend.copy(isChallenger = true))
        assertEquals(42L, map(data.copy(participants = participants)).participants.single { it.isChallenger }.userId)
    }

    @Test
    fun `challengeDate 만 null - 매핑 성공하고 challengeDate 는 null`() {
        val detail = map(data.copy(challengeDate = null))

        assertNull(detail.challengeDate)
        assertEquals(LocalDateTime(2026, 8, 4, 0, 0, 0), detail.deadline)
    }

    @Test
    fun `contract 가 null 이면 도메인도 null 이다`() {
        assertNull(map(data.copy(contract = null)).contract)
    }

    @Test
    fun `포인트 내기 - 내기와 판돈과 참가자별 지급액이 그대로 간다`() {
        val data = data.copy(
            betType = BetTypeDto.POINT,
            betContent = null,
            betPoint = 10_000,
            pot = 20_000,
            participants = listOf(me.copy(payout = 20_000), signedFriend.copy(payout = 0), waitingFriend),
        )

        val detail = map(data)

        assertEquals(Bet.Point(10_000), detail.bet)
        assertEquals(20_000L, detail.pot)
        assertEquals(listOf(20_000L, 0L, null), detail.participants.map { it.payout })
    }

    @Test
    fun `텍스트 내기 - 판돈과 지급액이 null 이다`() {
        val detail = map()

        assertNull(detail.pot)
        assertEquals(listOf(null, null, null, null), detail.participants.map { it.payout })
    }

    @Test
    fun `내기 필드 조합이 어긋나면 전체가 null`() {
        assertNull(response(data.copy(betType = BetTypeDto.POINT)).toChallengeDetail(TEST_BASE_URL))
    }
}
