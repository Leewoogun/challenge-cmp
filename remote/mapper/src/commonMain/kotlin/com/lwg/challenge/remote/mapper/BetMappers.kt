package com.lwg.challenge.remote.mapper

import com.lwg.challenge.domain.model.challenge.Bet
import com.lwg.challenge.remote.model.challenge.BetTypeDto

/** `betType` 과 나머지 두 필드의 조합이 어긋나면 null — 호출부가 항목 제외 또는 에러로 처리한다. */
internal fun betOf(betType: BetTypeDto, betContent: String?, betPoint: Long?): Bet? = when (betType) {
    BetTypeDto.TEXT -> if (betContent != null && betPoint == null) Bet.Text(betContent) else null
    BetTypeDto.POINT -> if (betContent == null && betPoint != null && betPoint >= 1) Bet.Point(betPoint) else null
}

internal fun Bet.toBetTypeDto(): BetTypeDto = when (this) {
    is Bet.Text -> BetTypeDto.TEXT
    is Bet.Point -> BetTypeDto.POINT
}
