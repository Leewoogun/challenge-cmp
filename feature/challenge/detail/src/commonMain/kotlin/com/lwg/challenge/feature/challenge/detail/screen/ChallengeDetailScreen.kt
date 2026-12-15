package com.lwg.challenge.feature.challenge.detail.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Info
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.components.button.ChallengeTextButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.VerificationStatus
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeDetail
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.domain.model.challenge.ChallengeParticipant
import com.lwg.challenge.domain.model.challenge.Contract
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.challenge.PointTransfer
import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.domain.model.signature.SignaturePoint
import com.lwg.challenge.domain.model.signature.SignatureStroke
import com.lwg.challenge.domain.model.verification.VerificationResult
import com.lwg.challenge.feature.challenge.detail.component.ContractFoldCard
import com.lwg.challenge.feature.challenge.detail.component.CancelledHero
import com.lwg.challenge.feature.challenge.detail.component.DetailPrimaryActionBar
import com.lwg.challenge.feature.challenge.detail.component.GroupResultCard
import com.lwg.challenge.feature.challenge.detail.component.MissionCard
import com.lwg.challenge.feature.challenge.detail.component.ParticipantRowsCard
import com.lwg.challenge.feature.challenge.detail.component.PartyAvatarRow
import com.lwg.challenge.feature.challenge.detail.component.PendingHero
import com.lwg.challenge.feature.challenge.detail.component.ProgressHero
import com.lwg.challenge.feature.challenge.detail.component.RejectionReasonText
import com.lwg.challenge.feature.challenge.detail.component.VerificationPhoto
import com.lwg.challenge.feature.challenge.detail.component.VersusParties
import com.lwg.challenge.feature.challenge.detail.component.VsHeaderCard
import com.lwg.challenge.feature.challenge.detail.contract.ChallengeDetailUiState
import com.lwg.challenge.feature.challenge.detail.contract.DetailHeroPhase
import com.lwg.challenge.feature.challenge.detail.contract.FORFEIT_ENTRY_TEXT
import com.lwg.challenge.feature.challenge.detail.contract.HeadlineDisplay
import com.lwg.challenge.feature.challenge.detail.contract.HeadlineTone
import com.lwg.challenge.feature.challenge.detail.contract.MY_MISSION_LABEL
import com.lwg.challenge.ui.components.ChallengeRulesEntryButton
import com.lwg.challenge.ui.components.ChallengeRulesSheet
import com.lwg.challenge.ui.components.ledger.ThisGameTransfersCard
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

private val PREVIEW_VERIFIED_AT = LocalDateTime(2026, 1, 1, 9, 30, 0)
private val PREVIEW_SIGNED_AT = LocalDateTime(2025, 12, 31, 21, 0, 0)

private val PhotoFooterSpacing = 12.dp

private val RejectionReasonSpacing = 8.dp

private val BodyBottomPadding = 32.dp

