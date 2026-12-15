package com.lwg.challenge.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/**
 * 화면 route 정의. feature 모듈 구조를 미러링한다 —
 * 단일 모듈 feature 는 평탄한 data object, 하위 모듈로 나뉜 feature(friends, challenge, mypage, ledger)만
 * 중첩 sealed interface 로 둔다.
 */
sealed interface Route : NavKey {

    @Serializable
    data object Splash : Route

    @Serializable
    data object Login : Route

    @Serializable
    data object Home : Route

    @Serializable
    data object Ranking : Route

    @Serializable
    sealed interface MyPage : Route {

        // 모듈명(mypage)과 맞춰 `MyPage` 로 지으면 바깥 interface 를 가려 상속할 수 없어 Main 으로 둔다.
        @Serializable
        data object Main : MyPage

        /** 계약서 보관함 — 종료된 챌린지 목록. 마이페이지 메뉴에서 push 로 들어가는 하위 화면이다. */
        @Serializable
        data object Archive : MyPage
    }

    @Serializable
    sealed interface Ledger : Route {

        /** 친구별 포인트 장부 목록. */
        @Serializable
        data object List : Ledger

        /** 이 친구와의 장부·정산. 장부 목록 행에서 진입. */
        @Serializable
        data class Friend(val friendId: Long) : Ledger
    }

    /** 알림 목록. home-feed 헤더 Bell 에서 push 로 들어가는 하위 화면이다. */
    @Serializable
    data object Notifications : Route

    @Serializable
    sealed interface Friends : Route {

        @Serializable
        data object List : Friends

        @Serializable
        data object Search : Friends

        /** 이 친구와의 전적. 친구 목록 행 탭 진입. */
        @Serializable
        data class Record(val friendId: Long) : Friends
    }

    @Serializable
    sealed interface Challenge : Route {

        /**
         * 챌린지 생성. 홈 FAB·빈 상태 / 보관함 / 친구 전적 빈 상태 CTA 진입.
         *
         * @property preselectedFriendId 친구 선택 단계에서 미리 골라 둘 친구. 단계를 건너뛰지 않는다.
         */
        @Serializable
        data class Create(val preselectedFriendId: Long? = null) : Challenge

        /** 챌린지 상세(계약서 + 양측 서명). home-feed 카드 탭 시 진입. */
        @Serializable
        data class Detail(val challengeId: Long) : Challenge

        /**
         * 상대방 맹세 화면. 홈 '받은 도전장' 수락 · 친구 전적 · 도전장 알림(푸시·목록) 진입.
         * 수락+서명이 단일 원자 요청이라 이 화면을 통과해야 챌린지가 시작된다.
         */
        @Serializable
        data class Oath(val challengeId: Long) : Challenge

        /**
         * 인증 사진 촬영·제출. 챌린지 상세의 인증 CTA 진입.
         *
         * @property isReplace 이미 인증한 뒤 사진을 교체하러 들어왔는지. 완료 문구만 가른다.
         *   진입 시점에 상세가 이미 아는 값이라 서버에 다시 묻지 않고 인자로 실어 보낸다.
         */
        @Serializable
        data class Verify(val challengeId: Long, val isReplace: Boolean) : Challenge
    }
}

val routeSerializersModule = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(Route.Splash::class)
        subclass(Route.Login::class)
        subclass(Route.Home::class)
        subclass(Route.Ranking::class)
        subclass(Route.MyPage.Main::class)
        subclass(Route.MyPage.Archive::class)
        subclass(Route.Ledger.List::class)
        subclass(Route.Ledger.Friend::class)
        subclass(Route.Notifications::class)
        subclass(Route.Friends.List::class)
        subclass(Route.Friends.Search::class)
        subclass(Route.Friends.Record::class)
        subclass(Route.Challenge.Create::class)
        subclass(Route.Challenge.Detail::class)
        subclass(Route.Challenge.Oath::class)
        subclass(Route.Challenge.Verify::class)
    }
}
