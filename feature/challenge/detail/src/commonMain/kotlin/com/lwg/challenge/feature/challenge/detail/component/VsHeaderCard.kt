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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.domain.model.challenge.ChallengeParticipant
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.feature.challenge.detail.contract.HeadlineTone
import com.lwg.challenge.ui.components.ProfileImage
import com.lwg.challenge.ui.components.challengeOutcomeVisualOf

/**
 * @param payoutText 포인트 내기 정산 후 헤드라인 바로 아래 `받은 포인트` 값. 1:1 은 이 줄이 유일한 지급 표시다.
 * @param forfeitText 기권으로 끝났을 때 헤드라인 아래에 붙는 안내 한 줄.
 * @param parties 2명이면 [VersusParties], 3명 이상이면 [PartyAvatarRow].
 */
@Composable
internal fun VsHeaderCard(
    headlineText: String,
    headlineTone: HeadlineTone,
    modifier: Modifier = Modifier,
    payoutText: String? = null,
    isPayoutPositive: Boolean = false,
    forfeitText: String? = null,
    parties: @Composable () -> Unit,
) {
    val visual = headlineVisualOf(headlineTone)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChallengeTheme.colorScheme.background.card,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            parties()

            VerticalSpacer(16.dp)

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = if (visual.badgeBrush != null) {
                        Modifier
                            .background(brush = visual.badgeBrush, shape = RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    } else {
                        Modifier
                    },
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = visual.iconTint,
                    )
                    Text(
                        text = headlineText,
                        style = visual.textStyle,
                        color = visual.textColor,
                    )
                }
            }

            if (payoutText != null) {
                VerticalSpacer(8.dp)
                PayoutBlock(payoutText = payoutText, isPositive = isPayoutPositive)
            }

            if (forfeitText != null) {
                VerticalSpacer(4.dp)
                Text(
                    text = forfeitText,
                    modifier = Modifier.fillMaxWidth(),
                    style = ChallengeTheme.typography.medium12,
                    color = ChallengeTheme.colorScheme.text.secondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun PayoutBlock(payoutText: String, isPositive: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "받은 포인트",
            style = ChallengeTheme.typography.medium12,
            color = ChallengeTheme.colorScheme.text.secondary,
        )
        Text(
            text = payoutText,
            style = ChallengeTheme.typography.bold30,
            color = if (isPositive) ChallengeTheme.colorScheme.text.point else ChallengeTheme.colorScheme.text.secondary,
        )
    }
}

@Composable
internal fun VersusParties(
    me: ChallengeParticipant,
    opponent: ChallengeParticipant,
    nameOf: (ChallengeParticipant) -> String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PartyColumn(
            participant = me,
            name = nameOf(me),
            avatarSize = 64.dp,
            avatarRadius = 20.dp,
            avatarTextStyle = ChallengeTheme.typography.medium24,
            nameStyle = ChallengeTheme.typography.bold14,
            spacing = 8.dp,
        )

        VsColumn()

        PartyColumn(
            participant = opponent,
            name = nameOf(opponent),
            avatarSize = 64.dp,
            avatarRadius = 20.dp,
            avatarTextStyle = ChallengeTheme.typography.medium24,
            nameStyle = ChallengeTheme.typography.bold14,
            spacing = 8.dp,
        )
    }
}

/** 5명(G7 상한) × 60dp + 간격 4dp 가 한 줄에 들어가 줄바꿈하지 않는다. */
@Composable
internal fun PartyAvatarRow(
    parties: List<ChallengeParticipant>,
    nameOf: (ChallengeParticipant) -> String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.Top,
    ) {
        parties.forEach { participant ->
            PartyColumn(
                participant = participant,
                name = nameOf(participant),
                avatarSize = 48.dp,
                avatarRadius = 12.dp,
                avatarTextStyle = ChallengeTheme.typography.medium20,
                nameStyle = ChallengeTheme.typography.bold12,
                spacing = 6.dp,
                modifier = Modifier.width(60.dp),
            )
        }
    }
}

private data class HeadlineVisual(
    val textColor: Color,
    val iconTint: Color,
    val icon: ImageVector,
    val textStyle: TextStyle,
    val badgeBrush: Brush? = null,
)

