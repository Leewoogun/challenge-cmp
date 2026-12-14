package com.lwg.challenge.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.ActiveChallenge
import com.lwg.challenge.domain.model.OtherChallengeInfo
import com.lwg.challenge.domain.model.ActiveChallengeStatus
import com.lwg.challenge.domain.model.MyChallengeInfo
import com.lwg.challenge.domain.model.UserRecord
import com.lwg.challenge.domain.model.VerificationStatus
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeCardInfo
import com.lwg.challenge.domain.model.challenge.ChallengeMember
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.challenge.ReceivedChallenge
import com.lwg.challenge.domain.model.challenge.ReceivedOpponentInfo
import com.lwg.challenge.domain.model.challenge.WaitingChallenge
import com.lwg.challenge.feature.home.component.StatsBar
import com.lwg.challenge.feature.home.component.WaitingChallengeCard
import com.lwg.challenge.feature.home.component.receivedChallengesSection
import com.lwg.challenge.feature.home.contract.HomeUiState
import com.lwg.challenge.ui.components.EmptyStateAction
import com.lwg.challenge.ui.components.EmptyStateActionsLayout
import com.lwg.challenge.ui.components.EmptyStateCard
import com.lwg.challenge.ui.components.card.ChallengeCard
import com.lwg.challenge.ui.components.text
import kotlinx.datetime.LocalDateTime

@Composable
internal fun HomeScreen(
    uiState: HomeUiState.Data,
    onChallengeClick: (Long) -> Unit,
    onAddFriendClick: () -> Unit,
    onCreateChallengeClick: () -> Unit,
    onAcceptClick: (ReceivedChallenge) -> Unit,
    onRejectClick: (ReceivedChallenge) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 16.dp,
            bottom = 96.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "record") {
            StatsBar(
                win = uiState.record.win,
                lose = uiState.record.lose,
                draw = uiState.record.draw,
                streakText = uiState.streakText,
                muted = uiState.isRecordMuted,
            )
        }

        if (uiState.receivedChallenges.isNotEmpty()) {
            receivedChallengesSection(
                challenges = uiState.receivedChallenges,
                deadlineTextOf = uiState::deadlineTextOf,
                isUrgent = uiState::isUrgent,
                isActionable = uiState::isActionable,
                participantCountLabelOf = uiState::participantCountLabelOf,
                avatarsOf = uiState::avatarsOf,
                responseSummaryOf = uiState::responseSummaryOf,
                onAccept = onAcceptClick,
                onReject = onRejectClick,
            )
        }
        if (uiState.isWaitingSectionVisible) {
            waitingChallengesSection(
                uiState = uiState,
                onChallengeClick = onChallengeClick,
            )
        }
        challengesSection(
            uiState = uiState,
            onChallengeClick = onChallengeClick,
            onAddFriendClick = onAddFriendClick,
            onCreateChallengeClick = onCreateChallengeClick,
        )
        if (uiState.completedChallenges.isNotEmpty()) {
            completedChallengesSection(
                challenges = uiState.completedChallenges,
                onChallengeClick = onChallengeClick,
            )
        }
    }
}

private fun LazyListScope.waitingChallengesSection(
    uiState: HomeUiState.Data,
    onChallengeClick: (Long) -> Unit,
) {
    item(key = "waiting-challenges-section-title") {
        SectionTitleRow(title = "시작 대기", count = uiState.waitingChallenges.size)
    }
    items(
        items = uiState.waitingChallenges,
        key = { "waiting-${it.challengeId}" },
    ) { challenge ->
        WaitingChallengeCard(
            titleText = uiState.waitingTitleOf(challenge),
            deadlineText = uiState.deadlineTextOf(challenge),
            myMission = challenge.myMission,
            avatars = uiState.avatarsOf(challenge),
            summaryText = uiState.waitingSummaryOf(challenge),
            rejectedTagText = uiState.waitingRejectedTagOf(challenge),
            penalty = challenge.bet.text,
            showsStartNowHint = uiState.isStartNowHintVisible(challenge),
            onClick = { onChallengeClick(challenge.challengeId) },
        )
    }
}

