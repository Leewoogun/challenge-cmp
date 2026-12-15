package com.lwg.challenge.designsystem.components.button

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

/**
 * 아이콘 + 텍스트 CTA 버튼.
 */
@Composable
fun IconTextButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: IconTextButtonStyle = IconTextButtonStyle.Filled,
    enabled: Boolean = true,
    containerColor: Color = ChallengeTheme.colorScheme.button.background,
    contentColor: Color = when (style) {
        IconTextButtonStyle.Filled -> ChallengeTheme.colorScheme.button.text
        IconTextButtonStyle.Outlined -> ChallengeTheme.colorScheme.button.subText
    },
    textStyle: TextStyle = ChallengeTheme.typography.medium14,
    shape: Shape = RoundedCornerShape(12.dp),
    minHeight: Dp = 52.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp),
) {
    val sizedModifier = modifier.heightIn(min = minHeight.coerceAtLeast(MIN_TOUCH_HEIGHT))

    when (style) {
        IconTextButtonStyle.Filled -> Button(
            onClick = onClick,
            modifier = sizedModifier,
            enabled = enabled,
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = containerColor,
                contentColor = contentColor,
                disabledContainerColor = containerColor.copy(alpha = DISABLED_CONTAINER_ALPHA),
                disabledContentColor = contentColor.copy(alpha = DISABLED_CONTENT_ALPHA),
            ),
            contentPadding = contentPadding,
        ) {
            IconTextContent(icon = icon, text = text, color = contentColor, enabled = enabled, textStyle = textStyle)
        }

        IconTextButtonStyle.Outlined -> OutlinedButton(
            onClick = onClick,
            modifier = sizedModifier,
            enabled = enabled,
            shape = shape,
            border = BorderStroke(
                width = 1.dp,
                color = ChallengeTheme.colorScheme.button.border.disabledIf(!enabled),
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = contentColor,
                disabledContentColor = contentColor.copy(alpha = DISABLED_CONTENT_ALPHA),
            ),
            contentPadding = contentPadding,
        ) {
            IconTextContent(icon = icon, text = text, color = contentColor, enabled = enabled, textStyle = textStyle)
        }
    }
}

enum class IconTextButtonStyle { Filled, Outlined }

private val MIN_TOUCH_HEIGHT = 48.dp
private const val DISABLED_CONTAINER_ALPHA = 0.6f
private const val DISABLED_CONTENT_ALPHA = 0.4f

private fun Color.disabledIf(disabled: Boolean): Color =
    if (disabled) copy(alpha = DISABLED_CONTENT_ALPHA) else this

@Composable
private fun IconTextContent(
    icon: ImageVector? = null,
    text: String,
    color: Color,
    enabled: Boolean,
    textStyle: TextStyle,
) {
    val tint = color.disabledIf(!enabled)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = tint,
            )
        }
        Text(
            text = text,
            style = textStyle,
            color = tint,
        )
    }
}

@ThemePreviews
@Composable
private fun IconTextButtonPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            IconTextButton(
                text = "친구 추가하기",
                icon = Icons.Filled.PersonAdd,
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
            )

            IconTextButton(
                text = "친구 등록",
                icon = Icons.Filled.PersonAdd,
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                style = IconTextButtonStyle.Outlined,
            )

            IconTextButton(
                text = "챌린지 만들기",
                icon = Icons.Filled.SportsKabaddi,
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                enabled = false,
            )

            IconTextButton(
                text = "친구 등록",
                icon = Icons.Filled.PersonAdd,
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                style = IconTextButtonStyle.Outlined,
                enabled = false,
            )

            IconTextButton(
                text = "지금 시작하기",
                icon = null,
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
            )

            IconTextButton(
                text = "수락",
                icon = Icons.Filled.PersonAdd,
                onClick = {},
                minHeight = 36.dp,
            )
        }
    }
}
