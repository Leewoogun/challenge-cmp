package com.lwg.challenge.feature.friends.search.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.ChallengeBaseTopBar
import com.lwg.challenge.designsystem.components.ChallengeTopBarBackButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

/**
 * 검색 화면 전용 상단바 — 뒤로가기 + 닉네임 입력.
 * Material3 TextField 의 고정 높이·indicator 를 피하려고 [BasicTextField] 로 입력 박스를 직접 구성한다.
 */
@Composable
internal fun FriendsSearchTopBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    ChallengeBaseTopBar(
        modifier = modifier,
        navigationIcon = { ChallengeTopBarBackButton(onClick = onBack) },
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .focusRequester(focusRequester),
            singleLine = true,
            textStyle = ChallengeTheme.typography.medium14.copy(
                color = ChallengeTheme.colorScheme.text.primary,
            ),
            cursorBrush = SolidColor(ChallengeTheme.colorScheme.point),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ChallengeTheme.colorScheme.background.field)
                        // 지우기 버튼이 48dp 터치 영역 안에 자기 여백을 가진다.
                        .padding(start = 12.dp, end = if (query.isNotEmpty()) 0.dp else 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = ChallengeTheme.colorScheme.icon.secondary,
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "닉네임 검색",
                                style = ChallengeTheme.typography.medium14,
                                color = ChallengeTheme.colorScheme.text.secondary,
                            )
                        }
                        innerTextField()
                    }
                    if (query.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button) { onQueryChange("") },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "검색어 지우기",
                                modifier = Modifier.size(16.dp),
                                tint = ChallengeTheme.colorScheme.icon.secondary,
                            )
                        }
                    }
                }
            },
        )
    }
}

@ThemePreviews
@Composable
private fun FriendsSearchTopBarPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            FriendsSearchTopBar(
                query = "우건",
                onQueryChange = {},
                onBack = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun FriendsSearchTopBarEmptyPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            FriendsSearchTopBar(
                query = "",
                onQueryChange = {},
                onBack = {},
            )
        }
    }
}
