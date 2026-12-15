package com.lwg.challenge.feature.ledger.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lwg.challenge.designsystem.components.ChallengeScaffold
import com.lwg.challenge.designsystem.components.ChallengeTopBar
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.feature.ledger.list.component.LedgerHelpButton
import com.lwg.challenge.feature.ledger.list.component.LedgerHelpSheet
import com.lwg.challenge.feature.ledger.list.contract.LedgerModalEffect
import com.lwg.challenge.feature.ledger.list.contract.LedgerUiEffect
import com.lwg.challenge.feature.ledger.list.contract.LedgerUiState
import com.lwg.challenge.feature.ledger.list.screen.LedgerEmptyScreen
import com.lwg.challenge.feature.ledger.list.screen.LedgerErrorScreen
import com.lwg.challenge.feature.ledger.list.screen.LedgerLoadingScreen
import com.lwg.challenge.feature.ledger.list.screen.LedgerScreen
import com.lwg.challenge.navigation.LocalMainAction
import com.lwg.challenge.navigation.LocalNavigateAction
import com.lwg.challenge.navigation.Route
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LedgerRoute(
    viewModel: LedgerViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val modalEffect by viewModel.modalEffect.collectAsStateWithLifecycle()
    val mainAction = LocalMainAction.current
    val navigator = LocalNavigateAction.current

    LaunchedEffect(viewModel) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is LedgerUiEffect.ShowMessage -> mainAction.showSnackBar(effect.message)
            }
        }
    }

    LedgerContent(
        uiState = uiState,
        onBack = navigator::popBackStack,
        onHelpClick = viewModel::showHelp,
        onFriendClick = navigator::navigateTo,
        onRetryClick = viewModel::retry,
    )

    when (modalEffect) {
        LedgerModalEffect.Hidden -> Unit
        LedgerModalEffect.Help -> LedgerHelpSheet(onDismiss = viewModel::dismiss)
    }
}

@Composable
private fun LedgerContent(
    uiState: LedgerUiState,
    onBack: () -> Unit,
    onHelpClick: () -> Unit,
    onFriendClick: (Route) -> Unit,
    onRetryClick: () -> Unit,
) {
    ChallengeScaffold(
        statusBarColor = ChallengeTheme.colorScheme.background.card,
        topBar = {
            ChallengeTopBar(
                title = "포인트 장부",
                onBack = onBack,
                actions = { LedgerHelpButton(onClick = onHelpClick) },
            )
        },
    ) {
        when (uiState) {
            LedgerUiState.Loading -> LedgerLoadingScreen()
            is LedgerUiState.Error -> LedgerErrorScreen(onRetryClick = onRetryClick)
            LedgerUiState.Empty -> LedgerEmptyScreen()
            is LedgerUiState.Data -> LedgerScreen(uiState = uiState, onFriendClick = onFriendClick)
        }
    }
}
