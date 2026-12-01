package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.VerificationStatus
import com.lwg.challenge.remote.model.verification.SubmitVerificationResponse
import com.lwg.challenge.remote.model.verification.VerificationResultDto
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * 인증 제출 응답 · 상세 `participants[].verification` 원문 바이트 → DTO → 도메인 통과 검증.
 *
 * [VerificationMappersTest] 는 DTO 를 코드로 조립해 매퍼만 검증한다 — DTO 바인딩 층
 * (JSON 키 이름, 날짜 포맷, null 이 명시적 키로 오는지) 이 통째로 사각지대라 이 테스트가 그 구간을 덮는다.
 *
 * 핵심은 [pendingWire] 다 — 미인증 참가자의 `photoUrl`/`verifiedAt` 이
 * **키는 존재하되 값이 null** 로 온다. DTO 를 non-nullable 로 잡으면 여기서 역직렬화가 터진다
 * (`contract: null` 로 같은 사고가 이미 있었다).
 */
class VerificationWireFixtureTest {

    // KtorfitModule.provideJson() 과 같은 옵션. 실제 응답 파싱과 조건이 어긋나면
    // 이 테스트가 통과해도 런타임 파싱을 보장하지 못한다.
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        prettyPrint = true
    }

    private val submitWire =
        """{"error":false,"code":200,"message":"","data":{"challengeId":7,"status":"VERIFIED","verifiedAt":"2026-08-14 15:32:10"}}"""

    private val submitNullVerifiedAtWire =
        """{"error":false,"code":200,"message":"","data":{"challengeId":7,"status":"VERIFIED","verifiedAt":null}}"""

    private val verifiedWire =
        """{"status":"VERIFIED","photoUrl":"/api/v1/challenges/7/photos/1","verifiedAt":"2026-08-14 15:32:10"}"""

    // 미인증 참가자 — 두 필드가 명시적 null (키는 존재). photoDeleted·aiReason 키는 아예 없다.
    private val pendingWire =
        """{"status":"PENDING","photoUrl":null,"verifiedAt":null}"""

    // 탈퇴자 — VERIFIED 인데 photoUrl 이 null 이고 photoDeleted 만 true 다.
    private val photoDeletedWire =
        """{"status":"VERIFIED","photoUrl":null,"verifiedAt":"2026-08-14 15:41:03","photoDeleted":true}"""

    // AI 반려 — FAILED 인데 photoUrl 이 살아 있다.
    private val aiRejectedWire =
        """{"status":"FAILED","photoUrl":"/api/v1/challenges/7/photos/1","verifiedAt":"2026-09-22 21:14:03","photoDeleted":false,"aiReason":"책상 위 커피잔 사진으로, 미션(주 3회 운동) 수행 증거로 보기 어렵습니다."}"""

    // 판정이 없는 칸 — aiReason 이 **명시적 null 키**로 온다.
    private val aiReasonNullWire =
        """{"status":"PENDING","photoUrl":null,"verifiedAt":null,"photoDeleted":false,"aiReason":null}"""

    private fun decode(raw: String) = json.decodeFromString<VerificationResultDto>(raw)

    @Test
    fun `미인증 원문이 역직렬화된다 - 명시적 null 키가 예외가 아니다`() {
        val result = decode(pendingWire).toVerificationResult(TEST_BASE_URL)

        assertEquals(VerificationStatus.PENDING, result.status)
        assertNull(result.photoUrl)
        assertNull(result.verifiedAt)
    }

    @Test
    fun `인증 원문이 도메인까지 통과하고 photoUrl 이 절대 URL 이 된다`() {
        val result = decode(verifiedWire).toVerificationResult(TEST_BASE_URL)

        assertEquals(VerificationStatus.VERIFIED, result.status)
        assertEquals("https://api.woo-challenge.shop/api/v1/challenges/7/photos/1", result.photoUrl)
        assertEquals(LocalDateTime(2026, 8, 14, 15, 32, 10), result.verifiedAt)
    }

    @Test
    fun `탈퇴자 원문이 도메인까지 통과하고 photoDeleted 만 true 로 남는다`() {
        val result = decode(photoDeletedWire).toVerificationResult(TEST_BASE_URL)

        assertEquals(VerificationStatus.VERIFIED, result.status)
        assertNull(result.photoUrl)
        assertTrue(result.photoDeleted)
    }

    /** 키 누락이 예외가 되면 상세 조회가 통째로 죽는다. false 로 들어와야 URL 유실 감지 분기가 탈퇴 문구에 가려지지 않는다. */
    @Test
    fun `photoDeleted 키가 없는 원문도 역직렬화되고 false 로 채워진다`() {
        assertFalse(decode(pendingWire).toVerificationResult(TEST_BASE_URL).photoDeleted)
    }

    /** 상태만 보고 사진이 없다고 단정하던 전제가 여기서 깨진다. */
    @Test
    fun `AI 판정이 실린 원문이 도메인까지 통과하고 반려 건의 사진이 남는다`() {
        val result = decode(aiRejectedWire).toVerificationResult(TEST_BASE_URL)

        assertEquals(VerificationStatus.FAILED, result.status)
        assertEquals("https://api.woo-challenge.shop/api/v1/challenges/7/photos/1", result.photoUrl)
        assertEquals(LocalDateTime(2026, 9, 22, 21, 14, 3), result.verifiedAt)
        assertTrue(assertNotNull(result.aiReason).startsWith("책상 위 커피잔"))
    }

    @Test
    fun `aiReason 이 명시적 null 키로 와도 역직렬화가 성립한다`() {
        assertNull(decode(aiReasonNullWire).aiReason)
    }

    @Test
    fun `aiReason 키가 없는 원문도 역직렬화되고 null 로 채워진다`() {
        assertNull(decode(pendingWire).toVerificationResult(TEST_BASE_URL).aiReason)
    }

    @Test
    fun `제출 확정 원문이 도메인까지 통과한다`() {
        val result = json.decodeFromString<SubmitVerificationResponse>(submitWire).toSubmitResult()

        assertEquals(7L, result.challengeId)
        assertEquals(VerificationStatus.VERIFIED, result.status)
        assertEquals(LocalDateTime(2026, 8, 14, 15, 32, 10), result.verifiedAt)
    }

    @Test
    fun `제출 확정의 verifiedAt 이 명시적 null 이어도 역직렬화와 매핑이 성립한다`() {
        val result = json.decodeFromString<SubmitVerificationResponse>(submitNullVerifiedAtWire).toSubmitResult()

        assertEquals(VerificationStatus.VERIFIED, result.status)
        assertNull(result.verifiedAt)
    }

    @Test
    fun `verifiedAt 이 ISO 로 오면 그 값만 null 이고 나머지는 살아남는다`() {
        val result = decode(verifiedWire.replace("2026-08-14 15:32:10", "2026-08-14T15:32:10"))
            .toVerificationResult(TEST_BASE_URL)

        assertNull(result.verifiedAt, "T 구분자는 wire 포맷이 아니라 읽지 않는다")
        assertEquals(VerificationStatus.VERIFIED, result.status)
        assertNotNull(result.photoUrl)
    }
}
