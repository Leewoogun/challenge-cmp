package com.lwg.challenge.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.ChallengePill
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.challenge.ParticipantResponse

/**
 * 시작 대기 구간의 참가자 응답 상태 캡슐. [VerificationStatusPill] 과 같은 그릇이다.
 *
 * @param isChallenger 신청자는 생성하며 서명해 항상 `SIGNED` 이고, `신청 · 서명` 으로 가른다.
 */
@Composable
fun ResponseStatusPill(
    response: ParticipantResponse,
    isChallenger: Boolean,
    modifier: Modifier = Modifier,
) {
    val visual = responseStatusVisualOf(response, isChallenger)
    ChallengePill(
        text = visual.label,
        accentColor = visual.accent,
        modifier = modifier,
        icon = visual.icon,
    )
}

private data class ResponseStatusVisual(
    val accent: Color,
    val label: String,
    val icon: ImageVector,
)

@Composable
private fun responseStatusVisualOf(response: ParticipantResponse, isChallenger: Boolean): ResponseStatusVisual =
    when (response) {
        ParticipantResponse.SIGNED -> ResponseStatusVisual(
            accent = ChallengeTheme.colorScheme.success,
            label = if (isChallenger) "신청 · 서명" else "서명 완료",
            icon = Icons.Filled.CheckCircle,
        )
        ParticipantResponse.WAITING -> ResponseStatusVisual(
            accent = ChallengeTheme.colorScheme.warning,
            label = "응답 대기",
            icon = Icons.Filled.Schedule,
        )
        ParticipantResponse.REJECTED -> ResponseStatusVisual(
            accent = ChallengeTheme.colorScheme.error,
            label = "거절",
            icon = Icons.Filled.Block,
        )
    }

@ThemePreviews
@Composable
private fun ResponseStatusPillAllPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ResponseStatusPill(response = ParticipantResponse.SIGNED, isChallenger = true)
            ResponseStatusPill(response = ParticipantResponse.SIGNED, isChallenger = false)
            ResponseStatusPill(response = ParticipantResponse.WAITING, isChallenger = false)
            ResponseStatusPill(response = ParticipantResponse.REJECTED, isChallenger = false)
        }
    }
}
