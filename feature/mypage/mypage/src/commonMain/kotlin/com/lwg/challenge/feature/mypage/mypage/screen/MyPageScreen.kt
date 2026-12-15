package com.lwg.challenge.feature.mypage.mypage.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.components.button.ChallengeTextButton
import com.lwg.challenge.designsystem.components.button.IconTextButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import com.lwg.challenge.domain.model.ThemeMode
import com.lwg.challenge.domain.model.UserRecord
import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.user.UserInfo
import com.lwg.challenge.feature.mypage.mypage.component.MyPageMenuCard
import com.lwg.challenge.feature.mypage.mypage.component.MyPointsCard
import com.lwg.challenge.feature.mypage.mypage.component.ThemeSettingCard
import com.lwg.challenge.feature.mypage.mypage.component.ProfileCard
import com.lwg.challenge.feature.mypage.mypage.contract.MyPageUiState

/** 마이페이지 탭 본문. 바텀바는 `MainScreen` 이 그리므로 여기서 그리지 않는다(이중 인셋). */
@Composable
internal fun MyPageScreen(
    uiState: MyPageUiState.Data,
    onPointsClick: () -> Unit,
    onArchiveClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onRetryProfileClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ProfileCard(
            nickname = uiState.userInfo?.nickname.orEmpty(),
            profileImageUrl = uiState.userInfo?.profileImageUrl,
            summary = uiState.recordSummary,
            record = uiState.record,
            muted = uiState.isRecordMuted,
            isProfileLoadFailed = uiState.isProfileLoadFailed,
            onRetryProfileClick = onRetryProfileClick,
        )

        VerticalSpacer(12.dp)

        MyPointsCard(
            pointsText = uiState.myPointsText,
            isPointsNegative = uiState.isPointsNegative,
            receivableTotal = uiState.receivableTotal,
            payableTotal = uiState.payableTotal,
            onClick = onPointsClick,
        )

        VerticalSpacer(8.dp)

        MyPageMenuCard(
            icon = Icons.Filled.Description,
            label = "계약서 보관함",
            description = "과거 영혼의 맹세 열람",
            onClick = onArchiveClick,
        )

        VerticalSpacer(8.dp)

        ThemeSettingCard(
            isDarkSelected = uiState.isDarkThemeSelected,
            isLightSelected = uiState.isLightThemeSelected,
            onThemeModeSelected = onThemeModeSelected,
        )

        VerticalSpacer(8.dp)

        IconTextButton(
            text = "로그아웃",
            icon = Icons.AutoMirrored.Filled.Logout,
            onClick = onLogoutClick,
            modifier = Modifier.fillMaxWidth(),
            containerColor = Color.Transparent,
            contentColor = ChallengeTheme.colorScheme.error,
        )

        VerticalSpacer(24.dp)

        // 전체 로딩으로 덮으면 로그아웃까지 막히므로 탈퇴 중에는 이 항목만 잠근다.
        if (uiState.isCheckingWithdrawal) {
            Box(modifier = Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(18.dp)
                        .semantics { contentDescription = "탈퇴할 수 있는지 확인하는 중" },
                    color = ChallengeTheme.colorScheme.text.secondary,
                    strokeWidth = 2.dp,
                )
            }
        } else {
            ChallengeTextButton(
                text = "회원 탈퇴",
                onClick = onWithdrawClick,
                enabled = uiState.isWithdrawEnabled,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun MyPageScreenPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            MyPageScreen(
                uiState = MyPageUiState.Data(
                    record = UserRecord(win = 7, lose = 3, draw = 2, currentStreak = 3),
                    userInfo = UserInfo(
                        id = 1,
                        kakaoId = 1,
                        nickname = "이우건",
                        profileImageUrl = null,
                    ),
                ),
                onPointsClick = {},
                onArchiveClick = {},
                onLogoutClick = {},
                onWithdrawClick = {},
                onThemeModeSelected = {},
                onRetryProfileClick = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun MyPageScreenEmptyRecordPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            MyPageScreen(
                uiState = MyPageUiState.Data(
                    record = UserRecord.Empty,
                    userInfo = UserInfo(
                        id = 1,
                        kakaoId = 1,
                        nickname = "이우건",
                        profileImageUrl = null,
                    ),
                ),
                onPointsClick = {},
                onArchiveClick = {},
                onLogoutClick = {},
                onWithdrawClick = {},
                onThemeModeSelected = {},
                onRetryProfileClick = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun MyPageScreenRecordFailedPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            MyPageScreen(
                uiState = MyPageUiState.Data(
                    record = null,
                    userInfo = UserInfo(
                        id = 1,
                        kakaoId = 1,
                        nickname = "이우건",
                        profileImageUrl = null,
                    ),
                ),
                onPointsClick = {},
                onArchiveClick = {},
                onLogoutClick = {},
                onWithdrawClick = {},
                onThemeModeSelected = {},
                onRetryProfileClick = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun MyPageScreenAllDrawPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            MyPageScreen(
                uiState = MyPageUiState.Data(
                    record = UserRecord(win = 0, lose = 0, draw = 3, currentStreak = 0),
                    userInfo = UserInfo(
                        id = 1,
                        kakaoId = 1,
                        nickname = "이우건",
                        profileImageUrl = null,
                    ),
                ),
                onPointsClick = {},
                onArchiveClick = {},
                onLogoutClick = {},
                onWithdrawClick = {},
                onThemeModeSelected = {},
                onRetryProfileClick = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun MyPageScreenLongNicknamePreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            MyPageScreen(
                uiState = MyPageUiState.Data(
                    record = UserRecord(win = 7, lose = 3, draw = 2, currentStreak = 3),
                    userInfo = UserInfo(
                        id = 1,
                        kakaoId = 1,
                        nickname = "오늘도지지않는불꽃같은도전자이우건입니다",
                        profileImageUrl = null,
                    ),
                ),
                onPointsClick = {},
                onArchiveClick = {},
                onLogoutClick = {},
                onWithdrawClick = {},
                onThemeModeSelected = {},
                onRetryProfileClick = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun MyPageScreenProfileFailedPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            MyPageScreen(
                uiState = MyPageUiState.Data(
                    record = UserRecord(win = 7, lose = 3, draw = 2, currentStreak = 3),
                    userInfo = null,
                ),
                onPointsClick = {},
                onArchiveClick = {},
                onLogoutClick = {},
                onWithdrawClick = {},
                onThemeModeSelected = {},
                onRetryProfileClick = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun MyPageScreenNegativePointsPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            MyPageScreen(
                uiState = MyPageUiState.Data(
                    record = UserRecord(win = 7, lose = 3, draw = 2, currentStreak = 3),
                    userInfo = UserInfo(
                        id = 1,
                        kakaoId = 1,
                        nickname = "이우건",
                        profileImageUrl = null,
                    ),
                    myPoints = -20_000,
                    ledger = Ledger(receivableTotal = 0, payableTotal = 70_000, items = emptyList()),
                ),
                onPointsClick = {},
                onArchiveClick = {},
                onLogoutClick = {},
                onWithdrawClick = {},
                onThemeModeSelected = {},
                onRetryProfileClick = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun MyPageScreenCheckingWithdrawalPreview() {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            MyPageScreen(
                uiState = MyPageUiState.Data(
                    record = UserRecord(win = 7, lose = 3, draw = 2, currentStreak = 3),
                    userInfo = UserInfo(
                        id = 1,
                        kakaoId = 1,
                        nickname = "이우건",
                        profileImageUrl = null,
                    ),
                    myPoints = 100_000,
                    ledger = Ledger(receivableTotal = 32_000, payableTotal = 6_000, items = emptyList()),
                    isCheckingWithdrawal = true,
                ),
                onPointsClick = {},
                onArchiveClick = {},
                onLogoutClick = {},
                onWithdrawClick = {},
                onThemeModeSelected = {},
                onRetryProfileClick = {},
            )
        }
    }
}
