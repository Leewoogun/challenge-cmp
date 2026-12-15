package com.lwg.challenge.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class WonTextTest {

    @Test
    fun `원 금액은 쉼표를 찍고 원을 붙인다`() {
        assertEquals("30,000원", formatWon(30_000))
        assertEquals("999원", formatWon(999))
        assertEquals("1,234,567원", formatWon(1_234_567))
    }

    @Test
    fun `부호 없는 원 금액은 음수도 크기만 쓴다`() {
        assertEquals("5,000원", formatWon(-5_000))
    }

    @Test
    fun `0원은 부호 없이 쓴다`() {
        assertEquals("0원", formatWon(0))
        assertEquals("0원", formatSignedWon(0))
    }

    @Test
    fun `받을 돈은 플러스 부호를 붙인다`() {
        assertEquals("+30,000원", formatSignedWon(30_000))
    }

    @Test
    fun `음수 포인트 잔액은 U+2212 로 쓰고 0 이상은 부호가 없다`() {
        assertEquals("\u221220,000", formatPointBalance(-20_000))
        assertEquals("0", formatPointBalance(0))
        assertEquals("100,000", formatPointBalance(100_000))
    }

    @Test
    fun `줄 돈은 하이픈이 아니라 U+2212 마이너스 기호를 붙인다`() {
        val text = formatSignedWon(-5_000)

        assertEquals("−5,000원", text)
        assertFalse(text.contains('-'))
    }
}
