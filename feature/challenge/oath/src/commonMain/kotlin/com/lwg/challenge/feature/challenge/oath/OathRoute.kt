package com.lwg.challenge.feature.challenge.oath

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lwg.challenge.designsystem.components.ChallengeScaffold
import com.lwg.challenge.designsystem.components.ChallengeTopBar
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.feature.challenge.oath.contract.OathModalEffect
import com.lwg.challenge.feature.challenge.oath.contract.OathUiEffect
import com.lwg.challenge.feature.challenge.oath.contract.OathUiState
import com.lwg.challenge.feature.challenge.oath.screen.OathErrorScreen
import com.lwg.challenge.feature.challenge.oath.screen.OathFormScreen
import com.lwg.challenge.feature.challenge.oath.screen.OathLoadingScreen
import com.lwg.challenge.navigation.LocalMainAction
import com.lwg.challenge.navigation.LocalNavigateAction
import com.lwg.challenge.navigation.Route
import com.lwg.challenge.ui.components.ConfirmDialog
import com.lwg.challenge.ui.components.PlatformBackHandler
import com.lwg.challenge.ui.components.RejectChallengeConfirmDialog
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun OathRoute(
    challengeId: Long,
    viewModel: OathViewModel = koinViewModel { parametersOf(challengeId) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val modalEffect by viewModel.modalEffect.collectAsStateWithLifecycle()
    val mainAction = LocalMainAction.current
    val navigator = LocalNavigateAction.current

    LaunchedEffect(viewModel) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is OathUiEffect.ShowMessage -> mainAction.showSnackBar(effect.message)
                OathUiEffect.NavigateBack -> navigator.popBackStack()
            }
        }
    }

    // 상태로 들고 있어 구독 전에 판정이 끝나도 놓치지 않는다. 교체라 뒤로 하면 들어온 화면으로 간다.
    LaunchedEffect(uiState) {
        val unanswerable = uiState as? OathUiState.Unanswerable ?: return@LaunchedEffect
        mainAction.showSnackBar(unanswerable.message)
        navigator.replace(Route.Challenge.Detail(unanswerable.challengeId))
    }

    // 시스템 백도 TopBar 뒤로가기와 같은 경로를 태운다 — 작성 중이면 확인부터 받는다.
    PlatformBackHandler(enabled = true) {
        viewModel.requestExit()
    }

    OathContent(
        uiState = uiState,
        onBack = viewModel::requestExit,
        onRetry = viewModel::retry,
        onMyMissionChange = viewModel::updateMyMission,
        onSignatureChange = viewModel::updateSignature,
        onSubmit = viewModel::submit,
        onRejectClick = viewModel::requestReject,
    )

    // uiState 분기 밖에 둔다 — Loading / Error 상태에서도 모달을 띄울 수 있어야 한다.
    OathModalContent(
        modalEffect = modalEffect,
        onConfirmExit = viewModel::confirmExit,
        onConfirmReject = viewModel::confirmReject,
        onDismiss = viewModel::dismiss,
    )
}

@Composable
private fun OathContent(
    uiState: OathUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onMyMissionChange: (String) -> Unit,
    onSignatureChange: (Signature) -> Unit,
    onSubmit: () -> Unit,
    onRejectClick: () -> Unit,
) {
    ChallengeScaffold(
        statusBarColor = ChallengeTheme.colorScheme.background.card,
        topBar = {
            ChallengeTopBar(
                title = "영혼의 맹세",
                onBack = onBack,
            )
        },
    ) {
        when (uiState) {
            // 상세로 교체되기 전까지 폼이 번쩍 보이지 않게 로딩을 유지한다
            OathUiState.Loading, is OathUiState.Unanswerable -> OathLoadingScreen()

            is OathUiState.Error -> OathErrorScreen(onRetry = onRetry)

            is OathUiState.Data -> OathFormScreen(
                uiState = uiState,
                onMyMissionChange = onMyMissionChange,
                onSignatureChange = onSignatureChange,
                onSubmit = onSubmit,
                onRejectClick = onRejectClick,
                onBackClick = onBack,
            )
        }
    }
}

@Composable
private fun OathModalContent(
    modalEffect: OathModalEffect,
    onConfirmExit: () -> Unit,
    onConfirmReject: () -> Unit,
    onDismiss: () -> Unit,
) {
    when (modalEffect) {
        OathModalEffect.Hidden -> Unit

        OathModalEffect.ExitConfirm -> ConfirmDialog(
            title = "작성 중인 내용이 사라져요",
            message = "입력한 미션과 서명이 저장되지 않아요.",
            confirmLabel = "나가기",
            onConfirm = onConfirmExit,
            onDismiss = onDismiss,
            dismissLabel = "계속 작성",
            destructive = true,
        )

        is OathModalEffect.RejectConfirm -> RejectChallengeConfirmDialog(
            counterpartNickname = modalEffect.counterpartNickname,
            onConfirm = onConfirmReject,
            onDismiss = onDismiss,
            loading = modalEffect.isLoading,
        )
    }
}
