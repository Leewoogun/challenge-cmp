package com.lwg.challenge.designsystem.components.button

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

@Composable
fun NormalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = ChallengeTheme.colorScheme.button.subBackground,
    contentColor: Color = ChallengeTheme.colorScheme.button.subText,
    disabledContainerColor: Color = containerColor.copy(alpha = 0.6f),
    disabledContentColor: Color = contentColor.copy(alpha = 0.4f),
    textStyle: TextStyle = ChallengeTheme.typography.medium14,
    shape: Shape = RoundedCornerShape(14.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    trailingIcon: ImageVector? = null,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = shape,
        color = if (enabled) containerColor else disabledContainerColor,
        contentColor = if (enabled) contentColor else disabledContentColor,
    ) {
        Box(
            modifier = Modifier.padding(contentPadding),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = text,
                    style = textStyle,
                )
                if (trailingIcon != null) {
                    Icon(imageVector = trailingIcon, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun NormalButtonPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NormalButton(
                text = "기본 버튼",
                onClick = {},
            )

            NormalButton(
                text = "비활성화 버튼",
                onClick = {},
                enabled = false,
            )

            NormalButton(
                text = "Primary 버튼",
                onClick = {},
                containerColor = ChallengeTheme.colorScheme.button.background,
                contentColor = ChallengeTheme.colorScheme.button.text,
            )

            NormalButton(
                text = "Bold 스타일 버튼",
                onClick = {},
                textStyle = ChallengeTheme.typography.bold16,
            )

            NormalButton(
                text = "다음 단계 보기",
                onClick = {},
                trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            )
        }
    }
}
