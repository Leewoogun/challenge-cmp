package com.lwg.challenge.ui.components.ledger

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

/** 할 일 한 줄 — 아이콘 + 글자. 색만으로 말하지 않는다. */
@Composable
internal fun LedgerTodoLabel(
    todo: LedgerTodo,
    modifier: Modifier = Modifier,
) {
    val visual = todoVisualOf(todo)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = visual.icon,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = visual.iconTint,
        )
        Text(
            text = todo.text,
            style = ChallengeTheme.typography.medium12,
            color = visual.textColor,
            maxLines = 1,
        )
    }
}

private class TodoVisual(val icon: ImageVector, val iconTint: Color, val textColor: Color)

@Composable
private fun todoVisualOf(todo: LedgerTodo): TodoVisual = when (todo) {
    LedgerTodo.SENT_TO_ME -> TodoVisual(
        icon = Icons.AutoMirrored.Filled.Send,
        iconTint = ChallengeTheme.colorScheme.warning,
        textColor = ChallengeTheme.colorScheme.warning,
    )
    LedgerTodo.AWAITING_CONFIRM -> TodoVisual(
        icon = Icons.Filled.Schedule,
        iconTint = ChallengeTheme.colorScheme.icon.secondary,
        textColor = ChallengeTheme.colorScheme.text.secondary,
    )
}

@ThemePreviews
@Composable
private fun LedgerTodoLabelPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LedgerTodoLabel(todo = LedgerTodo.SENT_TO_ME)
            LedgerTodoLabel(todo = LedgerTodo.AWAITING_CONFIRM)
        }
    }
}
