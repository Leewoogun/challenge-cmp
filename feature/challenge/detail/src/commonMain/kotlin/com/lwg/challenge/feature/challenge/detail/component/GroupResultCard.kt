package com.lwg.challenge.feature.challenge.detail.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.domain.model.challenge.ChallengeParticipant
import com.lwg.challenge.feature.challenge.detail.contract.ALL_LOSE_POINT_BET_TEXT
import com.lwg.challenge.feature.challenge.detail.contract.ALL_LOSE_RESULT_TITLE
import com.lwg.challenge.feature.challenge.detail.contract.DRAW_RESULT_TITLE
import com.lwg.challenge.feature.challenge.detail.contract.FORFEIT_RESULT_TITLE
import com.lwg.challenge.feature.challenge.detail.contract.GroupResult
import com.lwg.challenge.feature.challenge.detail.contract.GroupResultSplit
import com.lwg.challenge.feature.challenge.detail.contract.NO_WINNER_BET_TEXT
import com.lwg.challenge.ui.components.ChallengePenaltyArea
import com.lwg.challenge.ui.components.challengeOutcomeVisualOf

/**
 * 그룹 판정 완료 — 이긴 사람 / 진 사람 칸 + 내기 방향 띠. 1:1 은 헤드라인이 같은 정보라 그리지 않는다.
 * 포인트 판의 내 몫은 "이 판에서 오간 돈" 카드가 말하므로 이름 옆에 금액을 붙이지 않는다.
 */
@Composable
internal fun GroupResultCard(
    result: GroupResult,
    nameOf: (ChallengeParticipant) -> String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChallengeTheme.colorScheme.background.card,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            when (val split = result.split) {
                is GroupResultSplit.WinLose -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutcomeSection(
                        title = split.winnersTitle,
                        outcome = ChallengeOutcome.WIN,
                        people = split.winners,
                        nameOf = nameOf,
                        modifier = Modifier.weight(1f),
                    )
                    OutcomeSection(
                        title = split.losersTitle,
                        outcome = ChallengeOutcome.LOSE,
                        people = split.losers,
                        nameOf = nameOf,
                        modifier = Modifier.weight(1f),
                    )
                }

                is GroupResultSplit.Draw -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutcomeSection(
                        title = DRAW_RESULT_TITLE,
                        outcome = ChallengeOutcome.DRAW,
                        people = split.drawn,
                        nameOf = nameOf,
                    )
                    ForfeitersSection(forfeiters = split.forfeiters, nameOf = nameOf)
                }

                is GroupResultSplit.AllLose -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutcomeSection(
                        title = ALL_LOSE_RESULT_TITLE,
                        outcome = ChallengeOutcome.BOTH_LOSE,
                        people = split.losers,
                        nameOf = nameOf,
                    )
                    ForfeitersSection(forfeiters = split.forfeiters, nameOf = nameOf)
                }
            }

            result.betText?.let { text ->
                VerticalSpacer(12.dp)
                ChallengePenaltyArea(text = text, caption = result.betDirectionText)
            }
        }
    }
}

@Composable
private fun ForfeitersSection(
    forfeiters: List<ChallengeParticipant>,
    nameOf: (ChallengeParticipant) -> String,
) {
    if (forfeiters.isEmpty()) return
    ResultSection(
        title = FORFEIT_RESULT_TITLE,
        icon = Icons.Filled.Flag,
        accent = ChallengeTheme.colorScheme.error,
        people = forfeiters,
        nameOf = nameOf,
    )
}

@Composable
private fun OutcomeSection(
    title: String,
    outcome: ChallengeOutcome,
    people: List<ChallengeParticipant>,
    nameOf: (ChallengeParticipant) -> String,
    modifier: Modifier = Modifier,
) {
    val visual = challengeOutcomeVisualOf(outcome)
    ResultSection(
        title = title,
        icon = visual.icon,
        accent = visual.accent,
        people = people,
        nameOf = nameOf,
        modifier = modifier,
    )
}

@Composable
private fun ResultSection(
    title: String,
    icon: ImageVector,
    accent: Color,
    people: List<ChallengeParticipant>,
    nameOf: (ChallengeParticipant) -> String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = accent,
            )
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = ChallengeTheme.typography.bold12,
                color = accent,
            )
        }
        VerticalSpacer(8.dp)
        NameStack(people = people, nameOf = nameOf)
    }
}

