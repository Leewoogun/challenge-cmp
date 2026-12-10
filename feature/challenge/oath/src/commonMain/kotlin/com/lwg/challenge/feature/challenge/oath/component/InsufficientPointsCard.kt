package com.lwg.challenge.feature.challenge.oath.component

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

/**
 * 잔액이 1인당 금액보다 적을 때 미션 입력·서명·CTA 자리를 대신하는 안내 카드.
 * 보낼 수 없는 입력을 먼저 받으면 서명까지 하고 나서 거부당한다.
 */
@Composable
internal fun InsufficientPointsCard(
    requiredPointsText: String,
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
                text = "포인트가 부족해요",
                style = ChallengeTheme.typography.bold16,
                color = ChallengeTheme.colorScheme.text.primary,
            )

            VerticalSpacer(4.dp)

            Text(
                text = "이 맹세엔 $requiredPointsText 포인트가 필요해요",
                style = ChallengeTheme.typography.medium12,
                color = ChallengeTheme.colorScheme.text.secondary,
                textAlign = TextAlign.Center,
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
                PointRow(label = "필요한 포인트", value = requiredPointsText, valueColor = ChallengeTheme.colorScheme.text.primary)
                PointRow(label = "내 포인트", value = myPointsText, valueColor = ChallengeTheme.colorScheme.error)
            }

            VerticalSpacer(12.dp)

            Text(
                text = "포인트는 챌린지에서 이겨야 늘어나요",
                style = ChallengeTheme.typography.medium12,
                color = ChallengeTheme.colorScheme.text.secondary,
                textAlign = TextAlign.Center,
            )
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

@ThemePreviews
@Composable
private fun InsufficientPointsCardPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            InsufficientPointsCard(requiredPointsText = "10,000", myPointsText = "5,000")
        }
    }
}
