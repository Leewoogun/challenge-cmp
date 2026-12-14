package com.lwg.challenge.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

private const val OVERLAY_BACKGROUND_ALPHA = 0.6f

/** 인디케이터 위치. [Top] 은 위에서 64dp — 검색 결과처럼 상단에 붙는 자리. */
enum class LoadingAlignment { Center, Top }

/**
 * 전체 화면 로딩.
 *
 * @param overlay true 면 아래 화면 위를 반투명 배경으로 덮고 터치를 막는다(제출 대기용).
 */
@Composable
fun ChallengeLoadingScreen(
    modifier: Modifier = Modifier,
    alignment: LoadingAlignment = LoadingAlignment.Center,
    overlay: Boolean = false,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (overlay) {
                    Modifier
                        .background(ChallengeTheme.colorScheme.background.screen.copy(alpha = OVERLAY_BACKGROUND_ALPHA))
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    awaitPointerEvent().changes.forEach { it.consume() }
                                }
                            }
                        }
                } else {
                    Modifier
                },
            ),
        contentAlignment = when (alignment) {
            LoadingAlignment.Center -> Alignment.Center
            LoadingAlignment.Top -> Alignment.TopCenter
        },
    ) {
        CircularProgressIndicator(
            modifier = Modifier
                .then(if (alignment == LoadingAlignment.Top) Modifier.padding(top = 64.dp) else Modifier)
                .semantics { contentDescription = "불러오는 중" },
            color = ChallengeTheme.colorScheme.point,
        )
    }
}

@ThemePreviews
@Composable
private fun ChallengeLoadingScreenPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            ChallengeLoadingScreen()
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengeLoadingScreenTopPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            ChallengeLoadingScreen(alignment = LoadingAlignment.Top)
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengeLoadingScreenOverlayPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            Text(
                text = "아래 화면",
                style = ChallengeTheme.typography.bold18,
                color = ChallengeTheme.colorScheme.text.primary,
                modifier = Modifier.padding(24.dp),
            )
            ChallengeLoadingScreen(overlay = true)
        }
    }
}
