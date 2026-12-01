package com.lwg.challenge.feature.challenge.create.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.friend.Friend
import com.lwg.challenge.feature.challenge.create.component.StepHeader
import com.lwg.challenge.feature.challenge.create.component.FriendPickItem
import com.lwg.challenge.feature.challenge.create.component.FriendPickPlaceholderCard
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateUiState
import com.lwg.challenge.feature.challenge.create.contract.MAX_INVITEES
import com.lwg.challenge.ui.components.LoadingIconButton
import kotlinx.datetime.LocalDateTime

private const val BAR_BACKGROUND_ALPHA = 0.9f

@Composable
internal fun FriendPickScreen(
    uiState: ChallengeCreateUiState.FriendPick,
    onToggleFriend: (Friend) -> Unit,
    onConfirmFriends: () -> Unit,
    onClickAddFriend: () -> Unit,
    onRetryLoadFriends: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 하단 바 구분선이 전체 폭에 걸쳐야 해서 좌우 패딩은 자식마다 준다
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 16.dp),
    ) {
        StepHeader(
            title = "누구에게 걸래? 🔥",
            subtitle = "함께할 친구를 골라 · 최대 ${MAX_INVITEES}명",
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        VerticalSpacer(24.dp)

        when {
            uiState.loadFailed -> FriendPickPlaceholderCard(
                title = "친구 목록을 불러오지 못했어요",
                subtitle = "잠시 후 다시 시도해주세요",
                ctaLabel = "다시 시도",
                ctaIcon = Icons.Filled.Refresh,
                onClickCta = onRetryLoadFriends,
                modifier = Modifier.padding(horizontal = 20.dp),
            )

            uiState.isFriendsEmpty -> FriendPickPlaceholderCard(
                title = "아직 친구가 없어요",
                subtitle = "친구를 추가하고 챌린지를 걸어보세요",
                ctaLabel = "친구 추가하기",
                ctaIcon = Icons.Filled.PersonAdd,
                onClickCta = onClickAddFriend,
                modifier = Modifier.padding(horizontal = 20.dp),
            )

            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(
                        items = uiState.friends,
                        key = { it.userId },
                    ) { friend ->
                        FriendPickItem(
                            profileImageUrl = friend.profileImageUrl,
                            nickname = friend.nickname,
                            selected = uiState.isSelected(friend),
                            enabled = uiState.isSelectable(friend),
                            onClick = { onToggleFriend(friend) },
                        )
                    }
                }

                FriendPickBottomBar(
                    uiState = uiState,
                    onConfirmFriends = onConfirmFriends,
                )
            }
        }
    }
}

@Composable
private fun FriendPickBottomBar(
    uiState: ChallengeCreateUiState.FriendPick,
    onConfirmFriends: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ChallengeTheme.colorScheme.background.screen.copy(alpha = BAR_BACKGROUND_ALPHA)),
    ) {
        HorizontalDivider(thickness = 1.dp, color = ChallengeTheme.colorScheme.line.border)

        Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp)) {
            if (uiState.isMaxReached) {
                Text(
                    text = "최대 ${MAX_INVITEES}명까지 함께할 수 있어 (나 포함 ${MAX_INVITEES + 1}명)",
                    style = ChallengeTheme.typography.medium12,
                    color = ChallengeTheme.colorScheme.warning,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                VerticalSpacer(8.dp)
            }

            LoadingIconButton(
                text = uiState.ctaText,
                icon = Icons.Filled.SportsKabaddi,
                enabled = uiState.canProceed,
                loading = false,
                onClick = onConfirmFriends,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun FriendPickScreenDataPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            FriendPickScreen(
                uiState = previewState(
                    friends = listOf(previewFriend(1, "우건"), previewFriend(2, "도전왕")),
                    selectedFriendIds = listOf(2L),
                ),
                onToggleFriend = {},
                onConfirmFriends = {},
                onClickAddFriend = {},
                onRetryLoadFriends = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun FriendPickScreenNoSelectionPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            FriendPickScreen(
                uiState = previewState(
                    friends = listOf(previewFriend(1, "우건"), previewFriend(2, "도전왕")),
                ),
                onToggleFriend = {},
                onConfirmFriends = {},
                onClickAddFriend = {},
                onRetryLoadFriends = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun FriendPickScreenMaxReachedPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            FriendPickScreen(
                uiState = previewState(
                    friends = listOf(
                        previewFriend(1, "민수"),
                        previewFriend(2, "지연"),
                        previewFriend(3, "현우"),
                        previewFriend(4, "서윤"),
                        previewFriend(5, "도전왕"),
                    ),
                    selectedFriendIds = listOf(1L, 2L, 3L, 4L),
                ),
                onToggleFriend = {},
                onConfirmFriends = {},
                onClickAddFriend = {},
                onRetryLoadFriends = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun FriendPickScreenEmptyPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            FriendPickScreen(
                uiState = previewState(friends = emptyList()),
                onToggleFriend = {},
                onConfirmFriends = {},
                onClickAddFriend = {},
                onRetryLoadFriends = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun FriendPickScreenLoadFailedPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            FriendPickScreen(
                uiState = previewState(friends = emptyList(), loadFailed = true),
                onToggleFriend = {},
                onConfirmFriends = {},
                onClickAddFriend = {},
                onRetryLoadFriends = {},
            )
        }
    }
}

private fun previewFriend(id: Long, nickname: String) = Friend(
    userId = id,
    nickname = nickname,
    profileImageUrl = null,
    since = LocalDateTime.parse("2026-01-01T00:00:00"),
)

private fun previewState(
    friends: List<Friend>,
    selectedFriendIds: List<Long> = emptyList(),
    loadFailed: Boolean = false,
) = ChallengeCreateUiState.FriendPick(
    friends = friends,
    selectedFriendIds = selectedFriendIds,
    loadFailed = loadFailed,
)
