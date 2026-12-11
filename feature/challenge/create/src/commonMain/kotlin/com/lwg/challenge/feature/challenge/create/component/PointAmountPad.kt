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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.button.NormalButton
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.formatPoint

private val ADD_STEPS = listOf(100L, 1_000L, 10_000L)

private val KEY_HEIGHT = 48.dp

/**
 * 포인트 금액 입력 — 큰 금액 표시 + 더하기 버튼 + 4×3 키패드. 시스템 키보드를 띄우지 않는다.
 *
 * @param amountText 천 단위 쉼표가 붙은 금액
 * @param isEmpty 금액이 0 이면 보조색으로 그린다
 * @param remainingPointsText 잔액 − 금액. 입력 미리보기라 실제 차감은 서버가 검증한다
 */
@Composable
internal fun PointAmountPad(
    amountText: String,
    isEmpty: Boolean,
    myPointsText: String,
    remainingPointsText: String,
    onDigit: (Int) -> Unit,
    onDelete: () -> Unit,
    onClear: () -> Unit,
    onAdd: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = amountText,
                style = ChallengeTheme.typography.bold30,
                color = if (isEmpty) ChallengeTheme.colorScheme.text.secondary else ChallengeTheme.colorScheme.text.primary,
                modifier = Modifier.alignByBaseline(),
            )
            Text(
                text = "포인트",
                style = ChallengeTheme.typography.medium16,
                color = ChallengeTheme.colorScheme.text.secondary,
                modifier = Modifier.alignByBaseline(),
            )
        }

        VerticalSpacer(4.dp)

        Text(
            text = buildAnnotatedString {
                val numberStyle = SpanStyle(
                    color = ChallengeTheme.colorScheme.text.primary,
                    fontWeight = ChallengeTheme.typography.bold12.fontWeight,
                )
                append("내 포인트 ")
                withStyle(numberStyle) { append(myPointsText) }
                append(" · 남는 포인트 ")
                withStyle(numberStyle) { append(remainingPointsText) }
            },
            style = ChallengeTheme.typography.medium12,
            color = ChallengeTheme.colorScheme.text.secondary,
        )

        VerticalSpacer(12.dp)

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

        VerticalSpacer(8.dp)

        NumberKeypad(onDigit = onDigit, onDelete = onDelete, onClear = onClear)
    }
}

@Composable
private fun NumberKeypad(
    onDigit: (Int) -> Unit,
    onDelete: () -> Unit,
    onClear: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9)).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                row.forEach { digit -> DigitKey(digit = digit, onDigit = onDigit, modifier = Modifier.weight(1f)) }
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            KeypadKey(onClick = onClear, modifier = Modifier.weight(1f)) {
                Text(
                    text = "초기화",
                    style = ChallengeTheme.typography.medium14,
                    color = ChallengeTheme.colorScheme.text.secondary,
                )
            }
            DigitKey(digit = 0, onDigit = onDigit, modifier = Modifier.weight(1f))
            KeypadKey(onClick = onDelete, modifier = Modifier.weight(1f)) {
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
private fun DigitKey(digit: Int, onDigit: (Int) -> Unit, modifier: Modifier = Modifier) {
    KeypadKey(onClick = { onDigit(digit) }, modifier = modifier) {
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
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .height(KEY_HEIGHT)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun PointAmountPadPreviewBox(content: @Composable () -> Unit) {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            content()
        }
    }
}

@ThemePreviews
@Composable
private fun PointAmountPadEmptyPreview() {
    PointAmountPadPreviewBox {
        PointAmountPad(
            amountText = "0",
            isEmpty = true,
            myPointsText = "1,000,000",
            remainingPointsText = "1,000,000",
            onDigit = {},
            onDelete = {},
            onClear = {},
            onAdd = {},
        )
    }
}

@ThemePreviews
@Composable
private fun PointAmountPadFilledPreview() {
    PointAmountPadPreviewBox {
        PointAmountPad(
            amountText = "11,000",
            isEmpty = false,
            myPointsText = "1,000,000",
            remainingPointsText = "989,000",
            onDigit = {},
            onDelete = {},
            onClear = {},
            onAdd = {},
        )
    }
}

@ThemePreviews
@Composable
private fun PointAmountPadUnknownBalancePreview() {
    PointAmountPadPreviewBox {
        PointAmountPad(
            amountText = "10,000",
            isEmpty = false,
            myPointsText = "—",
            remainingPointsText = "—",
            onDigit = {},
            onDelete = {},
            onClear = {},
            onAdd = {},
        )
    }
}
