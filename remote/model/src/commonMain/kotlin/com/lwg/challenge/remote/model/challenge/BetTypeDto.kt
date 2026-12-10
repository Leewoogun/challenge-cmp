package com.lwg.challenge.remote.model.challenge

import kotlinx.serialization.Serializable

/** 내기 종류. 계약상 닫힌 집합이다. */
@Serializable
enum class BetTypeDto {
    TEXT,
    POINT,
}
