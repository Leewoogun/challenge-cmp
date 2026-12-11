package com.lwg.challenge.feature.mypage.mypage.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

/**
 * 메뉴 줄과 같은 그릇의 잔액 줄. 거래 내역 화면이 없어 눌리지 않고 chevron 도 두지 않는다.
 * 프로필 카드 안에 넣으면 승·패·무 옆에 단위가 다른 숫자가 서게 되어 따로 둔다.
 */
@Composable
internal fun MyPointsCard(
    pointsText: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChallengeTheme.colorScheme.background.card,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ChallengeTheme.colorScheme.background.cardSub),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Toll,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = ChallengeTheme.colorScheme.icon.point,
                )
            }

            Text(
                text = "내 포인트",
                style = ChallengeTheme.typography.bold14,
                color = ChallengeTheme.colorScheme.text.primary,
                modifier = Modifier.weight(1f),
            )

            Text(
                text = pointsText,
                style = ChallengeTheme.typography.bold16,
                color = ChallengeTheme.colorScheme.text.point,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun MyPointsCardPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            MyPointsCard(pointsText = "1,000,000")
        }
    }
}

@ThemePreviews
@Composable
private fun MyPointsCardUnknownPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            MyPointsCard(pointsText = "—")
        }
    }
}
