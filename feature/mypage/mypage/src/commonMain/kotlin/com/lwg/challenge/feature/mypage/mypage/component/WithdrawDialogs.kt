package com.lwg.challenge.feature.mypage.mypage.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.HorizontalSpacer
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.user.ActivePointChallenge
import com.lwg.challenge.domain.model.user.ActivePointChallengeStatus
import com.lwg.challenge.domain.model.user.FriendAmount
import com.lwg.challenge.feature.mypage.mypage.contract.MyPageModalEffect
import com.lwg.challenge.ui.components.ConfirmDialog
import com.lwg.challenge.ui.components.formatWon

private val ListRowMinHeight = 44.dp

// 5줄을 넘으면 다이얼로그 안에서 스크롤한다
private val ListMaxHeight = ListRowMinHeight * 5

/** 탈퇴 막힘 안내. 확인(빨강) 없이 닫기와 다음 행동만 둔다. */
@Composable
internal fun WithdrawBlockedDialog(
    modal: MyPageModalEffect.WithdrawBlocked,
    onNextActionClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    ConfirmDialog(
        title = modal.titleText,
        message = modal.messageText,
        confirmLabel = modal.confirmLabel,
        onConfirm = onNextActionClick,
        onDismiss = onDismiss,
        dismissLabel = "닫기",
    ) {
        DialogList {
            if (modal.isPayableBlocked) {
                if (modal.isBothBlocked) DialogListHeading(text = "줄 돈")
                modal.payables.forEach { FriendAmountRow(it) }
            }
            if (modal.isPointGameBlocked) {
                if (modal.isBothBlocked) {
                    VerticalSpacer(8.dp)
                    DialogListHeading(text = "진행 중인 포인트 내기")
                }
                modal.activePointChallenges.forEach { challenge ->
                    DialogListRow(start = challenge.title, end = modal.statusTextOf(challenge))
                }
            }
        }
    }
}

/** 받을 돈이 남아 있으면 포기에 동의해야 탈퇴할 수 있다. */
@Composable
internal fun ForfeitReceivablesDialog(
    modal: MyPageModalEffect.ConfirmForfeitReceivables,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    ConfirmDialog(
        title = "받을 돈을 포기하고 탈퇴할까요?",
        message = modal.messageText,
        confirmLabel = "포기하고 탈퇴",
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        destructive = true,
    ) {
        DialogList {
            modal.receivables.forEach { FriendAmountRow(it) }
        }
    }
}

@Composable
private fun DialogList(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = ListMaxHeight)
            .verticalScroll(rememberScrollState()),
    ) {
        content()
    }
}

@Composable
private fun DialogListHeading(text: String) {
    Text(
        text = text,
        style = ChallengeTheme.typography.medium12,
        color = ChallengeTheme.colorScheme.text.secondary,
        modifier = Modifier.semantics { heading() },
    )
}

// 제목이 줄 돈/받을 돈을 말하므로 금액에 부호를 붙이지 않는다
@Composable
private fun FriendAmountRow(item: FriendAmount) {
    DialogListRow(start = item.friend.nickname, end = formatWon(item.amount), isAmount = true)
}

@Composable
private fun DialogListRow(start: String, end: String, isAmount: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ListRowMinHeight)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = start,
            style = ChallengeTheme.typography.medium14,
            color = ChallengeTheme.colorScheme.text.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        HorizontalSpacer(8.dp)
        Text(
            text = end,
            style = if (isAmount) ChallengeTheme.typography.bold14 else ChallengeTheme.typography.medium12,
            color = if (isAmount) ChallengeTheme.colorScheme.text.primary else ChallengeTheme.colorScheme.text.secondary,
        )
    }
}

private val previewPayables = listOf(
    FriendAmount(UserBrief(userId = 42, nickname = "민수", profileImageUrl = null), 5_000),
    FriendAmount(UserBrief(userId = 43, nickname = "지연", profileImageUrl = null), 1_000),
)

private val previewChallenges = listOf(
    ActivePointChallenge(challengeId = 12, title = "운동 1시간", status = ActivePointChallengeStatus.IN_PROGRESS),
    ActivePointChallenge(challengeId = 11, title = "책 30쪽 읽기", status = ActivePointChallengeStatus.PENDING),
)

@Composable
private fun WithdrawDialogPreviewBox(content: @Composable () -> Unit) {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            content()
        }
    }
}

@ThemePreviews
@Composable
private fun WithdrawBlockedPayablePreview() {
    WithdrawDialogPreviewBox {
        WithdrawBlockedDialog(
            modal = MyPageModalEffect.WithdrawBlocked(payables = previewPayables, activePointChallenges = emptyList()),
            onNextActionClick = {},
            onDismiss = {},
        )
    }
}

@ThemePreviews
@Composable
private fun WithdrawBlockedPointGamePreview() {
    WithdrawDialogPreviewBox {
        WithdrawBlockedDialog(
            modal = MyPageModalEffect.WithdrawBlocked(payables = emptyList(), activePointChallenges = previewChallenges),
            onNextActionClick = {},
            onDismiss = {},
        )
    }
}

@ThemePreviews
@Composable
private fun WithdrawBlockedBothPreview() {
    WithdrawDialogPreviewBox {
        WithdrawBlockedDialog(
            modal = MyPageModalEffect.WithdrawBlocked(payables = previewPayables, activePointChallenges = previewChallenges),
            onNextActionClick = {},
            onDismiss = {},
        )
    }
}

@ThemePreviews
@Composable
private fun ForfeitReceivablesDialogPreview() {
    WithdrawDialogPreviewBox {
        ForfeitReceivablesDialog(
            modal = MyPageModalEffect.ConfirmForfeitReceivables(
                receivables = listOf(
                    FriendAmount(UserBrief(userId = 42, nickname = "민수", profileImageUrl = null), 30_000),
                    FriendAmount(UserBrief(userId = 43, nickname = "지연", profileImageUrl = null), 2_000),
                ),
                receivableTotal = 32_000,
            ),
            onConfirm = {},
            onDismiss = {},
        )
    }
}
