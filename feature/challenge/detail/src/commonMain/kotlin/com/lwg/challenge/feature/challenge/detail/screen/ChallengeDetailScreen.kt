package com.lwg.challenge.feature.challenge.detail.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.components.button.ChallengeTextButton
import com.lwg.challenge.designsystem.components.button.IconTextButton
import com.lwg.challenge.designsystem.components.button.IconTextButtonStyle
import com.lwg.challenge.designsystem.components.button.LoadingIconButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.VerificationStatus
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeDetail
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.domain.model.challenge.ChallengeParticipant
import com.lwg.challenge.domain.model.challenge.Contract
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.domain.model.signature.SignaturePoint
import com.lwg.challenge.domain.model.signature.SignatureStroke
import com.lwg.challenge.domain.model.verification.VerificationResult
import com.lwg.challenge.feature.challenge.detail.component.GroupResultCard
import com.lwg.challenge.feature.challenge.detail.component.MissionCard
import com.lwg.challenge.feature.challenge.detail.component.OathSummaryCard
import com.lwg.challenge.feature.challenge.detail.component.ParticipationCard
import com.lwg.challenge.feature.challenge.detail.component.PartyAvatarRow
import com.lwg.challenge.feature.challenge.detail.component.RejectionReasonText
import com.lwg.challenge.feature.challenge.detail.component.StartNowBar
import com.lwg.challenge.feature.challenge.detail.component.VerificationPhoto
import com.lwg.challenge.feature.challenge.detail.component.VersusParties
import com.lwg.challenge.feature.challenge.detail.component.VsHeaderCard
import com.lwg.challenge.feature.challenge.detail.contract.ChallengeDetailUiState
import com.lwg.challenge.feature.challenge.detail.contract.FORFEIT_ENTRY_TEXT
import com.lwg.challenge.feature.challenge.detail.contract.HeadlineDisplay
import com.lwg.challenge.feature.challenge.detail.contract.HeadlineTone
import com.lwg.challenge.feature.challenge.detail.contract.MyMissionSlot
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

private const val VERIFY_CTA_TEXT = "인증하기"
private const val RETAKE_CTA_TEXT = "다시 찍기"

private val PREVIEW_VERIFIED_AT = LocalDateTime(2026, 1, 1, 9, 30, 0)
private val PREVIEW_SIGNED_AT = LocalDateTime(2025, 12, 31, 21, 0, 0)

private val CtaFooterSpacing = 16.dp
private val PhotoFooterSpacing = 12.dp

private val RejectionReasonSpacing = 8.dp

@Composable
internal fun ChallengeDetailScreen(
    uiState: ChallengeDetailUiState.Data,
    onVerifyClick: () -> Unit,
    onForfeitClick: () -> Unit,
    onStartNowClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    var startNowBarHeight by remember { mutableStateOf(0.dp) }

    Box(modifier = modifier.fillMaxSize()) {
        ChallengeDetailBody(
            uiState = uiState,
            onVerifyClick = onVerifyClick,
            onForfeitClick = onForfeitClick,
            bottomInset = startNowBarHeight,
        )

        if (uiState.canStartNow) {
            StartNowBar(
                summaryText = uiState.startNowSummaryText,
                buttonText = uiState.startNowButtonText,
                loading = uiState.isStarting,
                onClick = onStartNowClick,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { startNowBarHeight = with(density) { it.height.toDp() } },
            )
        }
    }
}

