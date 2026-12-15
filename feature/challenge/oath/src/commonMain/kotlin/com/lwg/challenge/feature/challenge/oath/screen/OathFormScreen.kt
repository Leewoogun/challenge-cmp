package com.lwg.challenge.feature.challenge.oath.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.ChallengeScaffold
import com.lwg.challenge.designsystem.components.ChallengeToolTip
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.components.button.IconTextButton
import com.lwg.challenge.designsystem.components.button.IconTextButtonStyle
import com.lwg.challenge.designsystem.components.button.LoadingIconButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeDetail
import com.lwg.challenge.domain.model.challenge.ChallengeParticipant
import com.lwg.challenge.domain.model.challenge.Contract
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.domain.model.signature.SignaturePoint
import com.lwg.challenge.domain.model.signature.SignatureStroke
import com.lwg.challenge.feature.challenge.oath.contract.OathUiState
import com.lwg.challenge.ui.components.ChallengeBottomCtaBar
import com.lwg.challenge.ui.components.ChallengeRulesEntryButton
import com.lwg.challenge.ui.components.ChallengeRulesSheet
import com.lwg.challenge.ui.components.ContractCard
import com.lwg.challenge.ui.components.CtaNotice
import com.lwg.challenge.ui.components.CtaNoticeTone
import com.lwg.challenge.ui.components.InsufficientPointsCard
import com.lwg.challenge.ui.components.LabeledInputField
import com.lwg.challenge.ui.components.SignerList
import com.lwg.challenge.ui.components.signature.SignatureField
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/**
 * 계약서 확인 → 미션 입력 → 서명을 한 스크롤에 두고 거절·제출 버튼만 하단에 고정한다.
 * 서명란만 고정하면 미션 입력이 숨어 버튼이 왜 비활성인지 알 수 없다.
 * [ChallengeScaffold] 가 이미 IME 를 반영하므로 `imePadding()` 은 걸지 않는다.
 */
