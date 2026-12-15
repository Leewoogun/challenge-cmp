package com.lwg.challenge.ui.components.card

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.VerificationStatus
import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.domain.model.challenge.ChallengeCardInfo
import com.lwg.challenge.domain.model.challenge.ChallengeCardParticipant
import com.lwg.challenge.domain.model.challenge.ChallengeOutcome
import com.lwg.challenge.ui.components.ChallengePenaltyArea
import com.lwg.challenge.ui.components.card.component.ChallengeCardHeader
import com.lwg.challenge.ui.components.card.component.ChallengeCardMyMissionRow
import com.lwg.challenge.ui.components.card.component.ChallengeCardOpponentMissionRow
import com.lwg.challenge.ui.components.card.component.ChallengeCardOthersNamesRow
import com.lwg.challenge.ui.components.card.component.ChallengeCardOthersStackRow
import com.lwg.challenge.ui.components.netTransferTrailing
import com.lwg.challenge.ui.components.text
import kotlinx.datetime.LocalDate

/**
 * 홈·보관함의 챌린지 카드.
 *
 * @param deadlineTimeText 진행 중 카드의 남은 시간. 현재 시각으로 계산하는 값이라 [cardInfo] 밖에서 받는다.
 */
@Composable
fun ChallengeCard(
    cardInfo: ChallengeCardInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    deadlineTimeText: String? = null,
) {
    ChallengeCardContainer(
        cardInfo = cardInfo,
        onClick = onClick,
        modifier = modifier,
    ) {
        ChallengeCardHeader(deadlineTimeText = deadlineTimeText)
        ChallengeCardMyMissionRow()
        when {
            cardInfo.showsOthersStack -> ChallengeCardOthersStackRow()
            cardInfo.showsOthersNames -> ChallengeCardOthersNamesRow()
            else -> ChallengeCardOpponentMissionRow()
        }
        ChallengePenaltyArea(
            text = "내기: ${cardInfo.bet.text}",
            trailing = netTransferTrailing(cardInfo.myNetTransfer),
        )
    }
}

/** 홈 진행 중 — 남은 시간과 미션별 인증 상태. */
@ThemePreviews
@Composable
private fun ChallengeCardInProgressPreview() {
    ChallengeCardPreviewContainer {
        ChallengeCard(
            cardInfo = previewCardInfo(
                myVerification = VerificationStatus.VERIFIED,
                opponentVerification = VerificationStatus.PENDING,
            ),
            deadlineTimeText = "3시간 남음",
            onClick = {},
        )
        ChallengeCard(
            cardInfo = previewCardInfo(
                opponentNickname = "민지",
                myMission = "물 2L 마시기",
                opponentMission = "10000보 걷기",
                penalty = "점심 사기 🍚",
                myVerification = VerificationStatus.FAILED,
                opponentVerification = VerificationStatus.VERIFIED,
            ),
            deadlineTimeText = "곧 마감",
            onClick = {},
        )
    }
}

/** 홈 최근 결과 — 남은 시간 자리에 결과가 온다. */
@ThemePreviews
@Composable
private fun ChallengeCardCompletedPreview() {
    ChallengeCardPreviewContainer {
        ChallengeOutcome.entries.forEach { outcome ->
            ChallengeCard(
                cardInfo = previewCardInfo(
                    outcome = outcome,
                    myVerification = VerificationStatus.VERIFIED,
                    opponentVerification = VerificationStatus.FAILED,
                ),
                onClick = {},
            )
        }
    }
}

/** 보관함 — 날짜와 결과만 있고 인증 상태는 없다. */
@ThemePreviews
@Composable
private fun ChallengeCardArchivePreview() {
    ChallengeCardPreviewContainer {
        ChallengeCard(
            cardInfo = previewCardInfo(outcome = ChallengeOutcome.WIN, challengeDate = LocalDate(2026, 8, 14)),
            onClick = {},
        )
        // 탈퇴한 상대는 뱃지·톤다운 없이 닉네임만 "탈퇴한 사용자" 로 읽힌다.
        ChallengeCard(
            cardInfo = previewCardInfo(
                opponentNickname = "탈퇴한 사용자",
                outcome = ChallengeOutcome.LOSE,
                challengeDate = LocalDate(2026, 6, 12),
            ),
            onClick = {},
        )
    }
}

/** 포인트 내기 결과 — 홈·보관함 모두 띠 오른쪽에 이 판의 장부 변화(원). 0 이면 값 없음. */
@ThemePreviews
@Composable
private fun ChallengeCardPointPayoutPreview() {
    ChallengeCardPreviewContainer {
        ChallengeCard(
            cardInfo = previewCardInfo(
                outcome = ChallengeOutcome.WIN,
                myVerification = VerificationStatus.VERIFIED,
                opponentVerification = VerificationStatus.FAILED,
                bet = Bet.Point(10_000),
                myNetTransfer = 10_000,
            ),
            onClick = {},
        )
        ChallengeCard(
            cardInfo = previewCardInfo(
                outcome = ChallengeOutcome.BOTH_LOSE,
                challengeDate = LocalDate(2026, 8, 14),
                bet = Bet.Point(10_000),
                myNetTransfer = -10_000,
            ),
            onClick = {},
        )
        ChallengeCard(
            cardInfo = previewCardInfo(
                outcome = ChallengeOutcome.DRAW,
                challengeDate = LocalDate(2026, 8, 13),
                bet = Bet.Point(10_000),
                myNetTransfer = 0,
            ),
            onClick = {},
        )
    }
}

