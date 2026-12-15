package com.lwg.challenge.feature.ledger.list.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.ChallengeBottomSheet
import com.lwg.challenge.designsystem.components.ChallengeBottomSheetContent
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

private const val HELP_TITLE = "장부는 이렇게 써요"

private val HelpLines = listOf(
    "1포인트는 1원이에요.",
    "포인트 내기가 끝나면 진 사람이 이긴 사람에게 줄 돈이 장부에 쌓여요.",
    "돈은 앱 밖에서 보내요. 받은 사람이 받았어요를 누르면 장부에서 지워져요.",
    "갚은 사람은 갚은 만큼 다시 포인트를 걸 수 있어요.",
)

@Composable
internal fun LedgerHelpSheet(onDismiss: () -> Unit) {
    ChallengeBottomSheet(onDismiss = onDismiss, title = HELP_TITLE) {
        LedgerHelpBody()
    }
}

@Composable
private fun LedgerHelpBody() {
    Column(
        modifier = Modifier.padding(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HelpLines.forEachIndexed { index, line ->
            Row {
                Text(
                    text = "${index + 1}.",
                    style = ChallengeTheme.typography.medium14,
                    color = ChallengeTheme.colorScheme.text.secondary,
                    modifier = Modifier.widthIn(min = 20.dp),
                )
                Text(
                    text = line,
                    style = ChallengeTheme.typography.medium14,
                    color = ChallengeTheme.colorScheme.text.primary,
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun LedgerHelpSheetPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            ChallengeBottomSheetContent(
                title = HELP_TITLE,
                modifier = Modifier.background(ChallengeTheme.colorScheme.background.card),
            ) {
                LedgerHelpBody()
            }
        }
    }
}
