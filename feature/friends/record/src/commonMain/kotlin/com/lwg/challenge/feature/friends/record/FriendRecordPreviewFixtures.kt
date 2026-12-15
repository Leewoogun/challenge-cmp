package com.lwg.challenge.feature.friends.record

import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.friend.FriendChallengeStatus
import com.lwg.challenge.domain.model.friend.FriendOngoingChallenge
import com.lwg.challenge.domain.model.friend.FriendPastChallenge
import com.lwg.challenge.domain.model.friend.FriendRecord
import com.lwg.challenge.domain.model.friend.FriendScore
import com.lwg.challenge.domain.model.friend.UserBrief
import com.lwg.challenge.domain.model.ledger.LedgerItem
import com.lwg.challenge.feature.friends.record.contract.FriendRecordUiState
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/** 프리뷰 기준 시각. 진행 중 카드의 남은 시간이 이 값에서 나온다. */
internal val PreviewFriendRecordNow: LocalDateTime = LocalDateTime(2026, 11, 17, 13, 0)

internal val PreviewFriend: UserBrief = UserBrief(userId = 42L, nickname = "민수", profileImageUrl = null)

internal fun friendOngoingPreviewItem(
    challengeId: Long = 31L,
    status: FriendChallengeStatus = FriendChallengeStatus.IN_PROGRESS,
    sentByMe: Boolean = true,
    deadline: LocalDateTime = LocalDateTime(2026, 11, 18, 0, 0),
    myMission: String? = "책 한 권 읽기",
    friendMission: String? = "러닝 5km",
    bet: String = "커피 사기 ☕",
    participantCount: Int = 2,
    myResponse: ParticipantResponse = ParticipantResponse.SIGNED,
): FriendOngoingChallenge = FriendOngoingChallenge(
    challengeId = challengeId,
    status = status,
    sentByMe = sentByMe,
    deadline = deadline,
    myMission = myMission,
    friendMission = friendMission,
    bet = Bet.Text(bet),
    participantCount = participantCount,
    myResponse = myResponse,
)

internal val PreviewInProgressChallenge: FriendOngoingChallenge = friendOngoingPreviewItem()

/** 받은 도전장 — 내 미션은 수락 때 정한다. 마감 1시간 이내라 남은 시간이 error 색이다. */
internal val PreviewReceivedChallenge: FriendOngoingChallenge = friendOngoingPreviewItem(
    challengeId = 33L,
    status = FriendChallengeStatus.PENDING,
    sentByMe = false,
    deadline = LocalDateTime(2026, 11, 17, 13, 40),
    myMission = null,
    friendMission = "물 2L 마시기",
    bet = "밥 사기 🍚",
    myResponse = ParticipantResponse.WAITING,
)

/** 보낸 도전장 — 친구 미션이 아직 없다. */
internal val PreviewSentChallenge: FriendOngoingChallenge = friendOngoingPreviewItem(
    challengeId = 35L,
    status = FriendChallengeStatus.PENDING,
    sentByMe = true,
    deadline = LocalDateTime(2026, 11, 20, 0, 0),
    myMission = "새벽 6시 기상",
    friendMission = null,
)

/** 3명 판, 신청자는 제3자이고 나는 이미 서명했다 — 다른 사람 응답을 기다린다. */
internal val PreviewGroupWaitingChallenge: FriendOngoingChallenge = friendOngoingPreviewItem(
    challengeId = 37L,
    status = FriendChallengeStatus.PENDING,
    sentByMe = false,
    deadline = LocalDateTime(2026, 11, 19, 0, 0),
    myMission = "물 2L 마시기",
    friendMission = null,
    participantCount = 3,
    myResponse = ParticipantResponse.SIGNED,
)

internal fun friendPastPreviewItem(
    challengeId: Long,
    myResult: ChallengeOutcome,
    challengeDate: LocalDate = LocalDate(2026, 11, 12),
    participantCount: Int = 2,
    bet: Bet = Bet.Text("커피 사기 ☕"),
    myNetTransfer: Long? = null,
): FriendPastChallenge = FriendPastChallenge(
    challengeId = challengeId,
    challengeDate = challengeDate,
    myMission = "운동 1시간",
    friendMission = "책 30페이지",
    bet = bet,
    myResult = myResult,
    participantCount = participantCount,
    myNetTransfer = myNetTransfer,
)

/** 3명 판(나·민수 인증, 현우 미인증) — 그룹 결과는 승이지만 민수와의 쌍 결과는 무다. */
internal val PreviewGroupPastChallenge: FriendPastChallenge =
    friendPastPreviewItem(24L, ChallengeOutcome.DRAW, LocalDate(2026, 11, 14), participantCount = 3)

/** 결과 4값이 다 나오고 맨 앞은 3명 판이다. 서버 순서(id DESC)라 날짜가 거꾸로 놓인 행도 있다. */
internal val PreviewPastChallenges: List<FriendPastChallenge> = listOf(
    PreviewGroupPastChallenge,
    friendPastPreviewItem(21L, ChallengeOutcome.WIN, LocalDate(2026, 11, 13), bet = Bet.Point(10_000), myNetTransfer = 10_000),
    friendPastPreviewItem(20L, ChallengeOutcome.LOSE, LocalDate(2026, 11, 13), bet = Bet.Point(10_000), myNetTransfer = -10_000),
    friendPastPreviewItem(19L, ChallengeOutcome.WIN, LocalDate(2026, 11, 12)),
    friendPastPreviewItem(17L, ChallengeOutcome.BOTH_LOSE, LocalDate(2026, 11, 14)),
    friendPastPreviewItem(15L, ChallengeOutcome.LOSE, LocalDate(2026, 11, 2)),
    friendPastPreviewItem(12L, ChallengeOutcome.DRAW, LocalDate(2026, 10, 28)),
    friendPastPreviewItem(9L, ChallengeOutcome.WIN, LocalDate(2026, 10, 20)),
)

internal fun friendRecordPreviewData(
    score: FriendScore = FriendScore(myWins = 2, friendWins = 1, draws = 2, bothLose = 1),
    ongoing: List<FriendOngoingChallenge> = listOf(PreviewReceivedChallenge, PreviewInProgressChallenge, PreviewSentChallenge),
    pastChallenges: List<FriendPastChallenge> = PreviewPastChallenges,
    isPageEnd: Boolean = true,
    ledger: LedgerItem? = PreviewLedgerItem,
): FriendRecordUiState.Data = FriendRecordUiState.Data(
    record = FriendRecord(friend = PreviewFriend, score = score, ongoing = ongoing),
    pastChallenges = pastChallenges,
    isPageEnd = isPageEnd,
    now = PreviewFriendRecordNow,
    ledger = ledger,
)

/** 민수가 25,000원을 보냈다고 알린 받을 돈 30,000원. */
internal val PreviewLedgerItem: LedgerItem = LedgerItem(
    friend = PreviewFriend,
    balance = 30_000,
    sentAmount = 25_000,
    sentAt = LocalDateTime(2026, 11, 16, 20, 0),
    confirmAmount = 25_000,
    remainingAfterConfirm = 5_000,
)
