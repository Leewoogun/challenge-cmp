package com.lwg.challenge.feature.challenge.create.contract

import com.lwg.challenge.domain.model.challenge.RejectRule

internal val RejectRule.hint: String
    get() = when (this) {
        RejectRule.CANCEL_ALL -> "모두 수락해야 시작돼요"
        RejectRule.CONTINUE -> "2명 이상 모이면 진행 · 내가 먼저 시작할 수도 있어요"
    }