private fun LazyListScope.challengesSection(
    uiState: HomeUiState.Data,
    onChallengeClick: (Long) -> Unit,
    onAddFriendClick: () -> Unit,
    onCreateChallengeClick: () -> Unit,
) {
    item(key = "challenges-section-title") {
        SectionTitleRow(title = "진행 중인 챌린지", count = uiState.inProgressChallenges.size)
    }
    if (!uiState.isInProgressEmpty) {
        items(
            items = uiState.inProgressChallenges,
            key = { it.challengeId },
        ) { challenge ->
            ChallengeCard(
                cardInfo = ChallengeCardInfo(challenge),
                deadlineTimeText = uiState.deadlineTextOf(challenge),
                onClick = { onChallengeClick(challenge.challengeId) },
            )
        }
    } else {
        item(key = "challenges-empty-state") {
            EmptyStateCard(
                title = "진행 중인 챌린지가 없어요",
                subtitle = "친구에게 새 챌린지를 걸어 보세요",
                icon = Icons.Filled.LocalFireDepartment,
                primaryAction = EmptyStateAction("챌린지 만들기", Icons.Filled.SportsKabaddi, onCreateChallengeClick),
                secondaryAction = EmptyStateAction("친구 등록", Icons.Filled.PersonAdd, onAddFriendClick),
                actionsLayout = EmptyStateActionsLayout.SideBySide,
            )
        }
    }
}

private fun LazyListScope.completedChallengesSection(
    challenges: List<ActiveChallenge>,
    onChallengeClick: (Long) -> Unit,
) {
    item(key = "completed-challenges-section-title") {
        SectionTitleRow(title = "최근 결과", count = challenges.size)
    }
    items(
        items = challenges,
        key = { it.challengeId },
    ) { challenge ->
        ChallengeCard(
            cardInfo = ChallengeCardInfo(challenge),
            onClick = { onChallengeClick(challenge.challengeId) },
        )
    }
}

@Composable
private fun SectionTitleRow(title: String, count: Int) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title,
            style = ChallengeTheme.typography.bold18,
            color = ChallengeTheme.colorScheme.text.primary,
        )
        Text(
            text = "${count}개",
            style = ChallengeTheme.typography.medium10,
            color = ChallengeTheme.colorScheme.text.secondary,
            modifier = Modifier.padding(bottom = 4.dp),
        )
    }
}

private val previewChallenges = listOf(
    ActiveChallenge(
        challengeId = 1L,
        me = MyChallengeInfo(
            mission = "오늘 운동 1시간 하기",
            verificationStatus = VerificationStatus.VERIFIED,
        ),
        others = listOf(previewOther(nickname = "우건", mission = "책 30페이지 읽기", verificationStatus = VerificationStatus.PENDING)),
        deadline = LocalDateTime.parse("2026-06-27T10:00:00"),
        bet = Bet.Text("커피 사기 ☕"),
        status = ActiveChallengeStatus.IN_PROGRESS,
        outcome = null,
        myPayout = null,
    ),
    ActiveChallenge(
        challengeId = 2L,
        me = MyChallengeInfo(
            mission = "물 2L 마시기",
            verificationStatus = VerificationStatus.PENDING,
        ),
        others = listOf(previewOther(nickname = "민지", mission = "10000보 걷기", verificationStatus = VerificationStatus.FAILED)),
        deadline = LocalDateTime.parse("2026-06-27T22:00:00"),
        bet = Bet.Text("점심 사기 🍚"),
        status = ActiveChallengeStatus.IN_PROGRESS,
        outcome = null,
        myPayout = null,
    ),
)

private val previewCompletedChallenges = listOf(
    ActiveChallenge(
        challengeId = 3L,
        me = MyChallengeInfo(
            mission = "아침 6시 기상하기",
            verificationStatus = VerificationStatus.VERIFIED,
        ),
        others = listOf(previewOther(nickname = "도윤", mission = "영어 단어 30개 외우기", verificationStatus = VerificationStatus.FAILED)),
        deadline = LocalDateTime.parse("2026-06-26T23:59:00"),
        bet = Bet.Text("치킨 사기 🍗"),
        status = ActiveChallengeStatus.COMPLETED,
        outcome = ChallengeOutcome.WIN,
        myPayout = null,
    ),
    ActiveChallenge(
        challengeId = 4L,
        me = MyChallengeInfo(
            mission = "야식 참기",
            verificationStatus = VerificationStatus.FAILED,
        ),
        others = listOf(previewOther(nickname = "지훈", mission = "일기 쓰기", verificationStatus = VerificationStatus.FAILED)),
        deadline = LocalDateTime.parse("2026-06-25T23:59:00"),
        bet = Bet.Text("떡볶이 사기 🍢"),
        status = ActiveChallengeStatus.COMPLETED,
        outcome = ChallengeOutcome.BOTH_LOSE,
        myPayout = null,
    ),
)

private fun previewOther(
    nickname: String,
    mission: String,
    verificationStatus: VerificationStatus,
    forfeited: Boolean = false,
) = OtherChallengeInfo(
    userId = nickname.hashCode().toLong(),
    nickname = nickname,
    profileImageUrl = null,
    mission = mission,
    verificationStatus = verificationStatus,
    forfeited = forfeited,
)

