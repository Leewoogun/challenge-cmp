package com.lwg.challenge.ui.components

import com.lwg.challenge.domain.model.challenge.Bet
import kotlin.test.Test
import kotlin.test.assertEquals

class BetTextTest {

    @Test
    fun `세 자리마다 쉼표를 찍는다`() {
        assertEquals("0", formatPoint(0))
        assertEquals("999", formatPoint(999))
        assertEquals("1,000", formatPoint(1_000))
        assertEquals("1,000,000", formatPoint(1_000_000))
        assertEquals("123,456,789", formatPoint(123_456_789))
    }

    @Test
    fun `음수는 부호를 앞에 두고 쉼표를 찍는다`() {
        assertEquals("-10,000", formatPoint(-10_000))
    }

    @Test
    fun `텍스트 내기는 문구를 그대로 쓴다`() {
        assertEquals("커피 사기 ☕", Bet.Text("커피 사기 ☕").text)
    }

    @Test
    fun `포인트 내기는 쉼표 금액 뒤에 포인트를 붙인다`() {
        assertEquals("10,000 포인트", Bet.Point(10_000).text)
    }
}
