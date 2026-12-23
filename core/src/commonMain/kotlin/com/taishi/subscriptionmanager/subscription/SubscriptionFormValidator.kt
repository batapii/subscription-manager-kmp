package com.taishi.subscriptionmanager.subscription

/** 入力フォームの状態（画面の入力値そのまま。文字列で持つ）。 */
data class SubscriptionForm(
    val name: String = "",
    val amount: String = "",
    val cycle: BillingCycle = BillingCycle.MONTHLY,
    val nextPaymentDate: String = "",
    val paymentMethod: String = "",
) {
    companion object {
        /** 既存のサブスクから編集用フォームを作る。 */
        fun from(subscription: Subscription): SubscriptionForm = SubscriptionForm(
            name = subscription.name,
            amount = subscription.amountYen.toString(),
            cycle = subscription.cycle,
            nextPaymentDate = subscription.nextPaymentDate.toString(),
            paymentMethod = subscription.paymentMethod,
        )
    }
}

/** 項目ごとのエラーメッセージ。null ならその項目はエラーなし。 */
data class SubscriptionFormErrors(
    val name: String? = null,
    val amount: String? = null,
    val nextPaymentDate: String? = null,
    val paymentMethod: String? = null,
) {
    val hasError: Boolean get() = name != null || amount != null || nextPaymentDate != null || paymentMethod != null
}

/** 検証結果。 */
sealed interface SubscriptionValidationResult {
    data class Valid(val input: SubscriptionInput) : SubscriptionValidationResult
    data class Invalid(val errors: SubscriptionFormErrors) : SubscriptionValidationResult
}

/** 入力フォームの検証を行う。 */
object SubscriptionFormValidator {
    /** 名前の最大文字数。 */
    const val NAME_MAX_LENGTH = 50

    /** 支払い方法の最大文字数。 */
    const val PAYMENT_METHOD_MAX_LENGTH = 50

    /** 金額の上限（円）。 */
    const val AMOUNT_MAX_YEN = 10_000_000L

    const val ERROR_NAME_REQUIRED = "名前を入力してください"
    const val ERROR_NAME_TOO_LONG = "名前は${NAME_MAX_LENGTH}文字以内で入力してください"
    const val ERROR_AMOUNT_REQUIRED = "金額を入力してください"
    const val ERROR_AMOUNT_NOT_NUMBER = "金額は数字のみ（整数）で入力してください"
    const val ERROR_AMOUNT_NOT_POSITIVE = "金額は1円以上で入力してください"
    const val ERROR_AMOUNT_TOO_LARGE = "金額は10,000,000円以下で入力してください"
    const val ERROR_DATE_REQUIRED = "次回支払日を入力してください"
    const val ERROR_DATE_FORMAT = "次回支払日は yyyy-MM-dd 形式で入力してください（例: 2026-12-31）"
    const val ERROR_DATE_NOT_EXIST = "存在しない日付です"
    const val ERROR_PAYMENT_METHOD_TOO_LONG = "支払い方法は${PAYMENT_METHOD_MAX_LENGTH}文字以内で入力してください"

    fun validate(form: SubscriptionForm): SubscriptionValidationResult {
        val name = form.name.trim()
        val nameError = when {
            name.isEmpty() -> ERROR_NAME_REQUIRED
            name.length > NAME_MAX_LENGTH -> ERROR_NAME_TOO_LONG
            else -> null
        }

        var amountYen: Long? = null
        val amountText = normalizeDigits(form.amount.trim())
        val amountError = when {
            amountText.isEmpty() -> ERROR_AMOUNT_REQUIRED
            !amountText.all { it in '0'..'9' } -> ERROR_AMOUNT_NOT_NUMBER
            else -> {
                // 先頭の 0 を除いた桁数で上限超えを先に判定し、Long のオーバーフローを避ける
                val significant = amountText.trimStart('0')
                when {
                    significant.isEmpty() -> ERROR_AMOUNT_NOT_POSITIVE
                    significant.length > AMOUNT_MAX_YEN.toString().length -> ERROR_AMOUNT_TOO_LARGE
                    else -> {
                        val value = significant.toLong()
                        if (value > AMOUNT_MAX_YEN) ERROR_AMOUNT_TOO_LARGE else {
                            amountYen = value
                            null
                        }
                    }
                }
            }
        }

        var date: SimpleDate? = null
        val dateText = form.nextPaymentDate.trim()
        val dateError = when {
            dateText.isEmpty() -> ERROR_DATE_REQUIRED
            !SimpleDate.matchesFormat(dateText) -> ERROR_DATE_FORMAT
            else -> {
                date = SimpleDate.parse(dateText)
                if (date == null) ERROR_DATE_NOT_EXIST else null
            }
        }

        val paymentMethod = form.paymentMethod.trim()
        val paymentMethodError = if (paymentMethod.length > PAYMENT_METHOD_MAX_LENGTH) {
            ERROR_PAYMENT_METHOD_TOO_LONG
        } else null

        val errors = SubscriptionFormErrors(
            name = nameError,
            amount = amountError,
            nextPaymentDate = dateError,
            paymentMethod = paymentMethodError,
        )
        if (errors.hasError) return SubscriptionValidationResult.Invalid(errors)
        return SubscriptionValidationResult.Valid(
            SubscriptionInput(
                name = name,
                amountYen = amountYen!!,
                cycle = form.cycle,
                nextPaymentDate = date!!,
                paymentMethod = paymentMethod,
            )
        )
    }

    /** 全角数字を半角数字に変換する（日本語入力で全角のまま入力されることがあるため）。 */
    private fun normalizeDigits(text: String): String =
        text.map { if (it in '０'..'９') '0' + (it - '０') else it }.joinToString("")
}
