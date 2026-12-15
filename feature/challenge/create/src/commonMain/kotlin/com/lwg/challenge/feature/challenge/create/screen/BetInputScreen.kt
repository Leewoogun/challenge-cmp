package com.lwg.challenge.feature.challenge.create.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.components.button.LoadingIconButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.feature.challenge.create.component.BetTypeChips
import com.lwg.challenge.feature.challenge.create.component.PointKeypadPanel
import com.lwg.challenge.feature.challenge.create.component.StepHeader
import com.lwg.challenge.feature.challenge.create.component.computeKeyHeight
import com.lwg.challenge.feature.challenge.create.contract.BetType
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateUiState
import com.lwg.challenge.ui.components.ChallengeBottomCtaBar
import com.lwg.challenge.ui.components.InsufficientPointsCard
import com.lwg.challenge.ui.components.LabeledInputField

/** 화면 높이 < 700dp 이거나 금액이 8자리 이상이면 작은 금액 타이포를 쓴다. */
internal fun shouldUseCompactAmount(screenHeightDp: Int, digitCount: Int): Boolean =
    screenHeightDp < 700 || digitCount >= 8

@Composable
internal fun BetInputScreen(
    uiState: ChallengeCreateUiState.BetInput,
    onBetTypeSelect: (BetType) -> Unit,
    onPenaltyChange: (String) -> Unit,
    onPointDigit: (Int) -> Unit,
    onPointDelete: () -> Unit,
    onPointClear: () -> Unit,
    onPointAdd: (Long) -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    // 기준은 이 화면 영역이 아니라 창 높이(design §10-2 — 360×640 → 키 48, 430×932 → 60)
    val screenHeightDp = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp().value.toInt() }
    val keyHeight = computeKeyHeight(screenHeightDp)

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (uiState.isPointBet) {
                PointBetContent(
                    uiState = uiState,
                    screenHeightDp = screenHeightDp,
                    keyHeight = keyHeight,
                    onBetTypeSelect = { type ->
                        if (type == BetType.POINT) focusManager.clearFocus()
                        onBetTypeSelect(type)
                    },
                    onPointDigit = onPointDigit,
                    onPointDelete = onPointDelete,
                    onPointClear = onPointClear,
                    onPointAdd = onPointAdd,
                    onNext = onNext,
                    modifier = Modifier.weight(1f),
                )
            } else {
                TextBetContent(
                    uiState = uiState,
                    onBetTypeSelect = { type ->
                        if (type == BetType.POINT) focusManager.clearFocus()
                        onBetTypeSelect(type)
                    },
                    onPenaltyChange = onPenaltyChange,
                    onNext = onNext,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun PointBetContent(
    uiState: ChallengeCreateUiState.BetInput,
    screenHeightDp: Int,
    keyHeight: androidx.compose.ui.unit.Dp,
    onBetTypeSelect: (BetType) -> Unit,
    onPointDigit: (Int) -> Unit,
    onPointDelete: () -> Unit,
    onPointClear: () -> Unit,
    onPointAdd: (Long) -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        // 스크롤 영역: 제목 + 칩 + 가운데 정렬 금액 블록
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp),
        ) {
            StepHeader(title = uiState.title, subtitle = null)

            VerticalSpacer(16.dp)

            BetTypeChips(selected = uiState.betType, onSelect = onBetTypeSelect)

            if (uiState.isPointBalanceExhausted) {
                VerticalSpacer(20.dp)

                InsufficientPointsCard(
                    title = "포인트가 부족해 걸 수 없어요",
                    requiredPointsText = null,
                    myPointsText = uiState.myPointsText,
                )
            } else {
                // 금액 블록을 남는 공간 세로 가운데에 배치
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    AmountBlock(
                        uiState = uiState,
                        screenHeightDp = screenHeightDp,
                    )
                }
            }
        }

        if (uiState.isPointBalanceExhausted) {
            ChallengeBottomCtaBar {
                BetNextButton(uiState = uiState, onNext = onNext)
            }
        } else {
            // 키패드 패널 — 스크롤 밖, 하단에 고정
            PointKeypadPanel(
                keyHeight = keyHeight,
                onDigit = onPointDigit,
                onDelete = onPointDelete,
                onClear = onPointClear,
                onAdd = onPointAdd,
            )

            // 하단 CTA 바 — 패널과 같은 card 면, 구분선 없음, 안내 없음
            ChallengeBottomCtaBar(
                backgroundColor = ChallengeTheme.colorScheme.background.card,
                showDivider = false,
            ) {
                BetNextButton(uiState = uiState, onNext = onNext)
            }
        }
    }
}

