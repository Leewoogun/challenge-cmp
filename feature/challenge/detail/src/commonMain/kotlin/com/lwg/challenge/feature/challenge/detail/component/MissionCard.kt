package com.lwg.challenge.feature.challenge.detail.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.components.button.IconTextButton
import com.lwg.challenge.designsystem.components.button.IconTextButtonStyle
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.VerificationStatus
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.feature.challenge.detail.contract.MissionPill
import com.lwg.challenge.feature.challenge.detail.contract.VERIFICATION_REJECTED_PREFIX
import com.lwg.challenge.ui.components.ResponseStatusPill
import com.lwg.challenge.ui.components.VerificationStatusPill

private const val PENDING_MISSION_TEXT = "수락하면 정해져요"

private const val FORFEITED_PILL_TEXT = "기권"

/**
 * 참가자 1명의 미션 카드. 나/다른 사람은 [label] 과 [footer] 로만 구분한다.
 *
 * @param mission 아직 수락하지 않았으면 `null`. 카드 높이가 튀지 않게 자리표시자를 둔다.
 * @param pill 시작 대기면 응답, 이후엔 기권·인증. 둘 다 없으면 `null` 이고 뱃지를 뺀다.
 * @param missionDimmed 기권자 — 미션이 더는 지킬 약속이 아니다.
 * @param footerSpacing [footer] 위 여백. CTA(16dp)와 사진(12dp)이 달라 호출부가 정한다.
 */
@Composable
internal fun MissionCard(
    label: String,
    mission: String?,
    pill: MissionPill?,
    modifier: Modifier = Modifier,
    missionDimmed: Boolean = false,
    footerSpacing: Dp = 16.dp,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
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
                    text = label,
                    style = ChallengeTheme.typography.medium12,
                    color = ChallengeTheme.colorScheme.text.secondary,
                )
                when (pill) {
                    null -> Unit
                    MissionPill.Forfeited -> ForfeitedPill()
                    is MissionPill.Response -> ResponseStatusPill(
                        response = pill.response,
                        isChallenger = pill.isChallenger,
                    )
                    is MissionPill.Verification -> VerificationStatusPill(status = pill.status)
                }
            }

            VerticalSpacer(8.dp)

            if (mission == null) {
                Text(
                    text = PENDING_MISSION_TEXT,
                    style = ChallengeTheme.typography.medium14,
                    color = ChallengeTheme.colorScheme.text.secondary.copy(alpha = 0.7f),
                )
            } else {
                Text(
                    text = mission,
                    style = ChallengeTheme.typography.bold16,
                    color = if (missionDimmed) {
                        ChallengeTheme.colorScheme.text.secondary
                    } else {
                        ChallengeTheme.colorScheme.text.primary
                    },
                )
            }

            if (footer != null) {
                VerticalSpacer(footerSpacing)
                Column(content = footer)
            }
        }
    }
}

/** [VerificationStatusPill] 과 같은 그릇. 아이콘은 기권 알림과 같다. */
@Composable
private fun ForfeitedPill() {
    val accent = ChallengeTheme.colorScheme.error
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = 0.10f),
        contentColor = accent,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Flag,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = accent,
            )
            Text(
                text = FORFEITED_PILL_TEXT,
                style = ChallengeTheme.typography.medium10,
                color = accent,
            )
        }
    }
}

/** 나 / IN_PROGRESS — 인증 CTA 가 슬롯에 들어간다. */
@ThemePreviews
@Composable
private fun MissionCardMineWithCtaPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            MissionCard(
                label = "나의 미션",
                mission = "오늘 운동 1시간 하기",
                pill = MissionPill.Verification(VerificationStatus.PENDING),
                footer = {
                    IconTextButton(
                        text = "인증하기",
                        icon = Icons.Filled.PhotoCamera,
                        onClick = {},
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = ChallengeTheme.typography.bold16,
                    )
                },
            )
        }
    }
}

