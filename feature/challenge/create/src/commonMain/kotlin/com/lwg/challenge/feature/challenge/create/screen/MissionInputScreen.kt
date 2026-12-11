package com.lwg.challenge.feature.challenge.create.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.ChallengeToolTip
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.components.button.LoadingIconButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.feature.challenge.create.component.StepHeader
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateUiState
import com.lwg.challenge.ui.components.ChallengeBottomCtaBar
import com.lwg.challenge.ui.components.LabeledInputField

@Composable
internal fun MissionInputScreen(
    uiState: ChallengeCreateUiState.MissionInput,
    onMyMissionChange: (String) -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }

    // 입력 하나뿐인 화면이라 들어오자마자 키보드를 올린다
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 20.dp),
        ) {
            StepHeader(
                title = "무엇을 해낼까요? ✍️",
                subtitle = "마감까지 꼭 해낼 미션 하나를 적어 주세요",
            )

            VerticalSpacer(24.dp)

            LabeledInputField(
                label = "나의 미션",
                value = uiState.myMission,
                onValueChange = onMyMissionChange,
                placeholder = "예) 오늘 운동 1시간 하기",
                counterText = uiState.myMissionCounterText,
                counterAtMax = uiState.isMyMissionAtMax,
                imeAction = ImeAction.Done,
                keyboardActions = KeyboardActions(onDone = { if (uiState.canProceed) onNext() }),
                focusRequester = focusRequester,
                labelEndContent = {
                    ChallengeToolTip(
                        title = "사진으로 인증할 수 있는 미션을 적어 주세요",
                        text = "금연·금주처럼 안 하는 것을 지키는 미션은 사진으로 증명할 수 없어요",
                    )
                },
            )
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
private fun MissionInputScreenEmptyPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            MissionInputScreen(
                uiState = ChallengeCreateUiState.MissionInput(myMission = ""),
                onMyMissionChange = {},
                onNext = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun MissionInputScreenFilledPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            MissionInputScreen(
                uiState = ChallengeCreateUiState.MissionInput(myMission = "오늘 운동 1시간 하기"),
                onMyMissionChange = {},
                onNext = {},
            )
        }
    }
}
