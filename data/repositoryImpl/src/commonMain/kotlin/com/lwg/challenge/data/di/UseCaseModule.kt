package com.lwg.challenge.data.di

import com.lwg.challenge.domain.repository.ActiveChallengeRepository
import com.lwg.challenge.domain.repository.ChallengeRepository
import com.lwg.challenge.domain.repository.FriendsRepository
import com.lwg.challenge.domain.repository.LedgerRepository
import com.lwg.challenge.domain.repository.LoginRepository
import com.lwg.challenge.domain.repository.NotificationRepository
import com.lwg.challenge.domain.repository.RecordRepository
import com.lwg.challenge.domain.repository.ThemeRepository
import com.lwg.challenge.domain.repository.UserInfoRepository
import com.lwg.challenge.domain.repository.WithdrawRepository
import com.lwg.challenge.domain.usecase.CheckBetEligibilityUseCase
import com.lwg.challenge.domain.usecase.ConfirmSettlementUseCase
import com.lwg.challenge.domain.usecase.CreateChallengeUseCase
import com.lwg.challenge.domain.usecase.GetChallengeArchiveUseCase
import com.lwg.challenge.domain.usecase.GetChallengeDetailDataUseCase
import com.lwg.challenge.domain.usecase.GetFriendChallengesUseCase
import com.lwg.challenge.domain.usecase.GetFriendLedgerUseCase
import com.lwg.challenge.domain.usecase.GetFriendsDataUseCase
import com.lwg.challenge.domain.usecase.GetHomeDataUseCase
import com.lwg.challenge.domain.usecase.GetLedgerUseCase
import com.lwg.challenge.domain.usecase.GetMyPageDataUseCase
import com.lwg.challenge.domain.usecase.GetNotificationsUseCase
import com.lwg.challenge.domain.usecase.GetStoredTokensUseCase
import com.lwg.challenge.domain.usecase.GetWithdrawalCheckUseCase
import com.lwg.challenge.domain.usecase.LoginWithKakaoUseCase
import com.lwg.challenge.domain.usecase.LoginWithTestAccountUseCase
import com.lwg.challenge.domain.usecase.LogoutUseCase
import com.lwg.challenge.domain.usecase.ObserveThemeModeUseCase
import com.lwg.challenge.domain.usecase.SendSettlementUseCase
import com.lwg.challenge.domain.usecase.UpdateThemeModeUseCase
import com.lwg.challenge.domain.usecase.WithdrawUseCase
import org.koin.core.annotation.Factory
import org.koin.core.annotation.Module

/**
 * Domain UseCase 를 Koin 에 등록.
 *
 * UseCase 는 pure Kotlin (`:domain:usecase`) 이므로 Koin annotation 을 붙일 수 없어,
 * data 레이어에서 팩토리로 등록한다.
 */
@Module
class UseCaseModule {

    @Factory
    fun provideLoginWithKakaoUseCase(
        loginRepository: LoginRepository,
    ): LoginWithKakaoUseCase = LoginWithKakaoUseCase(loginRepository)

    @Factory
    fun provideLoginWithTestAccountUseCase(
        logoutUseCase: LogoutUseCase,
        loginRepository: LoginRepository,
    ): LoginWithTestAccountUseCase = LoginWithTestAccountUseCase(logoutUseCase, loginRepository)

    @Factory
    fun provideGetStoredTokensUseCase(
        loginRepository: LoginRepository,
    ): GetStoredTokensUseCase = GetStoredTokensUseCase(loginRepository)

    @Factory
    fun provideGetHomeDataUseCase(
        recordRepository: RecordRepository,
        activeChallengeRepository: ActiveChallengeRepository,
        userInfoRepository: UserInfoRepository,
        challengeRepository: ChallengeRepository,
        notificationRepository: NotificationRepository,
    ): GetHomeDataUseCase = GetHomeDataUseCase(
        recordRepository,
        activeChallengeRepository,
        userInfoRepository,
        challengeRepository,
        notificationRepository,
    )

    @Factory
    fun provideGetMyPageDataUseCase(
        recordRepository: RecordRepository,
        userInfoRepository: UserInfoRepository,
        ledgerRepository: LedgerRepository,
    ): GetMyPageDataUseCase = GetMyPageDataUseCase(
        recordRepository,
        userInfoRepository,
        ledgerRepository,
    )

    @Factory
    fun provideGetFriendsDataUseCase(
        friendsRepository: FriendsRepository,
    ): GetFriendsDataUseCase = GetFriendsDataUseCase(friendsRepository)

    @Factory
    fun provideGetFriendChallengesUseCase(
        friendsRepository: FriendsRepository,
    ): GetFriendChallengesUseCase = GetFriendChallengesUseCase(friendsRepository)

    @Factory
    fun provideGetChallengeArchiveUseCase(
        challengeRepository: ChallengeRepository,
    ): GetChallengeArchiveUseCase = GetChallengeArchiveUseCase(challengeRepository)

    @Factory
    fun provideGetChallengeDetailDataUseCase(
        challengeRepository: ChallengeRepository,
    ): GetChallengeDetailDataUseCase = GetChallengeDetailDataUseCase(challengeRepository)

    @Factory
    fun provideGetNotificationsUseCase(
        notificationRepository: NotificationRepository,
    ): GetNotificationsUseCase = GetNotificationsUseCase(notificationRepository)

    @Factory
    fun provideGetLedgerUseCase(
        ledgerRepository: LedgerRepository,
    ): GetLedgerUseCase = GetLedgerUseCase(ledgerRepository)

    @Factory
    fun provideGetFriendLedgerUseCase(
        ledgerRepository: LedgerRepository,
    ): GetFriendLedgerUseCase = GetFriendLedgerUseCase(ledgerRepository)

    @Factory
    fun provideSendSettlementUseCase(
        ledgerRepository: LedgerRepository,
    ): SendSettlementUseCase = SendSettlementUseCase(ledgerRepository)

    @Factory
    fun provideConfirmSettlementUseCase(
        ledgerRepository: LedgerRepository,
    ): ConfirmSettlementUseCase = ConfirmSettlementUseCase(ledgerRepository)

    @Factory
    fun provideCreateChallengeUseCase(
        challengeRepository: ChallengeRepository,
    ): CreateChallengeUseCase = CreateChallengeUseCase(challengeRepository)

    @Factory
    fun provideCheckBetEligibilityUseCase(
        challengeRepository: ChallengeRepository,
    ): CheckBetEligibilityUseCase = CheckBetEligibilityUseCase(challengeRepository)

    @Factory
    fun provideLogoutUseCase(
        loginRepository: LoginRepository,
        userInfoRepository: UserInfoRepository,
    ): LogoutUseCase = LogoutUseCase(loginRepository, userInfoRepository)

    @Factory
    fun provideWithdrawUseCase(
        withdrawRepository: WithdrawRepository,
        logoutUseCase: LogoutUseCase,
    ): WithdrawUseCase = WithdrawUseCase(withdrawRepository, logoutUseCase)

    @Factory
    fun provideGetWithdrawalCheckUseCase(
        withdrawRepository: WithdrawRepository,
    ): GetWithdrawalCheckUseCase = GetWithdrawalCheckUseCase(withdrawRepository)

    @Factory
    fun provideObserveThemeModeUseCase(
        themeRepository: ThemeRepository,
    ): ObserveThemeModeUseCase = ObserveThemeModeUseCase(themeRepository)

    @Factory
    fun provideUpdateThemeModeUseCase(
        themeRepository: ThemeRepository,
    ): UpdateThemeModeUseCase = UpdateThemeModeUseCase(themeRepository)
}
