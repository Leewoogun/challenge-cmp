package com.lwg.challenge.feature.challenge.detail.component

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
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.HorizontalDivider
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.challenge.ChallengeParticipant
import com.lwg.challenge.domain.model.challenge.Contract
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.domain.model.signature.Signature
import com.lwg.challenge.domain.model.signature.SignaturePoint
import com.lwg.challenge.domain.model.signature.SignatureStroke
import com.lwg.challenge.ui.components.SignerList
import kotlinx.datetime.LocalDateTime

/**
 * 계약 조건 + 서명을 한 장으로 압축한 계약서 카드.
 *
 * @param potText 포인트 내기의 판돈. `null`(텍스트 내기)이면 판돈 행을 뺀다.
 * @param ruleSentence 계약서 본문에 실린 거절 규칙 문장. `null` 이면 `거절 시` 블록을 뺀다.
 * @param settlementSentence 계약서 본문에 실린 정산 규칙 문장. `null` 이면 `정산` 블록을 뺀다.
 * @param contract 계약서가 없는 챌린지(soul-oath 이전 생성)면 `null` 이고 서명 블록을 통째로 뺀다.
 * @param signers 서명자 명단에 그릴 사람. 거절자는 [rejectedNicknames] 로만 남는다.
 */
@Composable
internal fun OathSummaryCard(
    betText: String,
    deadlineText: String,
    ruleSentence: String?,
    contract: Contract?,
    signers: List<ChallengeParticipant>,
    showChallengerCrown: Boolean,
    rejectedNicknames: List<String>,
    modifier: Modifier = Modifier,
    potLabel: String = "판돈",
    potText: String? = null,
    settlementSentence: String? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChallengeTheme.colorScheme.background.card,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Description,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = ChallengeTheme.colorScheme.icon.point,
                )
                Text(
                    text = "영혼의 맹세",
                    style = ChallengeTheme.typography.bold14,
                    color = ChallengeTheme.colorScheme.text.primary,
                )
            }

            VerticalSpacer(12.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ChallengeTheme.colorScheme.background.cardSub)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OathField(
                    label = "내기",
                    value = betText,
                    valueColor = ChallengeTheme.colorScheme.text.point,
                )

                if (potText != null) {
                    OathField(
                        label = potLabel,
                        value = potText,
                        valueColor = ChallengeTheme.colorScheme.text.point,
                    )
                }

                // 디자인에 없지만 의도적으로 둔 행이다. 상대 표기만으로는 마감 날짜를 알 수 없다.
                OathField(
                    label = "마감",
                    value = deadlineText,
                    valueColor = ChallengeTheme.colorScheme.text.primary,
                )

                if (ruleSentence != null) {
                    OathField(
                        label = "거절 시",
                        value = ruleSentence,
                        valueColor = ChallengeTheme.colorScheme.text.primary,
                    )
                }

                if (settlementSentence != null) {
                    OathField(
                        label = "정산",
                        value = settlementSentence,
                        valueColor = ChallengeTheme.colorScheme.text.primary,
                    )
                }

                if (contract != null) {
                    HorizontalDivider()

                    SignerList(
                        participants = signers,
                        showMission = true,
                        showChallengerCrown = showChallengerCrown,
                        rejectedNicknames = rejectedNicknames,
                    )
                }
            }
        }
    }
}

@Composable
private fun OathField(
    label: String,
    value: String,
    valueColor: Color,
) {
    Column {
        Text(
            text = label,
            style = ChallengeTheme.typography.medium10,
            color = ChallengeTheme.colorScheme.text.secondary,
        )

        VerticalSpacer(4.dp)

        Text(
            text = value,
            style = ChallengeTheme.typography.medium14,
            color = valueColor,
        )
    }
}

/** 1:1 — 서명자 명단 2줄(G17). */
@ThemePreviews
@Composable
private fun OathSummaryCardTwoPreview() {
    OathSummaryCardPreviewBox {
        OathSummaryCard(
            betText = "커피 사기",
            deadlineText = "7월 28일 (월) 24:00",
            ruleSentence = null,
            contract = oathPreviewContract,
            signers = oathPreviewSigners.take(2),
            showChallengerCrown = false,
            rejectedNicknames = emptyList(),
        )
    }
}