/** @param bottomInset 하단 고정 바가 가리는 높이. 바가 없으면 여백도 더하지 않는다. */
@Composable
private fun ChallengeDetailBody(
    uiState: ChallengeDetailUiState.Data,
    onVerifyClick: () -> Unit,
    onForfeitClick: () -> Unit,
    bottomInset: Dp,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        VsHeaderCard(
            headlineText = uiState.headline.text,
            headlineTone = uiState.headline.tone,
            payoutText = uiState.myPayoutText,
            isPayoutPositive = uiState.isMyPayoutPositive,
            forfeitText = uiState.forfeitNoticeText,
        ) {
            if (uiState.isGroupLayout) {
                PartyAvatarRow(parties = uiState.parties, nameOf = uiState::displayNameOf)
            } else {
                VersusParties(
                    me = uiState.me,
                    opponent = uiState.versusOpponent,
                    nameOf = uiState::displayNameOf,
                )
            }
        }

        if (uiState.isPending) {
            ParticipationCard(
                participants = uiState.detail.participants,
                countText = uiState.participationCountText,
                rejectRuleText = uiState.rejectRuleText,
                startConditionText = uiState.startConditionText,
                nameOf = uiState::displayNameOf,
                isRejected = uiState::isRejected,
            )
        }

        uiState.groupResult?.let { result ->
            GroupResultCard(result = result, nameOf = uiState::displayNameOf, payoutOf = uiState::groupPayoutTextOf)
        }

        uiState.parties.forEach { participant ->
            if (participant.isMe) {
                MyMissionCard(uiState = uiState, onVerifyClick = onVerifyClick)
            } else {
                OtherMissionCard(uiState = uiState, participant = participant)
            }
        }

        OathSummaryCard(
            betText = uiState.betText,
            potLabel = uiState.potLabelText,
            potText = uiState.potText,
            deadlineText = uiState.deadlineAbsoluteText,
            ruleSentence = uiState.detail.ruleSentence,
            settlementSentence = uiState.detail.settlementSentence,
            contract = uiState.detail.contract,
            signers = uiState.parties,
            showChallengerCrown = uiState.isGroupLayout,
            rejectedNicknames = uiState.rejectedNicknames,
        )
        if (uiState.canForfeit) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                ChallengeTextButton(
                    text = FORFEIT_ENTRY_TEXT,
                    onClick = onForfeitClick,
                    enabled = !uiState.isForfeiting,
                    color = ChallengeTheme.colorScheme.error,
                )
            }
        }

        if (uiState.canStartNow) {
            VerticalSpacer(bottomInset)
        }
    }
}

@Composable
private fun MyMissionCard(
    uiState: ChallengeDetailUiState.Data,
    onVerifyClick: () -> Unit,
) {
    val me = uiState.me
    val myVerification = me.verification

    MissionCard(
        label = uiState.missionLabelOf(me),
        mission = me.mission,
        pill = uiState.missionPillOf(me),
        missionDimmed = me.forfeited,
        footerSpacing = when (uiState.myMissionSlot) {
            MyMissionSlot.MY_PHOTO,
            MyMissionSlot.MY_PHOTO_WITH_RETAKE,
            -> PhotoFooterSpacing

            MyMissionSlot.VERIFY_CTA, MyMissionSlot.NONE -> CtaFooterSpacing
        },
        footer = when (uiState.myMissionSlot) {
            MyMissionSlot.VERIFY_CTA -> {
                {
                    LoadingIconButton(
                        text = VERIFY_CTA_TEXT,
                        icon = Icons.Filled.PhotoCamera,
                        enabled = true,
                        loading = false,
                        onClick = onVerifyClick,
                    )
                }
            }

            MyMissionSlot.MY_PHOTO -> {
                {
                    myVerification?.let { verification ->
                        VerificationPhoto(
                            status = verification.status,
                            photoUrl = verification.photoUrl,
                            cacheKey = uiState.myPhotoCacheKey,
                            photoDeleted = uiState.myPhotoDeleted,
                        )
                    }
                    uiState.myAiReasonText?.let { reasonText ->
                        VerticalSpacer(RejectionReasonSpacing)
                        RejectionReasonText(text = reasonText)
                    }
                }
            }
            MyMissionSlot.MY_PHOTO_WITH_RETAKE -> {
                {
                    myVerification?.let { verification ->
                        VerificationPhoto(
                            status = verification.status,
                            photoUrl = verification.photoUrl,
                            cacheKey = uiState.myPhotoCacheKey,
                            photoDeleted = uiState.myPhotoDeleted,
                        )
                    }
                    VerticalSpacer(12.dp)
                    IconTextButton(
                        text = RETAKE_CTA_TEXT,
                        icon = Icons.Filled.PhotoCamera,
                        onClick = onVerifyClick,
                        modifier = Modifier.fillMaxWidth(),
                        style = IconTextButtonStyle.Outlined,
                        textStyle = ChallengeTheme.typography.bold16,
                    )
                }
            }

            MyMissionSlot.NONE -> null
        },
    )
}

