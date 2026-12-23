package com.taishi.subscriptionmanager.subscription

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SimpleDateTest {

    @Test
    fun UTCの午前0時と日付を相互変換できる() {
        val cases = listOf(
            SimpleDate(1, 1, 1) to -62_135_596_800_000L,
            SimpleDate(1900, 3, 1) to -2_203_891_200_000L,
            SimpleDate(1969, 12, 31) to -86_400_000L,
            SimpleDate(1970, 1, 1) to 0L,
            SimpleDate(1970, 1, 2) to 86_400_000L,
            SimpleDate(2000, 2, 29) to 951_782_400_000L,
            SimpleDate(2024, 2, 29) to 1_709_164_800_000L,
            SimpleDate(9999, 12, 31) to 253_402_214_400_000L,
        )
        for ((date, millis) in cases) {
            assertEquals(millis, date.toEpochMillisUtc())
            assertEquals(date, SimpleDate.fromEpochMillisUtc(millis))
        }
    }

    @Test
    fun 時刻部分はUTCの日付に切り下げる() {
        assertEquals(SimpleDate(1969, 12, 30), SimpleDate.fromEpochMillisUtc(-86_400_001L))
        assertEquals(SimpleDate(1969, 12, 31), SimpleDate.fromEpochMillisUtc(-1L))
        assertEquals(SimpleDate(1970, 1, 1), SimpleDate.fromEpochMillisUtc(86_399_999L))
        assertEquals(SimpleDate(9999, 12, 31), SimpleDate.fromEpochMillisUtc(253_402_300_799_999L))
    }

    @Test
    fun 範囲外のミリ秒は日付に変換できない() {
        for (millis in listOf(Long.MIN_VALUE, -62_135_596_800_001L, 253_402_300_800_000L, Long.MAX_VALUE)) {
            assertFailsWith<IllegalArgumentException> { SimpleDate.fromEpochMillisUtc(millis) }
        }
    }

    @Test
    fun 正しい日付を解析できる() {
        assertEquals(SimpleDate(2026, 12, 13), SimpleDate.parse("2026-12-13"))
        assertEquals(SimpleDate(2026, 1, 1), SimpleDate.parse("2026-01-01"))
        assertEquals(SimpleDate(2026, 12, 31), SimpleDate.parse("2026-12-31"))
    }

    @Test
    fun 書式が違うと解析できない() {
        listOf("", "2026/12/13", "2026-1-1", "26-12-13", "2026-12-13 ", "20261213", "2026-12-1a", "２０２６-１２-１３")
            .forEach { assertNull(SimpleDate.parse(it), "「$it」は解析できないはず") }
    }

    @Test
    fun 存在しない日付は解析できない() {
        listOf("2026-00-10", "2026-13-01", "2026-04-31", "2026-01-32", "2026-01-00", "0000-01-01")
            .forEach { assertNull(SimpleDate.parse(it), "「$it」は存在しない日付のはず") }
    }

    @Test
    fun うるう年の2月29日() {
        assertEquals(SimpleDate(2024, 2, 29), SimpleDate.parse("2024-02-29"))
        assertEquals(SimpleDate(2000, 2, 29), SimpleDate.parse("2000-02-29")) // 400 で割り切れる
        assertNull(SimpleDate.parse("2026-02-29"))
        assertNull(SimpleDate.parse("1900-02-29")) // 100 で割り切れて 400 で割り切れない
        assertNull(SimpleDate.parse("2024-02-30"))
    }

    @Test
    fun うるう年判定() {
        assertTrue(SimpleDate.isLeapYear(2024))
        assertTrue(SimpleDate.isLeapYear(2000))
        assertFalse(SimpleDate.isLeapYear(1900))
        assertFalse(SimpleDate.isLeapYear(2026))
    }

    @Test
    fun 文字列化はゼロ埋めのyyyyMMdd() {
        assertEquals("2026-03-05", SimpleDate(2026, 3, 5).toString())
        assertEquals("0999-01-01", SimpleDate(999, 1, 1).toString())
    }

    @Test
    fun 不正な値では生成できない() {
        assertFailsWith<IllegalArgumentException> { SimpleDate(2026, 2, 29) }
    }

    @Test
    fun 日付の大小比較() {
        assertTrue(SimpleDate(2026, 1, 31) < SimpleDate(2026, 2, 1))
        assertTrue(SimpleDate(2025, 12, 31) < SimpleDate(2026, 1, 1))
    }

    @Test
    fun うるう日や年をまたいで日数を加減できる() {
        assertEquals(SimpleDate(2024, 2, 29), SimpleDate(2024, 3, 1).plusDays(-1))
        assertEquals(SimpleDate(1900, 3, 1), SimpleDate(1900, 2, 28).plusDays(1))
        assertEquals(SimpleDate(2000, 1, 1), SimpleDate(1999, 12, 31).plusDays(1))
    }

    @Test
    fun 月末に丸めた後も基準日を指定できる() {
        val feb = SimpleDate(2023, 1, 31).plusMonths(1)
        assertEquals(SimpleDate(2023, 2, 28), feb)
        assertEquals(SimpleDate(2023, 3, 31), feb.plusMonths(1, anchorDay = 31))
        val leap = SimpleDate(2024, 1, 31).plusMonths(1)
        assertEquals(SimpleDate(2024, 2, 29), leap)
        assertEquals(SimpleDate(2025, 2, 28), leap.plusYears(1))
        assertEquals(leap, feb.plusYears(1, anchorDay = 29))
    }

    @Test
    fun 基準日が1から31の範囲外なら例外になる() {
        val date = SimpleDate(2026, 1, 1)
        for (anchorDay in listOf(0, 32)) {
            assertFailsWith<IllegalArgumentException> { date.plusMonths(1, anchorDay) }
            assertFailsWith<IllegalArgumentException> { date.plusYears(1, anchorDay) }
        }
    }

    @Test
    fun 範囲外の日付には進めない() {
        val last = SimpleDate(9999, 12, 31)
        assertFailsWith<IllegalArgumentException> { last.plusDays(1) }
        assertFailsWith<IllegalArgumentException> { last.plusMonths(1) }
        assertFailsWith<IllegalArgumentException> { last.plusYears(1) }
        assertFailsWith<IllegalArgumentException> { SimpleDate(1, 1, 1).plusDays(-1) }
    }
}
