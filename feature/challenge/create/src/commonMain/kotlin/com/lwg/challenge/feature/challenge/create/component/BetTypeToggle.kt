package com.lwg.challenge.feature.challenge.create.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.button.SelectedButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.feature.challenge.create.contract.BetType

/** 내기 종류 가로 2칸 선택. 순서는 [BetType] 선언 순서를 따른다. 질문 제목이 라벨을 대신한다. */
@Composable
internal fun BetTypeToggle(
    selected: BetType,
    onSelect: (BetType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BetType.entries.forEach { type ->
            SelectedButton(
                text = type.label,
                selected = type == selected,
                onClick = { onSelect(type) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@ThemePreviews
@Composable
private fun BetTypeToggleTextPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            BetTypeToggle(selected = BetType.TEXT, onSelect = {})
        }
    }
}

@ThemePreviews
@Composable
private fun BetTypeTogglePointPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            BetTypeToggle(selected = BetType.POINT, onSelect = {})
        }
    }
}
