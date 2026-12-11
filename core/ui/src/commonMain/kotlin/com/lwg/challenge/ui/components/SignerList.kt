package com.lwg.challenge.ui.components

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
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.challenge.ChallengeParticipant
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.challenge.SignatureSlotState
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.ui.components.signature.PreviewSignature
import com.lwg.challenge.ui.components.signature.SignatureSlot
import kotlinx.datetime.LocalDateTime

private const val NOT_SIGNED_HINT = "대기"
private const val UNREADABLE_HINT = "불러오기 실패"
private const val PENDING_MISSION_TEXT = "수락하면 정해져요"
private const val MY_NAME = "나"

/**
 * 계약서 서명 블록 — 서명자 명단. 맹세(미션 줄 없음)·상세(미션 줄 있음) 공용.
 *
 * @param participants 줄로 그릴 사람만, 그릴 순서대로. 거절자·작성 중인 나를 거르는 건 호출부 몫
 * @param showChallengerCrown 신청자 이름 옆 왕관. 2명이면 누가 걸었는지 이미 분명해 끈다
 * @param rejectedNicknames 명단 아래 `{이름·이름} 거절 — 이 맹세에서 빠졌어요` 한 줄로 묶이는 사람, 표시 순서대로
 */
@Composable
fun SignerList(
    participants: List<ChallengeParticipant>,
    showMission: Boolean,
    showChallengerCrown: Boolean,
    modifier: Modifier = Modifier,
    rejectedNicknames: List<String> = emptyList(),
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "서명",
            style = ChallengeTheme.typography.medium12,
            color = ChallengeTheme.colorScheme.text.secondary,
        )

        VerticalSpacer(6.dp)

        participants.forEachIndexed { index, participant ->
            if (index > 0) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = ChallengeTheme.colorScheme.line.border,
                )
            }
            SignerRow(
                participant = participant,
                showMission = showMission,
                showCrown = showChallengerCrown && participant.isChallenger,
            )
        }

        if (rejectedNicknames.isNotEmpty()) {
            VerticalSpacer(8.dp)

            Text(
                text = "${rejectedNicknames.joinToString("·")} 거절 — 이 맹세에서 빠졌어요",
                style = ChallengeTheme.typography.medium12,
                color = ChallengeTheme.colorScheme.text.secondary,
            )
        }
    }
}

@Composable
private fun SignerRow(
    participant: ChallengeParticipant,
    showMission: Boolean,
    showCrown: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileImage(
            imageUrl = participant.profileImageUrl,
            nickname = participant.nickname,
            size = 32.dp,
            shape = RoundedCornerShape(8.dp),
            textStyle = ChallengeTheme.typography.medium14,
        )

        Column(modifier = Modifier.weight(1f)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (participant.isMe) MY_NAME else participant.nickname,
                    style = ChallengeTheme.typography.bold12,
                    color = ChallengeTheme.colorScheme.text.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (showCrown) {
                    Icon(
                        imageVector = Icons.Filled.WorkspacePremium,
                        contentDescription = "신청자",
                        tint = ChallengeTheme.colorScheme.point,
                        modifier = Modifier.size(11.dp),
                    )
                }
            }

            if (showMission) {
                Text(
                    text = participant.mission ?: PENDING_MISSION_TEXT,
                    style = ChallengeTheme.typography.medium12,
                    color = ChallengeTheme.colorScheme.text.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        SignatureSlot(
            signature = participant.signature.takeIf {
                participant.signatureState == SignatureSlotState.SIGNED
            },
            emptyHint = if (participant.signatureState == SignatureSlotState.UNREADABLE) {
                UNREADABLE_HINT
            } else {
                NOT_SIGNED_HINT
            },
            modifier = Modifier.width(96.dp),
        )
    }
}

@ThemePreviews
@Composable
private fun SignerListTwoPreview() {
    SignerListPreviewBox {
        SignerList(
            participants = previewSigners.take(2),
            showMission = true,
            showChallengerCrown = false,
        )
    }
}

/** 내 줄은 닉네임 대신 `나` 로 그린다. */
@ThemePreviews
@Composable
private fun SignerListMePreview() {
    SignerListPreviewBox {
        SignerList(
            participants = listOf(
                previewSigner(1, "이우건", isMe = true, mission = "운동 1시간", signature = PreviewSignature, signedAt = PREVIEW_SIGNED_AT),
                previewSigner(2, "민수", isChallenger = true, mission = "책 30쪽 읽기", signature = PreviewSignature, signedAt = PREVIEW_SIGNED_AT),
            ),
            showMission = true,
            showChallengerCrown = false,
        )
    }
}

@ThemePreviews
@Composable
private fun SignerListFivePreview() {
    SignerListPreviewBox {
        SignerList(
            participants = previewSigners,
            showMission = true,
            showChallengerCrown = true,
        )
    }
}

@ThemePreviews
@Composable
private fun SignerListNoMissionPreview() {
    SignerListPreviewBox {
        SignerList(
            participants = previewSigners.drop(1),
            showMission = false,
            showChallengerCrown = true,
        )
    }
}

@ThemePreviews
@Composable
private fun SignerListRejectedPreview() {
    SignerListPreviewBox {
        SignerList(
            participants = previewSigners.take(3),
            showMission = false,
            showChallengerCrown = true,
            rejectedNicknames = listOf("소영", "태호"),
        )
    }
}

@Composable
private fun SignerListPreviewBox(content: @Composable () -> Unit) {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            content()
        }
    }
}

private val PREVIEW_SIGNED_AT = LocalDateTime(2026, 11, 18, 10, 0, 0)

private fun previewSigner(
    userId: Long,
    nickname: String,
    isMe: Boolean = false,
    isChallenger: Boolean = false,
    mission: String? = null,
    signature: Signature? = null,
    signedAt: LocalDateTime? = null,
) = ChallengeParticipant(
    userId = userId,
    nickname = nickname,
    profileImageUrl = null,
    isMe = isMe,
    isChallenger = isChallenger,
    response = if (signedAt == null) ParticipantResponse.WAITING else ParticipantResponse.SIGNED,
    mission = mission,
    signature = signature,
    signedAt = signedAt,
    forfeited = false,
    outcome = null,
    verification = null,
    payout = null,
)

private val previewSigners = listOf(
    previewSigner(1, "이우건", isMe = true, mission = "운동 1시간", signature = PreviewSignature, signedAt = PREVIEW_SIGNED_AT),
    previewSigner(2, "민수", isChallenger = true, mission = "책 30쪽 읽기", signature = PreviewSignature, signedAt = PREVIEW_SIGNED_AT),
    previewSigner(3, "지연"),
    // 서명은 했는데 데이터를 못 읽은 칸
    previewSigner(4, "현우", mission = "물 2리터 마시기", signedAt = PREVIEW_SIGNED_AT),
    previewSigner(5, "아주긴닉네임을가진친구", mission = "아주 긴 미션 문장이 한 줄을 넘어가면 말줄임으로 잘린다", signature = PreviewSignature, signedAt = PREVIEW_SIGNED_AT),
)
