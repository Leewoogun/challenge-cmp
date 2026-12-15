package com.lwg.challenge.feature.mypage.mypage

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lwg.challenge.designsystem.components.ChallengeScaffold
import com.lwg.challenge.designsystem.components.ChallengeTabTopBar
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.ThemeMode
import com.lwg.challenge.feature.mypage.mypage.component.ForfeitReceivablesDialog
import com.lwg.challenge.feature.mypage.mypage.component.WithdrawBlockedDialog
import com.lwg.challenge.feature.mypage.mypage.contract.MyPageModalEffect
import com.lwg.challenge.feature.mypage.mypage.contract.MyPageUiEffect
import com.lwg.challenge.feature.mypage.mypage.contract.MyPageUiState
import com.lwg.challenge.feature.mypage.mypage.contract.WithdrawBlockedAction
import com.lwg.challenge.feature.mypage.mypage.screen.MyPageLoadingScreen
import com.lwg.challenge.feature.mypage.mypage.screen.MyPageScreen
import com.lwg.challenge.navigation.LocalMainAction
import com.lwg.challenge.navigation.LocalNavigateAction
import com.lwg.challenge.navigation.Route
import com.lwg.challenge.ui.components.ConfirmDialog
import org.koin.compose.viewmodel.koinViewModel

private const val WITHDRAW_TITLE = "정말 탈퇴하시겠어요?"

// 두 번째 문단이 빠지면 "내 기록이 전부 지워진다" 로 오해한 채 탈퇴한다.
private const val WITHDRAW_MESSAGE = "계정 정보와 인증 사진이 삭제되고 되돌릴 수 없어요.\n\n" +
    "지난 챌린지의 계약서와 결과는 상대방의 기록이라 남아요 — 상대 화면에서 나는 '탈퇴한 사용자' 로 보여요."

@Composable
fun MyPageRoute(
    viewModel: MyPageViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val modalEffect by viewModel.modalEffect.collectAsStateWithLifecycle()
    val mainAction = LocalMainAction.current
    val navigator = LocalNavigateAction.current

    MyPageContent(
        uiState = uiState,
        onPointsClick = viewModel::openLedger,
        onArchiveClick = { navigator.navigateTo(Route.MyPage.Archive) },
        onLogoutClick = mainAction::logout,
        onWithdrawClick = viewModel::requestWithdraw,
        onThemeModeSelected = viewModel::selectThemeMode,
        onRetryProfileClick = viewModel::retryProfile,
    )

    MyPageModalContent(
        modalEffect = modalEffect,
        onConfirmWithdraw = { viewModel.withdraw() },
        onConfirmForfeitAndWithdraw = { viewModel.withdraw(forfeitReceivables = true) },
        onBlockedActionClick = viewModel::selectWithdrawBlockedAction,
        onDismiss = viewModel::dismiss,
    )

    LaunchedEffect(viewModel) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is MyPageUiEffect.ShowMessage -> mainAction.showSnackBar(effect.message)
                MyPageUiEffect.Withdrawn -> mainAction.withdrawn()
                MyPageUiEffect.NavigateToLedger -> navigator.navigateTo(Route.Ledger.List)
                MyPageUiEffect.NavigateToHome -> navigator.switchTab(Route.Home)
            }
        }
    }
}

@Composable
private fun MyPageContent(
    uiState: MyPageUiState,
    onPointsClick: () -> Unit,
    onArchiveClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onRetryProfileClick: () -> Unit,
) {
    ChallengeScaffold(
        statusBarColor = ChallengeTheme.colorScheme.background.card,
        topBar = { ChallengeTabTopBar(title = "마이페이지") },
    ) {
        when (uiState) {
            is MyPageUiState.Loading -> MyPageLoadingScreen()

            is MyPageUiState.Data -> MyPageScreen(
                uiState = uiState,
                onPointsClick = onPointsClick,
                onArchiveClick = onArchiveClick,
                onLogoutClick = onLogoutClick,
                onWithdrawClick = onWithdrawClick,
                onThemeModeSelected = onThemeModeSelected,
                onRetryProfileClick = onRetryProfileClick,
            )
        }
    }
}

@Composable
private fun MyPageModalContent(
    modalEffect: MyPageModalEffect,
    onConfirmWithdraw: () -> Unit,
    onConfirmForfeitAndWithdraw: () -> Unit,
    onBlockedActionClick: (WithdrawBlockedAction) -> Unit,
    onDismiss: () -> Unit,
) {
    when (modalEffect) {
        MyPageModalEffect.Hidden -> Unit

        MyPageModalEffect.ConfirmWithdraw -> ConfirmDialog(
            title = WITHDRAW_TITLE,
            message = WITHDRAW_MESSAGE,
            confirmLabel = "탈퇴하기",
            onConfirm = onConfirmWithdraw,
            onDismiss = onDismiss,
            destructive = true,
        )

        is MyPageModalEffect.ConfirmForfeitReceivables -> ForfeitReceivablesDialog(
            modal = modalEffect,
            onConfirm = onConfirmForfeitAndWithdraw,
            onDismiss = onDismiss,
        )

        is MyPageModalEffect.WithdrawBlocked -> WithdrawBlockedDialog(
            modal = modalEffect,
            onNextActionClick = { onBlockedActionClick(modalEffect.nextAction) },
            onDismiss = onDismiss,
        )
    }
}
