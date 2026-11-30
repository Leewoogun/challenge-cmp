package com.lwg.challenge.ui.components.card.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.VerificationStatus
import com.lwg.challenge.domain.model.challenge.ChallengeCardParticipant
import com.lwg.challenge.ui.components.card.ChallengeCardScope

/**
 * 3명 이상 카드에서 `상대 미션` 행 대신 다른 사람을 요약하는 줄. 미션을 다 그리면 홈 카드가 상세가 된다.
 *
 * @param summaryText 스택 오른쪽 요약 (예: `3명 중 2명 인증 · 기권 1`)
 */
@Composable
fun ChallengeCardOthersStackRow(
    label: String,
    avatars: List<MemberAvatar>,
    summaryText: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            style = ChallengeTheme.typography.medium12,
            color = ChallengeTheme.colorScheme.text.secondary,
        )
        MemberAvatarStackWithSummary(avatars = avatars, summaryText = summaryText)
    }
}

/** 받은 도전장·시작 대기 카드처럼 라벨 없이 스택과 요약만 두는 줄. */
@Composable
fun MemberAvatarStackWithSummary(
    avatars: List<MemberAvatar>,
    summaryText: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MemberAvatarStack(avatars = avatars)
        Text(
            text = summaryText,
            style = ChallengeTheme.typography.medium12,
            color = ChallengeTheme.colorScheme.text.secondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun ChallengeCardScope.ChallengeCardOthersStackRow(modifier: Modifier = Modifier) {
    val avatars = remember(cardInfo.others) { cardInfo.others.map(::verificationAvatarOf) }
    ChallengeCardOthersStackRow(
        label = "함께하는 사람",
        avatars = avatars,
        summaryText = cardInfo.othersVerificationSummaryText,
        modifier = modifier,
    )
}

@Composable
internal fun ChallengeCardScope.ChallengeCardOthersNamesRow(modifier: Modifier = Modifier) {
    ChallengeCardMissionRow(
        label = "함께한 사람",
        mission = cardInfo.othersNicknamesText,
        isMine = false,
        verificationStatus = null,
        modifier = modifier,
    )
}

/** 기권은 인증 상태보다 앞선다 — 기권자의 인증 행은 PENDING 으로 남아 있어도 대기가 아니다. */
internal fun verificationAvatarOf(participant: ChallengeCardParticipant): MemberAvatar = MemberAvatar(
    nickname = participant.nickname,
    profileImageUrl = participant.profileImageUrl,
    dot = when {
        participant.forfeited -> MemberAvatarDot.ERROR
        participant.verification == VerificationStatus.VERIFIED -> MemberAvatarDot.SUCCESS
        participant.verification == VerificationStatus.FAILED -> MemberAvatarDot.ERROR
        else -> MemberAvatarDot.WARNING
    },
    dimmed = participant.forfeited,
)

@ThemePreviews
@Composable
private fun ChallengeCardOthersStackRowPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.card)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ChallengeCardOthersStackRow(
                label = "함께하는 사람",
                avatars = listOf(
                    MemberAvatar(nickname = "민수", profileImageUrl = null, dot = MemberAvatarDot.SUCCESS),
                    MemberAvatar(nickname = "지연", profileImageUrl = null, dot = MemberAvatarDot.WARNING),
                    MemberAvatar(nickname = "현우", profileImageUrl = null, dot = MemberAvatarDot.ERROR, dimmed = true),
                    MemberAvatar(nickname = "소영", profileImageUrl = null, dot = MemberAvatarDot.SUCCESS),
                ),
                summaryText = "3명 중 2명 인증 · 기권 1",
            )
            MemberAvatarStackWithSummary(
                avatars = listOf(
                    MemberAvatar(nickname = "민수", profileImageUrl = null, dot = MemberAvatarDot.SUCCESS),
                    MemberAvatar(nickname = "지연", profileImageUrl = null, dot = MemberAvatarDot.WARNING),
                ),
                summaryText = "민수 수락 · 지연 대기",
            )
        }
    }
}
