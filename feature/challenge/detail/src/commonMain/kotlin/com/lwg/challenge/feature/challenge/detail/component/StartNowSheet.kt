package com.lwg.challenge.feature.challenge.detail.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.components.button.NormalButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.challenge.ChallengeParticipant
import com.lwg.challenge.domain.model.challenge.ParticipantResponse

private const val SHEET_TITLE = "지금 시작하면"
private const val SHEET_SUBTITLE = "시작하면 되돌릴 수 없어요."
private const val LEAVERS_NOTICE = "응답하지 않아 거절로 처리돼요"
private const val WAIT_LABEL = "더 기다리기"

private val ButtonHeight = 52.dp

/** 되돌릴 수 없어 빠지는 사람을 이름으로 보여 준다 — 미응답자는 거절로 처리된다. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StartNowSheet(
    startersTitle: String,
    starters: List<ChallengeParticipant>,
    leaversTitle: String,
    leavers: List<ChallengeParticipant>,
    confirmLabel: String,
    nameOf: (ChallengeParticipant) -> String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ChallengeTheme.colorScheme.background.card,
        dragHandle = { BottomSheetDefaults.DragHandle(color = ChallengeTheme.colorScheme.line.divider) },
    ) {
        StartNowSheetContent(
            startersTitle = startersTitle,
            starters = starters,
            leaversTitle = leaversTitle,
            leavers = leavers,
            confirmLabel = confirmLabel,
            nameOf = nameOf,
            onConfirm = onConfirm,
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun StartNowSheetContent(
    startersTitle: String,
    starters: List<ChallengeParticipant>,
    leaversTitle: String,
    leavers: List<ChallengeParticipant>,
    confirmLabel: String,
    nameOf: (ChallengeParticipant) -> String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(start = 20.dp, end = 20.dp, bottom = 24.dp)) {
        Text(
            text = SHEET_TITLE,
            style = ChallengeTheme.typography.bold18,
            color = ChallengeTheme.colorScheme.text.primary,
        )

        VerticalSpacer(4.dp)

        Text(
            text = SHEET_SUBTITLE,
            style = ChallengeTheme.typography.medium14,
            color = ChallengeTheme.colorScheme.text.secondary,
        )

        VerticalSpacer(16.dp)

        SheetGroupCard {
            Text(
                text = startersTitle,
                style = ChallengeTheme.typography.bold12,
                color = ChallengeTheme.colorScheme.success,
            )
            VerticalSpacer(8.dp)
            NameStack(people = starters, nameOf = nameOf)
        }

        VerticalSpacer(12.dp)

        SheetGroupCard {
            Text(
                text = leaversTitle,
                style = ChallengeTheme.typography.bold12,
                color = ChallengeTheme.colorScheme.error,
            )
            VerticalSpacer(4.dp)
            Text(
                text = LEAVERS_NOTICE,
                style = ChallengeTheme.typography.medium12,
                color = ChallengeTheme.colorScheme.text.secondary,
            )
            VerticalSpacer(8.dp)
            NameStack(people = leavers, nameOf = nameOf)
        }

        VerticalSpacer(16.dp)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .weight(1f)
                    .height(ButtonHeight),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.button.border),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ChallengeTheme.colorScheme.button.subText),
            ) {
                Text(
                    text = WAIT_LABEL,
                    style = ChallengeTheme.typography.bold16,
                    color = ChallengeTheme.colorScheme.button.subText,
                )
            }
            NormalButton(
                text = confirmLabel,
                onClick = onConfirm,
                modifier = Modifier
                    .weight(1f)
                    .height(ButtonHeight),
                containerColor = ChallengeTheme.colorScheme.button.background,
                contentColor = ChallengeTheme.colorScheme.button.text,
                textStyle = ChallengeTheme.typography.bold16,
                shape = RoundedCornerShape(12.dp),
            )
        }
    }
}

@Composable
private fun SheetGroupCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = ChallengeTheme.colorScheme.background.cardSub,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            content()
        }
    }
}

@ThemePreviews
@Composable
private fun StartNowSheetContentPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            StartNowSheetContent(
                startersTitle = "함께 시작 2명",
                starters = listOf(
                    previewPerson(1, "이우건", isMe = true, isChallenger = true),
                    previewPerson(2, "민수"),
                ),
                leaversTitle = "빠지는 사람 2명",
                leavers = listOf(
                    previewPerson(3, "지연", response = ParticipantResponse.WAITING),
                    previewPerson(4, "현우", response = ParticipantResponse.WAITING),
                ),
                confirmLabel = "2명으로 시작",
                nameOf = { if (it.isMe) "나" else it.nickname },
                onConfirm = {},
                onDismiss = {},
                modifier = Modifier.background(ChallengeTheme.colorScheme.background.card),
            )
        }
    }
}
