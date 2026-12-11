package com.lwg.challenge.feature.challenge.create.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.components.button.LoadingIconButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.feature.challenge.create.component.BetTypeToggle
import com.lwg.challenge.feature.challenge.create.component.PointAmountPad
import com.lwg.challenge.feature.challenge.create.component.StepHeader
import com.lwg.challenge.feature.challenge.create.contract.BetType
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateUiState
import com.lwg.challenge.ui.components.ChallengeBottomCtaBar
import com.lwg.challenge.ui.components.LabeledInputField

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

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 20.dp),
        ) {
            // 부제를 두지 않는다 — 토글이 답하는 법을 말하고, 작은 화면에서 키패드가 들어갈 높이를 남긴다
            StepHeader(title = "진 사람은 뭘 할까요? 😈", subtitle = null)

            VerticalSpacer(24.dp)

            BetTypeToggle(
                selected = uiState.betType,
                onSelect = { type ->
                    // 키패드엔 포커스를 받을 입력칸이 없어 떠 있던 시스템 키보드를 직접 내린다
                    if (type == BetType.POINT) focusManager.clearFocus()
                    onBetTypeSelect(type)
                },
            )

            if (uiState.isPointBet) {
                VerticalSpacer(12.dp)

                PointAmountPad(
                    amountText = uiState.betPointAmountText,
                    isEmpty = uiState.isBetPointEmpty,
                    myPointsText = uiState.myPointsText,
                    remainingPointsText = uiState.remainingPointsText,
                    onDigit = onPointDigit,
                    onDelete = onPointDelete,
                    onClear = onPointClear,
                    onAdd = onPointAdd,
                )
            } else {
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
        }

        ChallengeBottomCtaBar(notices = uiState.notices) {
            LoadingIconButton(
                text = "다음",
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                enabled = uiState.canProceed,
                loading = false,
                onClick = onNext,
            )
        }
    }
}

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
private fun BetInputScreenPointPreview() {
    BetInputScreenPreviewBox(uiState = previewState(betPointInput = "11000"))
}

@ThemePreviews
@Composable
private fun BetInputScreenPointAllInPreview() {
    BetInputScreenPreviewBox(uiState = previewState(betPointInput = "15000", myPoints = 15_000))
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
) = ChallengeCreateUiState.BetInput(
    betType = betType,
    penalty = penalty,
    betPointInput = betPointInput,
    myPoints = myPoints,
)
