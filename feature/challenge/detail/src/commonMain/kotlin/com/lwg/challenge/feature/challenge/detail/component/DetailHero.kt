package com.lwg.challenge.feature.challenge.detail.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.ChallengePill
import com.lwg.challenge.designsystem.components.ChallengePillSize
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.feature.challenge.detail.contract.DEADLINE_AWAITING_JUDGEMENT_TEXT
import com.lwg.challenge.feature.challenge.detail.contract.MyProgressChip

private const val REMAINING_LABEL = "남은 시간"

private const val SIGNED_SUFFIX = " 명 서명"

/** 시작 대기 히어로. 시작하지 않은 챌린지라 마감까지 세지 않고 서명 현황과 절대 마감만 말한다. */
@Composable
internal fun PendingHero(
    labelText: String,
    signedCountText: String,
    startConditionText: String,
    deadlineText: String,
    modifier: Modifier = Modifier,
) {
    HeroContainer(modifier = modifier) {
        HeroLabel(labelText)
        Row {
            Text(
                text = signedCountText,
                modifier = Modifier.alignByBaseline(),
                style = ChallengeTheme.typography.bold30,
                color = ChallengeTheme.colorScheme.text.primary,
            )
            Text(
                text = SIGNED_SUFFIX,
                modifier = Modifier.alignByBaseline(),
                style = ChallengeTheme.typography.medium16,
                color = ChallengeTheme.colorScheme.text.secondary,
            )
        }
        Text(
            text = startConditionText,
            style = ChallengeTheme.typography.medium14,
            color = ChallengeTheme.colorScheme.text.secondary,
            textAlign = TextAlign.Center,
        )
        HeroDeadline(deadlineText)
    }
}

/**
 * 진행 중 히어로(마감 뒤 판정 대기 포함).
 *
 * @param remainingText null 이면 마감이 지나 값 자리에 판정 대기 중을 쓴다.
 * @param chip 시작 뒤 진행 중에만 non-null.
 */
@Composable
internal fun ProgressHero(
    labelText: String,
    remainingText: String?,
    chip: MyProgressChip?,
    deadlineText: String,
    modifier: Modifier = Modifier,
) {
    HeroContainer(modifier = modifier) {
        HeroLabel(labelText)
        if (remainingText != null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = REMAINING_LABEL,
                    style = ChallengeTheme.typography.medium12,
                    color = ChallengeTheme.colorScheme.text.secondary,
                )
                // 1분마다 바뀌는 값이라 liveRegion 을 걸지 않는다 — 바뀔 때마다 읽어 주면 소음이다
                Text(
                    text = remainingText,
                    style = ChallengeTheme.typography.bold30,
                    color = ChallengeTheme.colorScheme.text.primary,
                )
            }
        } else {
            Text(
                text = DEADLINE_AWAITING_JUDGEMENT_TEXT,
                style = ChallengeTheme.typography.bold20,
                color = ChallengeTheme.colorScheme.text.secondary,
            )
        }
        chip?.let { MyProgressChipPill(it) }
        HeroDeadline(deadlineText)
    }
}

/**
 * 시작되지 않은 도전장(파기·만료·알 수 없는 상태). 중립 톤 — error·그라데이션 없음.
 *
 * @param icon 파기 `Block`, 만료 `EventBusy`.
 * @param bodyText null 이면 아래 줄을 그리지 않는다(알 수 없는 상태).
 * @param refundText 포인트 내기이고 내가 서명했을 때만 환불 줄.
 */
@Composable
internal fun CancelledHero(
    labelText: String,
    headlineText: String,
    bodyText: String?,
    refundText: String?,
    deadlineText: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    HeroContainer(modifier = modifier) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = ChallengeTheme.colorScheme.icon.secondary,
        )
        HeroLabel(labelText)
        Text(
            text = headlineText,
            style = ChallengeTheme.typography.bold20,
            color = ChallengeTheme.colorScheme.text.primary,
            textAlign = TextAlign.Center,
        )
        bodyText?.let {
            Text(
                text = it,
                style = ChallengeTheme.typography.medium14,
                color = ChallengeTheme.colorScheme.text.secondary,
                textAlign = TextAlign.Center,
            )
        }
        refundText?.let { text ->
            Text(
                text = text,
                style = ChallengeTheme.typography.medium14,
                color = ChallengeTheme.colorScheme.text.secondary,
                textAlign = TextAlign.Center,
            )
        }
        HeroDeadline(deadlineText)
    }
}

@Composable
private fun HeroContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChallengeTheme.colorScheme.background.card,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}

