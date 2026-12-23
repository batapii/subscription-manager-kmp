package com.taishi.subscriptionmanager.subscription

/** 元の順序を保ち、名前・支払い方法の部分一致と支払い周期で絞り込む。 */
fun List<Subscription>.filterSubscriptions(query: String, cycle: BillingCycle?): List<Subscription> {
    val keyword = query.trim()
    if (keyword.isEmpty() && cycle == null) return this
    return filter {
        (cycle == null || it.cycle == cycle) &&
            (keyword.isEmpty() || it.name.contains(keyword, ignoreCase = true) ||
                it.paymentMethod.contains(keyword, ignoreCase = true))
    }
}