/** 1:1 · 상대 서명 전 — 상대 줄의 서명 자리가 `대기`. */
@ThemePreviews
@Composable
private fun OathSummaryCardOpponentNotSignedPreview() {
    OathSummaryCardPreviewBox {
        OathSummaryCard(
            betText = "커피 사기",
            deadlineText = "7월 28일 (월) 24:00",
            ruleSentence = null,
            contract = oathPreviewContract.copy(isFinalized = false),
            signers = listOf(
                oathPreviewSigners[0],
                oathPreviewSigner(2, "우건", isChallenger = true),
            ),
            showChallengerCrown = false,
            rejectedNicknames = emptyList(),
        )
    }
}

/** 그룹 — `거절 시` 블록 + 왕관 + 거절자 줄. */
@ThemePreviews
@Composable
private fun OathSummaryCardGroupPreview() {
    OathSummaryCardPreviewBox {
        OathSummaryCard(
            betText = "치킨 사기",
            deadlineText = "11월 20일 (금) 24:00",
            ruleSentence = "거절하거나 시작 전까지 응답하지 않은 사람은 빠지고, 남은 사람끼리 맹세를 지킨다.",
            contract = oathPreviewContract,
            signers = oathPreviewSigners,
            showChallengerCrown = true,
            rejectedNicknames = listOf("소영"),
        )
    }
}

/** 계약서 없음 — divider 와 서명 블록이 통째로 빠지고 내기·마감만 남는다. */
@ThemePreviews
@Composable
private fun OathSummaryCardNoContractPreview() {
    OathSummaryCardPreviewBox {
        OathSummaryCard(
            betText = "커피 사기",
            deadlineText = "7월 28일 (월) 24:00",
            ruleSentence = null,
            contract = null,
            signers = oathPreviewSigners.take(2),
            showChallengerCrown = false,
            rejectedNicknames = emptyList(),
        )
    }
}

@Composable
private fun OathSummaryCardPreviewBox(content: @Composable () -> Unit) {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            content()
        }
    }
}

private val OATH_PREVIEW_SIGNED_AT = LocalDateTime(2026, 7, 27, 21, 0, 0)

private val oathPreviewContract = Contract(content = "영혼의 맹세", isFinalized = true)

private fun oathPreviewSigner(
    userId: Long,
    nickname: String,
    isMe: Boolean = false,
    isChallenger: Boolean = false,
    mission: String? = null,
    signedAt: LocalDateTime? = null,
) = ChallengeParticipant(
    userId = userId,
    nickname = nickname,
    profileImageUrl = null,
    isMe = isMe,
    isChallenger = isChallenger,
    response = if (signedAt == null) ParticipantResponse.WAITING else ParticipantResponse.SIGNED,
    mission = mission,
    signature = signedAt?.let { oathPreviewSignature() },
    signedAt = signedAt,
    forfeited = false,
    outcome = null,
    verification = null,
    payout = null,
)

private val oathPreviewSigners = listOf(
    oathPreviewSigner(1, "이우건", isMe = true, mission = "책 30페이지 읽기", signedAt = OATH_PREVIEW_SIGNED_AT),
    oathPreviewSigner(2, "우건", isChallenger = true, mission = "오늘 운동 1시간 하기", signedAt = OATH_PREVIEW_SIGNED_AT),
    oathPreviewSigner(3, "지연", mission = "물 2리터 마시기", signedAt = OATH_PREVIEW_SIGNED_AT),
)

private fun oathPreviewSignature() = Signature(
    strokes = listOf(
        SignatureStroke(
            listOf(
                SignaturePoint(120, 620),
                SignaturePoint(300, 360),
                SignaturePoint(480, 640),
                SignaturePoint(700, 400),
            ),
        ),
    ),
)

/** 포인트 내기 — `1인당` 내기 · 판돈 · 정산 문장 행. */
@ThemePreviews
@Composable
private fun OathSummaryCardPointPreview() {
    OathSummaryCardPreviewBox {
        OathSummaryCard(
            betText = "1인당 10,000 포인트",
            potText = "20,000 포인트",
            deadlineText = "7월 28일 (월) 24:00",
            ruleSentence = null,
            settlementSentence = "판돈은 이기거나 비긴 사람이 나눠 갖고, 그런 사람이 없으면 사라진다. 기권하면 건 포인트를 돌려받지 못한다.",
            contract = null,
            signers = oathPreviewSigners.take(2),
            showChallengerCrown = false,
            rejectedNicknames = emptyList(),
        )
    }
}
