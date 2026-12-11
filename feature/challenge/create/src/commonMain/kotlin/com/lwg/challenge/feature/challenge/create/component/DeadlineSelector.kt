package com.lwg.challenge.feature.challenge.create.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.button.SelectedButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.feature.challenge.create.contract.DeadlineOption
import kotlinx.datetime.LocalDate

/**
 * 마감 선택 3-up 카드 (오늘 자정 / 내일 자정 / 날짜 선택). 고른 마감은 카드 아래 [DeadlineSummaryRow] 가 말한다.
 *
 * @param onCustomClick 날짜 선택 카드. 캘린더를 연다.
 * @param enabled false 면 클릭을 막고 컴포넌트 전체를 50% 로 흐린다(제출 중).
 */
@Composable
internal fun DeadlineSelector(
    selected: DeadlineOption,
    today: LocalDate,
    tomorrow: LocalDate,
    onDateSelect: (LocalDate) -> Unit,
    onCustomClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.5f),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DeadlineOption.entries.forEach { option ->
            SelectedButton(
                text = option.label,
                selected = option == selected,
                enabled = enabled,
                onClick = {
                    when (option) {
                        DeadlineOption.TODAY -> onDateSelect(today)
                        DeadlineOption.TOMORROW -> onDateSelect(tomorrow)
                        DeadlineOption.CUSTOM -> onCustomClick()
                    }
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DeadlineSelectorPreviewBox(
    selected: DeadlineOption,
    enabled: Boolean = true,
) {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            DeadlineSelector(
                selected = selected,
                today = LocalDate(2026, 11, 16),
                tomorrow = LocalDate(2026, 11, 17),
                onDateSelect = {},
                onCustomClick = {},
                enabled = enabled,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun DeadlineSelectorTodayPreview() {
    DeadlineSelectorPreviewBox(selected = DeadlineOption.TODAY)
}

@ThemePreviews
@Composable
private fun DeadlineSelectorTomorrowPreview() {
    DeadlineSelectorPreviewBox(selected = DeadlineOption.TOMORROW)
}

@ThemePreviews
@Composable
private fun DeadlineSelectorCustomPreview() {
    DeadlineSelectorPreviewBox(selected = DeadlineOption.CUSTOM)
}

@ThemePreviews
@Composable
private fun DeadlineSelectorDisabledPreview() {
    DeadlineSelectorPreviewBox(selected = DeadlineOption.TODAY, enabled = false)
}
