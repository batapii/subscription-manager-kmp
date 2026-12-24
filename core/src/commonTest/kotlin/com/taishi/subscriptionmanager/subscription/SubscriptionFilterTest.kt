package com.taishi.subscriptionmanager.subscription

import kotlin.test.Test
import kotlin.test.assertEquals

class SubscriptionFilterTest {
    private val date = SimpleDate(2026, 12, 25)
    private val video = Subscription(3, "Video Plus", 500, BillingCycle.MONTHLY, date, "Visa")
    private val music = Subscription(1, "Music Plus", 6000, BillingCycle.YEARLY, date, "口座振替")
    private val news = Subscription(2, "新聞", 100, BillingCycle.WEEKLY, date, "Visa")
    private val items = listOf(video, music, news)

    @Test
    fun 空条件なら全件を元の順序で返す() {
        assertEquals(items, items.filterSubscriptions("", null))
        assertEquals(items, items.filterSubscriptions("  ", null))
    }

    @Test
    fun 名前の一部で検索できる() {
        assertEquals(listOf(video, music), items.filterSubscriptions("Plus", null))
    }

    @Test
    fun 支払い方法の一部で検索できる() {
        assertEquals(listOf(music), items.filterSubscriptions("振替", null))
    }

    @Test
    fun 名前と支払い方法の大文字小文字を区別せず順序を保つ() {
        assertEquals(listOf(video, news), items.filterSubscriptions("VI", null))
        assertEquals(listOf(music), items.filterSubscriptions("MUSIC", null))
    }

    @Test
    fun 検索語の前後の空白を除く() {
        assertEquals(listOf(video), items.filterSubscriptions("  Video  ", null))
    }

    @Test
    fun 周期だけで絞り込める() {
        assertEquals(listOf(news), items.filterSubscriptions("", BillingCycle.WEEKLY))
    }

    @Test
    fun 検索語と周期の両方に一致するものを返す() {
        assertEquals(listOf(music), items.filterSubscriptions("plus", BillingCycle.YEARLY))
        assertEquals(listOf(video), items.filterSubscriptions("visa", BillingCycle.MONTHLY))
    }

    @Test
    fun 一致しなければ空になる() {
        assertEquals(emptyList(), items.filterSubscriptions("雑誌", null))
        assertEquals(emptyList(), items.filterSubscriptions("新聞", BillingCycle.MONTHLY))
    }
}
