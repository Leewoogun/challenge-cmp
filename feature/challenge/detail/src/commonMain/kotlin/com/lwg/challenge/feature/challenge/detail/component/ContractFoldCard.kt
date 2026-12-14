package com.lwg.challenge.feature.challenge.detail.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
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

private const val CONTRACT_TITLE = "영혼의 맹세"

internal const val EXPANDED_STATE_TEXT = "펼침"

internal const val COLLAPSED_STATE_TEXT = "접힘"

/**
 * 접히는 계약서 카드. 접힌 행은 무엇이 걸렸는지 한 줄만, 펼치면 계약 조건 + 서명 명단.
 *
 * @param potText 포인트 내기의 판돈. `null`(텍스트 내기)이면 판돈 행을 뺀다.
 * @param contract 계약서가 없는 챌린지(soul-oath 이전 생성)면 `null` 이고 서명 블록을 통째로 뺀다.
 * @param signers 서명자 명단에 그릴 사람. 거절자는 [rejectedNicknames] 로만 남는다.
 */
@Composable
internal fun ContractFoldCard(
    summaryText: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    betText: String,
    deadlineText: String,
    contract: Contract?,
    signers: List<ChallengeParticipant>,
    showChallengerCrown: Boolean,
    rejectedNicknames: List<String>,
    modifier: Modifier = Modifier,
    potLabel: String = "판돈",
    potText: String? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChallengeTheme.colorScheme.background.card,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        Column {
            FoldRow(summaryText = summaryText, expanded = expanded, onToggle = onToggle)

            // 시스템 "애니메이션 줄이기"(Android 배율 0)면 Compose 가 길이를 0 으로 줄여 즉시 펼친다
            AnimatedVisibility(visible = expanded) {
                ContractBody(
                    betText = betText,
                    potLabel = potLabel,
                    potText = potText,
                    deadlineText = deadlineText,
                    contract = contract,
                    signers = signers,
                    showChallengerCrown = showChallengerCrown,
                    rejectedNicknames = rejectedNicknames,
                )
            }
        }
    }
}

@Composable
private fun FoldRow(
    summaryText: String,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val chevronRotation by animateFloatAsState(if (expanded) 180f else 0f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onToggle)
            .semantics { stateDescription = if (expanded) EXPANDED_STATE_TEXT else COLLAPSED_STATE_TEXT }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Description,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = ChallengeTheme.colorScheme.icon.point,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = CONTRACT_TITLE,
                style = ChallengeTheme.typography.medium12,
                color = ChallengeTheme.colorScheme.text.secondary,
            )
            Text(
                text = summaryText,
                style = ChallengeTheme.typography.bold14,
                color = ChallengeTheme.colorScheme.text.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.Filled.ExpandMore,
            contentDescription = null,
            modifier = Modifier
                .size(18.dp)
                .rotate(chevronRotation),
            tint = ChallengeTheme.colorScheme.icon.secondary,
        )
    }
}

