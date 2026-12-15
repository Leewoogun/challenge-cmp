package com.lwg.challenge.feature.mypage.mypage.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.lwg.challenge.domain.model.ThemeMode
import com.lwg.challenge.domain.model.UserRecord
import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.user.UserInfo
import com.lwg.challenge.ui.components.formatPointBalance
import kotlin.math.floor

@Stable
sealed interface MyPageUiState {

    @Immutable
    data object Loading : MyPageUiState

    /**
     * @property record `null` 이면 전적 조회 실패다. `UserRecord.Empty` 로 폴백하지 않는다.
     * @property ledger `null` 이면 장부 조회 실패다
     * @property isCheckingWithdrawal 탈퇴 전 확인을 불러오는 중
     */
    @Immutable
    data class Data(
        val record: UserRecord?,
        val userInfo: UserInfo? = null,
        val myPoints: Long? = null,
        val ledger: Ledger? = null,
        val isWithdrawing: Boolean = false,
        val isCheckingWithdrawal: Boolean = false,
        val themeMode: ThemeMode = ThemeMode.DARK,
    ) : MyPageUiState {

        val isDarkThemeSelected: Boolean get() = themeMode == ThemeMode.DARK
        val isLightThemeSelected: Boolean get() = themeMode == ThemeMode.LIGHT

        val isRecordMuted: Boolean get() = record?.isEmpty == true

        // 캐시 우선 조회라 null 은 캐시도 없고 서버 조회도 실패했다는 뜻이다.
        val isProfileLoadFailed: Boolean get() = userInfo == null

        val myPointsText: String get() = myPoints?.let(::formatPointBalance) ?: "—"

        /** 서버 잔액의 부호만 본다. 음수인 동안 새 포인트 판을 걸 수 없다. */
        val isPointsNegative: Boolean get() = (myPoints ?: 0L) < 0L

        val receivableTotal: Long? get() = ledger?.receivableTotal

        val payableTotal: Long? get() = ledger?.payableTotal

        val isWithdrawEnabled: Boolean get() = !isWithdrawing && !isCheckingWithdrawal

        /**
         * 랭킹 패율과 숫자가 갈리지 않게 분모에 무를 넣고 서버 `Math.round` 처럼 `floor(x + 0.5)` 로 반올림한다.
         * `kotlin.math.round` 는 ties-to-even(62.5 → 62)이라 쓰지 않는다.
         */
        val recordSummary: String
            get() {
                // 모르는 값을 0 으로 그리면 사실 주장이 되므로 실패는 캡션으로만 말한다.
                val current = record ?: return "전적을 불러오지 못했어요"

                val total = current.win + current.lose + current.draw
                if (total == 0) return "아직 기록이 없어요"

                val rate = floor(current.win * 100.0 / total + 0.5).toInt()
                return "승률 $rate%"
            }
    }
}
