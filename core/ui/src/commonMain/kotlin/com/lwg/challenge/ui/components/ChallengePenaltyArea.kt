package com.lwg.challenge.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme

/**
 * @param trailing 오른쪽 끝 값(홈·보관함·친구 전적 결과 카드의 `+10,000원`). 왼쪽 문구는 1줄 말줄임
 * @param caption [text] 아래 보조 줄(그룹 결과의 `지연·현우 → 나·민수`). 있으면 [text] 를 굵게 올린다
 */
@Composable
fun ChallengePenaltyArea(
    text: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    caption: String? = null,
) {
    val primary = ChallengeTheme.colorScheme.point
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(color = primary.copy(alpha = 0.05f))
            .border(
                width = 1.dp,
                color = primary.copy(alpha = 0.10f),
                shape = RoundedCornerShape(10.dp),
            )
            .padding(PaddingValues(horizontal = 12.dp, vertical = 8.dp)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.LocalFireDepartment,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = primary,
        )
        Column(
            modifier = if (trailing != null) Modifier.weight(1f) else Modifier,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = text,
                style = if (caption != null) ChallengeTheme.typography.bold12 else ChallengeTheme.typography.medium12,
                color = primary,
                maxLines = if (trailing != null) 1 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis,
            )
            if (caption != null) {
                Text(
                    text = caption,
                    style = ChallengeTheme.typography.medium12,
                    color = ChallengeTheme.colorScheme.text.secondary,
                )
            }
        }
        trailing?.invoke()
    }
}

/** 띠 오른쪽 끝 값. 라벨이 없는 자리라 부호를 붙이고, 0·null(텍스트 판·종료 전)이면 값을 두지 않는다. */
fun netTransferText(myNetTransfer: Long?): String? =
    myNetTransfer?.takeIf { it != 0L }?.let(::formatSignedWon)

/** 띠 오른쪽 끝 `+10,000원` / `−10,000원`. 값이 없으면 null 이라 [ChallengePenaltyArea] 의 trailing 을 비운다. */
fun netTransferTrailing(myNetTransfer: Long?): (@Composable () -> Unit)? {
    val text = netTransferText(myNetTransfer) ?: return null
    val isReceivable = (myNetTransfer ?: 0L) > 0L
    return {
        Text(
            text = text,
            style = ChallengeTheme.typography.bold12,
            color = if (isReceivable) ChallengeTheme.colorScheme.text.point else ChallengeTheme.colorScheme.text.primary,
        )
    }
}

@ThemePreviews
@Composable
private fun BetStripPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ChallengePenaltyArea(text = "내기: 커피 사기 ☕")
        }
    }
}

@ThemePreviews
@Composable
private fun BetStripNetTransferPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ChallengePenaltyArea(text = "내기: 10,000 포인트", trailing = netTransferTrailing(10_000))
            ChallengePenaltyArea(text = "내기: 10,000 포인트", trailing = netTransferTrailing(-10_000))
            ChallengePenaltyArea(text = "내기: 10,000 포인트", trailing = netTransferTrailing(0))
        }
    }
}

@ThemePreviews
@Composable
private fun BetStripCaptionPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ChallengePenaltyArea(text = "치킨 사기", caption = "지연·현우 → 나·민수")
        }
    }
}
