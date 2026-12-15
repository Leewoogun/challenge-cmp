package com.lwg.challenge.remote.model.verification

import com.lwg.challenge.remote.model.serializer.WireLocalDateTimeSerializer
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

/** 상세 참가자 1명의 인증 현황 (`participants[].verification`). */
@Serializable
data class VerificationResultDto(
    /** `PENDING` / `VERIFIED` / `FAILED`. */
    val status: String = "",
    val photoUrl: String? = null,
    @Serializable(with = WireLocalDateTimeSerializer::class)
    val verifiedAt: LocalDateTime? = null,
    val photoDeleted: Boolean = false,
    val aiReason: String? = null,
)
