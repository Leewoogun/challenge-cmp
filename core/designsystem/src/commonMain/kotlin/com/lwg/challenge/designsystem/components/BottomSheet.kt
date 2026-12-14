package com.lwg.challenge.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

private const val SHEET_MAX_HEIGHT_FRACTION = 0.9f

/**
 * 제목 · 부제 · 본문을 가진 모달 바텀시트.
 *
 * @param scrollable `false` 면 본문을 스크롤로 감싸지 않는다. 탭처럼 고정할 머리가 있는 본문이 스스로 스크롤할 때 쓴다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeBottomSheet(
    onDismiss: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    scrollable: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    val maxHeight = with(density) { (LocalWindowInfo.current.containerSize.height * SHEET_MAX_HEIGHT_FRACTION).toDp() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier.heightIn(max = maxHeight),
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        containerColor = ChallengeTheme.colorScheme.background.card,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                width = 36.dp,
                height = 4.dp,
                color = ChallengeTheme.colorScheme.line.border,
            )
        },
    ) {
        ChallengeBottomSheetContent(
            title = title,
            subtitle = subtitle,
            scrollable = scrollable,
            content = content,
        )
    }
}

/** [ChallengeBottomSheet] 의 안쪽. 모달 없이 Preview 에서 같은 모양을 그릴 때도 쓴다. */
@Composable
fun ChallengeBottomSheetContent(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    scrollable: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.padding(horizontal = 20.dp)) {
        Text(
            text = title,
            style = ChallengeTheme.typography.bold20,
            color = ChallengeTheme.colorScheme.text.primary,
            modifier = Modifier.semantics { heading() },
        )

        if (subtitle != null) {
            VerticalSpacer(4.dp)

            Text(
                text = subtitle,
                style = ChallengeTheme.typography.medium14,
                color = ChallengeTheme.colorScheme.text.secondary,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                .padding(top = 16.dp, bottom = 24.dp),
            content = content,
        )
    }
}

@ThemePreviews
@Composable
private fun ChallengeBottomSheetContentPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.card)) {
            ChallengeBottomSheetContent(
                title = "이기고 지는 규칙",
                subtitle = "마감까지 미션을 인증했는지로 정해져요.",
            ) {
                Text(
                    text = "본문이 길면 이 영역만 스크롤돼요.",
                    style = ChallengeTheme.typography.medium14,
                    color = ChallengeTheme.colorScheme.text.primary,
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengeBottomSheetContentNoSubtitlePreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.card)) {
            ChallengeBottomSheetContent(title = "마감 날짜 선택") {
                Text(
                    text = "부제 없이 제목 바로 아래 본문",
                    style = ChallengeTheme.typography.medium14,
                    color = ChallengeTheme.colorScheme.text.secondary,
                )
            }
        }
    }
}
