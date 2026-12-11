package com.lwg.challenge.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import challenge.core.designsystem.generated.resources.Res
import challenge.core.designsystem.generated.resources.pretendard_bold
import challenge.core.designsystem.generated.resources.pretendard_extrabold
import challenge.core.designsystem.generated.resources.pretendard_light
import challenge.core.designsystem.generated.resources.pretendard_medium
import org.jetbrains.compose.resources.Font

/**
 * ChallengeTypography — Lovable(웹 디자인 레포) typography 매핑
 *
 * 디자인 단일 소스: `challenge-design/oathbound-challenges/src/styles.css` (Tailwind v4 기본 토큰).
 * 본 파일은 size / lineHeight / fontWeight 만 반영한다.
 * letter-spacing/tracking, leading-none/leading-relaxed 등 line-height 토큰은 무시.
 *
 * ## 사이즈 매핑 (Tailwind v4 기본 토큰)
 *
 * | Tailwind 클래스 | 슬롯       | fontSize | lineHeight |
 * |-----------------|------------|----------|------------|
 * | text-xs         | text12*    | 12sp     | 16sp       |
 * | text-sm         | *14        | 14sp     | 20sp       |
 * | text-base       | *16        | 16sp     | 24sp       |
 * | text-lg         | *18        | 18sp     | 28sp       |
 * | text-xl         | *20        | 20sp     | 28sp       |
 * | text-2xl        | text24*    | 24sp     | 32sp       |
 * | text-3xl        | text30*    | 30sp     | 36sp       |
 * | text-5xl        | bold48     | 48sp     | 48sp       |
 *
 * 비고:
 * - `*22` (light22/medium22/bold22)는 Lovable 디자인에 대응하는 사이즈가 없다.
 *   호출부 보호를 위해 일단 유지하지만, 점진적 제거 후보.
 *
 * ## fontWeight 매핑 (Pretendard Light/Medium/Bold/ExtraBold 4종)
 *
 * | 슬롯 | 굵기 |
 * |------|------|
 * | light* | Light(300) |
 * | medium* | Medium(500) |
 * | bold12 ~ bold18 | Bold(700) |
 * | bold20 ~ bold48 | ExtraBold(800) — 화면 제목·큰 숫자. 슬롯 이름은 `bold*` 유지 |
 */
val LocalTypography = staticCompositionLocalOf<ChallengeTypoGraphy> {
    error("ChallengeTypoGraphy를 provide 해야합니다.")
}

val TextUnit.nonScaledSp
    @Composable
    @ReadOnlyComposable
    get() = (this.value / LocalDensity.current.fontScale).sp

val TextStyle.nonScaledSp
    @Composable
    @ReadOnlyComposable
    get() = this.copy(
        fontSize = this.fontSize.nonScaledSp,
        lineHeight = this.lineHeight.nonScaledSp,
    )

@Composable
fun pretendard() = FontFamily(
    Font(Res.font.pretendard_light, FontWeight.Light),
    Font(Res.font.pretendard_medium, FontWeight.Medium),
    Font(Res.font.pretendard_bold, FontWeight.Bold),
    Font(Res.font.pretendard_extrabold, FontWeight.ExtraBold),
)

private fun pretendardStyle(fontFamily: FontFamily) = TextStyle(
    fontFamily = fontFamily,
    fontWeight = FontWeight.Normal,
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None,
    ),
)

@Immutable
data class ChallengeTypoGraphy(
    val bold48: TextStyle,

    val light30: TextStyle,
    val medium30: TextStyle,
    val bold30: TextStyle,

    val light24: TextStyle,
    val medium24: TextStyle,
    val bold24: TextStyle,

    // design 미사용. 점진적 제거 후보 (호출부 보호 위해 유지)
    val light22: TextStyle,
    val medium22: TextStyle,
    val bold22: TextStyle,

    val light20: TextStyle,
    val medium20: TextStyle,
    val bold20: TextStyle,

    val light18: TextStyle,
    val medium18: TextStyle,
    val bold18: TextStyle,

    val light16: TextStyle,
    val medium16: TextStyle,
    val bold16: TextStyle,

    val light14: TextStyle,
    val medium14: TextStyle,
    val bold14: TextStyle,

    val light12: TextStyle,
    val medium12: TextStyle,
    val bold12: TextStyle,

    val medium10: TextStyle,
)

@Composable
fun createTypography(): ChallengeTypoGraphy {
    val pretendardFamily = pretendard()
    val baseStyle = pretendardStyle(pretendardFamily)

    return ChallengeTypoGraphy(
        // text-5xl (48) + Lovable이 leading-none 사용
        bold48 = baseStyle.copy(
            fontSize = 48.sp,
            lineHeight = 48.sp,
            fontWeight = FontWeight.ExtraBold,
        ),
        // text-3xl (30 / 36)
        light30 = baseStyle.copy(
            fontSize = 30.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Light,
        ),
        medium30 = baseStyle.copy(
            fontSize = 30.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Medium,
        ),
        bold30 = baseStyle.copy(
            fontSize = 30.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.ExtraBold,
        ),
        // text-2xl (24 / 32)
        light24 = baseStyle.copy(
            fontSize = 24.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.Light,
        ),
        medium24 = baseStyle.copy(
            fontSize = 24.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.Medium,
        ),
        bold24 = baseStyle.copy(
            fontSize = 24.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.ExtraBold,
        ),
        light22 = baseStyle.copy(
            fontSize = 22.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Light,
        ),
        medium22 = baseStyle.copy(
            fontSize = 22.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Medium,
        ),
        bold22 = baseStyle.copy(
            fontSize = 22.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.ExtraBold,
        ),
        // text-xl (20 / 28)
        light20 = baseStyle.copy(
            fontSize = 20.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Light,
        ),
        medium20 = baseStyle.copy(
            fontSize = 20.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Medium,
        ),
        bold20 = baseStyle.copy(
            fontSize = 20.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.ExtraBold,
        ),
        // text-lg (18 / 28)
        light18 = baseStyle.copy(
            fontSize = 18.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Light,
        ),
        medium18 = baseStyle.copy(
            fontSize = 18.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Medium,
        ),
        bold18 = baseStyle.copy(
            fontSize = 18.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Bold,
        ),
        // text-base (16 / 24)
        light16 = baseStyle.copy(
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Light,
        ),
        medium16 = baseStyle.copy(
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Medium,
        ),
        bold16 = baseStyle.copy(
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Bold,
        ),
        // text-sm (14 / 20)
        light14 = baseStyle.copy(
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Light,
        ),
        medium14 = baseStyle.copy(
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        ),
        bold14 = baseStyle.copy(
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Bold,
        ),
        // text-xs (12 / 16)
        light12 = baseStyle.copy(
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Light,
        ),
        medium12 = baseStyle.copy(
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium,
        ),
        bold12 = baseStyle.copy(
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Bold,
        ),
        // 10 / 14
        medium10 = baseStyle.copy(
            fontSize = 10.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
        ),
    )
}
