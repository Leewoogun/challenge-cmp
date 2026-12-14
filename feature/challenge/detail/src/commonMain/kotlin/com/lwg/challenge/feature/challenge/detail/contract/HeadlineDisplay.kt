package com.lwg.challenge.feature.challenge.detail.contract

import androidx.compose.runtime.Immutable
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.ui.components.RESULT_ALL_LOSE_TEXT
import com.lwg.challenge.ui.components.RESULT_BOTH_LOSE_TEXT
import com.lwg.challenge.ui.components.RESULT_DRAW_TEXT
import com.lwg.challenge.ui.components.RESULT_LOSE_TEXT
import com.lwg.challenge.ui.components.RESULT_WIN_TEXT
import com.lwg.challenge.utils.datetime.toRelativeKoreanString
import kotlinx.datetime.LocalDateTime

internal const val DEADLINE_REMAINING_PREFIX = "남은 시간: "

internal const val DEADLINE_AWAITING_JUDGEMENT_TEXT = "판정 대기 중"

enum class HeadlineTone {

    /** 마감 전. 아직 손쓸 수 있어 행동을 촉구한다. */
    URGENT,

    /** 아직 결과가 없는 중립 — 마감 후 판정 전. 기다리는 중이라 시계를 든다. */
    NEUTRAL,

    /** 내가 이겼다. */
    WIN,

    /** 내가 졌거나 모두 졌다. */
    LOSE,

    /** 무승부. */
    DRAW,
}

/**
 * @property isDeadlinePassed 헤드라인 문구와 같은 시각으로 잰 값이라 "판정 대기 중" 과 버튼 노출이 어긋나지 않는다.
 * @property remainingText 마감 전에만 non-null. 결과가 먼저 나온 그룹 기권자도 진행 중 히어로엔 남은 시간을 보여 준다.
 */
@Immutable
data class HeadlineDisplay(
    val text: String,
    val tone: HeadlineTone,
    val isDeadlinePassed: Boolean = false,
    val remainingText: String? = null,
)

internal fun headlineDisplay(
    result: ChallengeOutcome?,
    deadline: LocalDateTime,
    now: LocalDateTime,
    isGroupLayout: Boolean,
): HeadlineDisplay {
    // 서버 인증 거부 경계(`!now.isBefore(deadline)`)와 같은 비교 — 마감 시각 정각부터 지난 것으로 본다
    val isDeadlinePassed = deadline <= now
    val remainingText = if (isDeadlinePassed) null else deadline.toRelativeKoreanString(now)
    return when {
        result != null -> result.toHeadline(isGroupLayout)
            .copy(isDeadlinePassed = isDeadlinePassed, remainingText = remainingText)

        remainingText == null -> HeadlineDisplay(
            text = DEADLINE_AWAITING_JUDGEMENT_TEXT,
            tone = HeadlineTone.NEUTRAL,
            isDeadlinePassed = true,
        )

        else -> HeadlineDisplay(
            text = DEADLINE_REMAINING_PREFIX + remainingText,
            tone = HeadlineTone.URGENT,
            remainingText = remainingText,
        )
    }
}

private fun ChallengeOutcome.toHeadline(isGroupLayout: Boolean): HeadlineDisplay = when (this) {
    ChallengeOutcome.WIN -> HeadlineDisplay(RESULT_WIN_TEXT, HeadlineTone.WIN)
    ChallengeOutcome.LOSE -> HeadlineDisplay(RESULT_LOSE_TEXT, HeadlineTone.LOSE)
    ChallengeOutcome.DRAW -> HeadlineDisplay(RESULT_DRAW_TEXT, HeadlineTone.DRAW)
    ChallengeOutcome.BOTH_LOSE -> HeadlineDisplay(
        text = if (isGroupLayout) RESULT_ALL_LOSE_TEXT else RESULT_BOTH_LOSE_TEXT,
        tone = HeadlineTone.LOSE,
    )
}
