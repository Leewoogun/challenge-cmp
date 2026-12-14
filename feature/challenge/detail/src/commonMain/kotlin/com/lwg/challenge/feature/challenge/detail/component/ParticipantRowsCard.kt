package com.lwg.challenge.feature.challenge.detail.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.HorizontalDivider
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.VerificationStatus
import com.lwg.challenge.domain.model.challenge.ChallengeParticipant
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.verification.VerificationResult
import com.lwg.challenge.feature.challenge.detail.contract.MissionPill
import com.lwg.challenge.ui.components.ProfileImage

/**
 * 다른 참가자를 한 줄씩 압축한 목록. 사진이 있는 행만 눌러 펼치고, 한 번에 한 행만 펼친다.
 *
 * @param countText 시작 대기의 서명 현황. 그 밖엔 null.
 * @param expandedParticipantId 사진을 펼친 행. [isExpandable] 이 거짓인 행은 이 값과 같아도 펼치지 않는다.
 * @param expandedContent 펼친 행 아래에 그릴 사진·반려 사유.
 */
@Composable
internal fun ParticipantRowsCard(
    title: String,
    countText: String?,
    participants: List<ChallengeParticipant>,
    expandedParticipantId: Long?,
    onToggle: (Long) -> Unit,
    nameOf: (ChallengeParticipant) -> String,
    missionTextOf: (ChallengeParticipant) -> String,
    pillOf: (ChallengeParticipant) -> MissionPill?,
    isRejected: (ChallengeParticipant) -> Boolean,
    isAvatarDimmed: (ChallengeParticipant) -> Boolean,
    isExpandable: (ChallengeParticipant) -> Boolean,
    modifier: Modifier = Modifier,
    expandedContent: @Composable ColumnScope.(ChallengeParticipant) -> Unit = {},
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChallengeTheme.colorScheme.background.card,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    modifier = Modifier.semantics { heading() },
                    style = ChallengeTheme.typography.bold14,
                    color = ChallengeTheme.colorScheme.text.primary,
                )
                countText?.let {
                    Text(
                        text = it,
                        style = ChallengeTheme.typography.medium12,
                        color = ChallengeTheme.colorScheme.text.secondary,
                    )
                }
            }

            VerticalSpacer(4.dp)

            participants.forEachIndexed { index, participant ->
                if (index > 0) HorizontalDivider()
                val expandable = isExpandable(participant)
                val expanded = expandable && participant.userId == expandedParticipantId
                ParticipantRow(
                    participant = participant,
                    name = nameOf(participant),
                    missionText = missionTextOf(participant),
                    pill = pillOf(participant),
                    rejected = isRejected(participant),
                    avatarDimmed = isAvatarDimmed(participant),
                    expandable = expandable,
                    expanded = expanded,
                    onClick = { onToggle(participant.userId) },
                )
                AnimatedVisibility(visible = expanded) {
                    Column(modifier = Modifier.padding(bottom = 12.dp)) {
                        expandedContent(participant)
                    }
                }
            }
        }
    }
}

