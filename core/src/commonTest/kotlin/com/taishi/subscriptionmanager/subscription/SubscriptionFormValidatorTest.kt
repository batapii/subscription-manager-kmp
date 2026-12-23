package com.taishi.subscriptionmanager.subscription

import com.taishi.subscriptionmanager.subscription.SubscriptionFormValidator.AMOUNT_MAX_YEN
import com.taishi.subscriptionmanager.subscription.SubscriptionFormValidator.ERROR_AMOUNT_NOT_NUMBER
import com.taishi.subscriptionmanager.subscription.SubscriptionFormValidator.ERROR_AMOUNT_NOT_POSITIVE
import com.taishi.subscriptionmanager.subscription.SubscriptionFormValidator.ERROR_AMOUNT_REQUIRED
import com.taishi.subscriptionmanager.subscription.SubscriptionFormValidator.ERROR_AMOUNT_TOO_LARGE
import com.taishi.subscriptionmanager.subscription.SubscriptionFormValidator.ERROR_DATE_FORMAT
import com.taishi.subscriptionmanager.subscription.SubscriptionFormValidator.ERROR_DATE_NOT_EXIST
import com.taishi.subscriptionmanager.subscription.SubscriptionFormValidator.ERROR_DATE_REQUIRED
import com.taishi.subscriptionmanager.subscription.SubscriptionFormValidator.ERROR_NAME_REQUIRED
import com.taishi.subscriptionmanager.subscription.SubscriptionFormValidator.ERROR_NAME_TOO_LONG
import com.taishi.subscriptionmanager.subscription.SubscriptionFormValidator.NAME_MAX_LENGTH
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class SubscriptionFormValidatorTest {

    private val validForm = SubscriptionForm(
        name = "動画配信",
        amount = "1490",
        cycle = BillingCycle.MONTHLY,
        nextPaymentDate = "2026-12-25",
    )

    private fun errorsOf(form: SubscriptionForm): SubscriptionFormErrors =
        assertIs<SubscriptionValidationResult.Invalid>(SubscriptionFormValidator.validate(form)).errors

    private fun inputOf(form: SubscriptionForm): SubscriptionInput =
        assertIs<SubscriptionValidationResult.Valid>(SubscriptionFormValidator.validate(form)).input

    @Test
    fun 支払い方法が未入力か空白のみなら空文字になる() {
        assertEquals("", inputOf(validForm).paymentMethod)
        assertEquals("", inputOf(validForm.copy(paymentMethod = " 　\t ")).paymentMethod)
    }

    @Test
    fun 支払い方法は前後の空白だけを除去する() {
        assertEquals("口座振替", inputOf(validForm.copy(paymentMethod = "口座振替")).paymentMethod)
        val input = inputOf(validForm.copy(paymentMethod = "  カード\n家族用  "))
        assertEquals("カード\n家族用", input.paymentMethod)
    }

    @Test
    fun 支払い方法は前後の空白を除いて50文字まで入力できる() {
        val method = "あ".repeat(50)
        assertEquals(method, inputOf(validForm.copy(paymentMethod = " $method ")).paymentMethod)
        val errors = errorsOf(validForm.copy(paymentMethod = " ${method}い "))
        assertEquals("支払い方法は50文字以内で入力してください", errors.paymentMethod)
    }

    @Test
    fun 編集用フォームに支払い方法がコピーされる() {
        val item = inputOf(validForm).toSubscription(1).copy(paymentMethod = "口座振替")
        assertEquals("口座振替", SubscriptionForm.from(item).paymentMethod)
    }

    @Test
    fun 正常な入力は検証を通る() {
        val input = inputOf(validForm.copy(cycle = BillingCycle.YEARLY))
        assertEquals(
            SubscriptionInput("動画配信", 1490, BillingCycle.YEARLY, SimpleDate(2026, 12, 25)),
            input,
        )
    }

    @Test
    fun 前後の空白は除去される() {
        val input = inputOf(validForm.copy(name = "  音楽  ", amount = " 980 ", nextPaymentDate = " 2026-12-25 "))
        assertEquals("音楽", input.name)
        assertEquals(980, input.amountYen)
        assertEquals(SimpleDate(2026, 12, 25), input.nextPaymentDate)
    }

    @Test
    fun 名前が空や空白のみならエラー() {
        assertEquals(ERROR_NAME_REQUIRED, errorsOf(validForm.copy(name = "")).name)
        assertEquals(ERROR_NAME_REQUIRED, errorsOf(validForm.copy(name = "   ")).name)
    }

    @Test
    fun 名前の長さの境界値() {
        assertEquals("あ".repeat(NAME_MAX_LENGTH), inputOf(validForm.copy(name = "あ".repeat(NAME_MAX_LENGTH))).name)
        assertEquals(ERROR_NAME_TOO_LONG, errorsOf(validForm.copy(name = "あ".repeat(NAME_MAX_LENGTH + 1))).name)
        // 空白除去後の長さで判定する
        inputOf(validForm.copy(name = " " + "あ".repeat(NAME_MAX_LENGTH) + " "))
    }

    @Test
    fun 金額が空ならエラー() {
        assertEquals(ERROR_AMOUNT_REQUIRED, errorsOf(validForm.copy(amount = "")).amount)
        assertEquals(ERROR_AMOUNT_REQUIRED, errorsOf(validForm.copy(amount = "  ")).amount)
    }

    @Test
    fun 金額が数字以外ならエラー() {
        listOf("12.5", "-100", "+100", "1,000", "abc", "1e3", "１０円").forEach {
            assertEquals(ERROR_AMOUNT_NOT_NUMBER, errorsOf(validForm.copy(amount = it)).amount, "「$it」")
        }
    }

    @Test
    fun 全角数字は半角として扱う() {
        assertEquals(1200, inputOf(validForm.copy(amount = "１２００")).amountYen)
    }

    @Test
    fun 金額の下限の境界値() {
        assertEquals(ERROR_AMOUNT_NOT_POSITIVE, errorsOf(validForm.copy(amount = "0")).amount)
        assertEquals(ERROR_AMOUNT_NOT_POSITIVE, errorsOf(validForm.copy(amount = "000")).amount)
        assertEquals(1, inputOf(validForm.copy(amount = "1")).amountYen)
        assertEquals(1, inputOf(validForm.copy(amount = "001")).amountYen)
    }

    @Test
    fun 金額の上限の境界値() {
        assertEquals(AMOUNT_MAX_YEN, inputOf(validForm.copy(amount = AMOUNT_MAX_YEN.toString())).amountYen)
        assertEquals(ERROR_AMOUNT_TOO_LARGE, errorsOf(validForm.copy(amount = (AMOUNT_MAX_YEN + 1).toString())).amount)
        // Long に収まらない桁数でも例外にならない
        assertEquals(ERROR_AMOUNT_TOO_LARGE, errorsOf(validForm.copy(amount = "9".repeat(30))).amount)
    }

    @Test
    fun 日付のエラー() {
        assertEquals(ERROR_DATE_REQUIRED, errorsOf(validForm.copy(nextPaymentDate = "")).nextPaymentDate)
        assertEquals(ERROR_DATE_FORMAT, errorsOf(validForm.copy(nextPaymentDate = "2026/12/25")).nextPaymentDate)
        assertEquals(ERROR_DATE_FORMAT, errorsOf(validForm.copy(nextPaymentDate = "2026-1-5")).nextPaymentDate)
        assertEquals(ERROR_DATE_NOT_EXIST, errorsOf(validForm.copy(nextPaymentDate = "2026-02-30")).nextPaymentDate)
        assertEquals(ERROR_DATE_NOT_EXIST, errorsOf(validForm.copy(nextPaymentDate = "2026-13-01")).nextPaymentDate)
    }

    @Test
    fun うるう年の2月29日() {
        assertEquals(SimpleDate(2028, 2, 29), inputOf(validForm.copy(nextPaymentDate = "2028-02-29")).nextPaymentDate)
        assertEquals(ERROR_DATE_NOT_EXIST, errorsOf(validForm.copy(nextPaymentDate = "2027-02-29")).nextPaymentDate)
        assertEquals(ERROR_DATE_NOT_EXIST, errorsOf(validForm.copy(nextPaymentDate = "2100-02-29")).nextPaymentDate)
    }

    @Test
    fun 複数項目のエラーを同時に返す() {
        val errors = errorsOf(SubscriptionForm(amount = "0", nextPaymentDate = "x", paymentMethod = "あ".repeat(51)))
        assertEquals(
            SubscriptionFormErrors(
                name = ERROR_NAME_REQUIRED,
                amount = ERROR_AMOUNT_NOT_POSITIVE,
                nextPaymentDate = ERROR_DATE_FORMAT,
                paymentMethod = SubscriptionFormValidator.ERROR_PAYMENT_METHOD_TOO_LONG,
            ),
            errors,
        )
    }

    @Test
    fun エラーの無い項目はnull() {
        val errors = errorsOf(validForm.copy(amount = ""))
        assertEquals(SubscriptionFormErrors(amount = ERROR_AMOUNT_REQUIRED), errors)
    }
}
