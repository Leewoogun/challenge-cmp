package com.lwg.challenge.feature.challenge.detail.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.challenge.ChallengeParticipant
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.ui.components.ProfileImage
import com.lwg.challenge.ui.components.ResponseStatusPill

private const val PARTICIPATION_TITLE = "참가 현황"

/**
 * 시작 대기 참가 현황. 거절자도 자기 행(취소선·흐림)으로 남아 명단 아래 거절자 줄을 따로 두지 않는다.
 *
 * @param participants 거절자 포함 전원, 서버 순서
 */
@Composable
internal fun ParticipationCard(
    participants: List<ChallengeParticipant>,
    countText: String,
    rejectRuleText: String,
    startConditionText: String,
    nameOf: (ChallengeParticipant) -> String,
    isRejected: (ChallengeParticipant) -> Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChallengeTheme.colorScheme.background.card,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = PARTICIPATION_TITLE,
                    style = ChallengeTheme.typography.bold14,
                    color = ChallengeTheme.colorScheme.text.primary,
                )
                Text(
                    text = countText,
                    style = ChallengeTheme.typography.medium12,
                    color = ChallengeTheme.colorScheme.text.secondary,
                )
            }

            VerticalSpacer(12.dp)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                participants.forEach { participant ->
                    ParticipationRow(
                        participant = participant,
                        name = nameOf(participant),
                        rejected = isRejected(participant),
                    )
                }
            }

            VerticalSpacer(12.dp)
            HorizontalDivider(thickness = 1.dp, color = ChallengeTheme.colorScheme.line.border)
            VerticalSpacer(12.dp)

            Text(
                text = rejectRuleText,
                style = ChallengeTheme.typography.medium12,
                color = ChallengeTheme.colorScheme.text.secondary,
            )
            VerticalSpacer(4.dp)
            Text(
                text = startConditionText,
                style = ChallengeTheme.typography.medium12,
                color = ChallengeTheme.colorScheme.text.primary,
            )
        }
    }
}

@Composable
private fun ParticipationRow(
    participant: ChallengeParticipant,
    name: String,
    rejected: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileImage(
            imageUrl = participant.profileImageUrl,
            nickname = participant.nickname,
            modifier = if (rejected) Modifier.dimmedAvatar() else Modifier,
            size = 32.dp,
            shape = RoundedCornerShape(8.dp),
            textStyle = ChallengeTheme.typography.medium14,
        )
        Text(
            text = name,
            modifier = Modifier.weight(1f),
            style = ChallengeTheme.typography.bold14,
            color = if (rejected) {
                ChallengeTheme.colorScheme.text.secondary
            } else {
                ChallengeTheme.colorScheme.text.primary
            },
            textDecoration = if (rejected) TextDecoration.LineThrough else null,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        ResponseStatusPill(response = participant.response, isChallenger = participant.isChallenger)
    }
}

/** 그룹 · 남은 사람끼리 · 수락자 시점 — 대기·거절 행이 섞인다. */
@ThemePreviews
@Composable
private fun ParticipationCardGroupPreview() {
    ParticipationCardPreviewBox {
        ParticipationCard(
            participants = listOf(
                previewPerson(1, "이우건", isMe = true),
                previewPerson(2, "민수", isChallenger = true),
                previewPerson(3, "지연", response = ParticipantResponse.WAITING),
                previewPerson(4, "소영", response = ParticipantResponse.REJECTED),
            ),
            countText = "2/4명 서명",
            rejectRuleText = "거절 시 · 남은 사람끼리 진행",
            startConditionText = "모두 응답하거나 민수님이 시작하면 시작돼요.",
            nameOf = { if (it.isMe) "나" else it.nickname },
            isRejected = { it.response == ParticipantResponse.REJECTED },
        )
    }
}

/** 1:1 보낸 도전장 — `나 신청 · 서명` / 상대 `응답 대기` 두 줄. */
@ThemePreviews
@Composable
private fun ParticipationCardOneOnOnePreview() {
    ParticipationCardPreviewBox {
        ParticipationCard(
            participants = listOf(
                previewPerson(1, "이우건", isMe = true, isChallenger = true),
                previewPerson(2, "수아", response = ParticipantResponse.WAITING),
            ),
            countText = "1/2명 서명",
            rejectRuleText = "거절 시 · 한 명이라도 거절하면 파기",
            startConditionText = "1명이 더 수락하면 시작돼요. 한 명이라도 거절하면 파기돼요.",
            nameOf = { if (it.isMe) "나" else it.nickname },
            isRejected = { false },
        )
    }
}

@Composable
private fun ParticipationCardPreviewBox(content: @Composable () -> Unit) {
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