@Composable
private fun ContractBody(
    betText: String,
    potLabel: String,
    potText: String?,
    deadlineText: String,
    contract: Contract?,
    signers: List<ChallengeParticipant>,
    showChallengerCrown: Boolean,
    rejectedNicknames: List<String>,
) {
    Column(
        modifier = Modifier
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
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

        OathField(
            label = "마감",
            value = deadlineText,
            valueColor = ChallengeTheme.colorScheme.text.primary,
        )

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

/** 기본값 — 모든 상태에서 접힌 채로 시작한다. */
@ThemePreviews
@Composable
private fun ContractFoldCardCollapsedPreview() {
    ContractFoldCardPreviewBox {
        ContractFoldCard(
            summaryText = "진 사람이 커피 사기",
            expanded = false,
            onToggle = {},
            betText = "커피 사기",
            deadlineText = "7/28 24:00",
            contract = contractPreviewContract,
            signers = contractPreviewSigners.take(2),
            showChallengerCrown = false,
            rejectedNicknames = emptyList(),
        )
    }
}

/** 1:1 텍스트 내기 펼침 — 서명자 명단 2줄(G17). */
@ThemePreviews
@Composable
private fun ContractFoldCardExpandedPreview() {
    ContractFoldCardPreviewBox {
        ContractFoldCard(
            summaryText = "진 사람이 커피 사기",
            expanded = true,
            onToggle = {},
            betText = "커피 사기",
            deadlineText = "7/28 24:00",
            contract = contractPreviewContract,
            signers = contractPreviewSigners.take(2),
            showChallengerCrown = false,
            rejectedNicknames = emptyList(),
        )
    }
}

/** 1:1 · 상대 서명 전 — 상대 줄의 서명 자리가 `대기`. */
@ThemePreviews
@Composable
private fun ContractFoldCardOpponentNotSignedPreview() {
    ContractFoldCardPreviewBox {
        ContractFoldCard(
            summaryText = "진 사람이 커피 사기",
            expanded = true,
            onToggle = {},
            betText = "커피 사기",
            deadlineText = "7/28 24:00",
            contract = contractPreviewContract.copy(isFinalized = false),
            signers = listOf(
                contractPreviewSigners[0],
                contractPreviewSigner(2, "우건", isChallenger = true),
            ),
            showChallengerCrown = false,
            rejectedNicknames = emptyList(),
        )
    }
}

/** 그룹 펼침 — 왕관 + 거절자 줄. */
@ThemePreviews
@Composable
private fun ContractFoldCardGroupPreview() {
    ContractFoldCardPreviewBox {
        ContractFoldCard(
            summaryText = "진 사람이 치킨 사기",
            expanded = true,
            onToggle = {},
            betText = "치킨 사기",
            deadlineText = "11/20 24:00",
            contract = contractPreviewContract,
            signers = contractPreviewSigners,
            showChallengerCrown = true,
            rejectedNicknames = listOf("소영"),
        )
    }
}

/** 계약서 없음 — 펼쳐도 divider 와 서명 블록이 빠지고 내기·마감만 남는다. */
@ThemePreviews
@Composable
private fun ContractFoldCardNoContractPreview() {
    ContractFoldCardPreviewBox {
        ContractFoldCard(
            summaryText = "진 사람이 커피 사기",
            expanded = true,
            onToggle = {},
            betText = "커피 사기",
            deadlineText = "7/28 24:00",
            contract = null,
            signers = contractPreviewSigners.take(2),
            showChallengerCrown = false,
            rejectedNicknames = emptyList(),
        )
    }
}

/** 포인트 내기 접힘 — 요약이 `1인당 · 판돈` 한 줄. */
@ThemePreviews
@Composable
private fun ContractFoldCardPointCollapsedPreview() {
    ContractFoldCardPreviewBox {
        ContractFoldCard(
            summaryText = "1인당 10,000 포인트 · 판돈 20,000 포인트",
            expanded = false,
            onToggle = {},
            betText = "1인당 10,000 포인트",
            potText = "20,000 포인트",
            deadlineText = "7/28 24:00",
            contract = contractPreviewContract,
            signers = contractPreviewSigners.take(2),
            showChallengerCrown = false,
            rejectedNicknames = emptyList(),
        )
    }
}

/** 포인트 내기 시작 대기 펼침 — 판돈 라벨이 서명한 사람 몫이라고 말한다. */
@ThemePreviews
@Composable
private fun ContractFoldCardPointPendingExpandedPreview() {
    ContractFoldCardPreviewBox {
        ContractFoldCard(
            summaryText = "1인당 10,000 포인트 · 지금 판돈 10,000 포인트",
            expanded = true,
            onToggle = {},
            betText = "1인당 10,000 포인트",
            potLabel = "지금 판돈 · 서명한 사람 몫",
            potText = "10,000 포인트",
            deadlineText = "7/28 24:00",
            contract = contractPreviewContract.copy(isFinalized = false),
            signers = listOf(
                contractPreviewSigners[0],
                contractPreviewSigner(2, "우건", isChallenger = true),
            ),
            showChallengerCrown = false,
            rejectedNicknames = emptyList(),
        )
    }
}

@Composable
private fun ContractFoldCardPreviewBox(content: @Composable () -> Unit) {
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

private val CONTRACT_PREVIEW_SIGNED_AT = LocalDateTime(2026, 7, 27, 21, 0, 0)

private val contractPreviewContract = Contract(content = "영혼의 맹세", isFinalized = true)

private fun contractPreviewSigner(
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
    signature = signedAt?.let { contractPreviewSignature() },
    signedAt = signedAt,
    forfeited = false,
    outcome = null,
    verification = null,
    payout = null,
)

private val contractPreviewSigners = listOf(
    contractPreviewSigner(1, "이우건", isMe = true, mission = "책 30페이지 읽기", signedAt = CONTRACT_PREVIEW_SIGNED_AT),
    contractPreviewSigner(2, "우건", isChallenger = true, mission = "오늘 운동 1시간 하기", signedAt = CONTRACT_PREVIEW_SIGNED_AT),
    contractPreviewSigner(3, "지연", mission = "물 2리터 마시기", signedAt = CONTRACT_PREVIEW_SIGNED_AT),
)

private fun contractPreviewSignature() = Signature(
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