@Composable
internal fun ChallengeDetailScreen(
    uiState: ChallengeDetailUiState.Data,
    onVerifyClick: () -> Unit,
    onForfeitClick: () -> Unit,
    onStartNowClick: () -> Unit,
    onLedgerClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    var bottomBarHeight by remember { mutableStateOf(0.dp) }
    // 펼침은 화면 상태라 VM 에 두지 않는다. 항목이 스크롤로 빠져도 남도록 LazyColumn 밖에서 기억한다
    var isContractExpanded by remember { mutableStateOf(false) }
    var expandedParticipantId by remember { mutableStateOf<Long?>(null) }
    var isRulesSheetVisible by rememberSaveable { mutableStateOf(false) }
    val primaryAction = uiState.primaryAction

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = BodyBottomPadding + if (primaryAction != null) bottomBarHeight else 0.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "hero") {
                DetailHeroBlock(uiState = uiState)
            }

            uiState.groupResult?.let { result ->
                item(key = "groupResult") {
                    GroupResultCard(
                        result = result,
                        nameOf = uiState::displayNameOf,
                    )
                }
            }

            if (uiState.isThisGameTransfersVisible) {
                item(key = "thisGameTransfers") {
                    ThisGameTransfersCard(
                        transfers = uiState.detail.myTransfers,
                        onLedgerClick = onLedgerClick,
                    )
                }
            }

            // 진입점은 계약서에 딸린 링크라 같은 item 으로 묶어 만들기·수락과 같은 간격(4)을 둔다
            item(key = "contract") {
                Column {
                    ContractFoldCard(
                        summaryText = uiState.contractSummaryText,
                        expanded = isContractExpanded,
                        onToggle = { isContractExpanded = !isContractExpanded },
                        betText = uiState.betText,
                        potText = uiState.potText,
                        deadlineText = uiState.deadlineAbsoluteText,
                        contract = uiState.detail.contract,
                        signers = uiState.parties,
                        showChallengerCrown = uiState.isGroupLayout,
                        rejectedNicknames = uiState.rejectedNicknames,
                    )
                    if (uiState.isRulesEntryVisible) {
                        VerticalSpacer(4.dp)
                        ChallengeRulesEntryButton(onClick = { isRulesSheetVisible = true })
                    }
                }
            }

            if (uiState.isMyMissionVisible) {
                item(key = "myMission") {
                    MyMissionCard(uiState = uiState)
                }
            }

            if (uiState.isParticipantRowsVisible) {
                item(key = "participants") {
                    ParticipantRowsCard(
                        title = uiState.participantRowsTitle,
                        countText = uiState.participantRowsCountText,
                        participants = uiState.participantRows,
                        expandedParticipantId = expandedParticipantId,
                        onToggle = { userId ->
                            expandedParticipantId = if (expandedParticipantId == userId) null else userId
                        },
                        nameOf = uiState::displayNameOf,
                        missionTextOf = uiState::rowMissionTextOf,
                        pillOf = uiState::missionPillOf,
                        isRejected = uiState::isRejected,
                        isAvatarDimmed = uiState::isAvatarDimmed,
                        isExpandable = uiState::isParticipantExpandable,
                    ) { participant ->
                        ParticipantPhoto(uiState = uiState, participant = participant)
                    }
                }
            }

            if (uiState.isForfeitVisible) {
                item(key = "forfeit") {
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
            }
        }

        primaryAction?.let { action ->
            DetailPrimaryActionBar(
                action = action,
                startNowButtonText = uiState.startNowButtonText,
                isStarting = uiState.isStarting,
                onStartNowClick = onStartNowClick,
                onVerifyClick = onVerifyClick,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { bottomBarHeight = with(density) { it.height.toDp() } },
            )
        }
    }

    if (isRulesSheetVisible) {
        ChallengeRulesSheet(
            isGroup = uiState.isGroupLayout,
            isPointBet = uiState.isPointBet,
            onDismiss = { isRulesSheetVisible = false },
        )
    }
}

