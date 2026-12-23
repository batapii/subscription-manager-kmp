package com.taishi.subscriptionmanager.subscription

/** 支払い周期。 */
enum class BillingCycle(val label: String) {
    WEEKLY("週額"),
    MONTHLY("月額"),
    YEARLY("年額"),
}

/**
 * サブスク 1 件分のデータ。
 * 金額は日本円の整数（Long）で持つ。浮動小数点は使わない。
 */
data class Subscription(
    val id: Long,
    val name: String,
    val amountYen: Long,
    val cycle: BillingCycle,
    val nextPaymentDate: SimpleDate,
    val paymentMethod: String = "",
)

/** 次回支払日の昇順。同じ日付なら id の昇順。 */
fun List<Subscription>.sortedByNextPayment(): List<Subscription> =
    sortedWith(compareBy(Subscription::nextPaymentDate, Subscription::id))

/** 検証済みの入力値（id 採番前）。 */
data class SubscriptionInput(
    val name: String,
    val amountYen: Long,
    val cycle: BillingCycle,
    val nextPaymentDate: SimpleDate,
    val paymentMethod: String = "",
) {
    fun toSubscription(id: Long): Subscription =
        Subscription(
            id = id,
            name = name,
            amountYen = amountYen,
            cycle = cycle,
            nextPaymentDate = nextPaymentDate,
            paymentMethod = paymentMethod,
        )
}
