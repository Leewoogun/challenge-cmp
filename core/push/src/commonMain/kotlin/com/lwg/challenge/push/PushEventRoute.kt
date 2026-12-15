package com.lwg.challenge.push

import com.lwg.challenge.navigation.Route

/**
 * 이벤트 → 목적지. `else ->` 를 쓰면 새 타입에서 목적지 지정을 강제하지 못한다.
 *
 * 푸시 수신과 알림 목록이 이 한 벌을 공유한다 — 같은 알림을 어디서 탭하든 같은 화면에 닿아야 한다.
 * 탭 루트로 보내는 알림이 없어야 작성 중이던 백스택을 비우지 않는다.
 */
fun PushEvent.toRoute(): Route = when (this) {
    // 이미 응답했거나 만료된 도전장이면 맹세 화면이 상세로 교체한다.
    is PushEvent.ChallengeRequest -> Route.Challenge.Oath(challengeId)
    is PushEvent.ChallengeAccepted -> Route.Challenge.Detail(challengeId)
    is PushEvent.ChallengeRejected -> Route.Challenge.Detail(challengeId)
    // 상대 인증 사진은 상세에서만 보인다. 홈 카드는 상태 뱃지뿐.
    is PushEvent.OpponentVerified -> Route.Challenge.Detail(challengeId)
    // 트레이 탭은 상세로 보내지만 알림 목록에서는 이동하지 않는다 — 목록 게이트는 NotificationState 의 isTappableInList.
    is PushEvent.ChallengeForfeited -> Route.Challenge.Detail(challengeId)
    // 지금 시작으로 빠진 사람도 상세를 열 수 있다.
    is PushEvent.ChallengeStarted -> Route.Challenge.Detail(challengeId)
    is PushEvent.SettlementSent -> Route.Ledger.Friend(friendId)
    is PushEvent.SettlementConfirmed -> Route.Ledger.Friend(friendId)
}
