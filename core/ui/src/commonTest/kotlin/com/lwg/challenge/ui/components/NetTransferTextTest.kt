package com.lwg.challenge.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NetTransferTextTest {

    @Test
    fun `받을 돈이 생긴 판은 플러스 부호와 원을 붙인다`() {
        assertEquals("+10,000원", netTransferText(10_000))
    }

    @Test
    fun `줄 돈이 생긴 판은 진짜 마이너스 기호를 붙인다`() {
        assertEquals("${MINUS_SIGN}10,000원", netTransferText(-10_000))
    }

    @Test
    fun `장부 변화가 0 이면 띠 값을 두지 않는다`() {
        assertNull(netTransferText(0))
    }

    @Test
    fun `텍스트 판이나 종료 전이면 띠 값을 두지 않는다`() {
        assertNull(netTransferText(null))
    }

    /** 서버 값의 크기를 그대로 쓴다 — 1/3 로 나뉜 금액도 앱이 반올림·재계산하지 않는다. */
    @Test
    fun `서버 금액을 계산 없이 그대로 그린다`() {
        assertEquals("+3,334원", netTransferText(3_334))
        assertEquals("${MINUS_SIGN}1,666원", netTransferText(-1_666))
    }
}
