package com.lwg.challenge.remote.network.util

import com.lwg.challenge.remote.model.BaseResponse
import de.jensklingenberg.ktorfit.Ktorfit
import de.jensklingenberg.ktorfit.converter.KtorfitResult
import de.jensklingenberg.ktorfit.converter.TypeData
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import io.ktor.util.reflect.typeInfo
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class ApiResultConverterFactoryTest {

    private val ktorfit = Ktorfit.Builder()
        .httpClient(HttpClient(MockEngine { error("응답 변환만 검증하므로 요청을 보내지 않는다") }))
        .baseUrl("https://test.local/")
        .build()

    private val converter = ApiResultConverterFactory().suspendResponseConverter(
        typeData = TypeData(
            qualifiedName = "ApiResult",
            typeArgs = listOf(TypeData(qualifiedName = "BaseResponse", typeInfo = typeInfo<BaseResponse>())),
            typeInfo = typeInfo<ApiResult<BaseResponse>>(),
        ),
        ktorfit = ktorfit,
    )!!

    @Test
    fun `요청 취소는 실패로 바꾸지 않고 그대로 전파한다`() = runTest {
        assertFailsWith<CancellationException> {
            converter.convert(KtorfitResult.Failure(CancellationException("화면 이탈")))
        }
    }

    @Test
    fun `IOException 은 NetworkError 로 변환한다`() = runTest {
        val result = converter.convert(KtorfitResult.Failure(IOException("연결 끊김")))

        assertIs<ApiResult.Failure.NetworkError>(result)
    }

    @Test
    fun `그 외 예외는 UnknownApiError 로 변환한다`() = runTest {
        val result = converter.convert(KtorfitResult.Failure(IllegalStateException("예상 못한 오류")))

        assertIs<ApiResult.Failure.UnknownApiError>(result)
    }

    @Test
    fun `HTTP 500 에 본문이 없으면 영문 상태 문구 대신 사용자 문구를 쓴다`() = runTest {
        val result = converter.convert(KtorfitResult.Success(respondWith(HttpStatusCode.InternalServerError, body = "")))

        val error = assertIs<ApiResult.Failure.HttpError>(result)
        assertEquals(500, error.code)
        assertEquals(HTTP_ERROR_MESSAGE, error.message)
    }

    @Test
    fun `HTTP 404 본문의 서버 message 는 화면 문구로 쓰지 않고 본문으로만 보존한다`() = runTest {
        val body = """{"error":true,"code":404,"message":"요청한 경로를 찾을 수 없습니다"}"""

        val result = converter.convert(KtorfitResult.Success(respondWith(HttpStatusCode.NotFound, body)))

        val error = assertIs<ApiResult.Failure.HttpError>(result)
        assertEquals(404, error.code)
        assertEquals(HTTP_ERROR_MESSAGE, error.message)
        assertEquals(body, error.body)
    }

    @Test
    fun `HTTP 200 envelope 의 에러 code 는 서버 message 를 그대로 쓴다`() = runTest {
        val body = """{"error":true,"code":700,"message":"포인트가 부족해요"}"""

        val result = converter.convert(KtorfitResult.Success(respondWith(HttpStatusCode.OK, body)))

        val error = assertIs<ApiResult.Failure.CustomError>(result)
        assertEquals(700, error.code)
        assertEquals("포인트가 부족해요", error.message)
    }

    @Test
    fun `HTTP 200 envelope 의 code 200 은 Success 로 변환한다`() = runTest {
        val body = """{"error":false,"code":200,"message":"OK"}"""

        val result = converter.convert(KtorfitResult.Success(respondWith(HttpStatusCode.OK, body)))

        assertIs<ApiResult.Success<BaseResponse>>(result)
    }

    private suspend fun respondWith(status: HttpStatusCode, body: String): HttpResponse {
        val client = HttpClient(
            MockEngine {
                respond(
                    content = body,
                    status = status,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )
            },
        ) {
            install(ContentNegotiation) { json() }
        }
        return client.get("https://test.local/any")
    }

    private companion object {
        const val HTTP_ERROR_MESSAGE = "잠시 후 다시 시도해 주세요"
    }
}
