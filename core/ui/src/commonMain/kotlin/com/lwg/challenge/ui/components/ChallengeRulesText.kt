package com.lwg.challenge.ui.components

// 규칙 "설명" 문구다. 승패·지급은 서버 값만 읽으니 이 문장으로 판정하지 않는다 — 규칙이 바뀌면 함께 고친다.

internal const val RULES_ENTRY_TEXT = "이기고 지는 규칙 보기"

internal const val RULES_TITLE_TEXT_BET = "이기고 지는 규칙"
internal const val RULES_TITLE_POINT_BET = "이 챌린지의 규칙"
internal const val RULES_SUBTITLE_OUTCOME = "마감까지 미션을 인증했는지로 정해져요."
internal const val RULES_SUBTITLE_POINT = "포인트 내기는 이기거나 비긴 사람이 판돈을 나눠 가져요."

internal const val RULES_TAB_OUTCOME = "이기고 지는 규칙"
internal const val RULES_TAB_POINT = "포인트 분배 규칙"
internal const val RULES_NEXT_BUTTON = "다음 · 포인트 분배 규칙"

internal const val RULES_WHO_WINS_TITLE = "누가 이기나요"
internal const val RULES_WIN_VERIFIED = "인증한 사람은 이겨요."
internal const val RULES_LOSE_UNVERIFIED = "인증하지 못한 사람은 져요."
internal const val RULES_DRAW_ALL_VERIFIED = "모두 인증하면 무승부예요."
internal const val RULES_ALL_LOSE = "아무도 인증하지 못하면 모두 져요."

internal val RULES_ONE_ON_ONE_EXAMPLES = listOf(
    "나 인증 · 상대 못 함" to "내가 이겨요",
    "둘 다 인증" to "무승부예요",
)
internal val RULES_GROUP_EXAMPLES = listOf(
    "5명 중 3명 인증" to "3명이 이기고 2명이 져요",
)
internal const val RULES_GROUP_EXAMPLE_NOTE =
    "꼴찌 한 명만 지는 게 아니에요. 인증한 사람은 모두 이기고, 못 한 사람은 모두 져요."

internal const val RULES_AI_TITLE = "인증 사진은 AI가 확인해요"
internal const val RULES_AI_CHECK = "마감 뒤 AI가 인증 사진이 미션과 맞는지 확인해요."
internal const val RULES_AI_REJECT = "미션과 맞지 않는 사진은 인증으로 인정되지 않아요."
internal const val RULES_AI_REASON = "인정되지 않으면 챌린지 상세에서 이유를 볼 수 있어요."

internal const val RULES_FORFEIT_TITLE = "기권하면"
internal const val RULES_FORFEIT = "기권한 사람은 바로 져요. 1:1이면 상대가 바로 이겨요."

internal const val RULES_TEXT_BET_TITLE = "내기는"
internal const val RULES_TEXT_BET = "진 사람이 이긴 사람에게 내기를 해요."
internal val RULES_TEXT_BET_EXAMPLES = listOf(
    "무승부 · 모두 짐" to "주고받지 않아요",
)

internal const val RULES_POT_TITLE = "판돈은"
internal const val RULES_POT = "모두 같은 포인트를 걸고, 서명하면 바로 빠져요. 모인 포인트가 판돈이에요."

internal const val RULES_PAYOUT_TITLE = "누가 받나요"
internal const val RULES_PAYOUT_SPLIT = "이기거나 비긴 사람이 판돈을 똑같이 나눠 가져요."
internal const val RULES_PAYOUT_VANISH = "받을 사람이 없으면(모두 졌으면) 판돈은 사라져요."
internal const val RULES_PAYOUT_FORFEIT = "기권하면 건 포인트를 돌려받지 못해요."

internal const val RULES_POINT_EXAMPLE_TITLE = "예시 · 1인당 10,000 포인트"
internal val RULES_POINT_ONE_ON_ONE_EXAMPLES = listOf(
    "내가 이김" to "판돈 20,000을 내가 받아요",
    "무승부" to "각자 10,000씩 돌려받아요",
    "상대가 기권" to "판돈 20,000을 내가 받아요",
    "둘 다 못 함" to "판돈 20,000이 사라져요",
)
internal val RULES_POINT_GROUP_EXAMPLES = listOf(
    "4명 · 3명 이기고 1명 짐" to "판돈 40,000 → 3명이 13,333씩",
    "1명 기권 · 남은 3명 모두 인증(무승부)" to "판돈 40,000 → 3명이 나눠요",
    "4명 모두 못 함" to "판돈 40,000이 사라져요",
)
internal const val RULES_FOOTNOTE = "실제 결과와 받는 포인트는 마감 뒤 판정에서 정해져요."
