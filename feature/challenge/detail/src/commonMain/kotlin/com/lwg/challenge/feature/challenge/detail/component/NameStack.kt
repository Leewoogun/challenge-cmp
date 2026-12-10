package com.lwg.challenge.feature.challenge.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.challenge.ChallengeParticipant
import com.lwg.challenge.domain.model.challenge.ParticipantResponse
import com.lwg.challenge.ui.components.ProfileImage

private const val FORFEITED_TAG_TEXT = "기권"

/**
 * 아바타 32 + 이름을 줄바꿈하며 나열한다. 기권자는 아바타가 흐리고 이름 뒤에 `기권` 이 붙는다.
 *
 * @param payoutOf 이름(과 `기권`) 뒤에 붙는 받은 포인트. null 이면 붙이지 않는다
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun NameStack(
    people: List<ChallengeParticipant>,
    nameOf: (ChallengeParticipant) -> String,
    modifier: Modifier = Modifier,
    payoutOf: (ChallengeParticipant) -> String? = { null },
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        people.forEach { participant ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProfileImage(
                    imageUrl = participant.profileImageUrl,
                    nickname = participant.nickname,
                    modifier = if (participant.forfeited) Modifier.dimmedAvatar() else Modifier,
                    size = 32.dp,
                    shape = RoundedCornerShape(8.dp),
                    textStyle = ChallengeTheme.typography.medium14,
                )
                Text(
                    text = nameOf(participant),
                    style = ChallengeTheme.typography.bold12,
                    color = ChallengeTheme.colorScheme.text.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (participant.forfeited) {
                    ForfeitedTag()
                }
                payoutOf(participant)?.let { payout ->
                    Text(
                        text = payout,
                        style = ChallengeTheme.typography.bold12,
                        color = ChallengeTheme.colorScheme.text.point,
                    )
                }
            }
        }
    }
}

@Composable
private fun ForfeitedTag() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Flag,
            contentDescription = null,
            modifier = Modifier.size(10.dp),
            tint = ChallengeTheme.colorScheme.error,
        )
        Text(
            text = FORFEITED_TAG_TEXT,
            style = ChallengeTheme.typography.medium10,
            color = ChallengeTheme.colorScheme.error,
        )
    }
}

@ThemePreviews
@Composable
private fun NameStackPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            NameStack(
                people = listOf(
                    previewPerson(1, "이우건", isMe = true),
                    previewPerson(2, "민수"),
                    previewPerson(3, "지연", forfeited = true),
                    previewPerson(4, "현우"),
                ),
                nameOf = { if (it.isMe) "나" else it.nickname },
            )
        }
    }
}

@ThemePreviews
@Composable
private fun NameStackPayoutPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            NameStack(
                people = listOf(previewPerson(1, "이우건", isMe = true), previewPerson(2, "민수")),
                nameOf = { if (it.isMe) "나" else it.nickname },
                payoutOf = { if (it.isMe) "+1,668" else "+1,666" },
            )
        }
    }
}

internal fun previewPerson(
    userId: Long,
    nickname: String,
    isMe: Boolean = false,
    isChallenger: Boolean = false,
    response: ParticipantResponse = ParticipantResponse.SIGNED,
    forfeited: Boolean = false,
    payout: Long? = null,
) = ChallengeParticipant(
    userId = userId,
    nickname = nickname,
    profileImageUrl = null,
    isMe = isMe,
    isChallenger = isChallenger,
    response = response,
    mission = null,
    signature = null,
    signedAt = null,
    forfeited = forfeited,
    outcome = null,
    verification = null,
    payout = payout,
)
