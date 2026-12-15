package com.lwg.challenge.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.button.IconTextButton
import com.lwg.challenge.designsystem.components.button.IconTextButtonStyle
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

/** 빈 상태 카드의 버튼 하나. */
@Immutable
data class EmptyStateAction(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

/** 버튼이 둘일 때 놓는 방향. */
enum class EmptyStateActionsLayout {
    /** 세로로 주 행동 → 보조 행동. */
    Stacked,

    /** 가로 1:1, 보조 행동이 왼쪽. */
    SideBySide,
}

/** 빈 상태를 담는 그릇. */
enum class EmptyStateContainer {
    /** r16 · `background.card` · 테두리 카드. */
    Card,

    /** 그릇 없음. 바깥 여백은 호출부가 준다. */
    Plain,
}

/**
 * 아이콘 + 헤드라인 + 서브라인 + 버튼(0~2개)으로 구성된 빈 상태 카드.
 *
 * @param subtitle null 이면 서브라인 없이 헤드라인만 둔다.
 * @param primaryAction Filled 버튼. null 이면 그리지 않는다.
 * @param secondaryAction Outlined 버튼. null 이면 그리지 않는다.
 */
@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    primaryAction: EmptyStateAction? = null,
    secondaryAction: EmptyStateAction? = null,
    actionsLayout: EmptyStateActionsLayout = EmptyStateActionsLayout.Stacked,
    container: EmptyStateContainer = EmptyStateContainer.Card,
) {
    when (container) {
        EmptyStateContainer.Card -> Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = ChallengeTheme.colorScheme.background.card,
            border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
        ) {
            EmptyStateContent(
                title = title,
                subtitle = subtitle,
                icon = icon,
                primaryAction = primaryAction,
                secondaryAction = secondaryAction,
                actionsLayout = actionsLayout,
                modifier = Modifier.padding(24.dp),
            )
        }

        // 안쪽 24 는 카드 그릇에 딸린 여백이라 그릇이 없으면 같이 빠진다 — 바깥 여백은 호출부가 준다
        EmptyStateContainer.Plain -> EmptyStateContent(
            title = title,
            subtitle = subtitle,
            icon = icon,
            primaryAction = primaryAction,
            secondaryAction = secondaryAction,
            actionsLayout = actionsLayout,
            modifier = modifier,
        )
    }
}

@Composable
private fun EmptyStateContent(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    primaryAction: EmptyStateAction?,
    secondaryAction: EmptyStateAction?,
    actionsLayout: EmptyStateActionsLayout,
    modifier: Modifier = Modifier,
) {
    val primary = ChallengeTheme.colorScheme.point

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(primary.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = primary,
            )
        }

        VerticalSpacer(16.dp)

        Text(
            text = title,
            style = ChallengeTheme.typography.bold16,
            color = ChallengeTheme.colorScheme.text.primary,
        )

        if (subtitle != null) {
            VerticalSpacer(4.dp)

            Text(
                text = subtitle,
                style = ChallengeTheme.typography.medium12,
                color = ChallengeTheme.colorScheme.text.secondary,
            )
        }

        if (primaryAction != null || secondaryAction != null) {
            VerticalSpacer(20.dp)

            when (actionsLayout) {
                EmptyStateActionsLayout.Stacked -> Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    primaryAction?.let { EmptyStateActionButton(it, IconTextButtonStyle.Filled, Modifier.fillMaxWidth()) }
                    secondaryAction?.let { EmptyStateActionButton(it, IconTextButtonStyle.Outlined, Modifier.fillMaxWidth()) }
                }

                EmptyStateActionsLayout.SideBySide -> Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    secondaryAction?.let { EmptyStateActionButton(it, IconTextButtonStyle.Outlined, Modifier.weight(1f)) }
                    primaryAction?.let { EmptyStateActionButton(it, IconTextButtonStyle.Filled, Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun EmptyStateActionButton(
    action: EmptyStateAction,
    style: IconTextButtonStyle,
    modifier: Modifier = Modifier,
) {
    IconTextButton(
        text = action.label,
        icon = action.icon,
        onClick = action.onClick,
        modifier = modifier,
        style = style,
    )
}

@Composable
private fun EmptyStateCardPreviewBox(content: @Composable () -> Unit) {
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
private fun EmptyStateCardPreview() {
    EmptyStateCardPreviewBox {
        EmptyStateCard(
            title = "아직 줄 세울 친구가 없어요",
            subtitle = "친구를 등록하면 누가 개돼지왕인지 가려져요",
            icon = Icons.Filled.Group,
            primaryAction = EmptyStateAction("친구 추가하기", Icons.Filled.PersonAdd, onClick = {}),
        )
    }
}

@ThemePreviews
@Composable
private fun EmptyStateCardStackedPreview() {
    EmptyStateCardPreviewBox {
        EmptyStateCard(
            title = "아직 친구가 없어요",
            subtitle = "친구를 추가하고 함께 챌린지를 시작해 보세요",
            icon = Icons.Filled.Group,
            primaryAction = EmptyStateAction("친구 추가하기", Icons.Filled.PersonAdd, onClick = {}),
            secondaryAction = EmptyStateAction("카카오톡으로 초대하기", Icons.AutoMirrored.Filled.Send, onClick = {}),
        )
    }
}

@ThemePreviews
@Composable
private fun EmptyStateCardSideBySidePreview() {
    EmptyStateCardPreviewBox {
        EmptyStateCard(
            title = "진행 중인 챌린지가 없어요",
            subtitle = "친구에게 새 챌린지를 걸어 보세요",
            icon = Icons.Filled.LocalFireDepartment,
            primaryAction = EmptyStateAction("챌린지 만들기", Icons.Filled.SportsKabaddi, onClick = {}),
            secondaryAction = EmptyStateAction("친구 등록", Icons.Filled.PersonAdd, onClick = {}),
            actionsLayout = EmptyStateActionsLayout.SideBySide,
        )
    }
}

@ThemePreviews
@Composable
private fun EmptyStateCardPlainPreview() {
    EmptyStateCardPreviewBox {
        EmptyStateCard(
            title = "8월엔 끝낸 챌린지가 없어요",
            subtitle = "화살표로 다른 달을 볼 수 있어요",
            icon = Icons.Filled.EventBusy,
            container = EmptyStateContainer.Plain,
        )
    }
}

@ThemePreviews
@Composable
private fun EmptyStateCardNoSubtitlePreview() {
    EmptyStateCardPreviewBox {
        EmptyStateCard(
            title = "주고받을 돈이 없어요",
            subtitle = null,
            icon = Icons.Filled.Handshake,
            container = EmptyStateContainer.Plain,
        )
    }
}
