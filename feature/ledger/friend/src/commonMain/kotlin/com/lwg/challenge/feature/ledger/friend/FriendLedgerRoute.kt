package com.lwg.challenge.feature.ledger.friend

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lwg.challenge.designsystem.components.ChallengeScaffold
import com.lwg.challenge.designsystem.components.ChallengeTopBar
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.feature.ledger.friend.component.FriendLedgerCtaBar
import com.lwg.challenge.feature.ledger.friend.contract.FriendLedgerModalEffect
import com.lwg.challenge.feature.ledger.friend.contract.FriendLedgerUiEffect
import com.lwg.challenge.feature.ledger.friend.contract.FriendLedgerUiState
import com.lwg.challenge.feature.ledger.friend.screen.FriendLedgerErrorScreen
import com.lwg.challenge.feature.ledger.friend.screen.FriendLedgerLoadingScreen
import com.lwg.challenge.feature.ledger.friend.screen.FriendLedgerScreen
import com.lwg.challenge.navigation.LocalMainAction
import com.lwg.challenge.navigation.LocalNavigateAction
import com.lwg.challenge.navigation.Route
import com.lwg.challenge.ui.components.ConfirmDialog
import com.lwg.challenge.ui.components.PaginationEffect
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun FriendLedgerRoute(
    friendId: Long,
    viewModel: FriendLedgerViewModel = koinViewModel { parametersOf(friendId) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val modalEffect by viewModel.modalEffect.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val mainAction = LocalMainAction.current
    val navigator = LocalNavigateAction.current

    LaunchedEffect(viewModel) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is FriendLedgerUiEffect.ShowMessage -> mainAction.showSnackBar(effect.message)
            }
        }
    }

    FriendLedgerContent(
        uiState = uiState,
        listState = listState,
        onBack = navigator::popBackStack,
        onEntryClick = navigator::navigateTo,
        onSettlementClick = viewModel::requestSettlement,
        onRetryClick = viewModel::retry,
    )

    FriendLedgerModalContent(
        modalEffect = modalEffect,
        onConfirmSend = viewModel::confirmSend,
        onConfirmReceive = viewModel::confirmReceive,
        onDismiss = viewModel::dismiss,
    )

    PaginationEffect(
        listState = listState,
        onLoadNextPage = viewModel::nextPage,
    )
}

@Composable
private fun FriendLedgerContent(
    uiState: FriendLedgerUiState,
    listState: LazyListState,
    onBack: () -> Unit,
    onEntryClick: (Route) -> Unit,
    onSettlementClick: () -> Unit,
    onRetryClick: () -> Unit,
) {
    ChallengeScaffold(
        statusBarColor = ChallengeTheme.colorScheme.background.card,
        topBar = { ChallengeTopBar(title = uiState.titleText, onBack = onBack) },
    ) {
        when (uiState) {
            FriendLedgerUiState.Loading -> FriendLedgerLoadingScreen()
            is FriendLedgerUiState.Error -> FriendLedgerErrorScreen(onRetryClick = onRetryClick)
            is FriendLedgerUiState.Data -> {
                FriendLedgerScreen(
                    uiState = uiState,
                    listState = listState,
                    onEntryClick = onEntryClick,
                    modifier = Modifier.weight(1f),
                )
                // bottomBar 슬롯은 내비게이션 바 inset 을 받지 않아 다른 화면처럼 content 안 스크롤 영역 아래에 둔다
                uiState.cta?.let { cta ->
                    FriendLedgerCtaBar(
                        cta = cta,
                        text = uiState.ctaText,
                        enabled = uiState.isCtaEnabled,
                        onClick = onSettlementClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun FriendLedgerModalContent(
    modalEffect: FriendLedgerModalEffect,
    onConfirmSend: () -> Unit,
    onConfirmReceive: () -> Unit,
    onDismiss: () -> Unit,
) {
    when (modalEffect) {
        FriendLedgerModalEffect.Hidden -> Unit

        is FriendLedgerModalEffect.SendConfirm -> ConfirmDialog(
            title = modalEffect.titleText,
            message = modalEffect.messageText,
            confirmLabel = "보냈어요",
            onConfirm = onConfirmSend,
            onDismiss = onDismiss,
            confirmLoading = modalEffect.isLoading,
        )

        is FriendLedgerModalEffect.ReceiveConfirm -> ConfirmDialog(
            title = modalEffect.titleText,
            message = modalEffect.messageText,
            confirmLabel = "받았어요",
            onConfirm = onConfirmReceive,
            onDismiss = onDismiss,
            confirmLoading = modalEffect.isLoading,
        )
    }
}