@Composable
internal fun OathFormScreen(
    uiState: OathUiState.Data,
    onMyMissionChange: (String) -> Unit,
    onSignatureChange: (Signature) -> Unit,
    onSubmit: () -> Unit,
    onRejectClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isSigning by remember { mutableStateOf(false) }
    var isRulesSheetVisible by rememberSaveable { mutableStateOf(false) }
    // 매 recomposition 새 List 를 넘기면 바 skipping 이 깨진다
    val notices = remember(uiState.startNoticeText, uiState.pointBalanceNoticeText, uiState.pointDeductionNoticeText) {
        listOfNotNull(uiState.startNoticeText, uiState.pointBalanceNoticeText, uiState.pointDeductionNoticeText)
            .map { CtaNotice(it, CtaNoticeTone.SECONDARY) }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                // 획을 긋는 동안 스크롤을 잠근다 — 캔버스 드래그가 스크롤로 새면 획이 끊긴다.
                .verticalScroll(rememberScrollState(), enabled = !isSigning)
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp),
        ) {
            Text(
                text = "영혼의 맹세 📜",
                style = ChallengeTheme.typography.bold20,
                color = ChallengeTheme.colorScheme.text.primary,
            )

            VerticalSpacer(4.dp)

            Text(
                text = "서명하면 고칠 수 없어요. 정말 맹세할까요?",
                style = ChallengeTheme.typography.medium14,
                color = ChallengeTheme.colorScheme.text.secondary,
            )

            VerticalSpacer(24.dp)

            // 입력 중인 미션을 실시간으로 되비춰 서명할 문서가 눈앞에서 완성되게 한다.
            ContractCard(
                opponentNickname = uiState.partyText,
                partyLabel = uiState.partyLabel,
                challengerNickname = uiState.challengerNickname,
                myMission = uiState.myMission,
                penalty = uiState.betText,
                deadlineText = uiState.deadlineText,
                extraMissionRows = uiState.missionRows,
                footer = {
                    // 내 서명은 카드 밖 패드가 받으므로 명단엔 나를 넣지 않는다. 미션은 바로 위 행에 이미 있다.
                    SignerList(
                        participants = uiState.signers,
                        showMission = false,
                        showChallengerCrown = uiState.isGroupLayout,
                        rejectedNicknames = uiState.rejectedNicknames,
                    )
                },
            )

            VerticalSpacer(4.dp)

            ChallengeRulesEntryButton(onClick = { isRulesSheetVisible = true })

            VerticalSpacer(12.dp)

            if (uiState.isPointShort) {
                InsufficientPointsCard(
                    title = "포인트가 부족해 맹세할 수 없어요",
                    requiredPointsText = uiState.requiredPointsText,
                    myPointsText = uiState.myPointsText,
                )
                VerticalSpacer(20.dp)
                return@Column
            }

            LabeledInputField(
                label = "나의 미션",
                value = uiState.myMission,
                onValueChange = onMyMissionChange,
                placeholder = "예) 책 30페이지 읽기",
                counterText = uiState.myMissionCounterText,
                counterAtMax = uiState.isMyMissionAtMax,
                imeAction = ImeAction.Done,
                readOnly = uiState.isBusy,
                labelEndContent = {
                    ChallengeToolTip(
                        title = "사진으로 인증할 수 있는 미션을 적어 주세요",
                        text = "금연·금주처럼 안 하는 것을 지키는 미션은 사진으로 증명할 수 없어요",
                    )
                },
            )

            VerticalSpacer(20.dp)

            Text(
                text = "서명란",
                style = ChallengeTheme.typography.medium12,
                color = ChallengeTheme.colorScheme.text.secondary,
            )

            VerticalSpacer(6.dp)

            SignatureField(
                signature = uiState.signature,
                onSignatureChange = onSignatureChange,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isBusy,
                onDrawingChange = { isSigning = it },
            )

            VerticalSpacer(16.dp)
        }

        if (uiState.isPointShort) {
            // 막다른 화면이 아니라는 걸 엄지 자리에서 보여 준다 — 도전장을 두고 나가거나 여기서 끝낸다
            ChallengeBottomCtaBar {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconTextButton(
                        text = "돌아가기",
                        onClick = onBackClick,
                        modifier = Modifier.weight(1f),
                        style = IconTextButtonStyle.Outlined,
                        enabled = !uiState.isBusy,
                        textStyle = ChallengeTheme.typography.bold14,
                    )
                    IconTextButton(
                        text = "거절하기",
                        icon = Icons.Filled.Close,
                        onClick = onRejectClick,
                        modifier = Modifier.weight(1f),
                        style = IconTextButtonStyle.Filled,
                        enabled = uiState.canReject,
                        textStyle = ChallengeTheme.typography.bold14,
                    )
                }
            }
        } else {
            ChallengeBottomCtaBar(notices = notices) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconTextButton(
                        text = "거절",
                        icon = Icons.Filled.Close,
                        onClick = onRejectClick,
                        modifier = Modifier.weight(1f),
                        style = IconTextButtonStyle.Outlined,
                        enabled = uiState.canReject,
                        textStyle = ChallengeTheme.typography.bold14,
                    )
                    LoadingIconButton(
                        text = "맹세한다! 🔥",
                        icon = Icons.Filled.Check,
                        enabled = uiState.canSubmit,
                        loading = uiState.isSubmitting,
                        onClick = onSubmit,
                        modifier = Modifier.weight(2f),
                    )
                }
            }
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

@ThemePreviews
@Composable
private fun OathFormScreenEmptyPreview() {
    OathFormPreviewBox(uiState = previewOathData())
}

@ThemePreviews
@Composable
private fun OathFormScreenFilledPreview() {
    OathFormPreviewBox(
        uiState = previewOathData(
            myMission = "책 30페이지 읽기",
            signature = previewSignature(),
        ),
    )
}

@ThemePreviews
@Composable
private fun OathFormScreenPointPreview() {
    OathFormPreviewBox(
        uiState = previewOathData(bet = Bet.Point(10_000), myPoints = 1_000_000),
    )
}

@ThemePreviews
@Composable
private fun OathFormScreenPointShortPreview() {
    OathFormPreviewBox(
        uiState = previewOathData(bet = Bet.Point(10_000), myPoints = 5_000),
    )
}

@ThemePreviews
@Composable
private fun OathFormScreenPointNegativeBalancePreview() {
    OathFormPreviewBox(
        uiState = previewOathData(bet = Bet.Point(10_000), myPoints = -20_000),
    )
}

@ThemePreviews
@Composable
private fun OathFormScreenSubmittingPreview() {
    OathFormPreviewBox(
        uiState = previewOathData(
            myMission = "책 30페이지 읽기",
            signature = previewSignature(),
            isSubmitting = true,
        ),
    )
}