@Composable
private fun headlineVisualOf(tone: HeadlineTone): HeadlineVisual = when (tone) {
    HeadlineTone.URGENT -> HeadlineVisual(
        textColor = ChallengeTheme.colorScheme.warning,
        iconTint = ChallengeTheme.colorScheme.warning,
        icon = Icons.Filled.Schedule,
        textStyle = ChallengeTheme.typography.medium14,
    )

    HeadlineTone.NEUTRAL -> HeadlineVisual(
        textColor = ChallengeTheme.colorScheme.text.secondary,
        iconTint = ChallengeTheme.colorScheme.text.secondary,
        icon = Icons.Filled.Schedule,
        textStyle = ChallengeTheme.typography.medium14,
    )

    // 그라데이션은 글자색으로 쓰면 다크 카드 위 대비가 모자라 배지 배경으로만 쓴다
    HeadlineTone.WIN -> HeadlineVisual(
        textColor = ChallengeTheme.colorScheme.text.onPoint,
        iconTint = ChallengeTheme.colorScheme.icon.onPoint,
        icon = challengeOutcomeVisualOf(ChallengeOutcome.WIN).icon,
        textStyle = ChallengeTheme.typography.bold20,
        badgeBrush = ChallengeTheme.brushes.fire,
    )

    HeadlineTone.LOSE -> outcomeVisual(ChallengeOutcome.LOSE)

    HeadlineTone.DRAW -> outcomeVisual(ChallengeOutcome.DRAW)
}

@Composable
private fun outcomeVisual(outcome: ChallengeOutcome): HeadlineVisual =
    with(challengeOutcomeVisualOf(outcome)) {
        HeadlineVisual(
            textColor = accent,
            iconTint = accent,
            icon = icon,
            textStyle = ChallengeTheme.typography.bold20,
        )
    }

@Composable
private fun PartyColumn(
    participant: ChallengeParticipant,
    name: String,
    avatarSize: Dp,
    avatarRadius: Dp,
    avatarTextStyle: TextStyle,
    nameStyle: TextStyle,
    spacing: Dp,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        ProfileImage(
            imageUrl = participant.profileImageUrl,
            nickname = participant.nickname,
            modifier = if (participant.forfeited) Modifier.dimmedAvatar() else Modifier,
            size = avatarSize,
            shape = RoundedCornerShape(avatarRadius),
            textStyle = avatarTextStyle,
        )
        Text(
            text = name,
            style = nameStyle,
            color = ChallengeTheme.colorScheme.text.primary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun VsColumn() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = Icons.Filled.LocalFireDepartment,
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            tint = ChallengeTheme.colorScheme.icon.point,
        )

        VerticalSpacer(4.dp)

        Text(
            text = "VS",
            style = ChallengeTheme.typography.bold12,
            color = ChallengeTheme.colorScheme.text.point,
        )
    }
}

@ThemePreviews
@Composable
private fun VsHeaderCardBeforeDeadlinePreview() {
    VsHeaderCardPreviewContainer {
        VsHeaderCard(
            headlineText = "남은 시간: 5시간 32분",
            headlineTone = HeadlineTone.URGENT,
        ) {
            VersusParties(me = previewMe, opponent = previewOpponent, nameOf = ::previewNameOf)
        }
    }
}

@ThemePreviews
@Composable
private fun VsHeaderCardAfterDeadlinePreview() {
    VsHeaderCardPreviewContainer {
        VsHeaderCard(
            headlineText = "판정 대기 중",
            headlineTone = HeadlineTone.NEUTRAL,
        ) {
            VersusParties(me = previewMe, opponent = previewOpponent, nameOf = ::previewNameOf)
        }
    }
}

@ThemePreviews
@Composable
private fun VsHeaderCardWinPreview() {
    VsHeaderCardPreviewContainer {
        VsHeaderCard(
            headlineText = "승리",
            headlineTone = HeadlineTone.WIN,
        ) {
            VersusParties(me = previewMe, opponent = previewOpponent, nameOf = ::previewNameOf)
        }
    }
}

@ThemePreviews
@Composable
private fun VsHeaderCardLosePreview() {
    VsHeaderCardPreviewContainer {
        VsHeaderCard(
            headlineText = "패배",
            headlineTone = HeadlineTone.LOSE,
        ) {
            VersusParties(me = previewMe, opponent = previewOpponent, nameOf = ::previewNameOf)
        }
    }
}

@ThemePreviews
@Composable
private fun VsHeaderCardDrawPreview() {
    VsHeaderCardPreviewContainer {
        VsHeaderCard(
            headlineText = "무승부",
            headlineTone = HeadlineTone.DRAW,
        ) {
            VersusParties(me = previewMe, opponent = previewOpponent, nameOf = ::previewNameOf)
        }
    }
}

