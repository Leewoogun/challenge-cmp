package com.lwg.challenge.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.lwg.challenge.designsystem.theme.color.BackgroundColor
import com.lwg.challenge.designsystem.theme.color.ButtonColor
import com.lwg.challenge.designsystem.theme.color.CalendarColor
import com.lwg.challenge.designsystem.theme.color.GradientColor
import com.lwg.challenge.designsystem.theme.color.IconColor
import com.lwg.challenge.designsystem.theme.color.InputFieldColor
import com.lwg.challenge.designsystem.theme.color.LineColor
import com.lwg.challenge.designsystem.theme.color.TextColor

/**
 * Challenge 디자인 시스템의 모든 시멘틱 색상을 담는 단일 진입점.
 *
 * Feature 코드는 `ChallengeTheme.colorScheme.<group>.<name>` 으로만 색에 접근한다.
 * (Material3 [androidx.compose.material3.MaterialTheme.colorScheme] 직접 사용 금지)
 *
 * @property point 브랜드 주홍. 진행바 · 강조 배경처럼 텍스트/아이콘/버튼이 아닌 자리에 쓴다.
 */
@Immutable
data class ChallengeColorScheme(
    val background: BackgroundColor,
    val text: TextColor,
    val icon: IconColor,
    val button: ButtonColor,
    val line: LineColor,
    val inputField: InputFieldColor,
    val gradient: GradientColor,
    val calendar: CalendarColor,

    val point: Color,
    val error: Color,
    val success: Color,
    val warning: Color,
)

internal val DarkChallengeColorScheme = ChallengeColorScheme(
    background = BackgroundColor(
        screen = ink1,
        card = ink4,
        cardSub = ink7,
        field = ink7,
    ),
    text = TextColor(
        primary = hanji3,
        secondary = stone6,
        point = vermilion5,
        onPoint = hanji6,
    ),
    icon = IconColor(
        primary = hanji3,
        secondary = stone6,
        point = vermilion4,
        onPoint = hanji6,
    ),
    button = ButtonColor(
        background = vermilion3,
        text = hanji6,
        subBackground = ink7,
        subText = hanji3,
        border = stone3,
    ),
    line = LineColor(
        border = stone3,
        divider = ink8,
        dividerSub = ink6,
    ),
    inputField = InputFieldColor(
        background = ink7,
        text = hanji3,
        hint = stone6,
        cursor = vermilion4,
        focusedBorder = vermilion4,
    ),
    gradient = GradientColor(
        fireStart = vermilion3,
        fireEnd = vermilion1,
        cardStart = ink5,
        cardEnd = ink2,
        glow = vermilion4.copy(alpha = 0.15f),
    ),
    calendar = CalendarColor(
        rangeBackground = vermilion4.copy(alpha = 0.18f),
        sundayText = rose3,
        saturdayText = blue2,
        disabledText = stone1,
    ),
    point = vermilion4,
    error = rose2,
    success = green2,
    warning = yellow2,
)

internal val LightChallengeColorScheme = ChallengeColorScheme(
    background = BackgroundColor(
        screen = hanji4,
        card = hanji7,
        cardSub = hanji2,
        field = hanji2,
    ),
    text = TextColor(
        primary = ink3,
        secondary = stone2,
        point = vermilion2,
        onPoint = hanji6,
    ),
    icon = IconColor(
        primary = ink3,
        secondary = stone2,
        point = vermilion3,
        onPoint = hanji6,
    ),
    button = ButtonColor(
        background = vermilion3,
        text = hanji6,
        subBackground = hanji2,
        subText = ink3,
        border = stone5,
    ),
    line = LineColor(
        border = stone4,
        divider = hanji1,
        dividerSub = hanji2,
    ),
    inputField = InputFieldColor(
        background = hanji2,
        text = ink3,
        hint = stone2,
        cursor = vermilion3,
        focusedBorder = vermilion3,
    ),
    gradient = GradientColor(
        fireStart = vermilion3,
        fireEnd = vermilion1,
        cardStart = hanji7,
        cardEnd = hanji5,
        glow = vermilion3.copy(alpha = 0.12f),
    ),
    calendar = CalendarColor(
        rangeBackground = vermilion3.copy(alpha = 0.16f),
        sundayText = rose1,
        saturdayText = blue1,
        disabledText = stone7,
    ),
    point = vermilion3,
    error = rose1,
    success = green1,
    warning = yellow1,
)

internal val LocalChallengeColorScheme = staticCompositionLocalOf<ChallengeColorScheme> {
    error("ChallengeColorScheme not provided. Wrap your composable in ChallengeTheme {}.")
}
