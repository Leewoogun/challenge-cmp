package com.lwg.challenge.ui.components.card.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.ui.components.ProfileImage

/** 스택 아바타 우하단 점. 뜻(응답·인증)은 화면마다 다르고 색만 셋이다. */
enum class MemberAvatarDot {
    SUCCESS,
    WARNING,
    ERROR,
}

/**
 * 미니 아바타 스택의 한 칸.
 *
 * @property nickname 프로필이 없을 때 이니셜로 쓴다
 * @property dimmed 거절자·기권자. 자리는 남기고 흐리게 그린다
 */
@Immutable
data class MemberAvatar(
    val nickname: String,
    val profileImageUrl: String?,
    val dot: MemberAvatarDot,
    val dimmed: Boolean = false,
)

private val AvatarSize = 28.dp
private val AvatarShape = RoundedCornerShape(8.dp)
private val DotSize = 10.dp

/** 겹친 미니 아바타 + 상태 점. 최대 4칸(5명 상한)이라 줄바꿈하지 않는다. */
@Composable
fun MemberAvatarStack(
    avatars: List<MemberAvatar>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy((-6).dp),
    ) {
        avatars.forEach { avatar -> StackedAvatar(avatar = avatar) }
    }
}

@Composable
private fun StackedAvatar(avatar: MemberAvatar) {
    val cardColor = ChallengeTheme.colorScheme.background.card
    Box(modifier = Modifier.size(AvatarSize)) {
        ProfileImage(
            imageUrl = avatar.profileImageUrl,
            nickname = avatar.nickname,
            modifier = Modifier
                .alpha(if (avatar.dimmed) 0.4f else 1f)
                .border(width = 2.dp, color = cardColor, shape = AvatarShape),
            size = AvatarSize,
            shape = AvatarShape,
            textStyle = ChallengeTheme.typography.medium12,
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 2.dp, y = 2.dp)
                .size(DotSize)
                .background(color = cardColor, shape = CircleShape)
                .padding(2.dp)
                .background(color = avatar.dot.color(), shape = CircleShape),
        )
    }
}

@Composable
private fun MemberAvatarDot.color(): Color = when (this) {
    MemberAvatarDot.SUCCESS -> ChallengeTheme.colorScheme.success
    MemberAvatarDot.WARNING -> ChallengeTheme.colorScheme.warning
    MemberAvatarDot.ERROR -> ChallengeTheme.colorScheme.error
}

@ThemePreviews
@Composable
private fun MemberAvatarStackPreview() {
    ChallengeTheme {
        Column(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.card)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MemberAvatarStack(
                avatars = listOf(
                    MemberAvatar(nickname = "민수", profileImageUrl = null, dot = MemberAvatarDot.SUCCESS),
                    MemberAvatar(nickname = "지연", profileImageUrl = null, dot = MemberAvatarDot.WARNING),
                    MemberAvatar(nickname = "현우", profileImageUrl = null, dot = MemberAvatarDot.ERROR, dimmed = true),
                    MemberAvatar(nickname = "소영", profileImageUrl = null, dot = MemberAvatarDot.SUCCESS),
                ),
            )
            MemberAvatarStack(
                avatars = listOf(
                    MemberAvatar(nickname = "수아", profileImageUrl = null, dot = MemberAvatarDot.WARNING),
                ),
            )
        }
    }
}
