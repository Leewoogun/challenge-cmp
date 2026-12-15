package com.lwg.challenge.designsystem.components.button

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

private const val DISABLED_TEXT_ALPHA = 0.4f

/** 글자만 있는 작은 행동 버튼. 터치 영역 최소 48. */
@Composable
fun ChallengeTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = ChallengeTheme.colorScheme.text.secondary,
    textStyle: TextStyle = ChallengeTheme.typography.medium12,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    leadingIcon: ImageVector? = null,
) {
    val contentColor = if (enabled) color else color.copy(alpha = DISABLED_TEXT_ALPHA)
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = contentColor,
                )
            }
            Text(
                text = text,
                style = textStyle,
                color = contentColor,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengeTextButtonPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ChallengeTextButton(text = "회원 탈퇴", onClick = {})
            ChallengeTextButton(
                text = "기권하기",
                onClick = {},
                color = ChallengeTheme.colorScheme.error,
            )
            ChallengeTextButton(
                text = "다시 시도",
                onClick = {},
                color = ChallengeTheme.colorScheme.text.point,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengeTextButtonDisabledPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ChallengeTextButton(text = "회원 탈퇴", onClick = {}, enabled = false)
            ChallengeTextButton(
                text = "기권하기",
                onClick = {},
                enabled = false,
                color = ChallengeTheme.colorScheme.error,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengeTextButtonLeadingIconPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ChallengeTextButton(
                text = "이기고 지는 규칙 보기",
                onClick = {},
                color = ChallengeTheme.colorScheme.text.point,
                textStyle = ChallengeTheme.typography.medium14,
                contentPadding = PaddingValues(start = 0.dp, end = 16.dp),
                leadingIcon = Icons.AutoMirrored.Outlined.HelpOutline,
            )
            ChallengeTextButton(
                text = "이기고 지는 규칙 보기",
                onClick = {},
                enabled = false,
                color = ChallengeTheme.colorScheme.text.point,
                textStyle = ChallengeTheme.typography.medium14,
                contentPadding = PaddingValues(start = 0.dp, end = 16.dp),
                leadingIcon = Icons.AutoMirrored.Outlined.HelpOutline,
            )
        }
    }
}