@Composable
private fun BetNextButton(uiState: ChallengeCreateUiState.BetInput, onNext: () -> Unit) {
    LoadingIconButton(
        text = "다음",
        icon = Icons.AutoMirrored.Filled.ArrowForward,
        enabled = uiState.canProceed,
        loading = uiState.isCheckingEligibility,
        onClick = onNext,
    )
}

@Composable
private fun TextBetContent(
    uiState: ChallengeCreateUiState.BetInput,
    onBetTypeSelect: (BetType) -> Unit,
    onPenaltyChange: (String) -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 20.dp),
        ) {
            StepHeader(title = uiState.title, subtitle = null)

            VerticalSpacer(16.dp)

            BetTypeChips(selected = uiState.betType, onSelect = onBetTypeSelect)

            VerticalSpacer(20.dp)

            LabeledInputField(
                label = "진 사람이 할 일",
                value = uiState.penalty,
                onValueChange = onPenaltyChange,
                placeholder = "예) 커피 사기",
                counterText = uiState.penaltyCounterText,
                counterAtMax = uiState.isPenaltyAtMax,
                imeAction = ImeAction.Done,
            )
        }

        ChallengeBottomCtaBar {
            LoadingIconButton(
                text = "다음",
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                enabled = uiState.canProceed,
                loading = uiState.isCheckingEligibility,
                onClick = onNext,
            )
        }
    }
}

/** 금액 표시 + 비율 막대 + 상태 한 줄. 초과 피드백 시 흔들림 + error 색. */
@Composable
private fun AmountBlock(
    uiState: ChallengeCreateUiState.BetInput,
    screenHeightDp: Int,
) {
    val isError = uiState.isOverflowFeedback
    val accentColor = if (isError) ChallengeTheme.colorScheme.error else ChallengeTheme.colorScheme.point

    // 흔들림 애니메이션: overflowFeedbackKey 가 바뀌면 350ms 좌우 흔들림
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(uiState.overflowFeedbackKey) {
        if (uiState.overflowFeedbackKey > 0) {
            shakeOffset.snapTo(0f)
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 350
                    (-8f) at 70
                    7f at 140
                    (-5f) at 210
                    3f at 280
                },
            )
        }
    }

    val density = LocalDensity.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(x = (shakeOffset.value * density.density).toInt(), y = 0) }
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 금액
        val compact = shouldUseCompactAmount(screenHeightDp, uiState.betPointAmountText.length)
        val amountStyle = if (compact) ChallengeTheme.typography.bold30 else ChallengeTheme.typography.bold48
        val unitStyle = if (compact) ChallengeTheme.typography.medium16 else ChallengeTheme.typography.medium18
        val amountColor = when {
            isError -> ChallengeTheme.colorScheme.error
            uiState.isBetPointEmpty -> ChallengeTheme.colorScheme.text.secondary
            else -> ChallengeTheme.colorScheme.text.primary
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = uiState.betPointAmountText,
                style = amountStyle,
                color = amountColor,
                modifier = Modifier.alignByBaseline(),
            )
            Text(
                text = "포인트",
                style = unitStyle,
                color = ChallengeTheme.colorScheme.text.secondary,
                modifier = Modifier.alignByBaseline(),
            )
        }

        VerticalSpacer(12.dp)

        // 비율 막대
        if (uiState.myPoints != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(accentColor.copy(alpha = 0.20f)),
            ) {
                if (uiState.barRatio > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(uiState.barRatio)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(accentColor),
                    )
                }
            }

            VerticalSpacer(8.dp)
        }

        // 상태 한 줄
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { liveRegion = LiveRegionMode.Polite },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            // 왼쪽: 빈 / 입력 중 / 초과
            when {
                isError -> Text(
                    text = "포인트가 부족해요",
                    style = ChallengeTheme.typography.bold14,
                    color = ChallengeTheme.colorScheme.error,
                )
                uiState.isBetPointEmpty -> Text(
                    text = "금액을 넣어 주세요",
                    style = ChallengeTheme.typography.medium14,
                    color = ChallengeTheme.colorScheme.text.secondary,
                )
                else -> Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "남는 포인트 ",
                        style = ChallengeTheme.typography.medium14,
                        color = if (isError) ChallengeTheme.colorScheme.error else ChallengeTheme.colorScheme.text.secondary,
                    )
                    Text(
                        text = uiState.remainingPointsText,
                        style = ChallengeTheme.typography.bold20,
                        color = if (isError) ChallengeTheme.colorScheme.error else ChallengeTheme.colorScheme.text.primary,
                    )
                }
            }

            // 오른쪽: 내 포인트
            Text(
                text = "내 포인트 ${uiState.myPointsText}",
                style = ChallengeTheme.typography.medium12,
                color = if (isError) ChallengeTheme.colorScheme.error else ChallengeTheme.colorScheme.text.secondary,
            )
        }
    }
}

