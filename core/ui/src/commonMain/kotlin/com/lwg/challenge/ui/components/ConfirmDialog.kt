package com.lwg.challenge.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

/**
 * 확인/취소 2버튼 다이얼로그. design.md §3.3.2.
 *
 * @param destructive 되돌릴 수 없는 행위인지. 색을 개별 파라미터로 열지 않고 이 플래그 하나로 묶는다 —
 *   열어 두면 호출부마다 다른 색 조합을 넘길 수 있게 되어 위계 규칙이 컴포넌트 밖으로 새어 나간다.
 * @param confirmLoading 확인 요청이 진행 중인지. 결과를 모른 채 닫히지 않게 두 버튼·바깥 탭·뒤로를 모두 잠근다.
 * @param message null 이면 본문 문장 없이 [content] 만 그린다
 * @param content 본문 문장 아래 붙는 내용(목록 등)
 */
@Composable
fun ConfirmDialog(
    title: String,
    message: String?,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String = "취소",
    destructive: Boolean = false,
    confirmLoading: Boolean = false,
    content: (@Composable () -> Unit)? = null,
) {
    // 파괴적일 때 확인=error / 취소=primary 로 뒤집는다. PermissionSettingsDialog 와 반대인 것이 의도다 —
    // 안전한 쪽이 먼저 눈에 들어와야 하는데 Material3 AlertDialog 는 confirmButton 이 오른쪽(강조 위치)에
    // 고정돼 있어 자리를 바꿀 수 없다. 그래서 색으로 뒤집는다.
    val confirmColor = if (destructive) {
        ChallengeTheme.colorScheme.error
    } else {
        ChallengeTheme.colorScheme.text.point
    }
    val dismissColor = if (destructive) {
        ChallengeTheme.colorScheme.text.point
    } else {
        ChallengeTheme.colorScheme.text.secondary
    }

    AlertDialog(
        onDismissRequest = { if (!confirmLoading) onDismiss() },
        modifier = modifier,
        properties = DialogProperties(
            dismissOnBackPress = !confirmLoading,
            dismissOnClickOutside = !confirmLoading,
        ),
        containerColor = ChallengeTheme.colorScheme.background.screen,
        title = {
            Text(
                text = title,
                style = ChallengeTheme.typography.bold18,
                color = ChallengeTheme.colorScheme.text.primary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                message?.let {
                    Text(
                        text = it,
                        style = ChallengeTheme.typography.medium14,
                        color = ChallengeTheme.colorScheme.text.secondary,
                    )
                }
                content?.invoke()
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !confirmLoading) {
                // 글자를 투명하게 남겨 진행 표시로 바뀌어도 버튼 폭이 흔들리지 않게 한다
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = confirmLabel,
                        style = ChallengeTheme.typography.medium14,
                        color = confirmColor,
                        modifier = Modifier.alpha(if (confirmLoading) 0f else 1f),
                    )
                    if (confirmLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(18.dp)
                                .semantics { contentDescription = "처리 중" },
                            color = confirmColor,
                            strokeWidth = 2.dp,
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !confirmLoading) {
                Text(
                    text = dismissLabel,
                    style = ChallengeTheme.typography.medium14,
                    color = if (confirmLoading) ChallengeTheme.colorScheme.text.secondary else dismissColor,
                )
            }
        },
    )
}

@ThemePreviews
@Composable
private fun ConfirmDialogDestructivePreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ConfirmDialog(
                title = "정말 탈퇴하시겠어요?",
                message = "계정 정보와 인증 사진이 삭제되고 되돌릴 수 없어요.\n\n" +
                    "지난 챌린지의 계약서와 결과는 상대방의 기록이라 남아요 — " +
                    "상대 화면에서 나는 '탈퇴한 사용자' 로 보여요.",
                confirmLabel = "탈퇴하기",
                onConfirm = {},
                onDismiss = {},
                destructive = true,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ConfirmDialogPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ConfirmDialog(
                title = "챌린지를 취소할까요?",
                message = "상대가 아직 수락하지 않은 도전장이에요.",
                confirmLabel = "취소하기",
                onConfirm = {},
                onDismiss = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ConfirmDialogLoadingPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ConfirmDialog(
                title = "도전장을 거절할까요?",
                message = "이 맹세에서 나만 빠져요. 되돌릴 수 없어요.",
                confirmLabel = "거절하기",
                onConfirm = {},
                onDismiss = {},
                destructive = true,
                confirmLoading = true,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ConfirmDialogContentPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ConfirmDialog(
                title = "정산한 뒤 탈퇴할 수 있어요",
                message = "친구에게 줄 돈이 남아 있어요.",
                confirmLabel = "장부 보기",
                onConfirm = {},
                onDismiss = {},
                dismissLabel = "닫기",
            ) {
                Text(
                    text = "민수 5,000원",
                    style = ChallengeTheme.typography.medium14,
                    color = ChallengeTheme.colorScheme.text.primary,
                )
            }
        }
    }
}
