package com.lwg.challenge.feature.challenge.create.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.feature.challenge.create.contract.BetType

/** 내기 종류 칩 2개. [BetType] 선언 순서(POINT → TEXT)를 따른다. */
@Composable
internal fun BetTypeChips(
    selected: BetType,
    onSelect: (BetType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BetType.entries.forEach { type ->
            val isSelected = type == selected
            val borderColor = if (isSelected) {
                ChallengeTheme.colorScheme.point
            } else {
                ChallengeTheme.colorScheme.line.border
            }
            val bgColor = if (isSelected) {
                ChallengeTheme.colorScheme.point.copy(alpha = 0.10f)
            } else {
                Color.Transparent
            }
            val textColor = if (isSelected) {
                ChallengeTheme.colorScheme.text.point
            } else {
                ChallengeTheme.colorScheme.text.secondary
            }

            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .semantics {
                        role = Role.RadioButton
                        this.selected = isSelected
                    }
                    .clickable { onSelect(type) },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .border(1.dp, borderColor, CircleShape)
                        .background(bgColor, CircleShape)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = type.label,
                        style = ChallengeTheme.typography.medium14,
                        color = textColor,
                    )
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun BetTypeChipsPointPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            BetTypeChips(selected = BetType.POINT, onSelect = {})
        }
    }
}

@ThemePreviews
@Composable
private fun BetTypeChipsTextPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            BetTypeChips(selected = BetType.TEXT, onSelect = {})
        }
    }
}
