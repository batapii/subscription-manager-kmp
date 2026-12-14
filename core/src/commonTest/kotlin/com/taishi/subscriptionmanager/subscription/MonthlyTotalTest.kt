package com.taishi.subscriptionmanager.subscription

import kotlin.test.Test
import kotlin.test.assertEquals

class MonthlyTotalTest {

    private val date = SimpleDate(2026, 12, 25)

    private fun sub(id: Long, amount: Long, cycle: BillingCycle) =
        Subscription(id, "サブスク$id", amount, cycle, date)

    @Test
    fun 空なら0円() {
        assertEquals(0, monthlyTotalYen(emptyList()))
    }

    @Test
    fun 月額はそのまま合計() {
        assertEquals(2470, monthlyTotalYen(listOf(sub(1, 1490, BillingCycle.MONTHLY), sub(2, 980, BillingCycle.MONTHLY))))
    }

    @Test
    fun 年額は12で割る() {
        assertEquals(1000, monthlyTotalYen(listOf(sub(1, 12000, BillingCycle.YEARLY))))
        // 5900 / 12 = 491.66… → 492
        assertEquals(492, monthlyTotalYen(listOf(sub(1, 5900, BillingCycle.YEARLY))))
    }

    @Test
    fun 週額は52倍して12で割る() {
        // 300 * 52 / 12 = 1300
        assertEquals(1300, monthlyTotalYen(listOf(sub(1, 300, BillingCycle.WEEKLY))))
    }

    @Test
    fun 丸めは合計の最後に1回だけ() {
        // 1 件ずつ丸めると 0 + 0 + 0 = 0 円だが、合計 (5+5+5)/12 = 1.25 → 1 円
        val list = listOf(sub(1, 5, BillingCycle.YEARLY), sub(2, 5, BillingCycle.YEARLY), sub(3, 5, BillingCycle.YEARLY))
        assertEquals(1, monthlyTotalYen(list))
        // 1 件ずつ丸めると 1 + 1 = 2 円だが、合計 (7+7)/12 = 1.16… → 1 円
        assertEquals(1, monthlyTotalYen(listOf(sub(1, 7, BillingCycle.YEARLY), sub(2, 7, BillingCycle.YEARLY))))
    }

    @Test
    fun 端数は四捨五入() {
        assertEquals(1, monthlyTotalYen(listOf(sub(1, 6, BillingCycle.YEARLY)))) // 0.5 → 1
        assertEquals(0, monthlyTotalYen(listOf(sub(1, 5, BillingCycle.YEARLY)))) // 0.41… → 0
    }

    @Test
    fun 周期が混在した合計() {
        val list = listOf(
            sub(1, 1000, BillingCycle.MONTHLY), // 1000
            sub(2, 6000, BillingCycle.YEARLY), // 500
            sub(3, 100, BillingCycle.WEEKLY), // 433.33…
        )
        assertEquals(1933, monthlyTotalYen(list))
    }

    @Test
    fun 料金を1件ずつ月額に換算する() {
        assertEquals(1490L, sub(1, 1490, BillingCycle.MONTHLY).monthlyEquivalentYen())
        assertEquals(1000L, sub(1, 12000, BillingCycle.YEARLY).monthlyEquivalentYen())
        assertEquals(492L, sub(1, 5900, BillingCycle.YEARLY).monthlyEquivalentYen())
        assertEquals(1300L, sub(1, 300, BillingCycle.WEEKLY).monthlyEquivalentYen())
        assertEquals(433L, sub(1, 100, BillingCycle.WEEKLY).monthlyEquivalentYen())
    }

    @Test
    fun 一件分の換算もちょうど半分は切り上げる() {
        assertEquals(1L, sub(1, 6, BillingCycle.YEARLY).monthlyEquivalentYen()) // 0.5 → 1
        assertEquals(0L, sub(1, 5, BillingCycle.YEARLY).monthlyEquivalentYen()) // 0.41… → 0
    }

    @Test
    fun 金額の表示形式() {
        assertEquals("0円", formatYen(0))
        assertEquals("980円", formatYen(980))
        assertEquals("1,000円", formatYen(1000))
        assertEquals("10,000,000円", formatYen(10_000_000))
    }
}