@Composable
private fun DetailHeroBlock(uiState: ChallengeDetailUiState.Data) {
    when (uiState.heroPhase) {
        DetailHeroPhase.PENDING -> PendingHero(
            labelText = uiState.heroLabelText,
            signedCountText = uiState.signedCountText,
            startConditionText = uiState.startConditionText,
            deadlineText = uiState.heroDeadlineText,
        )

        DetailHeroPhase.IN_PROGRESS,
        DetailHeroPhase.AWAITING_JUDGEMENT,
        -> ProgressHero(
            labelText = uiState.heroLabelText,
            remainingText = uiState.heroRemainingText,
            chip = uiState.myProgressChip,
            deadlineText = uiState.heroDeadlineText,
        )

        DetailHeroPhase.CANCELLED,
        DetailHeroPhase.EXPIRED,
        DetailHeroPhase.UNKNOWN_ENDED,
        -> CancelledHero(
            labelText = uiState.heroLabelText,
            headlineText = uiState.cancelledHeadlineText,
            refundText = uiState.refundText,
            deadlineText = uiState.heroDeadlineText,
            icon = when (uiState.heroPhase) {
                DetailHeroPhase.EXPIRED -> Icons.Filled.EventBusy
                DetailHeroPhase.CANCELLED -> Icons.Filled.Block
                else -> Icons.Filled.Info
            },
        )

        DetailHeroPhase.RESULT -> VsHeaderCard(
            headlineText = uiState.headline.text,
            headlineTone = uiState.headline.tone,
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
    }
}

@Composable
private fun MyMissionCard(uiState: ChallengeDetailUiState.Data) {
    val me = uiState.me

    MissionCard(
        label = MY_MISSION_LABEL,
        mission = me.mission,
        pill = uiState.missionPillOf(me),
        missionDimmed = me.forfeited,
        footerSpacing = PhotoFooterSpacing,
        footer = if (uiState.isMyPhotoVisible) {
            { ParticipantPhoto(uiState = uiState, participant = me) }
        } else {
            null
        },
    )
}

@Composable
private fun ParticipantPhoto(
    uiState: ChallengeDetailUiState.Data,
    participant: ChallengeParticipant,
) {
    participant.verification?.let { verification ->
        VerificationPhoto(
            status = verification.status,
            photoUrl = verification.photoUrl,
            cacheKey = uiState.photoCacheKeyOf(participant),
            photoDeleted = uiState.photoDeletedOf(participant),
            contentDescription = uiState.photoDescriptionOf(participant),
        )
    }
    uiState.aiReasonTextOf(participant)?.let { reasonText ->
        VerticalSpacer(RejectionReasonSpacing)
        RejectionReasonText(text = reasonText)
    }
}

/** 1:1 진행 중 · 인증 전 — 히어로 남은 시간 + `아직 인증 전이에요`, 하단 바 인증하기, 맨 아래 기권. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenInProgressPreview() {
    PreviewScreen(uiState = previewData())
}

/** 1:1 진행 중 · 인증 완료 — 내 카드에 사진, 하단 바 Outlined 다시 찍기, 기권 없음. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenVerifiedWithRetakePreview() {
    PreviewScreen(
        uiState = previewData(
            participants = previewPair(
                myVerification = previewVerification(VerificationStatus.VERIFIED, "https://example.com/mine.jpg"),
                opponentVerification = previewVerification(VerificationStatus.VERIFIED, "https://example.com/theirs.jpg"),
            ),
        ),
    )
}

/** 진행 중인데 마감 지남 — 히어로 `판정 대기 중`, 하단 바·기권 모두 없음. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenDeadlinePassedPreview() {
    PreviewScreen(uiState = previewData(headline = previewDeadlinePassedHeadline))
}

/** 1:1 포인트 진행 중 — 계약서 요약이 `1인당 · 판돈`, 규칙 창은 2페이지. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenPointInProgressPreview() {
    PreviewScreen(uiState = previewData(bet = Bet.Point(10_000), pot = 20_000))
}

/** 그룹 4명 진행 중 — 내 카드 + 함께하는 사람 행(기권자 pill, 사진 있는 행만 chevron). */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenGroupInProgressPreview() {
    PreviewScreen(uiState = previewData(participants = previewGroup()))
}

/** 그룹 포인트 진행 중 · 내가 기권 — 서버 outcome 이 LOSE 여도 `패배` 대신 `기권했어요` 칩, 바·기권 없음. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenGroupForfeitedByMePreview() {
    PreviewScreen(
        uiState = previewData(
            participants = previewGroup(meForfeited = true),
            bet = Bet.Point(10_000),
            pot = 40_000,
        ),
    )
}

/** 1:1 보낸 도전장 · 시작 대기 — 서명 현황 히어로, 참가 현황 행 2줄, 바 없음. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenOneOnOnePendingPreview() {
    PreviewScreen(
        uiState = previewData(
            participants = listOf(
                previewMe(verification = null).copy(isChallenger = true),
                previewOther(2, "수아", mission = null, verification = null)
                    .copy(response = ParticipantResponse.WAITING, signature = null, signedAt = null),
            ),
            status = "PENDING",
            contract = Contract(content = "영혼의 맹세", isFinalized = false),
        ),
    )
}

/** 그룹 · 시작 대기 · 수락자 시점 — 참가 현황에 나 포함 전원, 바 없음. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenGroupPendingPreview() {
    PreviewScreen(
        uiState = previewData(
            participants = listOf(
                previewMe(verification = null),
                previewOther(2, "민수", mission = "책 30쪽 읽기", isChallenger = true, verification = null),
                previewOther(3, "지연", mission = null, verification = null)
                    .copy(response = ParticipantResponse.WAITING, signature = null, signedAt = null),
            ),
            status = "PENDING",
            contract = Contract(content = "영혼의 맹세", isFinalized = false),
        ),
    )
}

/** 그룹 포인트 · 시작 대기 · 신청자 — 하단 바 `지금 n명으로 시작`, 거절자도 행으로 남는다. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenStartNowPreview() {
    PreviewScreen(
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
            status = "PENDING",
            contract = Contract(content = "영혼의 맹세", isFinalized = false),
            canStartNow = true,
            bet = Bet.Point(10_000),
            pot = 20_000,
        ),
    )
}

/** 1:1 포인트 완료 · 승리 — 결과 헤더엔 받은 포인트가 없고 바로 아래 "이 판에서 오간 돈"(원). */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenPointWinPreview() {
    PreviewScreen(
        uiState = previewData(
            headline = HeadlineDisplay(text = "승리", tone = HeadlineTone.WIN, isDeadlinePassed = true),
            participants = previewPair(
                myVerification = previewVerification(VerificationStatus.VERIFIED, "https://example.com/mine.jpg"),
                opponentVerification = previewVerification(VerificationStatus.FAILED),
                myOutcome = ChallengeOutcome.WIN,
                myPayout = 20_000,
            ),
            status = "COMPLETED",
            bet = Bet.Point(10_000),
            pot = 20_000,
            myTransfers = listOf(PointTransfer(UserBrief(userId = 2, nickname = "우건", profileImageUrl = null), 10_000)),
        ),
    )
}

/** 1:1 포인트 완료 · 무승부 — 오간 돈이 없어 카드에 `주고받을 돈이 없어요` 한 줄. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenPointDrawNoTransfersPreview() {
    PreviewScreen(
        uiState = previewData(
            headline = HeadlineDisplay(text = "무승부", tone = HeadlineTone.DRAW, isDeadlinePassed = true),
            participants = previewPair(myOutcome = ChallengeOutcome.DRAW),
            status = "COMPLETED",
            bet = Bet.Point(10_000),
            pot = 20_000,
        ),
    )
}

/** 완료 · 내 인증 AI 반려 — 내 사진 아래 반려 사유. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenMyVerificationRejectedPreview() {
    PreviewScreen(
        uiState = previewData(
            headline = HeadlineDisplay(text = "패배", tone = HeadlineTone.LOSE, isDeadlinePassed = true),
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
    )
}

/** 완료 · 상대가 기권 — "승리" 아래 "우건님이 기권했어요", 상대 행 `기권` pill. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenForfeitedByOpponentPreview() {
    PreviewScreen(
        uiState = previewData(
            headline = HeadlineDisplay(text = "승리", tone = HeadlineTone.WIN, isDeadlinePassed = true),
            participants = previewPair(myOutcome = ChallengeOutcome.WIN, opponentForfeited = true),
            status = "COMPLETED",
        ),
    )
}

/** 완료인데 내 결과가 아직 없음 — 칩 없는 판정 대기 히어로. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenCompletedAwaitingPreview() {
    PreviewScreen(
        uiState = previewData(
            headline = previewDeadlinePassedHeadline,
            status = "COMPLETED",
        ),
    )
}

/** 그룹 포인트 완료 · 승패 갈림 — 결과 헤더 → 결과 카드 → 이 판에서 오간 돈 → 계약서 → 내 카드 → 행. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenGroupWinLosePreview() {
    PreviewScreen(
        uiState = previewData(
            headline = HeadlineDisplay(text = "승리", tone = HeadlineTone.WIN, isDeadlinePassed = true),
            participants = listOf(
                previewMe(
                    verification = previewVerification(VerificationStatus.VERIFIED, "https://example.com/mine.jpg"),
                    outcome = ChallengeOutcome.WIN,
                ).copy(payout = 20_000),
                previewOther(
                    userId = 2,
                    nickname = "민수",
                    mission = "책 30쪽 읽기",
                    isChallenger = true,
                    verification = previewVerification(VerificationStatus.VERIFIED, "https://example.com/minsu.jpg"),
                    outcome = ChallengeOutcome.WIN,
                ).copy(payout = 20_000),
                previewOther(
                    userId = 3,
                    nickname = "지연",
                    mission = "물 2리터 마시기",
                    verification = previewVerification(VerificationStatus.FAILED),
                    outcome = ChallengeOutcome.LOSE,
                ).copy(payout = 0),
                previewOther(
                    userId = 4,
                    nickname = "현우",
                    mission = "만보 걷기",
                    outcome = ChallengeOutcome.LOSE,
                    forfeited = true,
                ).copy(payout = 0),
            ),
            status = "COMPLETED",
            bet = Bet.Point(10_000),
            pot = 40_000,
            myTransfers = listOf(
                PointTransfer(UserBrief(userId = 3, nickname = "지연", profileImageUrl = null), 5_000),
                PointTransfer(UserBrief(userId = 4, nickname = "현우", profileImageUrl = null), 5_000),
            ),
        ),
    )
}

/** 그룹 텍스트 완료 · 전원 패배. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenGroupAllLosePreview() {
    PreviewScreen(
        uiState = previewData(
            headline = HeadlineDisplay(text = "전원 패배", tone = HeadlineTone.LOSE, isDeadlinePassed = true),
            participants = previewGroup(
                verification = previewVerification(VerificationStatus.FAILED),
                outcome = ChallengeOutcome.BOTH_LOSE,
            ),
            status = "COMPLETED",
        ),
    )
}

/** 계약서 없음 — 접힌 행은 그대로, 펼치면 서명 블록만 빠진다. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenNoContractPreview() {
    PreviewScreen(uiState = previewData(contract = null))
}

/** 기권 요청 중 — 맨 아래 기권 진입점만 잠긴다. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenForfeitingPreview() {
    PreviewScreen(uiState = previewData(isForfeiting = true))
}

/** 1:1 파기 · 신청자 시점 — 하단 바·기권·규칙·내 카드 없음, 참가 현황에 응답 칩. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenCancelled1v1Preview() {
    PreviewScreen(
        uiState = previewData(
            participants = listOf(
                previewMe(verification = null).copy(isChallenger = true),
                previewOther(2, "수아", mission = null, verification = null)
                    .copy(response = ParticipantResponse.REJECTED, signature = null, signedAt = null),
            ),
            status = "REJECTED",
            contract = Contract(content = "영혼의 맹세", isFinalized = false),
        ),
    )
}

/** 그룹 포인트 파기 · 서명한 나 — 환불 줄, 계약서 요약에 판돈 없음. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenCancelledGroupPointPreview() {
    PreviewScreen(
        uiState = previewData(
            participants = listOf(
                previewMe(verification = null),
                previewOther(2, "민수", mission = "책 30쪽 읽기", isChallenger = true, verification = null),
                previewOther(3, "지연", mission = null, verification = null)
                    .copy(response = ParticipantResponse.REJECTED, signature = null, signedAt = null),
                previewOther(4, "현우", mission = null, verification = null)
                    .copy(response = ParticipantResponse.REJECTED, signature = null, signedAt = null),
            ),
            status = "REJECTED",
            contract = Contract(content = "영혼의 맹세", isFinalized = false),
            bet = Bet.Point(10_000),
            pot = 20_000,
        ),
    )
}

/** 만료 · 1:1 — 마감까지 모두 응답하지 않았어요. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenExpiredPreview() {
    PreviewScreen(
        uiState = previewData(
            participants = listOf(
                previewMe(verification = null).copy(isChallenger = true),
                previewOther(2, "수아", mission = null, verification = null)
                    .copy(response = ParticipantResponse.WAITING, signature = null, signedAt = null),
            ),
            status = "EXPIRED",
            contract = Contract(content = "영혼의 맹세", isFinalized = false),
        ),
    )
}

/** 알 수 없는 상태 — 보수적으로 "진행되지 않은 챌린지예요". */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenUnknownStatusPreview() {
    PreviewScreen(
        uiState = previewData(
            participants = previewPair(),
            status = "SOME_UNKNOWN_STATUS",
        ),
    )
}

/** 긴 미션 + 큰 폰트 — 히어로 bold30 과 하단 바가 겹치지 않는지 확인한다. */
@ThemePreviews
@Composable
private fun ChallengeDetailScreenLongMissionLargeFontPreview() {
    PreviewScreen(
        fontScale = 1.5f,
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
    )
}

@Composable
private fun PreviewScreen(
    uiState: ChallengeDetailUiState.Data,
    fontScale: Float = 1f,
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
                ChallengeDetailScreen(
                    uiState = uiState,
                    onVerifyClick = {},
                    onForfeitClick = {},
                    onStartNowClick = {},
                    onLedgerClick = {},
                )
            }
        }
    }
}

