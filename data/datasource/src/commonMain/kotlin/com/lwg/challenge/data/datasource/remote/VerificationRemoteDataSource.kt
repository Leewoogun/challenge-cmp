package com.lwg.challenge.data.datasource.remote

import com.lwg.challenge.domain.model.verification.VerificationSubmitOutcome

interface VerificationRemoteDataSource {

    suspend fun submitVerification(challengeId: Long, jpegBytes: ByteArray): VerificationSubmitOutcome
}
