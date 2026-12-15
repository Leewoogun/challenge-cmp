package com.lwg.challenge.domain.model.challenge

import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.domain.model.verification.VerificationResult
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/**
 * 챌린지 상세 + 계약서 1건.
 *
 * @property status 챌린지 진행 상태 문자열. 계약 완결 여부는 이 값이 아니라 [Contract.isFinalized] 가 정한다
 * @property challengeDate 챌린지 기준 날짜 (KST). 포맷이 어긋나면 null
 * @property deadline 마감 시각 (KST)
 * @property ruleSentence 계약서 본문에 실린 거절 규칙 문장. 본문에 문장이 없으면 null — non-null 일 때만 "거절 시" 행을 그린다
 * @property pot 지금 판돈(`SIGNED` 수 × 1인당 포인트). 텍스트 내기면 null
 * @property settlementSentence 계약서 본문에 실린 정산 규칙 문장. 포인트 내기면 non-null — non-null 일 때만 "정산" 행을 그린다
 * @property canStartNow "지금 시작" 가능 여부. 서버가 판정한다
 * @property participants 나 → 신청자 → 초대 순. 거절자 포함 전원이며 서버 순서를 보존한다
 * @property contract soul-oath 도입 이전에 만들어진 챌린지는 계약서가 없어 null 이다
 * @property myTransfers 이 판에서 나와 돈이 오간 사람, 문서 순서(신청자 → 초대 순). 포인트 판 종료 후에만 차고 그 외는 빈 목록
 */
data class ChallengeDetail(
    val challengeId: Long,
    val status: String,
    val challengeDate: LocalDate?,
    val deadline: LocalDateTime,
    val bet: Bet,
    val pot: Long?,
    val ruleSentence: String?,
    val settlementSentence: String?,
    val canStartNow: Boolean,
    val participants: List<ChallengeParticipant>,
    val contract: Contract?,
    val myTransfers: List<PointTransfer> = emptyList(),
) {
    val me: ChallengeParticipant get() = participants.first { it.isMe }
}

/**
 * 한 판에서 나와 상대 1명 사이에 오간 돈.
 *
 * @property amount 내 관점 ±. 양수 = 내가 받은 돈, 음수 = 내가 준 돈
 */
data class PointTransfer(
    val user: UserBrief,
    val amount: Long,
)

/**
 * 상세의 참가자 1명.
 *
 * 서명 문자열 디코드는 매퍼가 하며, 실패해도 `signedAt` 은 지우지 않는다.
 * 그래야 [SignatureSlotState.UNREADABLE] 과 [SignatureSlotState.NOT_SIGNED] 을 구분할 수 있다.
 *
 * @property profileImageUrl 카카오 프로필 미설정 시 null
 * @property mission 이 사람이 스스로에게 건 미션. `SIGNED` 가 아니면 null
 * @property outcome 서버 판정값. 판정 전 null, 진행 중 그룹의 기권자는 즉시 `LOSE`
 * @property verification 인증 행이 있는 참가자(시작된 챌린지의 `SIGNED`)만 non-null
 * @property payout 받은 포인트. 정산된 판의 `SIGNED` 는 전원 non-null(0 포함), 그 밖(텍스트·정산 전·미서명)은 null
 */
data class ChallengeParticipant(
    val userId: Long,
    val nickname: String,
    val profileImageUrl: String?,
    val isMe: Boolean,
    val isChallenger: Boolean,
    val response: ParticipantResponse,
    val mission: String?,
    val signature: Signature?,
    val signedAt: LocalDateTime?,
    val forfeited: Boolean,
    val outcome: ChallengeOutcome?,
    val verification: VerificationResult?,
    val payout: Long?,
) {

    val signatureState: SignatureSlotState
        get() = when {
            signedAt == null -> SignatureSlotState.NOT_SIGNED
            signature != null -> SignatureSlotState.SIGNED
            else -> SignatureSlotState.UNREADABLE
        }
}

/**
 * 영혼의 맹세 계약서.
 *
 * @property isFinalized 챌린지가 시작돼 계약이 완결됐는지. 서버가 판정한다
 */
data class Contract(
    val content: String,
    val isFinalized: Boolean,
)

/**
 * 서명 슬롯 1칸의 표시 상태.
 *
 * [UNREADABLE] 을 [NOT_SIGNED] 과 합치지 않는 이유: 서명은 했는데 디코드만 실패한 경우를
 * '서명 대기 중'으로 그리면 사용자에게 거짓을 보여주게 된다. 파싱 실패는 숨기지 않는다.
 */
enum class SignatureSlotState {

    /** 아직 서명하지 않았다 (`signedAt == null`). */
    NOT_SIGNED,

    /** 서명했고 정상적으로 읽었다. */
    SIGNED,

    /** 서명 시각은 있는데 서명 데이터를 읽지 못했다. */
    UNREADABLE,
}
