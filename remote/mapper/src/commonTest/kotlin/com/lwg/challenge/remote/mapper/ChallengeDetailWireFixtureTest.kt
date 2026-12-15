package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.VerificationStatus
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.challenge.PointTransfer
import com.lwg.challenge.domain.model.challenge.SignatureSlotState
import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.remote.model.challenge.ChallengeDetailResponse
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * `GET /api/v1/challenges/{id}` 원문 JSON 에서 도메인까지 한 번에 통과시킨다.
 *
 * [pendingGroupWire] 는 group-challenge api-contract §2 예시 그대로다. 나머지는 같은 shape 으로 합성했다.
 */
class ChallengeDetailWireFixtureTest {

    // KtorfitModule.provideJson() 과 같은 옵션. 실제 응답 파싱과 조건이 어긋나면
    // 이 테스트가 통과해도 런타임 파싱을 보장하지 못한다.
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        prettyPrint = true
    }

    private val pendingGroupWire = """
        {
          "error": false, "code": 200, "message": "",
          "data": {
            "challengeId": 24,
            "status": "PENDING",
            "challengeDate": "2026-11-20",
            "deadline": "2026-11-21 00:00:00",
            "betType": "TEXT", "betContent": "치킨 사기",
            "ruleSentence": "거절하거나 시작 전까지 응답하지 않은 사람은 빠지고, 남은 사람끼리 맹세를 지킨다.",
            "canStartNow": true,
            "participants": [
              {
                "userId": 1, "nickname": "나", "profileImageUrl": null,
                "isMe": true, "isChallenger": true, "response": "SIGNED",
                "mission": "운동 1시간",
                "signature": "{\"v\":1,\"g\":1000,\"s\":[[1,2,3,4]]}",
                "signedAt": "2026-11-18 10:00:00",
                "forfeited": false, "outcome": null, "verification": null
              },
              {
                "userId": 42, "nickname": "민수", "profileImageUrl": "https://cdn/u/42.jpg",
                "isMe": false, "isChallenger": false, "response": "SIGNED",
                "mission": "책 30쪽", "signature": "{\"v\":1,\"g\":1000,\"s\":[[5,6,7,8]]}",
                "signedAt": "2026-11-18 11:00:00",
                "forfeited": false, "outcome": null, "verification": null
              },
              {
                "userId": 43, "nickname": "지연", "profileImageUrl": null,
                "isMe": false, "isChallenger": false, "response": "WAITING",
                "mission": null, "signature": null, "signedAt": null,
                "forfeited": false, "outcome": null, "verification": null
              },
              {
                "userId": 44, "nickname": "소영", "profileImageUrl": null,
                "isMe": false, "isChallenger": false, "response": "REJECTED",
                "mission": null, "signature": null, "signedAt": null,
                "forfeited": false, "outcome": null, "verification": null
              }
            ],
            "contract": { "content": "영혼의 맹세\n\n...", "isFinalized": false }
          }
        }
    """.trimIndent()

    // 1:1 판정 후 — 2명이라 ruleSentence 는 null, 인증이 참가자별로 실린다.
    private val completedPairWire = """
        {
          "error": false, "code": 200, "message": "",
          "data": {
            "challengeId": 31,
            "status": "COMPLETED",
            "challengeDate": "2026-11-20",
            "deadline": "2026-11-21 00:00:00",
            "betType": "TEXT", "betContent": "커피",
            "ruleSentence": null,
            "canStartNow": false,
            "participants": [
              {
                "userId": 1, "nickname": "나", "profileImageUrl": null,
                "isMe": true, "isChallenger": false, "response": "SIGNED",
                "mission": "운동 1시간",
                "signature": "{\"v\":1,\"g\":1000,\"s\":[[1,2,3,4]]}",
                "signedAt": "2026-11-18 10:00:00",
                "forfeited": false, "outcome": "LOSE",
                "verification": {
                  "status": "FAILED", "photoUrl": null, "verifiedAt": null,
                  "photoDeleted": false, "aiReason": null
                }
              },
              {
                "userId": 42, "nickname": "민수", "profileImageUrl": null,
                "isMe": false, "isChallenger": true, "response": "SIGNED",
                "mission": "책 30쪽",
                "signature": "{\"v\":1,\"g\":1000,\"s\":[[5,6,7,8]]}",
                "signedAt": "2026-11-18 09:00:00",
                "forfeited": false, "outcome": "WIN",
                "verification": {
                  "status": "VERIFIED",
                  "photoUrl": "/api/v1/challenges/24/photos/42",
                  "verifiedAt": "2026-11-20 15:32:10",
                  "photoDeleted": false,
                  "aiReason": null
                }
              }
            ],
            "contract": null
          }
        }
    """.trimIndent()

    private fun parse(raw: String): ChallengeDetailResponse = json.decodeFromString(raw)

    private fun detailOf(raw: String) = assertNotNull(parse(raw).toChallengeDetail(TEST_BASE_URL))

    @Test
    fun `계약 예시 원문이 역직렬화되고 상위 필드가 매핑된다`() {
        val response = parse(pendingGroupWire)
        assertEquals(200, response.code)
        assertFalse(response.error)

        val detail = detailOf(pendingGroupWire)
        assertEquals(24L, detail.challengeId)
        assertEquals("PENDING", detail.status)
        assertEquals(Bet.Text("치킨 사기"), detail.bet)
        assertEquals(LocalDate(2026, 11, 20), detail.challengeDate)
        assertEquals(LocalDateTime(2026, 11, 21, 0, 0, 0), detail.deadline)
        assertTrue(detail.canStartNow)
        assertEquals(
            "거절하거나 시작 전까지 응답하지 않은 사람은 빠지고, 남은 사람끼리 맹세를 지킨다.",
            detail.ruleSentence,
        )
        assertFalse(assertNotNull(detail.contract).isFinalized)
    }

    @Test
    fun `참가자는 원문 순서 그대로이고 거절자도 포함된다`() {
        val detail = detailOf(pendingGroupWire)

        assertEquals(listOf(1L, 42L, 43L, 44L), detail.participants.map { it.userId })
        assertEquals(
            listOf(
                ParticipantResponse.SIGNED,
                ParticipantResponse.SIGNED,
                ParticipantResponse.WAITING,
                ParticipantResponse.REJECTED,
            ),
            detail.participants.map { it.response },
        )
        assertEquals(1L, detail.me.userId)
        assertTrue(detail.me.isChallenger)
        assertEquals("https://cdn/u/42.jpg", detail.participants[1].profileImageUrl)
    }

    @Test
    fun `서명자는 SIGNED 이고 대기자와 거절자는 NOT_SIGNED 다`() {
        val detail = detailOf(pendingGroupWire)

        assertEquals(
            listOf(
                SignatureSlotState.SIGNED,
                SignatureSlotState.SIGNED,
                SignatureSlotState.NOT_SIGNED,
                SignatureSlotState.NOT_SIGNED,
            ),
            detail.participants.map { it.signatureState },
        )
        assertEquals(LocalDateTime(2026, 11, 18, 11, 0, 0), detail.participants[1].signedAt)
        assertNull(detail.participants[2].mission)
    }

    @Test
    fun `바이트 왕복 - 서버가 돌려준 서명 문자열과 코덱이 만든 문자열이 같다`() {
        val response = parse(pendingGroupWire)
        val detail = assertNotNull(response.toChallengeDetail(TEST_BASE_URL))

        // 다르면 앱이 다시 저장하는 순간 서버 데이터의 표현이 바뀐다.
        response.data.participants.zip(detail.participants).take(2).forEach { (wire, domain) ->
            assertEquals(assertNotNull(wire.signature), SignatureCodec.encode(assertNotNull(domain.signature)))
        }
    }

    @Test
    fun `서명 문자열이 깨진 원문은 그 참가자만 UNREADABLE 이고 signedAt 은 남는다`() {
        val broken = pendingGroupWire.replace("""{\"v\":1,\"g\":1000,\"s\":[[5,6,7,8]]}""", "broken")
        val friend = detailOf(broken).participants[1]

        assertEquals(SignatureSlotState.UNREADABLE, friend.signatureState)
        assertNull(friend.signature)
        assertEquals(LocalDateTime(2026, 11, 18, 11, 0, 0), friend.signedAt)
    }

    @Test
    fun `판정 후 원문의 outcome 과 verification 이 참가자별로 매핑된다`() {
        val detail = detailOf(completedPairWire)
        val friend = detail.participants[1]
        val verification = assertNotNull(friend.verification)

        assertEquals(ChallengeOutcome.LOSE, detail.me.outcome)
        assertEquals(ChallengeOutcome.WIN, friend.outcome)
        assertTrue(friend.isChallenger)
        assertEquals(VerificationStatus.VERIFIED, verification.status)
        assertEquals("https://api.woo-challenge.shop/api/v1/challenges/24/photos/42", verification.photoUrl)
        assertEquals(LocalDateTime(2026, 11, 20, 15, 32, 10), verification.verifiedAt)
        assertEquals(VerificationStatus.FAILED, assertNotNull(detail.me.verification).status)
        assertNull(assertNotNull(detail.me.verification).photoUrl)
    }

    @Test
    fun `2명 챌린지 원문은 ruleSentence 와 contract 가 null 로 남는다`() {
        val detail = detailOf(completedPairWire)

        assertNull(detail.ruleSentence)
        assertNull(detail.contract)
        assertFalse(detail.canStartNow)
    }

    @Test
    fun `시작 전 원문의 verification 은 명시적 null 키여도 null 로 남는다`() {
        assertTrue(detailOf(pendingGroupWire).participants.all { it.verification == null })
    }

    @Test
    fun `isMe 키가 없으면 빈 값으로 넘어가지 않고 파싱이 실패한다`() {
        val missingIsMe = pendingGroupWire.replace("\"isMe\": true, ", "")

        assertFailsWith<SerializationException> { parse(missingIsMe) }
    }

    @Test
    fun `예전 me 와 opponent shape 이 오면 빈 값으로 넘어가지 않고 파싱이 실패한다`() {
        val legacy = """{"data":{"challengeId":33,"status":"IN_PROGRESS","myResult":null,"forfeitedBy":null,"challengeDate":"2026-10-07","deadline":"2026-10-08 00:00:00","betType":"TEXT","betContent":"커피","me":{"nickname":"이우건","profileImageUrl":null,"mission":"미션입니다"},"opponent":{"userId":14,"nickname":"테스터1","profileImageUrl":null,"mission":"내 미션"},"contract":null},"error":false,"code":200,"message":""}"""

        assertFailsWith<SerializationException> { parse(legacy) }
    }

    @Test
    fun `myTransfers 키가 없는 옛 원문은 빈 목록이다`() {
        assertTrue(detailOf(completedPairWire).myTransfers.isEmpty())
        assertTrue(detailOf(pendingGroupWire).myTransfers.isEmpty())
    }

    @Test
    fun `myTransfers 는 원문 순서와 내 관점 부호 그대로 매핑된다`() {
        val withTransfers = completedPairWire.replace(
            "\"contract\": null",
            """
            "contract": null,
            "myTransfers": [
              { "user": { "userId": 42, "nickname": "민수", "profileImageUrl": "https://cdn/u/42.jpg" }, "amount": 3334 },
              { "user": { "userId": 43, "nickname": "지연", "profileImageUrl": null }, "amount": -3333 }
            ]
            """.trimIndent(),
        )

        val transfers = detailOf(withTransfers).myTransfers

        assertEquals(
            listOf(
                PointTransfer(UserBrief(42L, "민수", "https://cdn/u/42.jpg"), 3_334L),
                PointTransfer(UserBrief(43L, "지연", null), -3_333L),
            ),
            transfers,
        )
    }

    @Test
    fun `myTransfers 가 빈 배열이면 빈 목록이다`() {
        val empty = completedPairWire.replace("\"contract\": null", "\"contract\": null, \"myTransfers\": []")

        assertTrue(detailOf(empty).myTransfers.isEmpty())
    }
}
