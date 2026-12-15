package com.taishi.subscriptionmanager.subscription

/**
 * この日を基準に支払い周期 [cycle] を [count] 回分進める。
 * 月額・年額は途中で月末に丸められても、元の日を基準にする。
 * 結果が 9999 年を超える場合は [IllegalArgumentException] を投げる。
 */
fun SimpleDate.plusCycles(cycle: BillingCycle, count: Int): SimpleDate = when (cycle) {
    BillingCycle.WEEKLY -> {
        require(count in Int.MIN_VALUE / 7..Int.MAX_VALUE / 7) { "週数が範囲外です" }
        plusDays(count * 7)
    }
    BillingCycle.MONTHLY -> plusMonths(count)
    BillingCycle.YEARLY -> plusYears(count)
}

/**
 * 登録された次回支払日を起点に、今日 [today] 以降で最初の支払日を返す。
 * 結果が 9999 年を超える場合は [IllegalArgumentException] を投げる。
 */
fun Subscription.nextPaymentOnOrAfter(today: SimpleDate): SimpleDate {
    val start = nextPaymentDate
    if (start >= today) return start

    val count = when (cycle) {
        BillingCycle.WEEKLY -> (today.dayIndex() - start.dayIndex()) / 7
        BillingCycle.MONTHLY -> (today.year - start.year) * 12 + today.month - start.month
        BillingCycle.YEARLY -> today.year - start.year
    }
    val candidate = start.plusCycles(cycle, count)
    return if (candidate >= today) candidate else start.plusCycles(cycle, count + 1)
}
