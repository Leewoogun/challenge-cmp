package com.lwg.challenge.remote.model.challenge

import com.lwg.challenge.remote.model.BaseResponse
import com.lwg.challenge.remote.model.serializer.WireYearMonthSerializer
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.serialization.Serializable

/**
 * GET /api/v1/challenges/history
 *
 * 한 번에 한 달치만 온다 — 다른 달은 `month` 파라미터를 붙여 다시 요청한다.
 */
@Serializable
data class ChallengeHistoryResponse(
    val data: ChallengeHistoryListData = ChallengeHistoryListData(),
) : BaseResponse()

@Serializable
data class ChallengeHistoryListData(
    /**
     * 가장 오래된 종료 챌린지의 달. **`null` 은 결측이 아니라 "종료한 챌린지가 하나도 없다"** 는 뜻이다 —
     * 이 값 하나가 (a) 이전 달로 이동할 수 있는지와 (b) *"이 달만 비었다"* vs *"기록이 아예 없다"* 를
     * 둘 다 결정한다.
     *
     * 사용자 전역 값이라 요청한 달과 무관하게 매 응답 같은 값이 온다.
     */
    @Serializable(with = WireYearMonthSerializer::class)
    val firstArchivedMonth: YearMonth? = null,
    val histories: List<ChallengeHistoryDto> = emptyList(),
)

@Serializable
data class ChallengeHistoryDto(
    val challengeId: Long = 0L,
    /** "yyyy-MM-dd" (KST) (예: "2026-08-14"). */
    val challengeDate: LocalDate,
    val myMission: String = "",
    /** `SIGNED` 인 나머지 전원. 1:1 은 1명. */
    val others: List<ChallengeHistoryOtherDto>,
    val betType: BetTypeDto,
    /** `TEXT` 면 non-null, `POINT` 면 null. */
    val betContent: String? = null,
    /** `POINT` 면 1인당 금액(1 이상), `TEXT` 면 null. */
    val betPoint: Long? = null,
    /** **이미 내 시점**으로 뒤집혀 온다 — 역할(challenger/opponent) 기준 원본은 이 응답에 없다. */
    val myResult: ChallengeOutcomeDto,
    /** 내가 받은 포인트(0 포함). `TEXT` 면 null. */
    val myPayout: Long? = null,
    /** 이 판에서 내 장부 변화 합(+ = 받을 돈이 생김). `TEXT`·종료 전이면 null, 종료된 포인트 판은 0 포함. */
    val myNetTransfer: Long? = null,
)

@Serializable
data class ChallengeHistoryOtherDto(
    /** 탈퇴한 상대는 `"탈퇴한 사용자"` 로 온다 — non-null 이 유지되므로 앱은 분기하지 않는다. */
    val nickname: String = "",
    val mission: String = "",
)