// === Previews ===

@Composable
private fun BetInputScreenPreviewBox(uiState: ChallengeCreateUiState.BetInput) {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            BetInputScreen(
                uiState = uiState,
                onBetTypeSelect = {},
                onPenaltyChange = {},
                onPointDigit = {},
                onPointDelete = {},
                onPointClear = {},
                onPointAdd = {},
                onNext = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun BetInputScreenPointEmptyPreview() {
    BetInputScreenPreviewBox(uiState = previewState())
}

@ThemePreviews
@Composable
private fun BetInputScreenPointFilledPreview() {
    BetInputScreenPreviewBox(uiState = previewState(betPointInput = "11000"))
}

@ThemePreviews
@Composable
private fun BetInputScreenPointAllInPreview() {
    BetInputScreenPreviewBox(uiState = previewState(betPointInput = "15000", myPoints = 15_000))
}

@ThemePreviews
@Composable
private fun BetInputScreenPointOverflowPreview() {
    BetInputScreenPreviewBox(
        uiState = previewState(
            betPointInput = "5000",
            myPoints = 5_000,
            overflowFeedbackKey = 1,
            isOverflowFeedback = true,
        ),
    )
}

@ThemePreviews
@Composable
private fun BetInputScreenPointCheckingEligibilityPreview() {
    BetInputScreenPreviewBox(uiState = previewState(betPointInput = "10000", isCheckingEligibility = true))
}

@ThemePreviews
@Composable
private fun BetInputScreenPointBalanceFailedPreview() {
    BetInputScreenPreviewBox(uiState = previewState(betPointInput = "10000", myPoints = null))
}

@ThemePreviews
@Composable
private fun BetInputScreenPointZeroBalancePreview() {
    BetInputScreenPreviewBox(uiState = previewState(myPoints = 0))
}

@ThemePreviews
@Composable
private fun BetInputScreenPointNegativeBalancePreview() {
    BetInputScreenPreviewBox(uiState = previewState(myPoints = -20_000))
}

@ThemePreviews
@Composable
private fun BetInputScreenTextPreview() {
    BetInputScreenPreviewBox(uiState = previewState(betType = BetType.TEXT, penalty = "커피 사기"))
}

private fun previewState(
    betType: BetType = BetType.POINT,
    penalty: String = "",
    betPointInput: String = "",
    myPoints: Long? = 1_000_000,
    overflowFeedbackKey: Int = 0,
    isOverflowFeedback: Boolean = false,
    isCheckingEligibility: Boolean = false,
) = ChallengeCreateUiState.BetInput(
    betType = betType,
    penalty = penalty,
    betPointInput = betPointInput,
    myPoints = myPoints,
    overflowFeedbackKey = overflowFeedbackKey,
    isOverflowFeedback = isOverflowFeedback,
    isCheckingEligibility = isCheckingEligibility,
)
