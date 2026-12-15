package com.lwg.challenge.feature.challenge.create

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lwg.challenge.designsystem.components.ChallengeLoadingScreen
import com.lwg.challenge.designsystem.components.ChallengeScaffold
import com.lwg.challenge.designsystem.components.ChallengeTopBar
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.friend.Friend
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.feature.challenge.create.component.BetIneligibleSheet
import com.lwg.challenge.feature.challenge.create.component.DeadlineCalendarSheet
import com.lwg.challenge.feature.challenge.create.component.NonFriendPairsSheet
import com.lwg.challenge.feature.challenge.create.component.WizardProgressBar
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateModalEffect
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateStep
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateUiEffect
import com.lwg.challenge.feature.challenge.create.contract.BetType
import com.lwg.challenge.feature.challenge.create.contract.ChallengeCreateUiState
import com.lwg.challenge.feature.challenge.create.screen.BetInputScreen
import com.lwg.challenge.feature.challenge.create.screen.DeadlineInputScreen
import com.lwg.challenge.feature.challenge.create.screen.FriendPickScreen
import com.lwg.challenge.feature.challenge.create.screen.MissionInputScreen
import com.lwg.challenge.feature.challenge.create.screen.OathScreen
import com.lwg.challenge.navigation.LocalMainAction
import com.lwg.challenge.navigation.LocalNavigateAction
import com.lwg.challenge.navigation.Route
import com.lwg.challenge.ui.components.PlatformBackHandler
import kotlinx.datetime.LocalDate
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun ChallengeCreateRoute(
    preselectedFriendId: Long?,
    viewModel: ChallengeCreateViewModel = koinViewModel { parametersOf(preselectedFriendId) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val modalEffect by viewModel.modalEffect.collectAsStateWithLifecycle()
    val mainAction = LocalMainAction.current
    val navigator = LocalNavigateAction.current

    LaunchedEffect(viewModel) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is ChallengeCreateUiEffect.ShowMessage -> mainAction.showSnackBar(effect.message)
                ChallengeCreateUiEffect.NavigateBack -> navigator.popBackStack()
            }
        }
    }

    val onBack = {
        if (uiState.step != ChallengeCreateStep.FRIEND_PICK) {
            viewModel.goToPreviousStep()
        } else {
            navigator.popBackStack()
        }
    }

    PlatformBackHandler(enabled = true, onBack = onBack)

    ChallengeCreateContent(
        uiState = uiState,
        onBack = onBack,
        onToggleFriend = viewModel::toggleFriend,
        onConfirmFriends = viewModel::goToNextStep,
        onClickAddFriend = { navigator.navigateTo(Route.Friends.Search) },
        onRetryLoadFriends = viewModel::retryLoadFriends,
        onMyMissionChange = viewModel::updateMyMission,
        onPenaltyChange = viewModel::updatePenalty,
        onChallengeDateChange = viewModel::selectChallengeDate,
        onOpenDeadlineCalendar = viewModel::openDeadlineCalendar,
        onBetTypeSelect = viewModel::selectBetType,
        onPointDigit = viewModel::appendBetPointDigit,
        onPointDelete = viewModel::deleteBetPointDigit,
        onPointClear = viewModel::clearBetPoint,
        onPointAdd = viewModel::addBetPoint,
        onNext = viewModel::goToNextStep,
        onSignatureChange = viewModel::updateSignature,
        onSubmit = viewModel::submit,
    )

    ChallengeCreateModalContent(
        modalEffect = modalEffect,
        uiState = uiState,
        onChallengeDateChange = viewModel::selectChallengeDate,
        onChangeBetAmount = viewModel::changeBetAmount,
        onExcludeIneligibleFriends = viewModel::excludeIneligibleFriends,
        onSwitchToTextBet = viewModel::switchToTextBet,
        onReselectFriends = viewModel::reselectFriends,
        onDismiss = viewModel::dismissModal,
    )
}