@ThemePreviews
@Composable
private fun OathFormScreenRejectingPreview() {
    OathFormPreviewBox(
        uiState = previewOathData(myMission = "책 30페이지 읽기", isRejecting = true),
    )
}

@ThemePreviews
@Composable
private fun OathFormScreenPointShortRejectingPreview() {
    OathFormPreviewBox(
        uiState = previewOathData(bet = Bet.Point(10_000), myPoints = 5_000, isRejecting = true),
    )
}

@ThemePreviews
@Composable
private fun OathFormScreenGroupThreePreview() {
    OathFormPreviewBox(
        uiState = previewOathData(
            participants = listOf(
                previewMe,
                previewChallenger,
                previewParticipant(3, "지연"),
            ),
            ruleSentence = PREVIEW_RULE_SENTENCE,
        ),
    )
}

@ThemePreviews
@Composable
private fun OathFormScreenGroupFiveRejectedPreview() {
    OathFormPreviewBox(
        uiState = previewOathData(
            participants = listOf(
                previewMe,
                previewChallenger,
                previewParticipant(3, "지연", mission = "물 2리터 마시기", signature = previewSignature()),
                previewParticipant(4, "현우"),
                previewParticipant(5, "소영", response = ParticipantResponse.REJECTED),
            ),
            ruleSentence = PREVIEW_RULE_SENTENCE,
        ),
    )
}

@Composable
private fun OathFormPreviewBox(uiState: OathUiState.Data) {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            OathFormScreen(
                uiState = uiState,
                onMyMissionChange = {},
                onSignatureChange = {},
                onSubmit = {},
                onRejectClick = {},
                onBackClick = {},
            )
        }
    }
}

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

private val PREVIEW_NOW = LocalDateTime(2026, 7, 28, 18, 28, 0)

private const val PREVIEW_RULE_SENTENCE = "미리보기 문장 — 서버 값이 들어간다"

private fun previewParticipant(
    userId: Long,
    nickname: String,
    isMe: Boolean = false,
    isChallenger: Boolean = false,
    mission: String? = null,
    signature: Signature? = null,
    response: ParticipantResponse = if (signature == null) ParticipantResponse.WAITING else ParticipantResponse.SIGNED,
) = ChallengeParticipant(
    userId = userId,
    nickname = nickname,
    profileImageUrl = null,
    isMe = isMe,
    isChallenger = isChallenger,
    response = response,
    mission = mission,
    signature = signature,
    signedAt = PREVIEW_NOW.takeIf { signature != null },
    forfeited = false,
    outcome = null,
    verification = null,
    payout = null,
)

private val previewMe = previewParticipant(1, "나", isMe = true)

private val previewChallenger = previewParticipant(
    userId = 2,
    nickname = "우건",
    isChallenger = true,
    mission = "오늘 운동 1시간 하기",
    signature = previewSignature(),
)

private fun previewOathData(
    myMission: String = "",
    signature: Signature = Signature.Empty,
    participants: List<ChallengeParticipant> = listOf(previewMe, previewChallenger),
    ruleSentence: String? = null,
    isSubmitting: Boolean = false,
    bet: Bet = Bet.Text("커피 사기"),
    myPoints: Long? = null,
    isRejecting: Boolean = false,
) = OathUiState.Data(
    detail = ChallengeDetail(
        challengeId = 1L,
        status = "PENDING",
        challengeDate = LocalDate(2026, 7, 28),
        deadline = LocalDateTime(2026, 7, 29, 0, 0, 0),
        bet = bet,
        pot = (bet as? Bet.Point)?.amount,
        ruleSentence = ruleSentence,
        settlementSentence = PREVIEW_SETTLEMENT_SENTENCE.takeIf { bet is Bet.Point },
        canStartNow = false,
        participants = participants,
        contract = Contract(content = "영혼의 맹세", isFinalized = false),
    ),
    now = PREVIEW_NOW,
    myMission = myMission,
    signature = signature,
    isSubmitting = isSubmitting,
    myPoints = myPoints,
    isRejecting = isRejecting,
)

private const val PREVIEW_SETTLEMENT_SENTENCE =
    "판돈은 이기거나 비긴 사람이 나눠 갖고, 그런 사람이 없으면 기권하지 않은 사람끼리 돌려받는다. 기권하면 건 포인트를 돌려받지 못한다."