@Composable
private fun HeroLabel(text: String) {
    Text(
        text = text,
        style = ChallengeTheme.typography.medium12,
        color = ChallengeTheme.colorScheme.text.secondary,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun HeroDeadline(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Schedule,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = ChallengeTheme.colorScheme.icon.secondary,
        )
        Text(
            text = text,
            style = ChallengeTheme.typography.medium12,
            color = ChallengeTheme.colorScheme.text.secondary,
        )
    }
}

@Composable
private fun MyProgressChipPill(chip: MyProgressChip) {
    val visual = myProgressChipVisualOf(chip)
    ChallengePill(
        text = visual.text,
        accentColor = visual.accent,
        // 칩은 내 상태가 바뀔 때만 바뀌어 그때 한 번 읽어 준다
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        icon = visual.icon,
        size = ChallengePillSize.Large,
    )
}

private class MyProgressChipVisual(
    val text: String,
    val accent: Color,
    val icon: ImageVector,
)

@Composable
private fun myProgressChipVisualOf(chip: MyProgressChip): MyProgressChipVisual = when (chip) {
    MyProgressChip.NOT_VERIFIED ->
        MyProgressChipVisual("아직 인증 전이에요", ChallengeTheme.colorScheme.warning, Icons.Filled.Schedule)
    MyProgressChip.VERIFIED ->
        MyProgressChipVisual("인증 완료", ChallengeTheme.colorScheme.success, Icons.Filled.CheckCircle)
    MyProgressChip.REJECTED ->
        MyProgressChipVisual("인증이 반려됐어요", ChallengeTheme.colorScheme.error, Icons.Filled.Cancel)
    MyProgressChip.FAILED ->
        MyProgressChipVisual("인증하지 못했어요", ChallengeTheme.colorScheme.error, Icons.Filled.Cancel)
    MyProgressChip.FORFEITED ->
        MyProgressChipVisual("기권했어요", ChallengeTheme.colorScheme.error, Icons.Filled.Flag)
}

/** 1:1 시작 대기 — 카운트다운 없이 `시작 전` + 서명 현황 + 절대 마감. */
@ThemePreviews
@Composable
private fun PendingHeroOneOnOnePreview() {
    HeroPreviewBox {
        PendingHero(
            labelText = "시작 전 · 나 vs 수아",
            signedCountText = "1/2",
            startConditionText = "모두 응답하면 시작돼요. 기다리지 않고 지금 시작할 수도 있어요.",
            deadlineText = "마감 7/28 24:00",
        )
    }
}

/** 그룹 시작 대기 · 수락자 시점. */
@ThemePreviews
@Composable
private fun PendingHeroGroupPreview() {
    HeroPreviewBox {
        PendingHero(
            labelText = "시작 전 · 4명이 함께해요",
            signedCountText = "2/5",
            startConditionText = "모두 응답하거나 민수님이 시작하면 시작돼요.",
            deadlineText = "마감 7/28 24:00",
        )
    }
}

@ThemePreviews
@Composable
private fun ProgressHeroNotVerifiedPreview() {
    HeroPreviewBox {
        ProgressHero(
            labelText = "나 vs 민수",
            remainingText = "5시간 32분",
            chip = MyProgressChip.NOT_VERIFIED,
            deadlineText = "마감 7/28 24:00",
        )
    }
}

@ThemePreviews
@Composable
private fun ProgressHeroVerifiedPreview() {
    HeroPreviewBox {
        ProgressHero(
            labelText = "4명이 함께해요",
            remainingText = "5시간 32분",
            chip = MyProgressChip.VERIFIED,
            deadlineText = "마감 7/28 24:00",
        )
    }
}

@ThemePreviews
@Composable
private fun ProgressHeroRejectedPreview() {
    HeroPreviewBox {
        ProgressHero(
            labelText = "나 vs 민수",
            remainingText = "5시간 32분",
            chip = MyProgressChip.REJECTED,
            deadlineText = "마감 7/28 24:00",
        )
    }
}

@ThemePreviews
@Composable
private fun ProgressHeroFailedPreview() {
    HeroPreviewBox {
        ProgressHero(
            labelText = "나 vs 민수",
            remainingText = null,
            chip = MyProgressChip.FAILED,
            deadlineText = "마감 7/28 24:00",
        )
    }
}

