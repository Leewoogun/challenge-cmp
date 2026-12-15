package com.lwg.challenge.remote.datasource.util

import com.lwg.challenge.remote.model.BaseResponse
import com.lwg.challenge.remote.network.util.ApiResult
import com.lwg.challenge.remote.network.util.suspendOnFailureWithErrorHandling
import com.lwg.challenge.utils.Logger

internal const val CODE_STATE_CONFLICT = 705

/** 705 만 [onConflict] 로 뺀다 — 서버 상태가 앞서 본 것과 달라져 화면이 다시 조회해야 하는 실패다. */
internal inline fun <T : BaseResponse> ApiResult<T>.suspendOnFailureWithConflict(
    crossinline onConflict: (String) -> Unit,
    crossinline onError: (String) -> Unit,
): ApiResult<T> {
    if (this is ApiResult.Failure.CustomError && code == CODE_STATE_CONFLICT) {
        Logger.w("StateConflict: message=$message")
        onConflict(message)
        return this
    }
    return suspendOnFailureWithErrorHandling(onError)
}
