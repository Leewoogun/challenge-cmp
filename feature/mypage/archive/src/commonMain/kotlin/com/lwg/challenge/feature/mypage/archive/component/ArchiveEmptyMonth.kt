package com.lwg.challenge.feature.mypage.archive.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.EmptyStateCard
import com.lwg.challenge.ui.components.EmptyStateContainer

@Composable
internal fun ArchiveEmptyMonth(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    // 가운데 정렬하면 월을 넘길 때마다 같은 빈 화면이 다른 높이에 나타나 바 아래 64dp 에 고정한다.
    EmptyStateCard(
        title = title,
        subtitle = subtitle,
        icon = Icons.Filled.EventBusy,
        modifier = modifier
            .padding(horizontal = 20.dp)
            .padding(top = 64.dp, bottom = 24.dp),
        container = EmptyStateContainer.Plain,
    )
}

/** A형 — 기록 구간 안의 빈 달. 이 방향으로 더 가면 기록이 있는 달이 나온다. */
@ThemePreviews
@Composable
private fun ArchiveEmptyMonthPreview() {
    ArchiveEmptyMonthPreviewContainer {
        ArchiveEmptyMonth(
            title = "8월엔 끝낸 챌린지가 없어요",
            subtitle = "화살표로 다른 달을 볼 수 있어요",
        )
    }
}

/** B형 — 첫 기록보다 이전 달. 더 가도 아무것도 없다는 사실을 부제가 대신 말한다. */
@ThemePreviews
@Composable
private fun ArchiveEmptyMonthBeforeFirstRecordPreview() {
    ArchiveEmptyMonthPreviewContainer {
        ArchiveEmptyMonth(
            title = "3월엔 끝낸 챌린지가 없어요",
            subtitle = "첫 기록은 2026년 5월이에요",
        )
    }
}

@Composable
private fun ArchiveEmptyMonthPreviewContainer(content: @Composable () -> Unit) {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            content()
        }
    }
}
