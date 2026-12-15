package com.taishi.subscriptionmanager.subscription

/**
 * 月額換算の合計（円）を求める。
 *
 * - 月額: そのまま
 * - 年額: ÷12
 * - 週額: ×52÷12（1 年 = 52 週とみなす）
 *
 * 途中で丸めると誤差が積み重なるので、いったん「12 分の 1 円」単位の整数で合計し、
 * 最後に 1 回だけ四捨五入する。
 */
fun monthlyTotalYen(subscriptions: List<Subscription>): Long {
    val totalTwelfths = subscriptions.sumOf { it.monthlyTwelfths() }
    // 0 以上の値なので (x + 6) / 12 で四捨五入になる
    return (totalTwelfths + 6) / 12
}

/** 1 件分の月額換算額を円単位に四捨五入する。 */
fun Subscription.monthlyEquivalentYen(): Long = (monthlyTwelfths() + 6) / 12

/** 月額換算額を「12 分の 1 円」単位で返す。 */
private fun Subscription.monthlyTwelfths(): Long = when (cycle) {
    BillingCycle.MONTHLY -> amountYen * 12
    BillingCycle.YEARLY -> amountYen
    BillingCycle.WEEKLY -> amountYen * 52
}

/** 円の金額を 3 桁区切りの表示用文字列にする（例: 1,200円）。 */
fun formatYen(amountYen: Long): String {
    val digits = if (amountYen < 0) (-amountYen).toString() else amountYen.toString()
    val grouped = digits.reversed().chunked(3).joinToString(",").reversed()
    return (if (amountYen < 0) "-" else "") + grouped + "円"
}
