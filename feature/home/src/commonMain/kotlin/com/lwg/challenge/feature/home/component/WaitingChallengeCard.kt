package com.lwg.challenge.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.ChallengePenaltyArea
import com.lwg.challenge.ui.components.card.ChallengeCardContainer
import com.lwg.challenge.ui.components.card.component.ChallengeCardHeader
import com.lwg.challenge.ui.components.card.component.ChallengeCardMissionRow
import com.lwg.challenge.ui.components.card.component.MemberAvatar
import com.lwg.challenge.ui.components.card.component.MemberAvatarDot
import com.lwg.challenge.ui.components.card.component.MemberAvatarStackWithSummary
import com.lwg.challenge.ui.components.card.component.MemberSummaryTag

/**
 * 내가 서명하고 시작을 기다리는 챌린지 카드.
 *
 * @param rejectedTagText 서명 요약 뒤 거절 꼬리 표식. 거절자가 없으면 null
 * @param showsStartNowHint 신청자에게 "지금 시작" 이 열렸다는 안내. 버튼은 상세에만 있다.
 */
@Composable
internal fun WaitingChallengeCard(
    titleText: String,
    deadlineText: String,
    myMission: String,
    avatars: List<MemberAvatar>,
    summaryText: String,
    rejectedTagText: String?,
    penalty: String,
    showsStartNowHint: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ChallengeCardContainer(onClick = onClick, modifier = modifier) {
        ChallengeCardHeader(leadingText = titleText, outcome = null, deadlineTimeText = deadlineText)
        ChallengeCardMissionRow(label = "나의 미션", mission = myMission, isMine = true, verificationStatus = null)
        MemberAvatarStackWithSummary(
            avatars = avatars,
            summaryText = summaryText,
            trailing = rejectedTagText?.let { tagText ->
                { MemberSummaryTag(icon = Icons.Filled.Block, text = tagText, color = ChallengeTheme.colorScheme.error) }
            },
        )
        ChallengePenaltyArea(text = "내기: $penalty")
        if (showsStartNowHint) {
            StartNowHint(modifier = Modifier.align(Alignment.End))
        }
    }
}

@Composable
private fun StartNowHint(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "지금 시작할 수 있어요",
            style = ChallengeTheme.typography.bold12,
            color = ChallengeTheme.colorScheme.point,
        )
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = ChallengeTheme.colorScheme.point,
        )
    }
}

private val previewGroupAvatars = listOf(
    MemberAvatar(nickname = "민수", profileImageUrl = null, dot = MemberAvatarDot.SUCCESS),
    MemberAvatar(nickname = "지연", profileImageUrl = null, dot = MemberAvatarDot.SUCCESS),
    MemberAvatar(nickname = "현우", profileImageUrl = null, dot = MemberAvatarDot.WARNING),
    MemberAvatar(nickname = "소영", profileImageUrl = null, dot = MemberAvatarDot.ERROR, dimmed = true),
)

/** 신청자 · 5명 · 남은 사람끼리 — 거절자가 흐리게 남고 지금 시작 안내가 붙는다. */
@ThemePreviews
@Composable
private fun WaitingChallengeCardSentGroupPreview() {
    WaitingChallengeCardPreviewContainer {
        WaitingChallengeCard(
            titleText = "vs 민수 외 3명",
            deadlineText = "5시간 32분",
            myMission = "오늘 운동 1시간 하기",
            avatars = previewGroupAvatars,
            summaryText = "3/5명 서명",
            rejectedTagText = "거절 1",
            penalty = "치킨 사기 🍗",
            showsStartNowHint = true,
            onClick = {},
        )
    }
}

/** 수락자 시점 — 제목이 신청자의 도전장이고 지금 시작 안내가 없다. */
@ThemePreviews
@Composable
private fun WaitingChallengeCardAcceptedPreview() {
    WaitingChallengeCardPreviewContainer {
        WaitingChallengeCard(
            titleText = "지연의 도전장",
            deadlineText = "8시간 15분",
            myMission = "물 2L 마시기",
            avatars = listOf(
                MemberAvatar(nickname = "지연", profileImageUrl = null, dot = MemberAvatarDot.SUCCESS),
                MemberAvatar(nickname = "현우", profileImageUrl = null, dot = MemberAvatarDot.WARNING),
            ),
            summaryText = "2/3명 서명",
            rejectedTagText = null,
            penalty = "밥 사기 🍚",
            showsStartNowHint = false,
            onClick = {},
        )
    }
}

/** 1:1 보낸 도전장 — 상대 응답을 기다린다. */
@ThemePreviews
@Composable
private fun WaitingChallengeCardOneOnOnePreview() {
    WaitingChallengeCardPreviewContainer {
        WaitingChallengeCard(
            titleText = "vs 수아",
            deadlineText = "31시간 5분",
            myMission = "아침 6시 기상하기",
            avatars = listOf(MemberAvatar(nickname = "수아", profileImageUrl = null, dot = MemberAvatarDot.WARNING)),
            summaryText = "수아의 응답을 기다리는 중",
            rejectedTagText = null,
            penalty = "설거지 일주일 🧽",
            showsStartNowHint = false,
            onClick = {},
        )
    }
}

@Composable
private fun WaitingChallengeCardPreviewContainer(content: @Composable () -> Unit) {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            content()
        }
    }
}
