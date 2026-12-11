package com.lwg.challenge.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

private const val EMPTY_VALUE_TEXT = "—"
private const val PENDING_MISSION_TEXT = "(수락 시 기재)"
private const val REJECT_RULE_ROW_LABEL = "거절 시"
private const val SETTLEMENT_ROW_LABEL = "정산"

/**
 * 챌린지 계약 내용을 보여주는 "영혼의 맹세" 카드. 서명란은 [footer] 슬롯으로 위임한다.
 *
 * @param partyLabel 첫 행 라벨. 값은 [opponentNickname]
 * @param challengerNickname non-null 이면 첫 행 위에 `신청자` 행을 둔다
 * @param extraMissionRows 상대 미션 행 자리에 순서대로 붙는 (라벨, 미션). 미션이 null 이면 `(수락 시 기재)`
 * @param rejectRuleLabel 마감 아래 `거절 시` 한 줄 행 값. 서버 문장이 아직 없는 생성 화면 전용
 * @param ruleSentence 마감 아래 `거절 시` 라벨 위·문장 아래 블록. 서버가 준 문장을 그대로 넣는다
 * @param settlementSentence 거절 시 블록 아래 `정산` 블록. 서버가 준 문장을 그대로 넣는다
 */
@Composable
fun ContractCard(
    opponentNickname: String,
    myMission: String?,
    penalty: String,
    deadlineText: String,
    modifier: Modifier = Modifier,
    opponentMission: String? = null,
    opponentMissionLabel: String = "상대 미션",
    myMissionLabel: String = "나의 미션",
    partyLabel: String = "대결 상대",
    challengerNickname: String? = null,
    extraMissionRows: List<Pair<String, String?>> = emptyList(),
    rejectRuleLabel: String? = null,
    ruleSentence: String? = null,
    settlementSentence: String? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChallengeTheme.colorScheme.background.card,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ContractTitle()

            ContractDivider()

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (challengerNickname != null) {
                    ContractRow(label = "신청자", value = challengerNickname)
                }
                ContractRow(label = partyLabel, value = opponentNickname)
                if (opponentMission != null) {
                    ContractRow(label = opponentMissionLabel, value = opponentMission)
                }
                extraMissionRows.forEach { (label, mission) ->
                    ContractRow(
                        label = label,
                        value = mission ?: PENDING_MISSION_TEXT,
                        valueColor = if (mission == null) {
                            ChallengeTheme.colorScheme.text.secondary
                        } else {
                            ChallengeTheme.colorScheme.text.primary
                        },
                    )
                }
                ContractRow(
                    label = myMissionLabel,
                    value = myMission?.takeIf { it.isNotBlank() } ?: EMPTY_VALUE_TEXT,
                    valueColor = if (myMission.isNullOrBlank()) {
                        ChallengeTheme.colorScheme.text.secondary
                    } else {
                        ChallengeTheme.colorScheme.text.primary
                    },
                )
                ContractRow(
                    label = "내기",
                    value = penalty,
                    valueColor = ChallengeTheme.colorScheme.text.point,
                )
                ContractRow(label = "마감", value = deadlineText)
                if (rejectRuleLabel != null) {
                    ContractRow(label = REJECT_RULE_ROW_LABEL, value = rejectRuleLabel)
                }
                if (ruleSentence != null) {
                    ContractSentence(label = REJECT_RULE_ROW_LABEL, sentence = ruleSentence)
                }
                if (settlementSentence != null) {
                    ContractSentence(label = SETTLEMENT_ROW_LABEL, sentence = settlementSentence)
                }
            }

            if (footer != null) {
                ContractDivider()
                Column(content = footer)
            }
        }
    }
}

@Composable
private fun ContractTitle() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "영혼의 맹세",
            style = ChallengeTheme.typography.bold18,
            color = ChallengeTheme.colorScheme.text.point,
        )

        VerticalSpacer(4.dp)

        Text(
            text = "SOUL CONTRACT",
            style = ChallengeTheme.typography.medium10,
            color = ChallengeTheme.colorScheme.text.secondary,
        )
    }
}

