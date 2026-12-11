package com.lwg.challenge.feature.mypage.mypage.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.button.ChallengeTextButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.UserRecord
import com.lwg.challenge.ui.components.ProfileImage

/**
 * 마이페이지 프로필 카드.
 *
 * @param record `null` 이면 전적 조회 실패다. 0 으로 그리면 사실처럼 보여 승/패/무 행을 빼고 [summary] 만 남긴다.
 * @param muted 전적이 없는 신규 사용자. 승/패/무를 muted 톤으로 내린다.
 * @param isProfileLoadFailed 닉네임 자리에 실패 문구와 다시 시도 버튼을 둔다.
 */
@Composable
internal fun ProfileCard(
    nickname: String,
    profileImageUrl: String?,
    summary: String,
    record: UserRecord?,
    muted: Boolean,
    modifier: Modifier = Modifier,
    isProfileLoadFailed: Boolean = false,
    onRetryProfileClick: () -> Unit = {},
) {
    val mutedColor = ChallengeTheme.colorScheme.text.secondary

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChallengeTheme.colorScheme.background.card,
        border = BorderStroke(width = 1.dp, color = ChallengeTheme.colorScheme.line.border),
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ProfileImage(
                imageUrl = profileImageUrl,
                nickname = nickname,
                size = 64.dp,
                shape = RoundedCornerShape(20.dp),
                textStyle = ChallengeTheme.typography.medium24,
            )

            Column(modifier = Modifier.weight(1f)) {
                if (isProfileLoadFailed) {
                    Text(
                        text = "프로필을 불러오지 못했어요",
                        style = ChallengeTheme.typography.medium14,
                        color = ChallengeTheme.colorScheme.text.secondary,
                    )
                    ChallengeTextButton(
                        text = "다시 시도",
                        onClick = onRetryProfileClick,
                        color = ChallengeTheme.colorScheme.text.point,
                        // 위아래 글자 줄과 시작선을 맞춘다 — 터치는 오른쪽 여백 16 으로 그대로 48 높이
                        contentPadding = PaddingValues(start = 0.dp, end = 16.dp),
                    )
                } else {
                    Text(
                        text = nickname,
                        style = ChallengeTheme.typography.bold18,
                        color = ChallengeTheme.colorScheme.text.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Text(
                    text = summary,
                    style = ChallengeTheme.typography.medium12,
                    color = mutedColor,
                )

                if (record != null) {
                    Row(
                        modifier = Modifier.padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        RecordCount(
                            text = "${record.win}승",
                            color = if (muted) mutedColor else ChallengeTheme.colorScheme.text.point,
                        )
                        RecordCount(
                            text = "${record.lose}패",
                            color = if (muted) mutedColor else ChallengeTheme.colorScheme.error,
                        )
                        RecordCount(
                            text = "${record.draw}무",
                            color = if (muted) mutedColor else ChallengeTheme.colorScheme.text.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordCount(
    text: String,
    color: Color,
) {
    Text(
        text = text,
        style = ChallengeTheme.typography.medium12,
        color = color,
    )
}

@ThemePreviews
@Composable
private fun ProfileCardEmptyRecordPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            ProfileCard(
                nickname = "이우건",
                profileImageUrl = null,
                summary = "아직 기록이 없어요",
                record = UserRecord.Empty,
                muted = true,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ProfileCardRecordFailedPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            ProfileCard(
                nickname = "이우건",
                profileImageUrl = null,
                summary = "전적을 불러오지 못했어요",
                record = null,
                muted = false,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ProfileCardAllDrawPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            ProfileCard(
                nickname = "이우건",
                profileImageUrl = null,
                summary = "총 3챌린지 · 승률 0%",
                record = UserRecord(win = 0, lose = 0, draw = 3, currentStreak = 0),
                muted = false,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ProfileCardPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            ProfileCard(
                nickname = "이우건",
                profileImageUrl = null,
                summary = "총 12챌린지 · 승률 58%",
                record = UserRecord(win = 7, lose = 3, draw = 2, currentStreak = 3),
                muted = false,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ProfileCardLongNicknamePreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            ProfileCard(
                nickname = "오늘도지지않는불꽃같은도전자이우건입니다",
                profileImageUrl = null,
                summary = "총 12챌린지 · 승률 58%",
                record = UserRecord(win = 7, lose = 3, draw = 2, currentStreak = 3),
                muted = false,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ProfileCardProfileFailedPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(20.dp),
        ) {
            ProfileCard(
                nickname = "",
                profileImageUrl = null,
                summary = "총 12챌린지 · 승률 58%",
                record = UserRecord(win = 7, lose = 3, draw = 2, currentStreak = 3),
                muted = false,
                isProfileLoadFailed = true,
            )
        }
    }
}
