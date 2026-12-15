package com.lwg.challenge.domain.model.ledger

import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.domain.model.friend.UserBrief
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/**
 * 친구 1명과의 장부 한 쪽.
 *
 * @property balance 내 관점. 양수 = 받을 돈, 음수 = 줄 돈. 장부가 비어 있으면 0
 * @property sentAmount 줄 쪽이 "보냈어요" 한 미확정 금액. 없으면 null
 * @property sentAt "보냈어요" 시각 (KST). 없거나 포맷이 어긋나면 null
 * @property confirmAmount "받았어요" 로 확정될 금액. 받을 돈이 없으면 null
 * @property remainingAfterConfirm 확정 뒤 장부에 남는 금액 (0 이상). [confirmAmount] 가 null 이면 null
 * @property pointsAfterConfirm 확정 뒤 내 포인트 잔액. 음수일 수 있다. 받을 쪽이 아니면 null
 * @property entries `ledgerEntryId DESC`. 서버가 준 순서를 재정렬하지 않는다
 * @property nextLedgerEntryId 다음 쪽 요청에 **그대로 되돌려 보낼** 값(다음 쪽 첫 항목의 id). 마지막 항목 id 로 만들면 경계 항목이 중복된다
 * @property isPageEnd 마지막 쪽인가. 더 받을지는 이 값으로만 판단한다
 */
data class FriendLedgerPage(
    val friend: UserBrief,
    val balance: Long,
    val sentAmount: Long?,
    val sentAt: LocalDateTime?,
    val confirmAmount: Long?,
    val remainingAfterConfirm: Long?,
    val entries: List<LedgerEntry>,
    val nextLedgerEntryId: Long?,
    val isPageEnd: Boolean,
    val pointsAfterConfirm: Long? = null,
)

/**
 * 이 친구가 상대방인 내 원장 1행.
 *
 * @property amount 내 관점 ±. 양수 = 받을 돈이 늘었다
 * @property createdAt 원장 기록 시각 (KST)
 * @property challenge [LedgerEntryType.CHALLENGE] 일 때만 non-null
 */
data class LedgerEntry(
    val ledgerEntryId: Long,
    val type: LedgerEntryType,
    val amount: Long,
    val createdAt: LocalDateTime,
    val challenge: LedgerChallenge?,
)

/**
 * 장부 행이 가리키는 판.
 *
 * @property title 내 미션 그대로. 서버가 자르지 않는다
 * @property challengeDate 챌린지 날짜 (KST). 포맷이 어긋나면 null
 * @property betPoint 그 판의 1인당 금액
 * @property myOutcome 그 판에서 내 결과
 */
data class LedgerChallenge(
    val challengeId: Long,
    val title: String,
    val challengeDate: LocalDate?,
    val betPoint: Long,
    val myOutcome: ChallengeOutcome,
)

/**
 * 장부 행 종류.
 *
 * | 값 | 뜻 |
 * |---|---|
 * | [CHALLENGE] | 판 결과로 오간 돈 |
 * | [SETTLE] | "받았어요" 로 확정된 정산 |
 * | [FORFEIT] | 탈퇴로 포기된 받을 돈 |
 * | [UNKNOWN] | 앱이 모르는 값 — 행은 버리지 않는다 |
 */
enum class LedgerEntryType {
    CHALLENGE,
    SETTLE,
    FORFEIT,
    UNKNOWN,
    ;

    companion object {
        fun fromCode(code: String): LedgerEntryType =
            entries.find { it != UNKNOWN && it.name == code } ?: UNKNOWN
    }
}
