package com.taishi.subscriptionmanager.subscription

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class NextPaymentTest {

    private fun subscription(cycle: BillingCycle, start: SimpleDate) =
        Subscription(1L, "テスト", 1000L, cycle, start)

    @Test
    fun 月額は短い月を過ぎても元の日を基準にする() {
        val start = SimpleDate(2023, 1, 31)
        val sub = subscription(BillingCycle.MONTHLY, start)
        assertEquals(SimpleDate(2023, 2, 28), start.plusCycles(sub.cycle, 1))
        assertEquals(SimpleDate(2023, 3, 31), start.plusCycles(sub.cycle, 2))
        assertEquals(SimpleDate(2023, 4, 30), start.plusCycles(sub.cycle, 3))
        assertEquals(SimpleDate(2024, 2, 29), sub.nextPaymentOnOrAfter(SimpleDate(2024, 2, 29)))
        assertEquals(SimpleDate(2024, 3, 31), sub.nextPaymentOnOrAfter(SimpleDate(2024, 3, 1)))
    }

    @Test
    fun 月額で今月の支払日が今日より前なら翌月の支払日を返す() {
        val sub = subscription(BillingCycle.MONTHLY, SimpleDate(2026, 1, 30))
        assertEquals(SimpleDate(2026, 4, 30), sub.nextPaymentOnOrAfter(SimpleDate(2026, 3, 31)))
    }

    @Test
    fun 次回支払日が9999年を超える場合は例外になる() {
        val sub = subscription(BillingCycle.MONTHLY, SimpleDate(9999, 6, 1))
        assertFailsWith<IllegalArgumentException> {
            sub.nextPaymentOnOrAfter(SimpleDate(9999, 12, 15))
        }
    }

    @Test
    fun うるう日からの年額は次のうるう年に29日に戻る() {
        val sub = subscription(BillingCycle.YEARLY, SimpleDate(2024, 2, 29))
        assertEquals(SimpleDate(2025, 2, 28), sub.nextPaymentOnOrAfter(SimpleDate(2024, 3, 1)))
        assertEquals(SimpleDate(2028, 2, 29), sub.nextPaymentOnOrAfter(SimpleDate(2028, 2, 28)))
    }

    @Test
    fun 週額は月や年をまたいでも7日ごと() {
        val sub = subscription(BillingCycle.WEEKLY, SimpleDate(2023, 12, 29))
        assertEquals(SimpleDate(2024, 1, 5), sub.nextPaymentOnOrAfter(SimpleDate(2024, 1, 1)))
        assertEquals(SimpleDate(2024, 3, 1), sub.nextPaymentOnOrAfter(SimpleDate(2024, 2, 29)))
    }

    @Test
    fun 登録された次回支払日が今日か未来ならそのまま返す() {
        val start = SimpleDate(2026, 5, 10)
        val sub = subscription(BillingCycle.MONTHLY, start)
        assertEquals(start, sub.nextPaymentOnOrAfter(start))
        assertEquals(start, sub.nextPaymentOnOrAfter(SimpleDate(2026, 4, 1)))
    }

    @Test
    fun 数十年前から週額を進めて今日が支払日なら今日を返す() {
        val sub = subscription(BillingCycle.WEEKLY, SimpleDate(1970, 1, 1))
        val today = SimpleDate(2024, 2, 29)
        assertEquals(today, sub.nextPaymentOnOrAfter(today))
    }
}
