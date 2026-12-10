package com.lwg.challenge.feature.challenge.create.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.ChallengeInputField
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.formatPoint

/**
 * `1인당 걸 포인트` 라벨 줄(오른쪽 잔액) + 숫자 입력 + 아래 안내 한 줄.
 *
 * @param value 숫자만 담긴 문자열. 쉼표는 표시할 때만 붙인다
 * @param isError 금액이 잔액을 넘었을 때. 테두리와 안내가 error 색이 된다
 */
@Composable
internal fun BetPointInput(
    value: String,
    onValueChange: (String) -> Unit,
    myPointsText: String,
    hintText: String,
    isError: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "1인당 걸 포인트",
                style = ChallengeTheme.typography.medium12,
                color = ChallengeTheme.colorScheme.text.secondary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = myPointsLabel(myPointsText),
                style = ChallengeTheme.typography.medium12,
                color = ChallengeTheme.colorScheme.text.secondary,
            )
        }

        VerticalSpacer(6.dp)

        ChallengeInputField(
            value = value,
            onValueChange = onValueChange,
            placeholder = "예) 10,000",
            textStyle = ChallengeTheme.typography.bold14,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            isError = isError,
            visualTransformation = PointAmountVisualTransformation,
            endContent = {
                Text(
                    text = "포인트",
                    style = ChallengeTheme.typography.medium14,
                    color = ChallengeTheme.colorScheme.text.secondary,
                )
            },
        )

        VerticalSpacer(6.dp)

        Text(
            text = hintText,
            style = ChallengeTheme.typography.medium12,
            color = if (isError) ChallengeTheme.colorScheme.error else ChallengeTheme.colorScheme.text.secondary,
        )
    }
}

@Composable
private fun myPointsLabel(myPointsText: String): AnnotatedString = buildAnnotatedString {
    append("내 포인트 ")
    withStyle(
        SpanStyle(
            color = ChallengeTheme.colorScheme.text.primary,
            fontWeight = ChallengeTheme.typography.bold12.fontWeight,
        ),
    ) {
        append(myPointsText)
    }
}

/** 입력 중에도 천 단위 쉼표를 보여 준다. 상태에는 숫자만 둔다. */
private object PointAmountVisualTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val formatted = digits.toLongOrNull()?.let(::formatPoint) ?: digits
        return TransformedText(AnnotatedString(formatted), CommaOffsetMapping(formatted))
    }
}

private class CommaOffsetMapping(private val formatted: String) : OffsetMapping {

    override fun originalToTransformed(offset: Int): Int {
        var digitsSeen = 0
        formatted.forEachIndexed { index, char ->
            if (digitsSeen == offset) return index
            if (char != ',') digitsSeen++
        }
        return formatted.length
    }

    override fun transformedToOriginal(offset: Int): Int = formatted.take(offset).count { it != ',' }
}

@ThemePreviews
@Composable
private fun BetPointInputEmptyPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            BetPointInput(
                value = "",
                onValueChange = {},
                myPointsText = "1,000,000",
                hintText = "모두 같은 포인트를 걸어요 · 신청하면 내 포인트에서 바로 빠져요",
                isError = false,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun BetPointInputOverBalancePreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            BetPointInput(
                value = "10000",
                onValueChange = {},
                myPointsText = "5,000",
                hintText = "포인트가 부족해요. 내 포인트까지만 걸 수 있어요",
                isError = true,
            )
        }
    }
}
