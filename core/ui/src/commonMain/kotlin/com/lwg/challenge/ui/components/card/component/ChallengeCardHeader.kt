package com.lwg.challenge.ui.components.card.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.ui.components.ChallengeOutcomePill
import com.lwg.challenge.ui.components.RESULT_ALL_LOSE_TEXT
import com.lwg.challenge.ui.components.card.ChallengeCardScope
import kotlinx.datetime.number

/**
 * 카드 첫 줄. 🔥 vs 닉네임 날짜 + 오른쪽에 결과 또는 남은 시간.
 *
 * @param dateText 닉네임 뒤에 붙인다 — pill 옆에 두면 표처럼 읽혀 서술로 읽히지 않는다.
 * @param moreOthersText 3명 이상일 때 닉네임 뒤의 `외 n명`. 닉네임만 줄어들고 이 값은 밀리지 않는다.
 * @param outcomeLabel 결과 pill 의 기본 라벨을 바꿀 때만 준다 (3명 이상 `전원 패배`).
 */
@Composable
fun ChallengeCardHeader(
    opponentNickname: String,
    outcome: ChallengeOutcome?,
    modifier: Modifier = Modifier,
    dateText: String? = null,
    deadlineTimeText: String? = null,
    moreOthersText: String? = null,
    outcomeLabel: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FireIcon()
            // 닉네임만 줄인다. 날짜와 결과는 카드의 핵심 정보라 밀려나면 안 된다.
            CaptionText(
                text = "vs $opponentNickname",
                modifier = Modifier.weight(1f, fill = false),
            )
            if (moreOthersText != null) {
                CaptionText(text = moreOthersText)
            }
            if (dateText != null) {
                // 구분 점 대신 간격으로 가른다 — Row 간격 6 + 2 = 8
                CaptionText(text = dateText, modifier = Modifier.padding(start = 2.dp))
            }
        }

        HeaderTrailing(
            outcome = outcome,
            deadlineTimeText = deadlineTimeText,
            isDeadlineUrgent = false,
            outcomeLabel = outcomeLabel,
        )
    }
}

/**
 * 상대가 한 사람뿐인 목록(친구 전적)의 첫 줄. `vs 닉네임` 대신 카드끼리 갈리는 값([leadingText])만 둔다.
 *
 * @param isDeadlineUrgent true 면 남은 시간을 `warning` 대신 `error` 로 그린다.
 * @param chipText [leadingText] 뒤의 작은 칩 (3명 이상 판의 `n명 챌린지`).
 */
@Composable
fun ChallengeCardHeader(
    leadingText: String,
    outcome: ChallengeOutcome?,
    modifier: Modifier = Modifier,
    deadlineTimeText: String? = null,
    isDeadlineUrgent: Boolean = false,
    chipText: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FireIcon()
            CaptionText(text = leadingText)
            if (chipText != null) {
                HeaderChip(text = chipText)
            }
        }

        HeaderTrailing(outcome = outcome, deadlineTimeText = deadlineTimeText, isDeadlineUrgent = isDeadlineUrgent)
    }
}

@Composable
internal fun ChallengeCardScope.ChallengeCardHeader(
    deadlineTimeText: String?,
    modifier: Modifier = Modifier,
) {
    ChallengeCardHeader(
        opponentNickname = cardInfo.firstOther.nickname,
        outcome = cardInfo.outcome,
        modifier = modifier,
        // 보관함 바가 연·월을 이미 말하지만 카드만 떼어 봐도 읽히도록 월을 반복한다.
        dateText = cardInfo.challengeDate?.let { "${it.month.number}월 ${it.day}일" },
        deadlineTimeText = deadlineTimeText,
        moreOthersText = cardInfo.moreOthersText,
        outcomeLabel = groupOutcomeLabelOf(outcome = cardInfo.outcome, isGroup = cardInfo.isGroup),
    )
}

/** wire 의 `BOTH_LOSE` 는 인원과 무관하게 같다. 3명 이상에서만 `전원 패배` 로 말한다. */
internal fun groupOutcomeLabelOf(outcome: ChallengeOutcome?, isGroup: Boolean): String? =
    if (isGroup && outcome == ChallengeOutcome.BOTH_LOSE) RESULT_ALL_LOSE_TEXT else null

