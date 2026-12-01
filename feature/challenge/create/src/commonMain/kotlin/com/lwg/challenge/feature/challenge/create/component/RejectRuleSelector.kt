package com.lwg.challenge.feature.challenge.create.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.components.button.SelectedButtonDefaults
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.challenge.RejectRule
import com.lwg.challenge.feature.challenge.create.contract.hint
import com.lwg.challenge.ui.components.label

/** 거절 시 규칙 세로 2장 선택 카드. 3명 이상 챌린지에서만 보인다. */
@Composable
internal fun RejectRuleSelector(
    selected: RejectRule,
    onSelect: (RejectRule) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = "누가 거절하면",
            style = ChallengeTheme.typography.medium12,
            color = ChallengeTheme.colorScheme.text.secondary,
        )

        VerticalSpacer(6.dp)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            RejectRule.entries.forEach { rule ->
                RejectRuleCard(
                    rule = rule,
                    selected = rule == selected,
                    onClick = { onSelect(rule) },
                )
            }
        }

        VerticalSpacer(6.dp)

        Text(
            text = "이 규칙은 계약서에 적혀서, 수락하는 사람 모두가 동의하고 서명해",
            style = ChallengeTheme.typography.medium12,
            color = ChallengeTheme.colorScheme.text.secondary,
        )
    }
}

// SelectedButton 은 가운데 정렬·medium14 고정이라, 같은 선택 색을 쓰되 왼쪽 정렬 2줄 카드로 따로 그린다
@Composable
private fun RejectRuleCard(
    rule: RejectRule,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val point = ChallengeTheme.colorScheme.point
    val shape = SelectedButtonDefaults.Shape

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (selected) {
                    point.copy(alpha = SelectedButtonDefaults.SelectedContainerAlpha)
                } else {
                    ChallengeTheme.colorScheme.background.field
                },
            )
            .then(
                if (selected) {
                    Modifier.border(border = BorderStroke(1.dp, point), shape = shape)
                } else {
                    Modifier
                },
            )
            .clickable(onClick = onClick)
            .semantics {
                role = Role.RadioButton
                this.selected = selected
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(SelectedButtonDefaults.TextSpacing)) {
            Text(
                text = rule.label,
                style = ChallengeTheme.typography.bold14,
                color = if (selected) point else ChallengeTheme.colorScheme.text.secondary,
            )
            Text(
                text = rule.hint,
                style = ChallengeTheme.typography.medium12,
                color = if (selected) {
                    point.copy(alpha = SelectedButtonDefaults.SelectedSupportingAlpha)
                } else {
                    ChallengeTheme.colorScheme.text.secondary.copy(
                        alpha = SelectedButtonDefaults.UnselectedSupportingAlpha,
                    )
                },
            )
        }
    }
}

@Composable
private fun RejectRuleSelectorPreviewBox(selected: RejectRule) {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            RejectRuleSelector(selected = selected, onSelect = {})
        }
    }
}

@ThemePreviews
@Composable
private fun RejectRuleSelectorCancelAllPreview() {
    RejectRuleSelectorPreviewBox(selected = RejectRule.CANCEL_ALL)
}

@ThemePreviews
@Composable
private fun RejectRuleSelectorContinuePreview() {
    RejectRuleSelectorPreviewBox(selected = RejectRule.CONTINUE)
}