@Composable
private fun OtherMissionCard(
    uiState: ChallengeDetailUiState.Data,
    participant: ChallengeParticipant,
) {
    MissionCard(
        label = uiState.missionLabelOf(participant),
        mission = participant.mission,
        pill = uiState.missionPillOf(participant),
        missionDimmed = participant.forfeited,
        footerSpacing = PhotoFooterSpacing,
        footer = if (uiState.showPhotoSlotOf(participant)) {
            {
                participant.verification?.let { verification ->
                    VerificationPhoto(
                        status = verification.status,
                        photoUrl = verification.photoUrl,
                        cacheKey = uiState.photoCacheKeyOf(participant),
                        photoDeleted = uiState.photoDeletedOf(participant),
                    )
                }
                uiState.aiReasonTextOf(participant)?.let { reasonText ->
                    VerticalSpacer(RejectionReasonSpacing)
                    RejectionReasonText(text = reasonText)
                }
            }
        } else {
            null
        },
    )
}

/** IN_PROGRESS / 양측 미인증 — 내 카드에 인증 CTA, 상대 카드에 "아직 인증하지 않았어요", 기권 진입점. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenPendingPreview() {
    PreviewContainer {
        ChallengeDetailScreen(
            uiState = previewData(),
            onVerifyClick = {},
            onForfeitClick = {},
            onStartNowClick = {},
        )
    }
}

/** IN_PROGRESS · 내가 인증 완료 — 내 사진 아래에 Outlined "다시 찍기" 가 붙는다. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenVerifiedWithRetakePreview() {
    PreviewContainer {
        ChallengeDetailScreen(
            uiState = previewData(
                participants = previewPair(
                    myVerification = previewVerification(VerificationStatus.VERIFIED, "https://example.com/mine.jpg"),
                ),
            ),
            onVerifyClick = {},
            onForfeitClick = {},
            onStartNowClick = {},
        )
    }
}

/** 내 인증 실패 · AI 반려 — 내 사진 아래 반려 사유가 붙고 재촬영 CTA 는 없다. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenMyVerificationRejectedPreview() {
    PreviewContainer {
        ChallengeDetailScreen(
            uiState = previewData(
                headlineText = "패배",
                headlineTone = HeadlineTone.LOSE,
                participants = previewPair(
                    myVerification = previewVerification(
                        status = VerificationStatus.FAILED,
                        photoUrl = "https://example.com/mine.jpg",
                        aiReason = "책상 위 커피잔 사진으로, 미션 수행 증거로 보기 어렵습니다.",
                    ),
                    opponentVerification = previewVerification(VerificationStatus.VERIFIED, "https://example.com/theirs.jpg"),
                    myOutcome = ChallengeOutcome.LOSE,
                ),
                status = "COMPLETED",
            ),
            onVerifyClick = {},
            onForfeitClick = {},
            onStartNowClick = {},
        )
    }
}

/** 상대 인증 AI 반려 — 상대 카드는 슬롯 분기 없이 붙어 자리가 달라 따로 확인한다. 긴 사유는 줄바꿈된다. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenOpponentVerificationRejectedPreview() {
    PreviewContainer {
        ChallengeDetailScreen(
            uiState = previewData(
                headlineText = "승리",
                headlineTone = HeadlineTone.WIN,
                participants = previewPair(
                    myVerification = previewVerification(VerificationStatus.VERIFIED, "https://example.com/mine.jpg"),
                    opponentVerification = previewVerification(
                        status = VerificationStatus.FAILED,
                        photoUrl = "https://example.com/theirs.jpg",
                        aiReason = "실내에서 찍힌 책상 위 커피잔 사진으로 보이며, 미션으로 약속한 " +
                            "야외 달리기를 수행했다고 볼 만한 장면이 확인되지 않습니다.",
                    ),
                    myOutcome = ChallengeOutcome.WIN,
                ),
                status = "COMPLETED",
            ),
            onVerifyClick = {},
            onForfeitClick = {},
            onStartNowClick = {},
        )
    }
}

/** 계약서 없음 — 서명 블록만 빠진다. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenNoContractPreview() {
    PreviewContainer {
        ChallengeDetailScreen(
            uiState = previewData(contract = null),
            onVerifyClick = {},
            onForfeitClick = {},
            onStartNowClick = {},
        )
    }
}

/** 판정 완료 · 양측 패배. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenBothLosePreview() {
    PreviewContainer {
        ChallengeDetailScreen(
            uiState = previewData(
                headlineText = "양측 패배",
                headlineTone = HeadlineTone.LOSE,
                participants = previewPair(
                    myVerification = previewVerification(VerificationStatus.FAILED),
                    opponentVerification = previewVerification(VerificationStatus.FAILED),
                    myOutcome = ChallengeOutcome.BOTH_LOSE,
                ),
                status = "COMPLETED",
            ),
            onVerifyClick = {},
            onForfeitClick = {},
            onStartNowClick = {},
        )
    }
}

/** 서명을 읽지 못한 칸 — 서명 자리가 실패 문구로 나온다. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenUnreadableSignaturePreview() {
    PreviewContainer {
        ChallengeDetailScreen(
            uiState = previewData(
                participants = listOf(
                    previewMe(),
                    previewOther(2, "우건", mission = "오늘 운동 1시간 하기", isChallenger = true)
                        .copy(signature = null),
                ),
            ),
            onVerifyClick = {},
            onForfeitClick = {},
            onStartNowClick = {},
        )
    }
}

/** 긴 미션 + 큰 폰트 — 첫 화면 안에 CTA 가 남는지 확인한다. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenLongMissionLargeFontPreview() {
    PreviewContainer(fontScale = 1.5f) {
        ChallengeDetailScreen(
            uiState = previewData(
                participants = listOf(
                    previewMe(mission = "매일 아침 6시에 일어나서 집 앞 공원 세 바퀴를 뛰고 인증 사진을 찍어 올리기"),
                    previewOther(
                        userId = 2,
                        nickname = "우건",
                        mission = "퇴근 후 카페에 들러 두 시간 동안 자격증 인강을 듣고 필기 노트 남기기",
                        isChallenger = true,
                    ),
                ),
            ),
            onVerifyClick = {},
            onForfeitClick = {},
            onStartNowClick = {},
        )
    }
}

/** 기권 요청 중 — 진입점만 잠긴다. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenForfeitingPreview() {
    PreviewContainer {
        ChallengeDetailScreen(
            uiState = previewData(isForfeiting = true),
            onVerifyClick = {},
            onForfeitClick = {},
            onStartNowClick = {},
        )
    }
}

/** 판정 완료 · 내가 기권 — "패배" 아래 "내가 기권했어요", 내 카드에 `기권` pill. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenForfeitedByMePreview() {
    PreviewContainer {
        ChallengeDetailScreen(
            uiState = previewData(
                headlineText = "패배",
                headlineTone = HeadlineTone.LOSE,
                participants = previewPair(
                    opponentVerification = previewVerification(VerificationStatus.VERIFIED, "https://example.com/theirs.jpg"),
                    myOutcome = ChallengeOutcome.LOSE,
                    meForfeited = true,
                ),
                status = "COMPLETED",
            ),
            onVerifyClick = {},
            onForfeitClick = {},
            onStartNowClick = {},
        )
    }
}

/** 판정 완료 · 상대가 기권 — "승리" 아래 "우건님이 기권했어요", 상대 아바타가 흐리다. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenForfeitedByOpponentPreview() {
    PreviewContainer {
        ChallengeDetailScreen(
            uiState = previewData(
                headlineText = "승리",
                headlineTone = HeadlineTone.WIN,
                participants = previewPair(
                    myOutcome = ChallengeOutcome.WIN,
                    opponentForfeited = true,
                ),
                status = "COMPLETED",
            ),
            onVerifyClick = {},
            onForfeitClick = {},
            onStartNowClick = {},
        )
    }
}

/** 그룹 4명 진행 중 — 아바타 한 줄, 카드 4장, 기권자 pill(헤더 안내 없음), `거절 시` + 왕관 + 거절자 줄. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenGroupInProgressPreview() {
    PreviewContainer {
        ChallengeDetailScreen(
            uiState = previewData(
                participants = previewGroup(),
                ruleSentence = PREVIEW_RULE_SENTENCE,
            ),
            onVerifyClick = {},
            onForfeitClick = {},
            onStartNowClick = {},
        )
    }
}

/** 그룹 · 판정 완료 · 전원 패배. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenGroupAllLosePreview() {
    PreviewContainer {
        ChallengeDetailScreen(
            uiState = previewData(
                headlineText = "전원 패배",
                headlineTone = HeadlineTone.LOSE,
                participants = previewGroup(
                    verification = previewVerification(VerificationStatus.FAILED),
                    outcome = ChallengeOutcome.BOTH_LOSE,
                ),
                ruleSentence = PREVIEW_RULE_SENTENCE,
                status = "COMPLETED",
            ),
            onVerifyClick = {},
            onForfeitClick = {},
            onStartNowClick = {},
        )
    }
}

/** 그룹 · 시작 대기 · 수락자 시점 — 참가 현황 + 응답 pill. 미응답자 카드는 `수락하면 정해져요`. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenGroupPendingPreview() {
    PreviewContainer {
        ChallengeDetailScreen(
            uiState = previewData(
                participants = listOf(
                    previewMe(verification = null),
                    previewOther(2, "민수", mission = "책 30쪽 읽기", verification = null),
                    previewOther(3, "지연", mission = null, verification = null)
                        .copy(response = ParticipantResponse.WAITING, signature = null, signedAt = null),
                ),
                ruleSentence = PREVIEW_RULE_SENTENCE,
                status = "PENDING",
                contract = Contract(content = "영혼의 맹세", isFinalized = false),
            ),
            onVerifyClick = {},
            onForfeitClick = {},
            onStartNowClick = {},
        )
    }
}

/** 그룹 · 시작 대기 · 신청자 · 남은 사람끼리 — 하단 고정 "지금 시작" 바. 거절자도 참가 현황에 자기 행으로 남는다. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenStartNowPreview() {
    PreviewContainer {
        ChallengeDetailScreen(
            uiState = previewData(
                participants = listOf(
                    previewMe(verification = null).copy(isChallenger = true),
                    previewOther(2, "민수", mission = "책 30쪽 읽기", verification = null),
                    previewOther(3, "지연", mission = null, verification = null)
                        .copy(response = ParticipantResponse.WAITING, signature = null, signedAt = null),
                    previewOther(4, "현우", mission = null, verification = null)
                        .copy(response = ParticipantResponse.WAITING, signature = null, signedAt = null),
                    previewOther(5, "소영", mission = null, verification = null)
                        .copy(response = ParticipantResponse.REJECTED, signature = null, signedAt = null),
                ),
                ruleSentence = PREVIEW_RULE_SENTENCE,
                status = "PENDING",
                contract = Contract(content = "영혼의 맹세", isFinalized = false),
                canStartNow = true,
            ),
            onVerifyClick = {},
            onForfeitClick = {},
            onStartNowClick = {},
        )
    }
}

/** 1:1 보낸 도전장 · 시작 대기 — 참가 현황 두 줄, 바 없음. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenOneOnOneSentPreview() {
    PreviewContainer {
        ChallengeDetailScreen(
            uiState = previewData(
                participants = listOf(
                    previewMe(verification = null).copy(isChallenger = true),
                    previewOther(2, "수아", mission = null, verification = null)
                        .copy(response = ParticipantResponse.WAITING, signature = null, signedAt = null),
                ),
                status = "PENDING",
                contract = Contract(content = "영혼의 맹세", isFinalized = false),
            ),
            onVerifyClick = {},
            onForfeitClick = {},
            onStartNowClick = {},
        )
    }
}

/** 그룹 · 판정 완료 · 승패 갈림 — 헤더 아래 결과 카드, 진 사람 칸의 기권자에 `기권`. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenGroupWinLosePreview() {
    PreviewContainer {
        ChallengeDetailScreen(
            uiState = previewData(
                headlineText = "승리",
                headlineTone = HeadlineTone.WIN,
                participants = listOf(
                    previewMe(
                        verification = previewVerification(VerificationStatus.VERIFIED, "https://example.com/mine.jpg"),
                        outcome = ChallengeOutcome.WIN,
                    ),
                    previewOther(
                        userId = 2,
                        nickname = "민수",
                        mission = "책 30쪽 읽기",
                        isChallenger = true,
                        verification = previewVerification(VerificationStatus.VERIFIED, "https://example.com/minsu.jpg"),
                        outcome = ChallengeOutcome.WIN,
                    ),
                    previewOther(
                        userId = 3,
                        nickname = "지연",
                        mission = "물 2리터 마시기",
                        verification = previewVerification(VerificationStatus.FAILED),
                        outcome = ChallengeOutcome.LOSE,
                    ),
                    previewOther(
                        userId = 4,
                        nickname = "현우",
                        mission = "만보 걷기",
                        outcome = ChallengeOutcome.LOSE,
                        forfeited = true,
                    ),
                ),
                ruleSentence = PREVIEW_RULE_SENTENCE,
                status = "COMPLETED",
            ),
            onVerifyClick = {},
            onForfeitClick = {},
            onStartNowClick = {},
        )
    }
}

@Composable
private fun PreviewContainer(
    fontScale: Float = 1f,
    content: @Composable () -> Unit,
) {
    ChallengeTheme {
        // KMP @Preview 에는 fontScale 파라미터가 없어 밀도를 직접 바꾼다.
        CompositionLocalProvider(
            LocalDensity provides Density(
                density = LocalDensity.current.density,
                fontScale = fontScale,
            ),
        ) {
            Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
                content()
            }
        }
    }
}

private const val PREVIEW_RULE_SENTENCE = "거절하거나 시작 전까지 응답하지 않은 사람은 빠지고, 남은 사람끼리 맹세를 지킨다."

private fun previewSignature() = Signature(
    strokes = listOf(
        SignatureStroke(
            listOf(
                SignaturePoint(120, 620),
                SignaturePoint(300, 360),
                SignaturePoint(480, 640),
                SignaturePoint(700, 400),
            ),
        ),
    ),
)

private fun previewVerification(
    status: VerificationStatus = VerificationStatus.PENDING,
    photoUrl: String? = null,
    aiReason: String? = null,
) = VerificationResult(
    status = status,
    photoUrl = photoUrl,
    verifiedAt = PREVIEW_VERIFIED_AT,
    photoDeleted = false,
    aiReason = aiReason,
)

private fun previewMe(
    mission: String? = "책 30페이지 읽기",
    verification: VerificationResult? = previewVerification(),
    outcome: ChallengeOutcome? = null,
    forfeited: Boolean = false,
) = ChallengeParticipant(
    userId = 1L,
    nickname = "이우건",
    profileImageUrl = null,
    isMe = true,
    isChallenger = false,
    response = ParticipantResponse.SIGNED,
    mission = mission,
    signature = previewSignature(),
    signedAt = PREVIEW_SIGNED_AT,
    forfeited = forfeited,
    outcome = outcome,
    verification = verification,
    payout = null,
)

private fun previewOther(
    userId: Long,
    nickname: String,
    mission: String?,
    isChallenger: Boolean = false,
    verification: VerificationResult? = previewVerification(),
    outcome: ChallengeOutcome? = null,
    forfeited: Boolean = false,
) = ChallengeParticipant(
    userId = userId,
    nickname = nickname,
    profileImageUrl = null,
    isMe = false,
    isChallenger = isChallenger,
    response = ParticipantResponse.SIGNED,
    mission = mission,
    signature = previewSignature(),
    signedAt = PREVIEW_SIGNED_AT,
    forfeited = forfeited,
    outcome = outcome,
    verification = verification,
    payout = null,
)

private fun previewPair(
    myVerification: VerificationResult? = previewVerification(),
    opponentVerification: VerificationResult? = previewVerification(),
    myOutcome: ChallengeOutcome? = null,
    meForfeited: Boolean = false,
    opponentForfeited: Boolean = false,
) = listOf(
    previewMe(verification = myVerification, outcome = myOutcome, forfeited = meForfeited),
    previewOther(
        userId = 2,
        nickname = "우건",
        mission = "오늘 운동 1시간 하기",
        isChallenger = true,
        verification = opponentVerification,
        forfeited = opponentForfeited,
    ),
)

private fun previewGroup(
    verification: VerificationResult? = previewVerification(),
    outcome: ChallengeOutcome? = null,
) = listOf(
    previewMe(verification = verification, outcome = outcome),
    previewOther(2, "민수", "책 30쪽 읽기", isChallenger = true, verification = verification, outcome = outcome),
    previewOther(
        userId = 3,
        nickname = "지연",
        mission = "물 2리터 마시기",
        verification = previewVerification(),
        outcome = ChallengeOutcome.LOSE,
        forfeited = true,
    ),
    previewOther(
        userId = 4,
        nickname = "현우",
        mission = "만보 걷기",
        verification = previewVerification(VerificationStatus.VERIFIED, "https://example.com/hyunwoo.jpg"),
        outcome = outcome,
    ),
    previewOther(5, "소영", mission = null, verification = null)
        .copy(response = ParticipantResponse.REJECTED, signature = null, signedAt = null),
)

private fun previewData(
    participants: List<ChallengeParticipant> = previewPair(),
    contract: Contract? = Contract(content = "영혼의 맹세", isFinalized = true),
    ruleSentence: String? = null,
    status: String = "IN_PROGRESS",
    headlineText: String = "남은 시간: 5시간 32분",
    headlineTone: HeadlineTone = HeadlineTone.URGENT,
    isForfeiting: Boolean = false,
    canStartNow: Boolean = false,
) = ChallengeDetailUiState.Data(
    detail = ChallengeDetail(
        challengeId = 1L,
        status = status,
        challengeDate = LocalDate(2026, 7, 28),
        deadline = LocalDateTime(2026, 7, 29, 0, 0, 0),
        bet = Bet.Text("커피 사기"),
        pot = null,
        ruleSentence = ruleSentence,
        settlementSentence = null,
        canStartNow = canStartNow,
        participants = participants,
        contract = contract,
    ),
    headline = HeadlineDisplay(text = headlineText, tone = headlineTone),
    isForfeiting = isForfeiting,
    isStarting = false,
)