@Composable
private fun HeaderTrailing(
    outcome: ChallengeOutcome?,
    deadlineTimeText: String?,
    isDeadlineUrgent: Boolean,
    outcomeLabel: String? = null,
) {
    if (outcome != null) {
        ChallengeOutcomePill(outcome = outcome, label = outcomeLabel)
    } else if (deadlineTimeText != null) {
        DeadlineTimeText(text = deadlineTimeText, isUrgent = isDeadlineUrgent)
    }
}

@Composable
private fun FireIcon() {
    Icon(
        imageVector = Icons.Filled.LocalFireDepartment,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
        tint = ChallengeTheme.colorScheme.icon.point,
    )
}

@Composable
private fun DeadlineTimeText(text: String, isUrgent: Boolean) {
    val color = if (isUrgent) ChallengeTheme.colorScheme.error else ChallengeTheme.colorScheme.warning
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.Schedule,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = color,
        )
        Text(
            text = text,
            style = ChallengeTheme.typography.medium12,
            color = color,
        )
    }
}

@Composable
private fun HeaderChip(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .background(
                color = ChallengeTheme.colorScheme.background.cardSub,
                shape = RoundedCornerShape(6.dp),
            )
            .padding(horizontal = 6.dp, vertical = 2.dp),
        style = ChallengeTheme.typography.medium10,
        color = ChallengeTheme.colorScheme.text.secondary,
        maxLines = 1,
    )
}

@Composable
private fun CaptionText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        style = ChallengeTheme.typography.medium12,
        color = ChallengeTheme.colorScheme.text.secondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@ThemePreviews
@Composable
private fun ChallengeCardHeaderPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.card)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ChallengeCardHeader(opponentNickname = "우건", outcome = null, deadlineTimeText = "3시간 남음")
            ChallengeCardHeader(opponentNickname = "우건", outcome = ChallengeOutcome.WIN)
            ChallengeCardHeader(opponentNickname = "준혁", outcome = ChallengeOutcome.LOSE, dateText = "8월 14일")
            ChallengeCardHeader(
                opponentNickname = "오늘도지지않는불꽃같은도전자김준혁입니다",
                outcome = ChallengeOutcome.DRAW,
                dateText = "8월 31일",
            )
        }
    }
}

/** 3명 이상 — 닉네임 뒤 `외 n명`, 양측 패배 대신 전원 패배. */
@ThemePreviews
@Composable
private fun ChallengeCardHeaderGroupPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.card)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ChallengeCardHeader(
                opponentNickname = "민수",
                outcome = null,
                deadlineTimeText = "3시간 10분",
                moreOthersText = "외 3명",
            )
            ChallengeCardHeader(
                opponentNickname = "지연",
                outcome = ChallengeOutcome.BOTH_LOSE,
                dateText = "8월 21일",
                moreOthersText = "외 2명",
                outcomeLabel = RESULT_ALL_LOSE_TEXT,
            )
            ChallengeCardHeader(
                opponentNickname = "오늘도지지않는불꽃같은도전자김준혁입니다",
                outcome = ChallengeOutcome.WIN,
                dateText = "8월 31일",
                moreOthersText = "외 4명",
            )
        }
    }
}

/** 닉네임 없이 leading 만 — 친구 전적의 진행 중(상태 라벨)·지난(날짜) 카드. */
@ThemePreviews
@Composable
private fun ChallengeCardHeaderLeadingOnlyPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.card)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ChallengeCardHeader(leadingText = "진행 중", outcome = null, deadlineTimeText = "3시간 남음")
            ChallengeCardHeader(
                leadingText = "받은 도전장",
                outcome = null,
                deadlineTimeText = "곧 마감",
                isDeadlineUrgent = true,
            )
            ChallengeCardHeader(leadingText = "11월 12일", outcome = ChallengeOutcome.BOTH_LOSE)
            ChallengeCardHeader(leadingText = "11월 14일", outcome = ChallengeOutcome.DRAW, chipText = "3명 챌린지")
        }
    }
}
