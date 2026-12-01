package com.lwg.challenge.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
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
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = visual.accent.copy(alpha = 0.10f),
        contentColor = visual.accent,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = visual.icon,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = visual.accent,
            )
            Text(
                text = visual.label,
                style = ChallengeTheme.typography.medium10,
                color = visual.accent,
            )
        }
    }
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
