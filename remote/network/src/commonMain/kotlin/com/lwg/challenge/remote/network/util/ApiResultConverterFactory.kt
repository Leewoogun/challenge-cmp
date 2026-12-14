package com.lwg.challenge.remote.network.util

import com.lwg.challenge.remote.model.BaseResponse
import de.jensklingenberg.ktorfit.Ktorfit
import de.jensklingenberg.ktorfit.converter.Converter
import de.jensklingenberg.ktorfit.converter.KtorfitResult
import de.jensklingenberg.ktorfit.converter.TypeData
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import kotlin.coroutines.cancellation.CancellationException

/**
 * Ktorfit Converter Factory for ApiResult.
 *
 * 응답 변환 규칙 (ADR-0002):
 * 1. HTTP 4xx/5xx → [ApiResult.Failure.HttpError]. message 는 고정 사용자 문구다.
 * 2. HTTP 2xx + `body.code != 200` → [ApiResult.Failure.CustomError] (서버 비즈니스 에러).
 * 3. HTTP 2xx + `body.code == 200` → [ApiResult.Success].
 * 4. IOException → [ApiResult.Failure.NetworkError].
 * 5. 기타 예외 → [ApiResult.Failure.UnknownApiError].
 * 6. 코루틴 취소는 실패가 아니므로 변환하지 않고 다시 던진다.
 *
 * `T : BaseResponse` 제약이 ApiResult 시그니처에 걸려있어, 응답 body 는 항상 [BaseResponse] 자손.
 * Repository 는 더 이상 `body.code` 를 직접 검사하지 않는다.
 */
class ApiResultConverterFactory : Converter.Factory {

    override fun suspendResponseConverter(
        typeData: TypeData,
        ktorfit: Ktorfit,
    ): Converter.SuspendResponseConverter<HttpResponse, *>? {
        if (typeData.typeInfo.type != ApiResult::class) {
            return null
        }

        return object : Converter.SuspendResponseConverter<HttpResponse, ApiResult<BaseResponse>> {
            override suspend fun convert(result: KtorfitResult): ApiResult<BaseResponse> {
                return when (result) {
                    is KtorfitResult.Success -> {
                        val response = result.response
                        try {
                            if (response.status.value in 200..299) {
                                val innerTypeData = typeData.typeArgs.first()
                                val body = response.body(innerTypeData.typeInfo) as BaseResponse
                                if (body.code != CODE_SUCCESS) {
                                    ApiResult.Failure.CustomError(
                                        code = body.code,
                                        message = body.message,
                                    )
                                } else {
                                    ApiResult.Success(body)
                                }
                            } else {
                                ApiResult.Failure.HttpError(
                                    code = response.status.value,
                                    // status.description 은 영문("Internal Server Error")이고, 비 2xx 본문 message 는
                                    // 서버가 로그용으로만 채우므로(404·500) 화면에는 고정 문구를 쓴다
                                    message = HTTP_ERROR_MESSAGE,
                                    body = response.bodyAsText(),
                                )
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            ApiResult.Failure.UnknownApiError(e)
                        }
                    }

                    is KtorfitResult.Failure -> {
                        val throwable = result.throwable
                        if (throwable is CancellationException) throw throwable
                        if (throwable is kotlinx.io.IOException) {
                            ApiResult.Failure.NetworkError(
                                message = throwable.message ?: "네트워크 연결 실패",
                            )
                        } else {
                            ApiResult.Failure.UnknownApiError(throwable)
                        }
                    }
                }
            }
        }
    }

    private companion object {
        const val CODE_SUCCESS = 200
        const val HTTP_ERROR_MESSAGE = "잠시 후 다시 시도해 주세요"
    }
}
