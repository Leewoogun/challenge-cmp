package com.lwg.challenge.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

/**
 * [ChallengeInputField] 의 높이 동작.
 *
 * - [Basic] : 한 줄 높이([ChallengeInputFieldDefaults.MinHeight])에 맞추고 세로 중앙 정렬.
 * - [FixedHeight] : dp 가 아니라 줄 수로 높이를 고정하고(minLines = maxLines) 상단 정렬.
 */
@Stable
sealed interface InputFieldType {

    @Immutable
    data object Basic : InputFieldType

    @Immutable
    data class FixedHeight(val lines: Int) : InputFieldType
}

object ChallengeInputFieldDefaults {
    val MinHeight = 48.dp
    val Shape = RoundedCornerShape(12.dp)
    val HorizontalPadding = 16.dp
    val VerticalPadding = 12.dp
    val FocusBorderWidth = 2.dp
    val ContentSpacing = 8.dp
}

/**
 * 공용 텍스트 입력 필드.
 */
@Composable
fun ChallengeInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    type: InputFieldType = InputFieldType.Basic,
    textStyle: TextStyle = ChallengeTheme.typography.medium14,
    placeholderStyle: TextStyle = ChallengeTheme.typography.medium14,
    imeAction: ImeAction = ImeAction.Default,
    keyboardOptions: KeyboardOptions = KeyboardOptions(imeAction = imeAction),
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    focusRequester: FocusRequester? = null,
    onFocusChanged: (Boolean) -> Unit = {},
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    startContent: @Composable (() -> Unit)? = null,
    endContent: @Composable (() -> Unit)? = null,
) {
    var focused by remember { mutableStateOf(false) }

    val (minLines, maxLines) = when (type) {
        InputFieldType.Basic -> 1 to if (singleLine) 1 else Int.MAX_VALUE
        is InputFieldType.FixedHeight -> type.lines to type.lines
    }
    val alignTop = type is InputFieldType.FixedHeight

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .then(focusRequester?.let { Modifier.focusRequester(it) } ?: Modifier)
            .onFocusChanged {
                focused = it.isFocused
                onFocusChanged(it.isFocused)
            },
        enabled = enabled,
        readOnly = readOnly,
        singleLine = type is InputFieldType.Basic && singleLine,
        minLines = minLines,
        maxLines = maxLines,
        textStyle = textStyle.copy(
            color = if (enabled) {
                ChallengeTheme.colorScheme.inputField.text
            } else {
                ChallengeTheme.colorScheme.inputField.hint
            },
        ),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        cursorBrush = SolidColor(ChallengeTheme.colorScheme.inputField.cursor),
        decorationBox = { innerTextField ->
            InputFieldBox(focused = focused, isError = isError) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = if (alignTop) Alignment.Top else Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ChallengeInputFieldDefaults.ContentSpacing),
                ) {
                    startContent?.invoke()

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = if (alignTop) Alignment.TopStart else Alignment.CenterStart,
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = placeholderStyle,
                                color = ChallengeTheme.colorScheme.inputField.hint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        innerTextField()
                    }

                    endContent?.invoke()
                }
            }
        },
    )
}

/**
 * 입력 필드 외곽 박스. 편집 불가 입력(선택형·클릭형)도 같은 시각을 갖도록 분리해 둔다.
 */
@Composable
fun InputFieldBox(
    modifier: Modifier = Modifier,
    focused: Boolean = false,
    isError: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = ChallengeInputFieldDefaults.MinHeight)
            .clip(ChallengeInputFieldDefaults.Shape)
            .background(
                color = ChallengeTheme.colorScheme.inputField.background,
                shape = ChallengeInputFieldDefaults.Shape,
            )
            .then(
                when {
                    isError -> Modifier.border(
                        width = ChallengeInputFieldDefaults.FocusBorderWidth,
                        color = ChallengeTheme.colorScheme.error,
                        shape = ChallengeInputFieldDefaults.Shape,
                    )
                    focused -> Modifier.border(
                        width = ChallengeInputFieldDefaults.FocusBorderWidth,
                        color = ChallengeTheme.colorScheme.inputField.focusedBorder,
                        shape = ChallengeInputFieldDefaults.Shape,
                    )
                    else -> Modifier
                },
            )
            .padding(
                horizontal = ChallengeInputFieldDefaults.HorizontalPadding,
                vertical = ChallengeInputFieldDefaults.VerticalPadding,
            ),
        contentAlignment = Alignment.CenterStart,
        content = content,
    )
}

@ThemePreviews
@Composable
private fun ChallengeInputFieldEmptyPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ChallengeInputField(
                value = "",
                onValueChange = {},
                placeholder = "예) 오늘 운동 1시간 하기",
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengeInputFieldFilledPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ChallengeInputField(
                value = "커피 사기",
                onValueChange = {},
                placeholder = "예) 커피 사기",
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengeInputFieldErrorPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ChallengeInputField(
                value = "50000",
                onValueChange = {},
                isError = true,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengeInputFieldFixedHeightPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ChallengeInputField(
                value = "여러 줄 입력이 필요한 경우 줄 수로 높이를 고정한다.",
                onValueChange = {},
                singleLine = false,
                type = InputFieldType.FixedHeight(lines = 3),
            )
        }
    }
}

@ThemePreviews
@Composable
private fun InputFieldBoxFocusedPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            InputFieldBox(focused = true) {
                Text(
                    text = "포커스",
                    style = ChallengeTheme.typography.medium14,
                    color = ChallengeTheme.colorScheme.text.primary,
                )
            }
            InputFieldBox {
                Text(
                    text = "기본",
                    style = ChallengeTheme.typography.medium14,
                    color = ChallengeTheme.colorScheme.inputField.hint,
                )
            }
        }
    }
}