/** 그룹 진행 중 내 기권 — 서버가 이미 LOSE 를 줬어도 "패배" 대신 기권 칩. */
@ThemePreviews
@Composable
private fun ProgressHeroForfeitedInGroupPreview() {
    HeroPreviewBox {
        ProgressHero(
            labelText = "4명이 함께해요",
            remainingText = "5시간 32분",
            chip = MyProgressChip.FORFEITED,
            deadlineText = "마감 7/28 24:00",
        )
    }
}

/** 진행 중인데 마감이 지남 — 값 자리가 `판정 대기 중`, 칩은 그대로. */
@ThemePreviews
@Composable
private fun ProgressHeroAwaitingJudgementPreview() {
    HeroPreviewBox {
        ProgressHero(
            labelText = "나 vs 민수",
            remainingText = null,
            chip = MyProgressChip.VERIFIED,
            deadlineText = "마감 7/28 24:00",
        )
    }
}

/** 완료됐는데 내 결과가 아직 없음 — 칩 없이 판정 대기. */
@ThemePreviews
@Composable
private fun ProgressHeroCompletedWithoutResultPreview() {
    HeroPreviewBox {
        ProgressHero(
            labelText = "나 vs 민수",
            remainingText = null,
            chip = null,
            deadlineText = "마감 7/28 24:00",
        )
    }
}

/** 1:1 파기 · 신청자 시점 — 상대 이름으로 "도전장을 거절했어요". */
@ThemePreviews
@Composable
private fun CancelledHero1v1ChallengerPreview() {
    HeroPreviewBox {
        CancelledHero(
            labelText = "시작되지 않은 도전장 · 나 vs 수아",
            headlineText = "수아님이 도전장을 거절했어요",
            bodyText = "챌린지가 시작되지 않았어요.",
            refundText = null,
            deadlineText = "마감 7/28 24:00",
            icon = Icons.Filled.Block,
        )
    }
}

/** 1:1 파기 · 거절한 나 — 내가 거절한 경우 이름 없이. */
@ThemePreviews
@Composable
private fun CancelledHero1v1RejectedByMePreview() {
    HeroPreviewBox {
        CancelledHero(
            labelText = "시작되지 않은 도전장 · 나 vs 민수",
            headlineText = "도전장을 거절했어요",
            bodyText = "챌린지가 시작되지 않았어요.",
            refundText = null,
            deadlineText = "마감 7/28 24:00",
            icon = Icons.Filled.Block,
        )
    }
}

/** 그룹 파기 — 서명한 사람이 2명보다 적어. */
@ThemePreviews
@Composable
private fun CancelledHeroGroupPreview() {
    HeroPreviewBox {
        CancelledHero(
            labelText = "시작되지 않은 도전장 · 4명",
            headlineText = "함께할 사람이 모이지 않았어요",
            bodyText = "서명한 사람이 2명보다 적어 시작되지 않았어요.",
            refundText = "건 10,000 포인트는 돌려받았어요",
            deadlineText = "마감 7/28 24:00",
            icon = Icons.Filled.Block,
        )
    }
}

/** 만료 — 마감까지 모두 응답하지 않음. */
@ThemePreviews
@Composable
private fun ExpiredHeroPreview() {
    HeroPreviewBox {
        CancelledHero(
            labelText = "시작되지 않은 도전장 · 나 vs 민수",
            headlineText = "시작되지 못하고 마감됐어요",
            bodyText = "마감까지 모두 응답하지 않았어요.",
            refundText = null,
            deadlineText = "마감 7/28 24:00",
            icon = Icons.Filled.EventBusy,
        )
    }
}

/** 만료 · 포인트 내기 · 서명한 나 — 환불 줄이 추가. */
@ThemePreviews
@Composable
private fun ExpiredHeroPointRefundPreview() {
    HeroPreviewBox {
        CancelledHero(
            labelText = "시작되지 않은 도전장 · 나 vs 민수",
            headlineText = "시작되지 못하고 마감됐어요",
            bodyText = "마감까지 모두 응답하지 않았어요.",
            refundText = "건 10,000 포인트는 돌려받았어요",
            deadlineText = "마감 7/28 24:00",
            icon = Icons.Filled.EventBusy,
        )
    }
}

/** 알 수 없는 상태. */
@ThemePreviews
@Composable
private fun UnknownEndedHeroPreview() {
    HeroPreviewBox {
        CancelledHero(
            labelText = "끝난 도전장",
            headlineText = "진행되지 않은 챌린지예요",
            bodyText = null,
            refundText = null,
            deadlineText = "마감 7/28 24:00",
            icon = Icons.Filled.Info,
        )
    }
}

@Composable
private fun HeroPreviewBox(content: @Composable () -> Unit) {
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
