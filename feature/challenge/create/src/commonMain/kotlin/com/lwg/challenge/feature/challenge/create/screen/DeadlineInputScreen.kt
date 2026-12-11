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
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.components.button.LoadingIconButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.feature.challenge.create.component.DeadlineSelector
import com.lwg.challenge.feature.challenge.create.component.DeadlineSummaryRow
import com.lwg.challenge.feature.challenge.create.component.StepHeader
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateUiState
import com.lwg.challenge.feature.challenge.create.contract.selectableDatesFrom
import com.lwg.challenge.ui.components.ChallengeBottomCtaBar
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

@Composable
internal fun DeadlineInputScreen(
    uiState: ChallengeCreateUiState.DeadlineInput,
    onChallengeDateChange: (LocalDate) -> Unit,
    onOpenDeadlineCalendar: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 20.dp),
        ) {
            StepHeader(
                title = "언제까지 해낼까요? ⏰",
                subtitle = "고른 날 자정까지가 챌린지 기간이에요",
            )

            VerticalSpacer(24.dp)

            DeadlineSelector(
                selected = uiState.selectedDeadlineOption,
                today = uiState.today,
                tomorrow = uiState.tomorrow,
                onDateSelect = onChallengeDateChange,
                onCustomClick = onOpenDeadlineCalendar,
            )

            VerticalSpacer(12.dp)

            DeadlineSummaryRow(deadlineText = uiState.deadlineText)
        }

        ChallengeBottomCtaBar {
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

@ThemePreviews
@Composable
private fun DeadlineInputScreenTodayPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            DeadlineInputScreen(
                uiState = previewState(challengeDate = PREVIEW_TODAY),
                onChallengeDateChange = {},
                onOpenDeadlineCalendar = {},
                onNext = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun DeadlineInputScreenCustomPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            DeadlineInputScreen(
                uiState = previewState(challengeDate = PREVIEW_TODAY.plus(10, DateTimeUnit.DAY)),
                onChallengeDateChange = {},
                onOpenDeadlineCalendar = {},
                onNext = {},
            )
        }
    }
}

private fun previewState(challengeDate: LocalDate) = ChallengeCreateUiState.DeadlineInput(
    challengeDate = challengeDate,
    today = PREVIEW_TODAY,
    selectableDates = selectableDatesFrom(PREVIEW_TODAY),
)

private val PREVIEW_TODAY = LocalDate(2026, 11, 16)
