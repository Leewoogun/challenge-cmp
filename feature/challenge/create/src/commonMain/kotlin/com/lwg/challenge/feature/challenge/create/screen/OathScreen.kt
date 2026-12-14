package com.lwg.challenge.feature.challenge.create.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.ChallengeLoadingScreen
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.components.button.LoadingIconButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.friend.Friend
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.domain.model.signature.SignaturePoint
import com.lwg.challenge.domain.model.signature.SignatureStroke
import com.lwg.challenge.feature.challenge.create.component.StepHeader
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateUiState
import com.lwg.challenge.ui.components.ChallengeBottomCtaBar
import com.lwg.challenge.ui.components.ChallengeRulesEntryButton
import com.lwg.challenge.ui.components.ChallengeRulesSheet
import com.lwg.challenge.ui.components.ContractCard
import com.lwg.challenge.ui.components.signature.SignatureField
import kotlinx.datetime.LocalDateTime

/**
 * 계약서 확인 후 서명.
 */
@Composable
internal fun OathScreen(
    uiState: ChallengeCreateUiState.Oath,
    onSignatureChange: (Signature) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        OathForm(
            uiState = uiState,
            onSignatureChange = onSignatureChange,
            onSubmit = onSubmit,
        )

        if (uiState.isSubmitting) {
            ChallengeLoadingScreen(overlay = true)
        }
    }
}

@Composable
private fun OathForm(
    uiState: ChallengeCreateUiState.Oath,
    onSignatureChange: (Signature) -> Unit,
    onSubmit: () -> Unit,
) {
    var isRulesSheetVisible by rememberSaveable { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp),
        ) {
            StepHeader(
                title = "영혼의 맹세 📜",
                subtitle = "서명하면 고칠 수 없어요. 정말 맹세할까요?",
            )

            VerticalSpacer(24.dp)

            ContractCard(
                opponentNickname = uiState.partyText,
                partyLabel = uiState.partyLabel,
                myMission = uiState.myMission,
                penalty = uiState.betText,
                deadlineText = uiState.deadlineText,
            )

            VerticalSpacer(4.dp)

            ChallengeRulesEntryButton(onClick = { isRulesSheetVisible = true })
        }

        // 서명 캔버스를 스크롤 안에 넣으면 드래그가 스크롤과 다퉈 고정 영역에 둔다
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 4.dp),
        ) {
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
            )
        }

        ChallengeBottomCtaBar(notices = uiState.notices) {
            LoadingIconButton(
                text = "맹세한다! 🔥",
                icon = Icons.Filled.Check,
                enabled = uiState.canSubmit,
                loading = false,
                onClick = onSubmit,
            )
        }
    }

    if (isRulesSheetVisible) {
        ChallengeRulesSheet(
            isGroup = uiState.isGroup,
            isPointBet = uiState.isPointBet,
            onDismiss = { isRulesSheetVisible = false },
        )
    }
}

@ThemePreviews
@Composable
private fun OathScreenEmptySignaturePreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            OathScreen(
                uiState = previewOathState(),
                onSignatureChange = {},
                onSubmit = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun OathScreenSignedPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            OathScreen(
                uiState = previewOathState(signature = previewSignature()),
                onSignatureChange = {},
                onSubmit = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun OathScreenGroupPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            OathScreen(
                uiState = previewOathState(
                    opponents = listOf(previewFriend(1, "민수"), previewFriend(2, "지연"), previewFriend(3, "현우")),
                    bet = Bet.Point(10_000),
                ),
                onSignatureChange = {},
                onSubmit = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun OathScreenPointBetNoticePreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            OathScreen(
                uiState = previewOathState(
                    bet = Bet.Point(10_000),
                    notices = listOf(
                        com.lwg.challenge.ui.components.CtaNotice(
                            "내 포인트 1,000,000",
                            com.lwg.challenge.ui.components.CtaNoticeTone.SECONDARY,
                        ),
                        com.lwg.challenge.ui.components.CtaNotice(
                            "신청하면 10,000 포인트가 바로 빠져요",
                            com.lwg.challenge.ui.components.CtaNoticeTone.SECONDARY,
                        ),
                    ),
                ),
                onSignatureChange = {},
                onSubmit = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun OathScreenSubmittingPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            OathScreen(
                uiState = previewOathState(
                    signature = previewSignature(),
                    isSubmitting = true,
                ),
                onSignatureChange = {},
                onSubmit = {},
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

private fun previewFriend(id: Long, nickname: String) = Friend(
    userId = id,
    nickname = nickname,
    profileImageUrl = null,
    since = LocalDateTime.parse("2026-01-01T00:00:00"),
)

private fun previewOathState(
    opponents: List<Friend> = listOf(previewFriend(1, "우건")),
    bet: Bet = Bet.Text("커피 사기"),
    signature: Signature = Signature.Empty,
    isSubmitting: Boolean = false,
    notices: List<com.lwg.challenge.ui.components.CtaNotice> = emptyList(),
) = ChallengeCreateUiState.Oath(
    opponents = opponents,
    myMission = "오늘 운동 1시간 하기",
    bet = bet,
    deadlineText = "7/28 24:00",
    signature = signature,
    isSubmitting = isSubmitting,
    notices = notices,
)
