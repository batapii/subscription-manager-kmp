package com.taishi.subscriptionmanager.subscription

import kotlin.test.Test
import kotlin.test.assertEquals

class SubscriptionSortTest {

    private fun subscription(id: Long, date: SimpleDate) =
        Subscription(id, "動画配信", 1200, BillingCycle.MONTHLY, date)

    @Test
    fun 次回支払日の昇順に並ぶ() {
        val first = subscription(3, SimpleDate(2026, 11, 30))
        val second = subscription(2, SimpleDate(2026, 12, 1))
        val third = subscription(1, SimpleDate(2026, 12, 2))

        assertEquals(listOf(first, second, third), listOf(third, first, second).sortedByNextPayment())
    }

    @Test
    fun 年をまたいでも次回支払日の昇順に並ぶ() {
        val december = subscription(2, SimpleDate(2026, 12, 31))
        val january = subscription(1, SimpleDate(2027, 1, 1))

        assertEquals(listOf(december, january), listOf(january, december).sortedByNextPayment())
    }

    @Test
    fun 同じ日付ならidの昇順に並ぶ() {
        val date = SimpleDate(2026, 12, 25)
        val first = subscription(2, date)
        val second = subscription(10, date)

        assertEquals(listOf(first, second), listOf(second, first).sortedByNextPayment())
    }

    @Test
    fun 空の一覧は空のまま() {
        assertEquals(emptyList(), emptyList<Subscription>().sortedByNextPayment())
    }
}
