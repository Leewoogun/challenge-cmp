package com.lwg.challenge.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

/**
 * 받은 도전장 거절 확인. 맹세 화면과 홈 받은 도전장 카드가 같은 행동이라 같은 문구를 쓴다.
 *
 * @param loading 거절 요청 진행 중. 다이얼로그를 연 채 `거절하기` 에 진행 표시를 한다.
 * @param counterpartNickname 1:1 신청자 닉네임. 그룹이면 null — 남은 사람끼리 진행될지는 서명 수에 달려 있어 단정하지 않는다.
 */
@Composable
fun RejectChallengeConfirmDialog(
    counterpartNickname: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
) {
    ConfirmDialog(
        title = "도전장을 거절할까요?",
        message = if (counterpartNickname != null) {
            "${counterpartNickname}님과의 맹세가 시작되지 않아요. 되돌릴 수 없어요."
        } else {
            "이 맹세에서 나만 빠져요. 되돌릴 수 없어요."
        },
        confirmLabel = "거절하기",
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        modifier = modifier,
        dismissLabel = "취소",
        destructive = true,
        confirmLoading = loading,
    )
}

@ThemePreviews
@Composable
private fun RejectChallengeConfirmDialogOneOnOnePreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            RejectChallengeConfirmDialog(counterpartNickname = "우건", onConfirm = {}, onDismiss = {})
        }
    }
}

@ThemePreviews
@Composable
private fun RejectChallengeConfirmDialogGroupPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            RejectChallengeConfirmDialog(counterpartNickname = null, onConfirm = {}, onDismiss = {})
        }
    }
}

@ThemePreviews
@Composable
private fun RejectChallengeConfirmDialogLoadingPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            RejectChallengeConfirmDialog(counterpartNickname = "우건", onConfirm = {}, onDismiss = {}, loading = true)
        }
    }
}