@Composable
private fun ParticipantRow(
    participant: ChallengeParticipant,
    name: String,
    missionText: String,
    pill: MissionPill?,
    rejected: Boolean,
    avatarDimmed: Boolean,
    expandable: Boolean,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val chevronRotation by animateFloatAsState(if (expanded) 180f else 0f)
    // 사진이 없는 행은 펼칠 게 없어 눌림 효과도 두지 않는다
    val clickModifier = if (expandable) {
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { stateDescription = if (expanded) EXPANDED_STATE_TEXT else COLLAPSED_STATE_TEXT }
    } else {
        Modifier
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .then(clickModifier)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileImage(
            imageUrl = participant.profileImageUrl,
            nickname = participant.nickname,
            modifier = if (avatarDimmed) Modifier.dimmedAvatar() else Modifier,
            size = 32.dp,
            shape = RoundedCornerShape(8.dp),
            textStyle = ChallengeTheme.typography.medium14,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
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
            Text(
                text = missionText,
                style = ChallengeTheme.typography.medium12,
                color = ChallengeTheme.colorScheme.text.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        pill?.let { MissionPillBadge(it) }
        if (expandable) {
            Icon(
                imageVector = Icons.Filled.ExpandMore,
                contentDescription = null,
                modifier = Modifier
                    .size(16.dp)
                    .rotate(chevronRotation),
                tint = ChallengeTheme.colorScheme.icon.secondary,
            )
        }
    }
}

/** 1:1 진행 중 · 상대 인증 완료 — 접힘(chevron 만). */
@ThemePreviews
@Composable
private fun ParticipantRowsCardOneOnOneCollapsedPreview() {
    ParticipantRowsCardPreview(
        title = "상대",
        participants = listOf(rowPreviewPerson(2, "민수", verification = rowPreviewPhoto())),
    )
}

/** 1:1 진행 중 · 상대 인증 완료 — 펼침(사진이 행 아래로). */
@ThemePreviews
@Composable
private fun ParticipantRowsCardOneOnOneExpandedPreview() {
    ParticipantRowsCardPreview(
        title = "상대",
        participants = listOf(rowPreviewPerson(2, "민수", verification = rowPreviewPhoto())),
        expandedParticipantId = 2L,
    )
}

/** 그룹 진행 중 — 미인증·기권 행은 눌리지 않고 pill 만 말한다. */
@ThemePreviews
@Composable
private fun ParticipantRowsCardGroupInProgressPreview() {
    ParticipantRowsCardPreview(
        title = "함께하는 사람",
        participants = listOf(
            rowPreviewPerson(2, "민수", verification = rowPreviewPhoto()),
            rowPreviewPerson(3, "지연", verification = rowPreviewPending()),
            rowPreviewPerson(4, "현우", forfeited = true, verification = rowPreviewPending()),
            rowPreviewPerson(5, "아주긴닉네임을가진친구", mission = "매일 아침 6시에 일어나 공원 세 바퀴를 뛰고 인증 사진 올리기"),
        ),
        expandedParticipantId = 2L,
    )
}

/** 시작 대기 · 참가 현황 — 나 포함 전원, 응답 pill, 거절자 취소선, 미수락 자리표시. */
@ThemePreviews
@Composable
private fun ParticipantRowsCardPendingPreview() {
    ParticipantRowsCardPreview(
        title = "참가 현황",
        countText = "2/4명 서명",
        isPending = true,
        participants = listOf(
            rowPreviewPerson(1, "이우건", isMe = true),
            rowPreviewPerson(2, "민수", isChallenger = true),
            rowPreviewPerson(3, "지연", mission = null, response = ParticipantResponse.WAITING),
            rowPreviewPerson(4, "소영", mission = null, response = ParticipantResponse.REJECTED),
        ),
    )
}

@Composable
private fun ParticipantRowsCardPreview(
    title: String,
    participants: List<ChallengeParticipant>,
    countText: String? = null,
    isPending: Boolean = false,
    expandedParticipantId: Long? = null,
) {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            ParticipantRowsCard(
                title = title,
                countText = countText,
                participants = participants,
                expandedParticipantId = expandedParticipantId,
                onToggle = {},
                nameOf = { if (it.isMe) "나" else it.nickname },
                missionTextOf = {
                    when {
                        it.response == ParticipantResponse.REJECTED -> "참여하지 않아요"
                        else -> it.mission ?: "수락하면 정해져요"
                    }
                },
                pillOf = {
                    when {
                        isPending -> MissionPill.Response(it.response, it.isChallenger)
                        it.forfeited -> MissionPill.Forfeited
                        else -> it.verification?.status?.let(MissionPill::Verification)
                    }
                },
                isRejected = { it.response == ParticipantResponse.REJECTED },
                isAvatarDimmed = { it.response == ParticipantResponse.REJECTED || it.forfeited },
                isExpandable = { !it.forfeited && it.verification?.photoUrl != null },
                expandedContent = { participant ->
                    VerificationPhoto(
                        status = participant.verification?.status ?: VerificationStatus.PENDING,
                        photoUrl = null,
                        cacheKey = null,
                    )
                },
            )
        }
    }
}

private fun rowPreviewPending() = VerificationResult(
    status = VerificationStatus.PENDING,
    photoUrl = null,
    verifiedAt = null,
    photoDeleted = false,
    aiReason = null,
)

private fun rowPreviewPhoto() = VerificationResult(
    status = VerificationStatus.VERIFIED,
    photoUrl = "https://example.com/photo.jpg",
    verifiedAt = null,
    photoDeleted = false,
    aiReason = null,
)

private fun rowPreviewPerson(
    userId: Long,
    nickname: String,
    isMe: Boolean = false,
    isChallenger: Boolean = false,
    response: ParticipantResponse = ParticipantResponse.SIGNED,
    mission: String? = "책 30페이지 읽기",
    forfeited: Boolean = false,
    verification: VerificationResult? = null,
) = ChallengeParticipant(
    userId = userId,
    nickname = nickname,
    profileImageUrl = null,
    isMe = isMe,
    isChallenger = isChallenger,
    response = response,
    mission = mission,
    signature = null,
    signedAt = null,
    forfeited = forfeited,
    outcome = null,
    verification = verification,
    payout = null,
)