/** 나 / 인증 완료 — CTA 자리에 내 인증 사진이 들어간다(슬롯 여백 12dp). */
@ThemePreviews
@Composable
private fun MissionCardMineWithPhotoPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            MissionCard(
                label = "나의 미션",
                mission = "오늘 운동 1시간 하기",
                pill = MissionPill.Verification(VerificationStatus.VERIFIED),
                footerSpacing = 12.dp,
                footer = {
                    VerificationPhoto(
                        status = VerificationStatus.VERIFIED,
                        photoUrl = null,
                        cacheKey = null,
                    )
                },
            )
        }
    }
}

/** 나 / 인증 완료 + 재촬영 가능 — 사진 아래에 보조 강조(Outlined)의 "다시 찍기" 가 하나 더 붙는다. */
@ThemePreviews
@Composable
private fun MissionCardMineWithPhotoAndRetakePreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            MissionCard(
                label = "나의 미션",
                mission = "오늘 운동 1시간 하기",
                pill = MissionPill.Verification(VerificationStatus.VERIFIED),
                footerSpacing = 12.dp,
                footer = {
                    VerificationPhoto(
                        status = VerificationStatus.VERIFIED,
                        photoUrl = null,
                        cacheKey = null,
                    )
                    VerticalSpacer(12.dp)
                    IconTextButton(
                        text = "다시 찍기",
                        icon = Icons.Filled.PhotoCamera,
                        onClick = {},
                        modifier = Modifier.fillMaxWidth(),
                        style = IconTextButtonStyle.Outlined,
                        textStyle = ChallengeTheme.typography.bold16,
                    )
                },
            )
        }
    }
}

/** 나 / AI 반려 — 실패 뱃지 + 내 사진 + 반려 사유. 마감 뒤라 재촬영 CTA 는 없다. */
@ThemePreviews
@Composable
private fun MissionCardMineFailedPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            MissionCard(
                label = "나의 미션",
                mission = "오늘 운동 1시간 하기",
                pill = MissionPill.Verification(VerificationStatus.FAILED),
                footerSpacing = 12.dp,
                footer = {
                    VerificationPhoto(
                        status = VerificationStatus.FAILED,
                        photoUrl = null,
                        cacheKey = null,
                    )
                    VerticalSpacer(8.dp)
                    RejectionReasonText(
                        text = "${VERIFICATION_REJECTED_PREFIX}책상 위 커피잔 사진으로, " +
                            "미션 수행 증거로 보기 어렵습니다.",
                    )
                },
            )
        }
    }
}

/** 상대 / 미인증 — 슬롯에 사진 영역이 들어가고 "아직 인증하지 않았어요" 를 그린다. */
@ThemePreviews
@Composable
private fun MissionCardOpponentPendingPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            MissionCard(
                label = "우건의 미션",
                mission = "책 30페이지 읽기",
                pill = MissionPill.Verification(VerificationStatus.PENDING),
                footerSpacing = 12.dp,
                footer = {
                    VerificationPhoto(
                        status = VerificationStatus.PENDING,
                        photoUrl = null,
                        cacheKey = null,
                    )
                },
            )
        }
    }
}

/** 기권자 — `기권` pill, 미션 글자가 흐려지고 슬롯은 없다. */
@ThemePreviews
@Composable
private fun MissionCardForfeitedPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            MissionCard(
                label = "우건의 미션",
                mission = "책 30페이지 읽기",
                pill = MissionPill.Forfeited,
                missionDimmed = true,
            )
        }
    }
}

/** 시작 대기 · 아직 수락하지 않음 — 본문이 자리표시자로 남고 응답 pill 이 붙는다. */
@ThemePreviews
@Composable
private fun MissionCardMissionNotSetPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            MissionCard(
                label = "우건의 미션",
                mission = null,
                pill = MissionPill.Response(ParticipantResponse.WAITING, isChallenger = false),
            )
        }
    }
}

/** 시작 대기 · 신청자 — `신청 · 서명`. */
@ThemePreviews
@Composable
private fun MissionCardChallengerSignedPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            MissionCard(
                label = "나의 미션",
                mission = "오늘 운동 1시간 하기",
                pill = MissionPill.Response(ParticipantResponse.SIGNED, isChallenger = true),
            )
        }
    }
}
