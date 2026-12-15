package com.lwg.challenge.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

/**
 * 포인트가 모자라 입력 자리(맹세의 미션·서명, 만들기의 금액 키패드)를 대신하는 안내 카드.
 *
 * @param requiredPointsText null 이면 `필요한 포인트` 행을 그리지 않는다 — 금액을 아직 정하지 않은 자리
 */
@Composable
fun InsufficientPointsCard(
    title: String,
    requiredPointsText: String?,
    myPointsText: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChallengeTheme.colorScheme.background.card,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ChallengeTheme.colorScheme.error.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Toll,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = ChallengeTheme.colorScheme.error,
                )
            }

            VerticalSpacer(12.dp)

            Text(
                text = title,
                style = ChallengeTheme.typography.bold16,
                color = ChallengeTheme.colorScheme.text.primary,
            )

            VerticalSpacer(16.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ChallengeTheme.colorScheme.background.cardSub)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (requiredPointsText != null) {
                    PointRow(label = "필요한 포인트", value = requiredPointsText, valueColor = ChallengeTheme.colorScheme.text.primary)
                }
                PointRow(label = "내 포인트", value = myPointsText, valueColor = ChallengeTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun PointRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = ChallengeTheme.typography.medium14,
            color = ChallengeTheme.colorScheme.text.secondary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = ChallengeTheme.typography.bold14,
            color = valueColor,
        )
    }
}

@Composable
private fun InsufficientPointsCardPreviewBox(content: @Composable () -> Unit) {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            content()
        }
    }
}

@ThemePreviews
@Composable
private fun InsufficientPointsCardPreview() {
    InsufficientPointsCardPreviewBox {
        InsufficientPointsCard(
            title = "포인트가 부족해 맹세할 수 없어요",
            requiredPointsText = "10,000",
            myPointsText = formatPointBalance(-20_000),
        )
    }
}

@ThemePreviews
@Composable
private fun InsufficientPointsCardBalanceOnlyPreview() {
    InsufficientPointsCardPreviewBox {
        InsufficientPointsCard(
            title = "포인트가 부족해 걸 수 없어요",
            requiredPointsText = null,
            myPointsText = formatPointBalance(-20_000),
        )
    }
}
