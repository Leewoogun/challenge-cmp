package com.lwg.challenge.feature.ledger.friend.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.HorizontalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.domain.model.ledger.LedgerEntry
import com.lwg.challenge.domain.model.ledger.LedgerEntryType
import com.lwg.challenge.feature.ledger.friend.PreviewLedgerEntries

/**
 * 친구별 장부 내역 1행. 라벨 없이 금액만 놓이는 자리라 부호를 붙인다.
 *
 * @param onClick 판 행만 non-null. 정산·탈퇴 행은 눌리지 않는다
 */
@Composable
internal fun LedgerEntryRow(
    entry: LedgerEntry,
    title: String,
    subtitle: String?,
    amountText: String,
    contentDescription: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val visual = entryVisualOf(entry)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .clearAndSetSemantics {
                this.contentDescription = contentDescription
                if (onClick != null) {
                    role = Role.Button
                    onClick {
                        onClick()
                        true
                    }
                }
            }
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = visual.icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = visual.tint,
        )
        HorizontalSpacer(12.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = ChallengeTheme.typography.medium14,
                color = ChallengeTheme.colorScheme.text.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            subtitle?.let {
                Text(
                    text = it,
                    style = ChallengeTheme.typography.medium12,
                    color = ChallengeTheme.colorScheme.text.secondary,
                    maxLines = 1,
                )
            }
        }
        HorizontalSpacer(12.dp)
        Text(
            text = amountText,
            style = ChallengeTheme.typography.bold14,
            color = if (entry.amount > 0) {
                ChallengeTheme.colorScheme.text.point
            } else {
                ChallengeTheme.colorScheme.text.secondary
            },
            maxLines = 1,
        )
    }
}

private class EntryVisual(val icon: ImageVector, val tint: Color)

@Composable
private fun entryVisualOf(entry: LedgerEntry): EntryVisual = when (entry.type) {
    LedgerEntryType.CHALLENGE -> when (entry.challenge?.myOutcome) {
        ChallengeOutcome.WIN -> EntryVisual(Icons.Filled.EmojiEvents, ChallengeTheme.colorScheme.icon.point)
        ChallengeOutcome.LOSE, ChallengeOutcome.BOTH_LOSE ->
            EntryVisual(Icons.Filled.Cancel, ChallengeTheme.colorScheme.error)
        ChallengeOutcome.DRAW, null -> EntryVisual(Icons.Filled.HorizontalRule, ChallengeTheme.colorScheme.icon.secondary)
    }
    LedgerEntryType.SETTLE -> EntryVisual(Icons.Filled.Check, ChallengeTheme.colorScheme.success)
    LedgerEntryType.FORFEIT -> EntryVisual(Icons.Filled.Flag, ChallengeTheme.colorScheme.icon.secondary)
    LedgerEntryType.UNKNOWN -> EntryVisual(Icons.Filled.HorizontalRule, ChallengeTheme.colorScheme.icon.secondary)
}

@ThemePreviews
@Composable
private fun LedgerEntryRowPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(horizontal = 16.dp),
        ) {
            LedgerEntryRow(
                entry = PreviewLedgerEntries[0],
                title = "매일 30분 걷기",
                subtitle = "12/13 이겼어요",
                amountText = "+10,000원",
                contentDescription = "",
                onClick = {},
            )
            LedgerEntryRow(
                entry = PreviewLedgerEntries[1],
                title = "정산했어요",
                subtitle = null,
                amountText = "−15,000원",
                contentDescription = "",
                onClick = null,
            )
            LedgerEntryRow(
                entry = PreviewLedgerEntries[2],
                title = "아침 7시 전에 일어나서 물 한 잔 마시고 스트레칭 10분 하기",
                subtitle = "12/9 졌어요",
                amountText = "−5,000원",
                contentDescription = "",
                onClick = {},
            )
            LedgerEntryRow(
                entry = PreviewLedgerEntries[3],
                title = "민수님 탈퇴로 정리됐어요",
                subtitle = null,
                amountText = "+5,000원",
                contentDescription = "",
                onClick = null,
            )
        }
    }
}
