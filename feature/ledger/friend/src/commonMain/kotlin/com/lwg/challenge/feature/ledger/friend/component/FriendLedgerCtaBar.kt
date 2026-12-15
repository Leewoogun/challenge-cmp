package com.lwg.challenge.feature.ledger.friend.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lwg.challenge.designsystem.components.button.LoadingIconButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.feature.ledger.friend.contract.FriendLedgerCta
import com.lwg.challenge.ui.components.ChallengeBottomCtaBar

/** 정산 버튼. 진행 표시는 확인 다이얼로그가 맡아 버튼은 loading 을 쓰지 않는다. */
@Composable
internal fun FriendLedgerCtaBar(
    cta: FriendLedgerCta,
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ChallengeBottomCtaBar(modifier = modifier) {
        LoadingIconButton(
            text = text,
            icon = when (cta) {
                FriendLedgerCta.SEND -> Icons.AutoMirrored.Filled.Send
                FriendLedgerCta.CONFIRM -> Icons.Filled.Check
                FriendLedgerCta.WAITING -> null
            },
            enabled = enabled,
            loading = false,
            onClick = onClick,
        )
    }
}

@Composable
private fun FriendLedgerCtaBarPreviewBox(content: @Composable () -> Unit) {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            content()
        }
    }
}

@ThemePreviews
@Composable
private fun FriendLedgerCtaBarSendPreview() {
    FriendLedgerCtaBarPreviewBox {
        FriendLedgerCtaBar(cta = FriendLedgerCta.SEND, text = "5,000원 보냈어요", enabled = true, onClick = {})
    }
}

@ThemePreviews
@Composable
private fun FriendLedgerCtaBarConfirmPreview() {
    FriendLedgerCtaBarPreviewBox {
        FriendLedgerCtaBar(cta = FriendLedgerCta.CONFIRM, text = "25,000원 받았어요", enabled = true, onClick = {})
    }
}

@ThemePreviews
@Composable
private fun FriendLedgerCtaBarWaitingPreview() {
    FriendLedgerCtaBarPreviewBox {
        FriendLedgerCtaBar(cta = FriendLedgerCta.WAITING, text = "확인 기다리는 중", enabled = false, onClick = {})
    }
}
