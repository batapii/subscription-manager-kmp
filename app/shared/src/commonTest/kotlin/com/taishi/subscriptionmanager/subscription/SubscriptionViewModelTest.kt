package com.taishi.subscriptionmanager.subscription

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SubscriptionViewModelTest {

    private fun newViewModel(repository: SubscriptionRepository = InMemorySubscriptionRepository()) =
        SubscriptionViewModel(repository)

    private fun SubscriptionViewModel.formScreen(): SubscriptionScreen.Form =
        assertIs<SubscriptionScreen.Form>(screen.value)

    private fun SubscriptionViewModel.fillValidForm(name: String = "動画配信", amount: String = "1200") {
        onNameChange(name)
        onAmountChange(amount)
        onCycleChange(BillingCycle.MONTHLY)
        onNextPaymentDateChange("2026-12-25")
    }

    @Test
    fun 初期状態は空の一覧() {
        val vm = newViewModel()
        assertEquals(SubscriptionScreen.List, vm.screen.value)
        assertEquals(SubscriptionListState(), vm.listState.value)
    }

    @Test
    fun 追加して保存すると一覧に戻り合計に反映される() {
        val vm = newViewModel()
        vm.startAdd()
        assertFalse(vm.formScreen().isEditing)

        vm.fillValidForm()
        assertTrue(vm.save())

        assertEquals(SubscriptionScreen.List, vm.screen.value)
        assertEquals(1, vm.listState.value.items.size)
        assertEquals("動画配信", vm.listState.value.items.single().name)
        assertEquals(1200, vm.listState.value.monthlyTotalYen)
    }

    @Test
    fun 検証エラーならフォームに留まり項目ごとのエラーが出る() {
        val vm = newViewModel()
        vm.startAdd()
        vm.onAmountChange("abc")

        assertFalse(vm.save())

        val form = vm.formScreen()
        assertEquals(SubscriptionFormValidator.ERROR_NAME_REQUIRED, form.errors.name)
        assertEquals(SubscriptionFormValidator.ERROR_AMOUNT_NOT_NUMBER, form.errors.amount)
        assertEquals(SubscriptionFormValidator.ERROR_DATE_REQUIRED, form.errors.nextPaymentDate)
        assertEquals("abc", form.form.amount) // 入力内容は残る
        assertTrue(vm.listState.value.items.isEmpty())
    }

    @Test
    fun 入力を変更するとその項目のエラーだけ消える() {
        val vm = newViewModel()
        vm.startAdd()
        vm.save()

        vm.onNameChange("音楽")

        val errors = vm.formScreen().errors
        assertNull(errors.name)
        assertNotNull(errors.amount)
        assertNotNull(errors.nextPaymentDate)
    }

    @Test
    fun 編集画面は既存の値で開き保存で更新される() {
        val repo = InMemorySubscriptionRepository()
        val vm = newViewModel(repo)
        vm.startAdd()
        vm.fillValidForm()
        vm.save()
        val id = vm.listState.value.items.single().id

        vm.startEdit(id)
        val form = vm.formScreen()
        assertTrue(form.isEditing)
        assertEquals(SubscriptionForm("動画配信", "1200", BillingCycle.MONTHLY, "2026-12-25"), form.form)

        vm.onAmountChange("12000")
        vm.onCycleChange(BillingCycle.YEARLY)
        assertTrue(vm.save())

        assertEquals(SubscriptionScreen.List, vm.screen.value)
        val updated = vm.listState.value.items.single()
        assertEquals(id, updated.id)
        assertEquals(12000, updated.amountYen)
        assertEquals(BillingCycle.YEARLY, updated.cycle)
        assertEquals(1000, vm.listState.value.monthlyTotalYen)
    }

    @Test
    fun 存在しないidの編集は開かない() {
        val vm = newViewModel()
        vm.startEdit(42)
        assertEquals(SubscriptionScreen.List, vm.screen.value)
    }

    @Test
    fun キャンセルすると保存されずに一覧へ戻る() {
        val vm = newViewModel()
        vm.startAdd()
        vm.fillValidForm()

        vm.cancel()

        assertEquals(SubscriptionScreen.List, vm.screen.value)
        assertTrue(vm.listState.value.items.isEmpty())
    }

    @Test
    fun 一覧は次回支払日の早い順() {
        val vm = newViewModel()
        listOf("B" to "2027-01-10", "A" to "2026-12-20").forEach { (name, date) ->
            vm.startAdd()
            vm.fillValidForm(name = name)
            vm.onNextPaymentDateChange(date)
            vm.save()
        }
        assertEquals(listOf("A", "B"), vm.listState.value.items.map { it.name })
    }

    @Test
    fun 保存済みの一覧は初期表示から次回支払日の早い順() {
        val repo = InMemorySubscriptionRepository()
        val later = repo.add(SubscriptionInput("動画配信", 1200, BillingCycle.MONTHLY, SimpleDate(2026, 12, 25)))
        val earlier = repo.add(SubscriptionInput("音楽", 600, BillingCycle.MONTHLY, SimpleDate(2026, 12, 20)))

        val vm = newViewModel(repo)

        assertEquals(listOf(earlier, later), vm.listState.value.items)
        assertEquals(listOf(later, earlier), repo.getAll())
    }

    @Test
    fun リポジトリ側の変更も一覧に反映される() {
        val repo = InMemorySubscriptionRepository()
        val vm = newViewModel(repo)
        repo.add(SubscriptionInput("外部追加", 600, BillingCycle.YEARLY, SimpleDate(2026, 12, 31)))
        assertEquals(50, vm.listState.value.monthlyTotalYen)
    }
}