private val previewNameOf: (ChallengeParticipant) -> String = { if (it.isMe) "나" else it.nickname }

/** 승패 갈림 — 진 사람 칸의 기권자에 `기권` 이 붙고, 내기 방향에도 기권자가 들어간다. */
@ThemePreviews
@Composable
private fun GroupResultCardWinLosePreview() {
    GroupResultCardPreviewBox {
        GroupResultCard(
            result = GroupResult(
                split = GroupResultSplit.WinLose(
                    winners = listOf(previewPerson(1, "이우건", isMe = true), previewPerson(2, "민수")),
                    losers = listOf(previewPerson(3, "지연"), previewPerson(4, "현우", forfeited = true)),
                ),
                betText = "치킨 사기",
                betDirectionText = "지연·현우 → 나·민수",
            ),
            nameOf = previewNameOf,
        )
    }
}

/** 전원 인증 무승부 + 기권자 — 기권자도 내기를 면제받는다. */
@ThemePreviews
@Composable
private fun GroupResultCardDrawPreview() {
    GroupResultCardPreviewBox {
        GroupResultCard(
            result = GroupResult(
                split = GroupResultSplit.Draw(
                    drawn = listOf(previewPerson(1, "이우건", isMe = true), previewPerson(2, "민수")),
                    forfeiters = listOf(previewPerson(4, "현우", forfeited = true)),
                ),
                betText = NO_WINNER_BET_TEXT,
                betDirectionText = null,
            ),
            nameOf = previewNameOf,
        )
    }
}

@ThemePreviews
@Composable
private fun GroupResultCardAllLosePreview() {
    GroupResultCardPreviewBox {
        GroupResultCard(
            result = GroupResult(
                split = GroupResultSplit.AllLose(
                    losers = listOf(
                        previewPerson(1, "이우건", isMe = true),
                        previewPerson(2, "민수"),
                        previewPerson(3, "지연"),
                    ),
                    forfeiters = emptyList(),
                ),
                betText = NO_WINNER_BET_TEXT,
                betDirectionText = null,
            ),
            nameOf = previewNameOf,
        )
    }
}

@Composable
private fun GroupResultCardPreviewBox(content: @Composable () -> Unit) {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            content()
        }
    }
}

/** 포인트 내기 승패 갈림 — 이름 옆 금액 없이 띠는 판돈 문구. */
@ThemePreviews
@Composable
private fun GroupResultCardPointPreview() {
    GroupResultCardPreviewBox {
        GroupResultCard(
            result = GroupResult(
                split = GroupResultSplit.WinLose(
                    winners = listOf(previewPerson(1, "이우건", isMe = true), previewPerson(2, "민수"), previewPerson(3, "지연")),
                    losers = listOf(previewPerson(4, "현우"), previewPerson(5, "소영", forfeited = true)),
                ),
                betText = "판돈 5,000 포인트를 나눠 가졌어요",
                betDirectionText = null,
            ),
            nameOf = previewNameOf,
        )
    }
}

/** 포인트 내기인데 서버 판돈이 없음 — 0 으로 지어내지 않고 띠를 뺀다. */
@ThemePreviews
@Composable
private fun GroupResultCardPointWithoutPotPreview() {
    GroupResultCardPreviewBox {
        GroupResultCard(
            result = GroupResult(
                split = GroupResultSplit.WinLose(
                    winners = listOf(previewPerson(1, "이우건", isMe = true), previewPerson(2, "민수")),
                    losers = listOf(previewPerson(3, "지연")),
                ),
                betText = null,
                betDirectionText = null,
            ),
            nameOf = previewNameOf,
        )
    }
}

/** 포인트 내기 전원 패배 — 판돈이 사라지지 않고 기권하지 않은 사람끼리 돌려받는다. */
@ThemePreviews
@Composable
private fun GroupResultCardPointAllLosePreview() {
    GroupResultCardPreviewBox {
        GroupResultCard(
            result = GroupResult(
                split = GroupResultSplit.AllLose(
                    losers = listOf(previewPerson(1, "이우건", isMe = true), previewPerson(2, "민수")),
                    forfeiters = listOf(previewPerson(3, "지연", forfeited = true)),
                ),
                betText = ALL_LOSE_POINT_BET_TEXT,
                betDirectionText = null,
            ),
            nameOf = previewNameOf,
        )
    }
}