private val previewGroupChallenges = listOf(
    ActiveChallenge(
        challengeId = 5L,
        me = MyChallengeInfo(mission = "스트레칭 30분", verificationStatus = VerificationStatus.PENDING),
        others = listOf(
            previewOther(nickname = "민수", mission = "책 30쪽", verificationStatus = VerificationStatus.VERIFIED),
            previewOther(nickname = "지연", mission = "물 2L", verificationStatus = VerificationStatus.PENDING),
            previewOther(
                nickname = "현우",
                mission = "러닝 5km",
                verificationStatus = VerificationStatus.PENDING,
                forfeited = true,
            ),
            previewOther(nickname = "소영", mission = "일기 쓰기", verificationStatus = VerificationStatus.VERIFIED),
        ),
        deadline = LocalDateTime.parse("2026-06-27T12:10:00"),
        bet = Bet.Text("커피 사기 ☕"),
        status = ActiveChallengeStatus.IN_PROGRESS,
        outcome = null,
        myPayout = null,
    ),
    ActiveChallenge(
        challengeId = 6L,
        me = MyChallengeInfo(mission = "야식 참기", verificationStatus = VerificationStatus.FAILED),
        others = listOf(
            previewOther(nickname = "도윤", mission = "금주", verificationStatus = VerificationStatus.FAILED),
            previewOther(nickname = "지훈", mission = "일기 쓰기", verificationStatus = VerificationStatus.FAILED),
        ),
        deadline = LocalDateTime.parse("2026-06-25T23:59:00"),
        bet = Bet.Text("떡볶이 사기 🍢"),
        status = ActiveChallengeStatus.COMPLETED,
        outcome = ChallengeOutcome.BOTH_LOSE,
        myPayout = null,
    ),
)

private fun previewMember(
    userId: Long,
    nickname: String,
    response: ParticipantResponse,
    isChallenger: Boolean = false,
) = ChallengeMember(
    userId = userId,
    nickname = nickname,
    profileImageUrl = null,
    isChallenger = isChallenger,
    response = response,
)

private val previewWaitingChallenges = listOf(
    WaitingChallenge(
        challengeId = 301L,
        sentByMe = true,
        canStartNow = true,
        myMission = "오늘 운동 1시간 하기",
        bet = Bet.Text("치킨 사기 🍗"),
        deadline = LocalDateTime.parse("2026-06-27T14:32:00"),
        members = listOf(
            previewMember(42L, "민수", ParticipantResponse.SIGNED),
            previewMember(43L, "지연", ParticipantResponse.SIGNED),
            previewMember(44L, "현우", ParticipantResponse.WAITING),
            previewMember(45L, "소영", ParticipantResponse.REJECTED),
        ),
    ),
    WaitingChallenge(
        challengeId = 302L,
        sentByMe = false,
        canStartNow = false,
        myMission = "물 2L 마시기",
        bet = Bet.Text("밥 사기 🍚"),
        deadline = LocalDateTime.parse("2026-06-27T17:15:00"),
        members = listOf(
            previewMember(43L, "지연", ParticipantResponse.SIGNED, isChallenger = true),
            previewMember(44L, "현우", ParticipantResponse.WAITING),
        ),
    ),
    WaitingChallenge(
        challengeId = 303L,
        sentByMe = true,
        canStartNow = false,
        myMission = "아침 6시 기상하기",
        bet = Bet.Text("설거지 일주일 🧽"),
        deadline = LocalDateTime.parse("2026-06-28T16:05:00"),
        members = listOf(previewMember(46L, "수아", ParticipantResponse.WAITING)),
    ),
)

private val previewNow = LocalDateTime.parse("2026-06-27T09:00:00")

private val previewReceivedChallenges = listOf(
    ReceivedChallenge(
        challengeId = 501L,
        opponent = ReceivedOpponentInfo(
            id = 3L,
            nickname = "도윤",
            profileImageUrl = null,
            mission = "아침 6시 기상하기",
        ),
        bet = Bet.Text("치킨 사기 🍗"),
        deadline = LocalDateTime.parse("2026-06-27T09:40:00"),
        createdAt = LocalDateTime.parse("2026-06-27T08:00:00"),
        participantCount = 4,
        members = listOf(
            previewMember(42L, "민수", ParticipantResponse.SIGNED),
            previewMember(43L, "지연", ParticipantResponse.WAITING),
        ),
    ),
    ReceivedChallenge(
        challengeId = 502L,
        opponent = ReceivedOpponentInfo(
            id = 4L,
            nickname = "민지",
            profileImageUrl = null,
            mission = "10000보 걷기",
        ),
        bet = Bet.Text("커피 사기 ☕"),
        deadline = LocalDateTime.parse("2026-06-28T12:00:00"),
        createdAt = LocalDateTime.parse("2026-06-27T07:00:00"),
        participantCount = 2,
        members = emptyList(),
    ),
)

