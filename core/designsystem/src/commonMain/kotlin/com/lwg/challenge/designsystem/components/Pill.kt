package com.lwg.challenge.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

private const val PILL_CONTAINER_ALPHA = 0.10f

/** [ChallengePill] 크기. Large 는 한 화면의 주 상태를 말하는 칩(상세 히어로)에만 쓴다. */
enum class ChallengePillSize {
    Small,
    Large,
}

/** 상태 표시 캡슐. 배경은 [accentColor] 를 옅게 깔고 글자·아이콘은 [accentColor] 로 그린다. */
@Composable
fun ChallengePill(
    text: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    size: ChallengePillSize = ChallengePillSize.Small,
) {
    val horizontalPadding: Dp
    val verticalPadding: Dp
    val iconSize: Dp
    val textStyle: TextStyle
    when (size) {
        ChallengePillSize.Small -> {
            horizontalPadding = 8.dp
            verticalPadding = 4.dp
            iconSize = 12.dp
            textStyle = ChallengeTheme.typography.medium10
        }
        ChallengePillSize.Large -> {
            horizontalPadding = 12.dp
            verticalPadding = 6.dp
            iconSize = 14.dp
            textStyle = ChallengeTheme.typography.medium12
        }
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = accentColor.copy(alpha = PILL_CONTAINER_ALPHA),
        contentColor = accentColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = horizontalPadding, vertical = verticalPadding),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(iconSize),
                    tint = accentColor,
                )
            }
            Text(
                text = text,
                style = textStyle,
                color = accentColor,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengePillWithIconPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ChallengePill(
                text = "대기중",
                accentColor = ChallengeTheme.colorScheme.warning,
                icon = Icons.Filled.Schedule,
            )
            ChallengePill(
                text = "인증완료",
                accentColor = ChallengeTheme.colorScheme.success,
                icon = Icons.Filled.CheckCircle,
            )
            ChallengePill(
                text = "기권",
                accentColor = ChallengeTheme.colorScheme.error,
                icon = Icons.Filled.Flag,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengePillTextOnlyPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ChallengePill(text = "진행 중", accentColor = ChallengeTheme.colorScheme.text.point)
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengePillLargePreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ChallengePill(
                text = "아직 인증 전이에요",
                accentColor = ChallengeTheme.colorScheme.warning,
                icon = Icons.Filled.Schedule,
                size = ChallengePillSize.Large,
            )
            ChallengePill(
                text = "인증 완료",
                accentColor = ChallengeTheme.colorScheme.success,
                icon = Icons.Filled.CheckCircle,
                size = ChallengePillSize.Large,
            )
            ChallengePill(
                text = "기권했어요",
                accentColor = ChallengeTheme.colorScheme.error,
                size = ChallengePillSize.Large,
            )
        }
    }
}