@Composable
private fun ChallengeCreateContent(
    uiState: ChallengeCreateUiState,
    onBack: () -> Unit,
    onToggleFriend: (Friend) -> Unit,
    onConfirmFriends: () -> Unit,
    onClickAddFriend: () -> Unit,
    onRetryLoadFriends: () -> Unit,
    onMyMissionChange: (String) -> Unit,
    onPenaltyChange: (String) -> Unit,
    onChallengeDateChange: (LocalDate) -> Unit,
    onOpenDeadlineCalendar: () -> Unit,
    onBetTypeSelect: (BetType) -> Unit,
    onPointDigit: (Int) -> Unit,
    onPointDelete: () -> Unit,
    onPointClear: () -> Unit,
    onPointAdd: (Long) -> Unit,
    onNext: () -> Unit,
    onSignatureChange: (Signature) -> Unit,
    onSubmit: () -> Unit,
) {
    ChallengeScaffold(
        statusBarColor = ChallengeTheme.colorScheme.background.card,
        topBar = {
            ChallengeTopBar(
                title = "새 챌린지",
                onBack = onBack,
            )
            WizardProgressBar(step = uiState.step)
        },
    ) {
        when (uiState) {
            ChallengeCreateUiState.Loading -> ChallengeLoadingScreen()

            is ChallengeCreateUiState.FriendPick -> FriendPickScreen(
                uiState = uiState,
                onToggleFriend = onToggleFriend,
                onConfirmFriends = onConfirmFriends,
                onClickAddFriend = onClickAddFriend,
                onRetryLoadFriends = onRetryLoadFriends,
            )

            is ChallengeCreateUiState.MissionInput -> MissionInputScreen(
                uiState = uiState,
                onMyMissionChange = onMyMissionChange,
                onNext = onNext,
            )

            is ChallengeCreateUiState.BetInput -> BetInputScreen(
                uiState = uiState,
                onBetTypeSelect = onBetTypeSelect,
                onPenaltyChange = onPenaltyChange,
                onPointDigit = onPointDigit,
                onPointDelete = onPointDelete,
                onPointClear = onPointClear,
                onPointAdd = onPointAdd,
                onNext = onNext,
            )

            is ChallengeCreateUiState.DeadlineInput -> DeadlineInputScreen(
                uiState = uiState,
                onChallengeDateChange = onChallengeDateChange,
                onOpenDeadlineCalendar = onOpenDeadlineCalendar,
                onNext = onNext,
            )

            is ChallengeCreateUiState.Oath -> OathScreen(
                uiState = uiState,
                onSignatureChange = onSignatureChange,
                onSubmit = onSubmit,
            )
        }
    }
}

@Composable
private fun ChallengeCreateModalContent(
    modalEffect: ChallengeCreateModalEffect,
    uiState: ChallengeCreateUiState,
    onChallengeDateChange: (LocalDate) -> Unit,
    onChangeBetAmount: () -> Unit,
    onExcludeIneligibleFriends: () -> Unit,
    onSwitchToTextBet: () -> Unit,
    onReselectFriends: () -> Unit,
    onDismiss: () -> Unit,
) {
    when (modalEffect) {
        ChallengeCreateModalEffect.Hidden -> Unit

        ChallengeCreateModalEffect.DeadlineCalendar -> if (uiState is ChallengeCreateUiState.DeadlineInput) {
            DeadlineCalendarSheet(
                challengeDate = uiState.challengeDate,
                today = uiState.today,
                selectableDates = uiState.selectableDates,
                onDateSelect = onChallengeDateChange,
                onDismiss = onDismiss,
            )
        }

        is ChallengeCreateModalEffect.BetIneligible -> BetIneligibleSheet(
            sheet = modalEffect,
            onChangeAmount = onChangeBetAmount,
            onExclude = onExcludeIneligibleFriends,
            onDismiss = onDismiss,
        )

        is ChallengeCreateModalEffect.NonFriendPairs -> NonFriendPairsSheet(
            sheet = modalEffect,
            onSwitchToTextBet = onSwitchToTextBet,
            onReselectFriends = onReselectFriends,
            onDismiss = onDismiss,
        )
    }
}
