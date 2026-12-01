package com.lwg.challenge.feature.home.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.button.IconTextButton
import com.lwg.challenge.designsystem.components.button.IconTextButtonStyle
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.challenge.ChallengeMember
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.challenge.ReceivedChallenge
import com.lwg.challenge.domain.model.challenge.ReceivedOpponentInfo
import com.lwg.challenge.domain.model.challenge.RejectRule
import com.lwg.challenge.ui.components.ChallengePenaltyArea
import com.lwg.challenge.ui.components.ProfileImage
import com.lwg.challenge.ui.components.card.component.MemberAvatar
import com.lwg.challenge.ui.components.card.component.MemberAvatarDot
import com.lwg.challenge.ui.components.card.component.MemberAvatarStackWithSummary
import kotlinx.datetime.LocalDateTime

/**
 * 받은 도전장 카드.
 *
 * @param deadlineText 마감까지 남은 시간. `now` 가 필요해 State 가 계산해서 넘긴다.
 * @param isUrgent 잔여 1시간 이하. true 면 남은 시간을 `error`, 아니면 `warning` 으로 렌더한다.
 * @param actionsEnabled 수락/거절 in-flight 동안 false. 해당 카드의 두 버튼만 비활성화된다.
 * @param participantCountLabel 3명 이상일 때 제목 옆 `나 포함 n명`. 1:1 과 첫눈에 가른다.
 * @param responseSummary 다른 초대자 응답 요약. 1:1 이면 null 이고 줄째 그리지 않는다.
 */
@Composable
internal fun ReceivedChallengeCard(
    challenge: ReceivedChallenge,
    deadlineText: String,
    isUrgent: Boolean,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier,
    actionsEnabled: Boolean = true,
    participantCountLabel: String? = null,
    memberAvatars: List<MemberAvatar> = emptyList(),
    responseSummary: String? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChallengeTheme.colorScheme.background.card,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            HeaderRow(
                opponentNickname = challenge.opponent.nickname,
                opponentProfileImageUrl = challenge.opponent.profileImageUrl,
                deadlineText = deadlineText,
                isUrgent = isUrgent,
                participantCountLabel = participantCountLabel,
            )

            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "${challenge.opponent.nickname}의 미션",
                    style = ChallengeTheme.typography.medium12,
                    color = ChallengeTheme.colorScheme.text.secondary,
                )
                Text(
                    text = challenge.opponent.mission,
                    style = ChallengeTheme.typography.bold14,
                    color = ChallengeTheme.colorScheme.text.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (responseSummary != null) {
                MemberAvatarStackWithSummary(
                    avatars = memberAvatars,
                    summaryText = responseSummary,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }

            ChallengePenaltyArea(
                text = "내기: ${challenge.penalty}",
                modifier = Modifier.padding(top = 10.dp),
            )

            ActionRow(
                onAccept = onAccept,
                onReject = onReject,
                enabled = actionsEnabled,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}

@Composable
private fun HeaderRow(
    opponentNickname: String,
    opponentProfileImageUrl: String?,
    deadlineText: String,
    isUrgent: Boolean,
    participantCountLabel: String?,
) {
    val deadlineColor = if (isUrgent) {
        ChallengeTheme.colorScheme.error
    } else {
        ChallengeTheme.colorScheme.warning
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileImage(imageUrl = opponentProfileImageUrl, nickname = opponentNickname)

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "${opponentNickname}의 도전장",
                    modifier = Modifier.weight(1f, fill = false),
                    style = ChallengeTheme.typography.bold14,
                    color = ChallengeTheme.colorScheme.text.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (participantCountLabel != null) {
                    Text(
                        text = participantCountLabel,
                        style = ChallengeTheme.typography.medium12,
                        color = ChallengeTheme.colorScheme.text.secondary,
                        maxLines = 1,
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = deadlineColor,
                )
                Text(
                    text = deadlineText,
                    style = ChallengeTheme.typography.medium12,
                    color = deadlineColor,
                )
            }
        }
    }
}

@Composable
private fun ActionRow(
    onAccept: () -> Unit,
    onReject: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconTextButton(
            text = "수락",
            icon = Icons.Filled.Check,
            onClick = onAccept,
            modifier = Modifier.weight(1f),
            style = IconTextButtonStyle.Filled,
            enabled = enabled,
            textStyle = ChallengeTheme.typography.bold14,
            shape = RoundedCornerShape(12.dp),
            height = 36.dp,
            contentPadding = PaddingValues(horizontal = 12.dp),
        )
        IconTextButton(
            text = "거절",
            icon = Icons.Filled.Close,
            onClick = onReject,
            modifier = Modifier.weight(1f),
            style = IconTextButtonStyle.Outlined,
            enabled = enabled,
            textStyle = ChallengeTheme.typography.bold14,
            shape = RoundedCornerShape(12.dp),
            height = 36.dp,
            contentPadding = PaddingValues(horizontal = 12.dp),
        )
    }
}