@Composable
private fun ContractDivider() {
    HorizontalDivider(
        thickness = 1.dp,
        color = ChallengeTheme.colorScheme.line.divider,
    )
}

@Composable
private fun ContractRow(
    label: String,
    value: String,
    valueColor: Color = ChallengeTheme.colorScheme.text.primary,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = ChallengeTheme.typography.medium14,
            color = ChallengeTheme.colorScheme.text.secondary,
        )
        Text(
            text = value,
            style = ChallengeTheme.typography.bold14,
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ContractSentence(label: String, sentence: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = ChallengeTheme.typography.medium14,
            color = ChallengeTheme.colorScheme.text.secondary,
        )

        VerticalSpacer(4.dp)

        Text(
            text = sentence,
            style = ChallengeTheme.typography.bold14,
            color = ChallengeTheme.colorScheme.text.primary,
        )
    }
}

@ThemePreviews
@Composable
private fun ContractCardPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ContractCard(
                opponentNickname = "우건",
                myMission = "오늘 운동 1시간 하기",
                penalty = "커피 사기",
                deadlineText = "7/28 24:00",
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ContractCardMissionEmptyPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ContractCard(
                opponentNickname = "우건",
                myMission = null,
                penalty = "커피 사기",
                deadlineText = "7/28 24:00",
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ContractCardWithOpponentMissionPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ContractCard(
                opponentNickname = "우건",
                myMission = null,
                penalty = "커피 사기",
                deadlineText = "5시간 32분",
                opponentMission = "오늘 운동 1시간 하기",
                opponentMissionLabel = "우건의 미션",
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ContractCardCustomMyMissionLabelPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ContractCard(
                opponentNickname = "지민",
                myMission = "오늘 운동 1시간 하기",
                penalty = "커피 사기",
                deadlineText = "7/28 24:00",
                opponentMission = "책 30페이지 읽기",
                opponentMissionLabel = "지민의 미션",
                myMissionLabel = "우건의 미션",
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ContractCardWithFooterPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ContractCard(
                opponentNickname = "우건",
                myMission = "오늘 운동 1시간 하기",
                penalty = "커피 사기",
                deadlineText = "7/28 24:00",
                footer = {
                    Text(
                        text = "서명 완료",
                        style = ChallengeTheme.typography.medium12,
                        color = ChallengeTheme.colorScheme.text.secondary,
                    )
                },
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ContractCardGroupCreatePreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ContractCard(
                opponentNickname = "민수·지연·현우",
                partyLabel = "함께하는 사람",
                myMission = "오늘 운동 1시간 하기",
                penalty = "커피 사기",
                deadlineText = "7/28 24:00",
                rejectRuleLabel = REJECT_RULE_TEXT,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ContractCardRuleSentencePreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ContractCard(
                challengerNickname = "민수",
                opponentNickname = "지연·현우",
                partyLabel = "함께하는 사람",
                myMission = null,
                penalty = "커피 사기",
                deadlineText = "7/28 24:00",
                extraMissionRows = listOf(
                    "민수의 미션" to "책 30페이지 읽기",
                    "현우의 미션" to null,
                ),
                ruleSentence = "미리보기용 문장 — 서버가 내려준 거절 규칙 문장이 이 자리에 그대로 들어간다.",
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ContractCardPointSettlementPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ContractCard(
                opponentNickname = "민수",
                myMission = "운동 1시간",
                opponentMission = "책 30페이지 읽기",
                penalty = "1인당 10,000 포인트",
                deadlineText = "7/28 24:00",
                settlementSentence = "판돈은 이기거나 비긴 사람이 나눠 갖고, 그런 사람이 없으면 사라진다. 기권하면 건 포인트를 돌려받지 못한다.",
            )
        }
    }
}