@ThemePreviews
@Composable
private fun HomeScreenDataPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            HomeScreen(
                uiState = HomeUiState.Data(
                    record = UserRecord(win = 12, lose = 3, draw = 1, currentStreak = 4),
                    challenges = previewChallenges,
                    now = previewNow,
                ),
                onChallengeClick = {},
                onAddFriendClick = {},
                onCreateChallengeClick = {},
                onAcceptClick = {},
                onRejectClick = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun HomeScreenNoRecordPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            HomeScreen(
                uiState = HomeUiState.Data(
                    record = UserRecord.Empty,
                    challenges = emptyList(),
                    now = previewNow,
                ),
                onChallengeClick = {},
                onAddFriendClick = {},
                onCreateChallengeClick = {},
                onAcceptClick = {},
                onRejectClick = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun HomeScreenNoActiveChallengePreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            HomeScreen(
                uiState = HomeUiState.Data(
                    record = UserRecord(win = 8, lose = 5, draw = 2, currentStreak = 0),
                    challenges = emptyList(),
                    now = previewNow,
                ),
                onChallengeClick = {},
                onAddFriendClick = {},
                onCreateChallengeClick = {},
                onAcceptClick = {},
                onRejectClick = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun HomeScreenWithCompletedChallengesPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            HomeScreen(
                uiState = HomeUiState.Data(
                    record = UserRecord(win = 12, lose = 3, draw = 1, currentStreak = 4),
                    challenges = previewChallenges + previewCompletedChallenges,
                    now = previewNow,
                ),
                onChallengeClick = {},
                onAddFriendClick = {},
                onCreateChallengeClick = {},
                onAcceptClick = {},
                onRejectClick = {},
            )
        }
    }
}

/**
 * 이번 변경의 핵심 장면 — 진행 중 0건이라 빈 상태 카드가 뜨고, 그 아래 최근 결과 구획이 함께 보인다.
 */
@ThemePreviews
@Composable
private fun HomeScreenNoActiveWithCompletedChallengesPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            HomeScreen(
                uiState = HomeUiState.Data(
                    record = UserRecord.Empty,
                    challenges = previewCompletedChallenges,
                    now = previewNow,
                ),
                onChallengeClick = {},
                onAddFriendClick = {},
                onCreateChallengeClick = {},
                onAcceptClick = {},
                onRejectClick = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun HomeScreenWithReceivedChallengesPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            HomeScreen(
                uiState = HomeUiState.Data(
                    record = UserRecord(win = 12, lose = 3, draw = 1, currentStreak = 4),
                    challenges = previewChallenges,
                    now = previewNow,
                    receivedChallenges = previewReceivedChallenges,
                ),
                onChallengeClick = {},
                onAddFriendClick = {},
                onCreateChallengeClick = {},
                onAcceptClick = {},
                onRejectClick = {},
            )
        }
    }
}

/** 받은 도전장 → 시작 대기 → 진행 중(그룹 포함) → 최근 결과(그룹 전원 패배) 순서가 한 화면에 보인다. */
@ThemePreviews
@Composable
private fun HomeScreenGroupChallengesPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            HomeScreen(
                uiState = HomeUiState.Data(
                    record = UserRecord(win = 12, lose = 3, draw = 1, currentStreak = 4),
                    challenges = previewChallenges + previewGroupChallenges,
                    now = previewNow,
                    receivedChallenges = previewReceivedChallenges,
                    waitingChallenges = previewWaitingChallenges,
                ),
                onChallengeClick = {},
                onAddFriendClick = {},
                onCreateChallengeClick = {},
                onAcceptClick = {},
                onRejectClick = {},
            )
        }
    }
}

/** 벨 뱃지가 켜진 장면 — 붉은 점이 벨 아이콘 어디에 찍히는지 눈으로 확인하는 자리다. */
@ThemePreviews
@Composable
private fun HomeScreenUnreadNotificationPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            HomeScreen(
                uiState = HomeUiState.Data(
                    record = UserRecord(win = 12, lose = 3, draw = 1, currentStreak = 4),
                    challenges = previewChallenges,
                    now = previewNow,
                    unreadCount = 3,
                ),
                onChallengeClick = {},
                onAddFriendClick = {},
                onCreateChallengeClick = {},
                onAcceptClick = {},
                onRejectClick = {},
            )
        }
    }
}
