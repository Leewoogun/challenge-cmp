package com.lwg.challenge.remote.datasource

import com.lwg.challenge.domain.model.user.WithdrawalBlocker
import com.lwg.challenge.domain.model.user.WithdrawalCheck
import com.lwg.challenge.remote.api.createUserApi
import com.lwg.challenge.remote.network.di.KtorfitModule
import com.lwg.challenge.remote.network.util.ApiResultConverterFactory
import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import io.ktor.util.appendIfNameAbsent
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** 실제 Ktorfit + MockEngine 으로 경로·쿼리와 envelope code 분기까지 고정한다. */
class WithdrawRemoteDataSourceImplTest {

    private val requests = mutableListOf<HttpRequestData>()

    private fun dataSource(wire: String): WithdrawRemoteDataSourceImpl {
        val client = HttpClient(
            MockEngine { request ->
                requests.add(request)
                respond(
                    content = wire,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            },
        ) {
            install(ContentNegotiation) { json(KtorfitModule().provideJson()) }
            // 운영(KtorfitModule.provideHttpClient)과 같은 기본 Content-Type — 없으면 JSON body 가 직렬화되지 않는다
            install(DefaultRequest) {
                headers.appendIfNameAbsent(HttpHeaders.ContentType, "application/json; charset=utf-8")
            }
        }
        val api = Ktorfit.Builder()
            .httpClient(client)
            .baseUrl("http://localhost:8080/")
            .converterFactories(ApiResultConverterFactory())
            .build()
            .createUserApi()
        return WithdrawRemoteDataSourceImpl(api)
    }

    private val checkWire =
        """{"error":false,"code":200,"message":"","data":{"canWithdraw":false,"blockers":["PAYABLE"],"payables":[{"friend":{"userId":42,"nickname":"민수","profileImageUrl":null},"amount":5000}],"activePointChallenges":[],"receivables":[],"receivableTotal":0}}"""

    private val badRequestWire = """{"error":true,"code":700,"message":"잘못된 요청"}"""

    private val okWire = """{"error":false,"code":200,"message":""}"""

    private val receivableLeftWire = """{"error":true,"code":705,"message":"받을 돈을 포기해야 탈퇴할 수 있어요"}"""

    private val kakaoUnlinkFailedWire = """{"error":true,"code":701,"message":"잠시 후 다시 시도해 주세요"}"""

    private class Callbacks {
        var successCount = 0
        val errors = mutableListOf<String>()
        val conflicts = mutableListOf<String>()
    }

    private suspend fun withdraw(wire: String, forfeitReceivables: Boolean): Callbacks {
        val callbacks = Callbacks()
        dataSource(wire).withdraw(
            forfeitReceivables = forfeitReceivables,
            onSuccess = { callbacks.successCount += 1 },
            onError = { callbacks.errors += it },
            onConflict = { callbacks.conflicts += it },
        )
        return callbacks
    }

    @Test
    fun `탈퇴 전 확인은 GET users me withdrawal-check 로 나가고 도메인으로 1회 흐른다`() = runTest {
        val errors = mutableListOf<String>()

        val emitted = dataSource(checkWire).getWithdrawalCheck(onError = { errors += it }).toList()

        val request = requests.single()
        assertEquals(HttpMethod.Get, request.method)
        assertEquals("/api/v1/users/me/withdrawal-check", request.url.encodedPath)
        val check = emitted.single()
        assertFalse(check.canWithdraw)
        assertEquals(listOf(WithdrawalBlocker.PAYABLE), check.blockers)
        assertEquals(5_000L, check.payables.single().amount)
        assertEquals(emptyList(), errors)
    }

    @Test
    fun `탈퇴 전 확인이 실패하면 onError 1회이고 흐르지 않는다`() = runTest {
        val errors = mutableListOf<String>()

        val emitted = dataSource(badRequestWire).getWithdrawalCheck(onError = { errors += it }).toList()

        assertEquals(emptyList<WithdrawalCheck>(), emitted)
        assertEquals(listOf("잘못된 요청"), errors)
    }

    @Test
    fun `받을 돈 포기 탈퇴는 DELETE users me 에 forfeitReceivables true 를 싣는다`() = runTest {
        val callbacks = withdraw(okWire, forfeitReceivables = true)

        val request = requests.single()
        assertEquals(HttpMethod.Delete, request.method)
        assertEquals("/api/v1/users/me", request.url.encodedPath)
        assertEquals("forfeitReceivables=true", request.url.encodedQuery)
        assertEquals(1, callbacks.successCount)
        assertEquals(emptyList(), callbacks.errors)
    }

    @Test
    fun `포기하지 않는 탈퇴는 forfeitReceivables false 를 싣는다`() = runTest {
        withdraw(okWire, forfeitReceivables = false)

        assertEquals("forfeitReceivables=false", requests.single().url.encodedQuery)
    }

    @Test
    fun `탈퇴가 705 면 onConflict 로만 가고 onError 는 부르지 않는다`() = runTest {
        val callbacks = withdraw(receivableLeftWire, forfeitReceivables = false)

        assertEquals(0, callbacks.successCount)
        assertEquals(listOf("받을 돈을 포기해야 탈퇴할 수 있어요"), callbacks.conflicts)
        assertEquals(emptyList(), callbacks.errors)
    }

    @Test
    fun `카카오 연결 해제 실패 701 은 onError 로만 간다`() = runTest {
        val callbacks = withdraw(kakaoUnlinkFailedWire, forfeitReceivables = false)

        assertEquals(0, callbacks.successCount)
        assertEquals(listOf("잠시 후 다시 시도해 주세요"), callbacks.errors)
        assertEquals(emptyList(), callbacks.conflicts)
    }
}
