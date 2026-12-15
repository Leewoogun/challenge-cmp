package com.lwg.challenge.remote.datasource

import com.lwg.challenge.domain.model.ledger.FriendLedgerPage
import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.ledger.LedgerEntryType
import com.lwg.challenge.domain.model.ledger.SettlementConfirmed
import com.lwg.challenge.domain.model.ledger.SettlementSent
import com.lwg.challenge.remote.api.createLedgerApi
import com.lwg.challenge.remote.network.di.KtorfitModule
import com.lwg.challenge.remote.network.util.ApiResultConverterFactory
import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.engine.mock.toByteArray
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
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** 실제 Ktorfit + MockEngine 으로 경로·쿼리와 envelope 처리까지 고정한다. */
class LedgerRemoteDataSourceImplTest {

    private val requests = mutableListOf<HttpRequestData>()

    private fun dataSource(wire: String): LedgerRemoteDataSourceImpl {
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
            .createLedgerApi()
        return LedgerRemoteDataSourceImpl(api)
    }

    private val ledgerWire =
        """{"error":false,"code":200,"message":"","data":{"receivableTotal":30000,"payableTotal":5000,"items":[{"friend":{"userId":42,"nickname":"민수","profileImageUrl":null},"balance":-5000,"sentAmount":5000,"sentAt":"2026-12-14 15:20:00"},{"friend":{"userId":43,"nickname":"지연","profileImageUrl":null},"balance":30000,"sentAmount":null,"sentAt":null,"confirmAmount":30000,"remainingAfterConfirm":0}]}}"""

    private val friendLedgerWire =
        """{"error":false,"code":200,"message":"","data":{"friend":{"userId":43,"nickname":"지연","profileImageUrl":null},"balance":30000,"sentAmount":null,"sentAt":null,"entries":[{"ledgerEntryId":901,"type":"SETTLE","amount":-20000,"createdAt":"2026-12-14 15:30:00","challenge":null}],"nextLedgerEntryId":860,"isPageEnd":false}}"""

    private val notFoundWire =
        """{"error":true,"code":700,"message":"상대를 찾을 수 없어요"}"""

    @Test
    fun `getLedger 는 GET api v1 ledger 로 쿼리 없이 나가고 도메인으로 1회 흐른다`() = runTest {
        val errors = mutableListOf<String>()

        val emitted = dataSource(ledgerWire).getLedger(onError = { errors += it }).toList()

        val request = requests.single()
        assertEquals(HttpMethod.Get, request.method)
        assertEquals("/api/v1/ledger", request.url.encodedPath)
        assertEquals("", request.url.encodedQuery)
        val ledger = emitted.single()
        assertEquals(30_000L, ledger.receivableTotal)
        assertEquals(5_000L, ledger.payableTotal)
        assertEquals(listOf(42L, 43L), ledger.items.map { it.friend.userId })
        assertEquals(listOf(null, 30_000L), ledger.items.map { it.confirmAmount })
        assertEquals(emptyList(), errors)
    }

    @Test
    fun `첫 쪽은 nextLedgerEntryId 없이 size 만 싣는다`() = runTest {
        val emitted = dataSource(friendLedgerWire)
            .getFriendLedger(friendId = 43L, nextLedgerEntryId = null, size = 20, onError = {})
            .toList()

        val url = requests.single().url
        assertEquals("/api/v1/friends/43/ledger", url.encodedPath)
        assertEquals("size=20", url.encodedQuery)
        val page = emitted.single()
        assertEquals(860L, page.nextLedgerEntryId)
        assertEquals(LedgerEntryType.SETTLE, page.entries.single().type)
    }

    @Test
    fun `다음 쪽은 받은 nextLedgerEntryId 를 그대로 싣는다`() = runTest {
        dataSource(friendLedgerWire)
            .getFriendLedger(friendId = 43L, nextLedgerEntryId = 860L, size = 20, onError = {})
            .toList()

        val url = requests.single().url
        assertEquals("/api/v1/friends/43/ledger", url.encodedPath)
        assertEquals("860", url.parameters["nextLedgerEntryId"])
        assertEquals("20", url.parameters["size"])
    }

    @Test
    fun `code 700 이면 서버 message 로 onError 1회이고 흐르지 않는다`() = runTest {
        val errors = mutableListOf<String>()

        val emitted = dataSource(notFoundWire)
            .getFriendLedger(friendId = 1L, nextLedgerEntryId = null, size = 20, onError = { errors += it })
            .toList()

        assertEquals(emptyList<FriendLedgerPage>(), emitted)
        assertEquals(listOf("상대를 찾을 수 없어요"), errors)
    }