@ThemePreviews
@Composable
private fun ReceivedChallengeCardPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            ReceivedChallengeCard(
                challenge = previewReceivedChallenge(mission = "아침 6시 기상하기"),
                deadlineText = "5시간 32분",
                isUrgent = false,
                onAccept = {},
                onReject = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ReceivedChallengeCardLongMissionPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            ReceivedChallengeCard(
                challenge = previewReceivedChallenge(mission = "아침 6시에 일어나서 30분 스트레칭하고 찬물 샤워까지 끝낸 다음 " +
                    "출근 전에 책 20페이지 읽고 인증샷 남기기"),
                deadlineText = "42분",
                isUrgent = true,
                onAccept = {},
                onReject = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ReceivedChallengeCardActionsDisabledPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            ReceivedChallengeCard(
                challenge = previewReceivedChallenge(mission = "아침 6시 기상하기"),
                deadlineText = "곧 마감",
                isUrgent = true,
                onAccept = {},
                onReject = {},
                actionsEnabled = false,
            )
        }
    }
}

/** 4명 · 파기 규칙 — 인원 라벨과 다른 초대자 응답 줄이 붙는다. */
@ThemePreviews
@Composable
private fun ReceivedChallengeCardGroupPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            ReceivedChallengeCard(
                challenge = previewReceivedChallenge(mission = "아침 6시 기상하기").copy(
                    participantCount = 4,
                    rejectRule = RejectRule.CANCEL_ALL,
                    members = listOf(
                        previewMember(42L, "민수", ParticipantResponse.SIGNED),
                        previewMember(43L, "지연", ParticipantResponse.WAITING),
                    ),
                ),
                deadlineText = "42분",
                isUrgent = true,
                onAccept = {},
                onReject = {},
                participantCountLabel = "나 포함 4명",
                memberAvatars = listOf(
                    MemberAvatar(nickname = "민수", profileImageUrl = null, dot = MemberAvatarDot.SUCCESS),
                    MemberAvatar(nickname = "지연", profileImageUrl = null, dot = MemberAvatarDot.WARNING),
                ),
                responseSummary = "민수 수락 · 지연 대기",
            )
        }
    }
}

private fun previewMember(userId: Long, nickname: String, response: ParticipantResponse) = ChallengeMember(
    userId = userId,
    nickname = nickname,
    profileImageUrl = null,
    isChallenger = false,
    response = response,
)

private fun previewReceivedChallenge(mission: String) = ReceivedChallenge(
    challengeId = 501L,
    opponent = ReceivedOpponentInfo(
        id = 3L,
        nickname = "도윤",
        profileImageUrl = null,
        mission = mission,
    ),
    penalty = "치킨 사기 🍗",
    deadline = LocalDateTime.parse("2026-06-27T14:00:00"),
    createdAt = null,
    participantCount = 2,
    rejectRule = RejectRule.CANCEL_ALL,
    members = emptyList(),
)