/** 1:1 포인트 내기 승리 — 받은 포인트가 헤드라인 아래 큰 숫자로 붙는다. */
@ThemePreviews
@Composable
private fun VsHeaderCardWinPayoutPreview() {
    VsHeaderCardPreviewContainer {
        VsHeaderCard(
            headlineText = "승리",
            headlineTone = HeadlineTone.WIN,
            payoutText = "+20,000",
            isPayoutPositive = true,
        ) {
            VersusParties(me = previewMe, opponent = previewOpponent, nameOf = ::previewNameOf)
        }
    }
}

@ThemePreviews
@Composable
private fun VsHeaderCardLoseZeroPayoutPreview() {
    VsHeaderCardPreviewContainer {
        VsHeaderCard(
            headlineText = "패배",
            headlineTone = HeadlineTone.LOSE,
            payoutText = "0",
        ) {
            VersusParties(me = previewMe, opponent = previewOpponent, nameOf = ::previewNameOf)
        }
    }
}

/** 판정 완료 + 기권 안내 — 결과 한 줄 아래에 어떻게 끝났는지가 한 단계 낮은 위계로 붙는다. */
@ThemePreviews
@Composable
private fun VsHeaderCardForfeitedPreview() {
    VsHeaderCardPreviewContainer {
        VsHeaderCard(
            headlineText = "승리",
            headlineTone = HeadlineTone.WIN,
            forfeitText = "우건님이 기권했어요",
        ) {
            VersusParties(
                me = previewMe,
                opponent = previewOpponent.copy(forfeited = true),
                nameOf = ::previewNameOf,
            )
        }
    }
}

/** 3명 — VS 없이 아바타 한 줄. */
@ThemePreviews
@Composable
private fun VsHeaderCardGroupPreview() {
    VsHeaderCardPreviewContainer {
        VsHeaderCard(
            headlineText = "남은 시간: 5시간 32분",
            headlineTone = HeadlineTone.URGENT,
        ) {
            PartyAvatarRow(parties = previewGroup.take(3), nameOf = ::previewNameOf)
        }
    }
}

/** 5명(상한) + 기권자 + 긴 닉네임 — 한 줄에 들어가고 기권자 아바타만 흐리다. */
@ThemePreviews
@Composable
private fun VsHeaderCardGroupFiveForfeitedPreview() {
    VsHeaderCardPreviewContainer {
        VsHeaderCard(
            headlineText = "전원 패배",
            headlineTone = HeadlineTone.LOSE,
        ) {
            PartyAvatarRow(parties = previewGroup, nameOf = ::previewNameOf)
        }
    }
}

@Composable
private fun VsHeaderCardPreviewContainer(content: @Composable () -> Unit) {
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

private fun previewNameOf(participant: ChallengeParticipant): String =
    if (participant.isMe) "나" else participant.nickname

private fun previewParticipant(
    userId: Long,
    nickname: String,
    isMe: Boolean = false,
    forfeited: Boolean = false,
) = ChallengeParticipant(
    userId = userId,
    nickname = nickname,
    profileImageUrl = null,
    isMe = isMe,
    isChallenger = isMe,
    response = ParticipantResponse.SIGNED,
    mission = null,
    signature = null,
    signedAt = null,
    forfeited = forfeited,
    outcome = null,
    verification = null,
    payout = null,
)

private val previewMe = previewParticipant(1, "나", isMe = true)

private val previewOpponent = previewParticipant(2, "우건")

private val previewGroup = listOf(
    previewMe,
    previewParticipant(2, "민수"),
    previewParticipant(3, "지연", forfeited = true),
    previewParticipant(4, "현우"),
    previewParticipant(5, "아주긴닉네임을가진친구"),
)

@ThemePreviews
@Composable
private fun VsHeaderCardPointPayoutPreview() {
    VsHeaderCardPreviewContainer {
        VsHeaderCard(
            headlineText = "승리",
            headlineTone = HeadlineTone.WIN,
            payoutText = "+20,000",
            isPayoutPositive = true,
        ) {
            VersusParties(me = previewMe, opponent = previewOpponent, nameOf = ::previewNameOf)
        }
    }
}

@ThemePreviews
@Composable
private fun VsHeaderCardPointZeroPayoutPreview() {
    VsHeaderCardPreviewContainer {
        VsHeaderCard(
            headlineText = "패배",
            headlineTone = HeadlineTone.LOSE,
            payoutText = "0",
        ) {
            VersusParties(me = previewMe, opponent = previewOpponent, nameOf = ::previewNameOf)
        }
    }
}