/** 3명 이상 홈 — 상대 미션 대신 함께하는 사람 스택과 인증 요약. 최근 결과면 남은 시간 자리에 결과. */
@ThemePreviews
@Composable
private fun ChallengeCardGroupHomePreview() {
    ChallengeCardPreviewContainer {
        ChallengeCard(
            cardInfo = previewGroupCardInfo(),
            deadlineTimeText = "3시간 10분",
            onClick = {},
        )
        ChallengeCard(
            cardInfo = previewGroupCardInfo(outcome = ChallengeOutcome.BOTH_LOSE, myVerification = VerificationStatus.FAILED),
            onClick = {},
        )
    }
}

/** 3명 이상 보관함 — 함께한 사람 이름 나열, 양측 패배 대신 전원 패배. */
@ThemePreviews
@Composable
private fun ChallengeCardGroupArchivePreview() {
    ChallengeCardPreviewContainer {
        ChallengeCard(
            cardInfo = previewGroupCardInfo(outcome = ChallengeOutcome.WIN, challengeDate = LocalDate(2026, 8, 21)),
            onClick = {},
        )
        ChallengeCard(
            cardInfo = previewGroupCardInfo(outcome = ChallengeOutcome.BOTH_LOSE, challengeDate = LocalDate(2026, 8, 14)),
            onClick = {},
        )
    }
}

/** 긴 닉네임만 말줄임되고 날짜·결과는 밀리지 않는다. */
@ThemePreviews
@Composable
private fun ChallengeCardLongTextPreview() {
    ChallengeCardPreviewContainer {
        ChallengeCard(
            cardInfo = previewCardInfo(
                opponentNickname = "오늘도지지않는불꽃같은도전자김준혁입니다",
                myMission = "새벽 다섯 시에 일어나서 헬스장 가서 유산소 30분 웨이트 60분 하기",
                opponentMission = "퇴근하고 집에 오는 길에 편의점 들르지 않고 곧장 집으로 가기",
                penalty = "제일 비싼 한우 오마카세 사주기 🥩",
                outcome = ChallengeOutcome.LOSE,
                challengeDate = LocalDate(2026, 8, 31),
            ),
            onClick = {},
        )
    }
}

private fun previewCardInfo(
    opponentNickname: String = "우건",
    myMission: String = "오늘 운동 1시간 하기",
    opponentMission: String = "책 30페이지 읽기",
    penalty: String = "커피 사기 ☕",
    outcome: ChallengeOutcome? = null,
    challengeDate: LocalDate? = null,
    myVerification: VerificationStatus? = null,
    opponentVerification: VerificationStatus? = null,
    bet: Bet = Bet.Text(penalty),
    myNetTransfer: Long? = null,
) = ChallengeCardInfo(
    myMission = myMission,
    others = listOf(
        ChallengeCardParticipant(
            nickname = opponentNickname,
            profileImageUrl = null,
            mission = opponentMission,
            verification = opponentVerification,
            forfeited = false,
        ),
    ),
    bet = bet,
    outcome = outcome,
    challengeDate = challengeDate,
    myVerification = myVerification,
    myPayout = null,
    myNetTransfer = myNetTransfer,
)

private fun previewGroupCardInfo(
    outcome: ChallengeOutcome? = null,
    challengeDate: LocalDate? = null,
    myVerification: VerificationStatus? = VerificationStatus.PENDING,
) = ChallengeCardInfo(
    myMission = "스트레칭 30분",
    others = listOf(
        previewParticipant("민수", VerificationStatus.VERIFIED),
        previewParticipant("지연", VerificationStatus.PENDING),
        previewParticipant("현우", VerificationStatus.PENDING, forfeited = true),
        previewParticipant("소영", VerificationStatus.VERIFIED),
    ).map { if (challengeDate != null) it.copy(verification = null) else it },
    bet = Bet.Text("커피 사기 ☕"),
    outcome = outcome,
    challengeDate = challengeDate,
    myVerification = if (challengeDate != null) null else myVerification,
    myPayout = null,
)

private fun previewParticipant(
    nickname: String,
    verification: VerificationStatus?,
    forfeited: Boolean = false,
) = ChallengeCardParticipant(
    nickname = nickname,
    profileImageUrl = null,
    mission = "$nickname 미션",
    verification = verification,
    forfeited = forfeited,
)

@Composable
private fun ChallengeCardPreviewContainer(content: @Composable () -> Unit) {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            content()
        }
    }
}
