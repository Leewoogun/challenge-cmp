package com.lwg.challenge.feature.challenge.create.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.components.button.NormalButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.formatPoint

private val ADD_STEPS = listOf(100L, 1_000L, 10_000L)

private val PANEL_TOP_CORNER = 20.dp
private val PANEL_HORIZONTAL_PADDING = 20.dp
private val PANEL_TOP_PADDING = 10.dp

/** 화면 높이에 비례하는 키 높이를 48~60dp 로 제한한다. */
internal fun computeKeyHeight(screenHeightDp: Int): Dp {
    val raw = (screenHeightDp * 0.072f).dp
    return raw.coerceIn(48.dp, 60.dp)
}

/**
 * 하단 고정 키패드 패널 — 더하기 버튼 + 4×3 숫자 키패드.
 * `background.card` 면 위에 `line.border` 구분선, 위 모서리 20.
 */
@Composable
internal fun PointKeypadPanel(
    keyHeight: Dp,
    onDigit: (Int) -> Unit,
    onDelete: () -> Unit,
    onClear: () -> Unit,
    onAdd: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = PANEL_TOP_CORNER, topEnd = PANEL_TOP_CORNER))
            .background(ChallengeTheme.colorScheme.background.card),
    ) {
        HorizontalDivider(
            thickness = 1.dp,
            color = ChallengeTheme.colorScheme.line.border,
        )

        Column(
            modifier = Modifier
                .padding(horizontal = PANEL_HORIZONTAL_PADDING)
                .padding(top = PANEL_TOP_PADDING),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ADD_STEPS.forEach { step ->
                    NormalButton(
                        text = "+${formatPoint(step)}",
                        onClick = { onAdd(step) },
                        textStyle = ChallengeTheme.typography.bold14,
                        contentPadding = PaddingValues(vertical = 10.dp),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            VerticalSpacer(6.dp)

            NumberKeypad(
                keyHeight = keyHeight,
                onDigit = onDigit,
                onDelete = onDelete,
                onClear = onClear,
            )
        }
    }
}

@Composable
private fun NumberKeypad(
    keyHeight: Dp,
    onDigit: (Int) -> Unit,
    onDelete: () -> Unit,
    onClear: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9)).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                row.forEach { digit ->
                    DigitKey(
                        digit = digit,
                        keyHeight = keyHeight,
                        onDigit = onDigit,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            KeypadKey(onClick = onClear, keyHeight = keyHeight, modifier = Modifier.weight(1f)) {
                Text(
                    text = "초기화",
                    style = ChallengeTheme.typography.medium14,
                    color = ChallengeTheme.colorScheme.text.secondary,
                )
            }
            DigitKey(digit = 0, keyHeight = keyHeight, onDigit = onDigit, modifier = Modifier.weight(1f))
            KeypadKey(onClick = onDelete, keyHeight = keyHeight, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = "지우기",
                    modifier = Modifier.size(22.dp),
                    tint = ChallengeTheme.colorScheme.icon.primary,
                )
            }
        }
    }
}

@Composable
private fun DigitKey(
    digit: Int,
    keyHeight: Dp,
    onDigit: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    KeypadKey(onClick = { onDigit(digit) }, keyHeight = keyHeight, modifier = modifier) {
        Text(
            text = digit.toString(),
            style = ChallengeTheme.typography.bold24,
            color = ChallengeTheme.colorScheme.text.primary,
        )
    }
}

@Composable
private fun KeypadKey(
    onClick: () -> Unit,
    keyHeight: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .height(keyHeight)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = null,
                indication = ripple(color = ChallengeTheme.colorScheme.background.cardSub),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@ThemePreviews
@Composable
private fun PointKeypadPanelSmallPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            PointKeypadPanel(
                keyHeight = 48.dp,
                onDigit = {},
                onDelete = {},
                onClear = {},
                onAdd = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun PointKeypadPanelLargePreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            PointKeypadPanel(
                keyHeight = 60.dp,
                onDigit = {},
                onDelete = {},
                onClear = {},
                onAdd = {},
            )
        }
    }
}
