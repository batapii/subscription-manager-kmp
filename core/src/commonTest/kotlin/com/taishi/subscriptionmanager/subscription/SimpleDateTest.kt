package com.taishi.subscriptionmanager.subscription

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SimpleDateTest {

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
}
