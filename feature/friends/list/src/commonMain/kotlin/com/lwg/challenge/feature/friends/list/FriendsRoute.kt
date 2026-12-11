package com.lwg.challenge.feature.friends.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lwg.challenge.designsystem.components.ChallengeScaffold
import com.lwg.challenge.designsystem.components.ChallengeTabTopBar
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.friend.Friend
import com.lwg.challenge.domain.model.friend.FriendRequest
import com.lwg.challenge.feature.friends.list.contract.FriendsUiEffect
import com.lwg.challenge.feature.friends.list.contract.FriendsUiState
import com.lwg.challenge.feature.friends.list.screen.FriendsEmptyScreen
import com.lwg.challenge.feature.friends.list.screen.FriendsErrorScreen
import com.lwg.challenge.feature.friends.list.screen.FriendsLoadingScreen
import com.lwg.challenge.feature.friends.list.screen.FriendsScreen
import com.lwg.challenge.navigation.LocalMainAction
import com.lwg.challenge.navigation.LocalNavigateAction
import com.lwg.challenge.navigation.Route
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FriendsRoute(
    viewModel: FriendsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val mainAction = LocalMainAction.current
    val navigator = LocalNavigateAction.current

    LaunchedEffect(viewModel) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is FriendsUiEffect.ShowMessage -> mainAction.showSnackBar(effect.message)
            }
        }
    }

    FriendsContent(
        uiState = uiState,
        onClickAddFriend = { navigator.navigateTo(Route.Friends.Search) },
        onClickInvite = viewModel::inviteFriend,
        onAcceptRequest = viewModel::acceptRequest,
        onRejectRequest = viewModel::rejectRequest,
        onFriendClick = { friend -> navigator.navigateTo(Route.Friends.Record(friend.userId)) },
        onRetryClick = viewModel::retry,
    )
}

@Composable
private fun FriendsContent(
    uiState: FriendsUiState,
    onClickAddFriend: () -> Unit,
    onClickInvite: () -> Unit,
    onAcceptRequest: (FriendRequest) -> Unit,
    onRejectRequest: (FriendRequest) -> Unit,
    onFriendClick: (Friend) -> Unit,
    onRetryClick: () -> Unit,
) {
    ChallengeScaffold(
        statusBarColor = ChallengeTheme.colorScheme.background.card,
        topBar = { ChallengeTabTopBar(title = "친구") },
    ) {
        when (uiState) {
            FriendsUiState.Loading -> FriendsLoadingScreen()

            FriendsUiState.Empty -> FriendsEmptyScreen(
                onClickAddFriend = onClickAddFriend,
                onClickInvite = onClickInvite,
            )

            is FriendsUiState.Data -> FriendsScreen(
                uiState = uiState,
                onClickAddFriend = onClickAddFriend,
                onClickInvite = onClickInvite,
                onAcceptRequest = onAcceptRequest,
                onRejectRequest = onRejectRequest,
                onFriendClick = onFriendClick,
            )

            FriendsUiState.Error -> FriendsErrorScreen(onRetryClick = onRetryClick)
        }
    }
}