private val previewInProgressHeadline = HeadlineDisplay(
    text = "5시간 32분",
    tone = HeadlineTone.URGENT,
    remainingText = "5시간 32분",
)

private val previewDeadlinePassedHeadline = HeadlineDisplay(
    text = "판정 대기 중",
    tone = HeadlineTone.NEUTRAL,
    isDeadlinePassed = true,
)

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
    myPayout: Long? = null,
    opponentForfeited: Boolean = false,
) = listOf(
    previewMe(verification = myVerification, outcome = myOutcome).copy(payout = myPayout),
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
    meForfeited: Boolean = false,
) = listOf(
    previewMe(
        verification = verification,
        outcome = if (meForfeited) ChallengeOutcome.LOSE else outcome,
        forfeited = meForfeited,
    ),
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
    status: String = "IN_PROGRESS",
    headline: HeadlineDisplay = previewInProgressHeadline,
    isForfeiting: Boolean = false,
    canStartNow: Boolean = false,
    bet: Bet = Bet.Text("커피 사기"),
    pot: Long? = null,
    myTransfers: List<PointTransfer> = emptyList(),
) = ChallengeDetailUiState.Data(
    detail = ChallengeDetail(
        challengeId = 1L,
        status = status,
        challengeDate = LocalDate(2026, 7, 28),
        deadline = LocalDateTime(2026, 7, 29, 0, 0, 0),
        bet = bet,
        pot = pot,
        ruleSentence = null,
        settlementSentence = null,
        canStartNow = canStartNow,
        participants = participants,
        contract = contract,
        myTransfers = myTransfers,
    ),
    headline = headline,
    isForfeiting = isForfeiting,
    isStarting = false,
)