    @Test
    fun `장부 목록이 code 700 이면 onError 1회이고 흐르지 않는다`() = runTest {
        val errors = mutableListOf<String>()

        val emitted = dataSource(notFoundWire).getLedger(onError = { errors += it }).toList()

        assertEquals(emptyList<Ledger>(), emitted)
        assertEquals(listOf("상대를 찾을 수 없어요"), errors)
    }

    private val sentWire =
        """{"error":false,"code":200,"message":"","data":{"balance":-5000,"sentAmount":5000,"sentAt":"2026-12-14 15:20:00"}}"""

    private val confirmWire =
        """{"error":false,"code":200,"message":"","data":{"settledAmount":20000,"balance":10000,"sentAmount":null,"sentAt":null,"confirmAmount":10000}}"""

    private val nothingToSendWire =
        """{"error":true,"code":700,"message":"보낼 돈이 없어요"}"""

    private val nothingToReceiveWire =
        """{"error":true,"code":700,"message":"받을 돈이 없어요"}"""

    private val amountChangedWire =
        """{"error":true,"code":705,"message":"금액이 바뀌었어요. 다시 확인해 주세요"}"""

    @Test
    fun `보냈어요는 POST settlement sent 로 본문 없이 나가고 도메인으로 1회 흐른다`() = runTest {
        val errors = mutableListOf<String>()

        val emitted = dataSource(sentWire).sendSettlement(friendId = 42L, onError = { errors += it }).toList()

        val request = requests.single()
        assertEquals(HttpMethod.Post, request.method)
        assertEquals("/api/v1/friends/42/settlement/sent", request.url.encodedPath)
        assertEquals("", request.body.toByteArray().decodeToString())
        assertEquals(
            listOf(SettlementSent(balance = -5_000L, sentAmount = 5_000L, sentAt = LocalDateTime(2026, 12, 14, 15, 20, 0))),
            emitted,
        )
        assertEquals(emptyList(), errors)
    }

    @Test
    fun `보낼 돈이 없는 700 이면 서버 message 로 onError 1회이고 흐르지 않는다`() = runTest {
        val errors = mutableListOf<String>()

        val emitted = dataSource(nothingToSendWire).sendSettlement(friendId = 42L, onError = { errors += it }).toList()

        assertEquals(emptyList<SettlementSent>(), emitted)
        assertEquals(listOf("보낼 돈이 없어요"), errors)
    }

    @Test
    fun `받았어요는 POST settlement confirm 에 expectedAmount 를 싣고 확정 뒤 상태로 흐른다`() = runTest {
        val emitted = dataSource(confirmWire)
            .confirmSettlement(friendId = 43L, expectedAmount = 20_000L, onError = {}, onConflict = {})
            .toList()

        val request = requests.single()
        assertEquals(HttpMethod.Post, request.method)
        assertEquals("/api/v1/friends/43/settlement/confirm", request.url.encodedPath)
        assertEquals(
            JsonObject(mapOf("expectedAmount" to JsonPrimitive(20_000L))),
            Json.parseToJsonElement(request.body.toByteArray().decodeToString()),
        )
        val confirmed = emitted.single()
        assertEquals(20_000L, confirmed.settledAmount)
        assertEquals(10_000L, confirmed.balance)
        assertNull(confirmed.sentAmount)
        assertEquals(10_000L, confirmed.confirmAmount)
    }

    @Test
    fun `받았어요가 705 면 onConflict 로만 가고 onError 는 부르지 않는다`() = runTest {
        val errors = mutableListOf<String>()
        val conflicts = mutableListOf<String>()

        val emitted = dataSource(amountChangedWire)
            .confirmSettlement(friendId = 43L, expectedAmount = 20_000L, onError = { errors += it }, onConflict = { conflicts += it })
            .toList()

        assertEquals(emptyList<SettlementConfirmed>(), emitted)
        assertEquals(listOf("금액이 바뀌었어요. 다시 확인해 주세요"), conflicts)
        assertEquals(emptyList(), errors)
    }

    @Test
    fun `받았어요가 700 이면 onError 로만 가고 onConflict 는 부르지 않는다`() = runTest {
        val errors = mutableListOf<String>()
        val conflicts = mutableListOf<String>()

        val emitted = dataSource(nothingToReceiveWire)
            .confirmSettlement(friendId = 43L, expectedAmount = 20_000L, onError = { errors += it }, onConflict = { conflicts += it })
            .toList()

        assertEquals(emptyList<SettlementConfirmed>(), emitted)
        assertEquals(listOf("받을 돈이 없어요"), errors)
        assertEquals(emptyList(), conflicts)
    }
}
