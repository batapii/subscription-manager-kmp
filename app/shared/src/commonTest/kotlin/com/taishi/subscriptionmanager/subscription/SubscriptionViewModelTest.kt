package com.taishi.subscriptionmanager.subscription

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SubscriptionViewModelTest {
    @Test
    fun 検索と周期で絞り込むと表示分だけを集計し解除すると全件に戻る() {
        val repo = InMemorySubscriptionRepository()
        val date = SimpleDate(2026, 12, 25)
        val video = repo.add(SubscriptionInput("動画", 800, BillingCycle.MONTHLY, date, "Visa"))
        val music = repo.add(SubscriptionInput("音楽", 12000, BillingCycle.YEARLY, date, "Visa"))
        val news = repo.add(SubscriptionInput("新聞", 500, BillingCycle.MONTHLY, date))
        val vm = newViewModel(repo)
        val initial = vm.listState.value
        assertFalse(initial.isFiltered)

        vm.onCycleFilterChange(BillingCycle.MONTHLY)
        assertTrue(vm.listState.value.isFiltered)
        assertEquals(listOf(video, news), vm.listState.value.items)
        vm.onCycleFilterChange(null)
        vm.onSearchQueryChange(" visa ")
        assertTrue(vm.listState.value.isFiltered)
        assertEquals(listOf(video, music), vm.listState.value.items)
        assertEquals(1800L, vm.listState.value.monthlyTotalYen)

        vm.onCycleFilterChange(BillingCycle.YEARLY)
        assertEquals(
            SubscriptionListState(listOf(music), 1000L, 3, " visa ", BillingCycle.YEARLY),
            vm.listState.value,
        )
        vm.onSearchQueryChange("新聞")
        assertEquals(0L, vm.listState.value.monthlyTotalYen)
        assertEquals(3, vm.listState.value.totalCount)
        assertTrue(vm.listState.value.items.isEmpty())
        vm.clearFilters()
        assertEquals(initial, vm.listState.value)
    }

    @Test
    fun 空白だけの検索語はそのまま保持し一覧を絞り込まない() {
        val repo = InMemorySubscriptionRepository()
        repo.addVideo()
        val vm = newViewModel(repo)
        val initial = vm.listState.value

        vm.onSearchQueryChange("  ")

        val state = vm.listState.value
        assertEquals("  ", state.searchQuery)
        assertFalse(state.isFiltered)
        assertEquals(initial.items, state.items)
        assertEquals(initial.monthlyTotalYen, state.monthlyTotalYen)
        assertEquals(initial.totalCount, state.totalCount)
    }

    @Test
    fun 日付更新後も条件を保ち支払日順に並べ直す() {
        var today = SimpleDate(2026, 12, 18)
        val repo = InMemorySubscriptionRepository()
        val first = repo.add(SubscriptionInput("動画A", 500, BillingCycle.MONTHLY, today))
        val second = repo.add(SubscriptionInput("動画B", 700, BillingCycle.MONTHLY, SimpleDate(2026, 12, 20)))
        repo.add(SubscriptionInput("音楽", 900, BillingCycle.MONTHLY, today))
        repo.add(SubscriptionInput("動画C", 1200, BillingCycle.YEARLY, today))
        val vm = SubscriptionViewModel(repo, { today })
        vm.onSearchQueryChange("動画")
        vm.onCycleFilterChange(BillingCycle.MONTHLY)
        assertTrue(vm.listState.value.advancedPaymentDateIds.isEmpty())
        today = SimpleDate(2026, 12, 19)
        vm.refreshToday()

        val visible = listOf(second, first.copy(nextPaymentDate = SimpleDate(2027, 1, 18)))
        assertEquals(
            SubscriptionListState(visible, 1200L, 4, "動画", BillingCycle.MONTHLY, setOf(first.id)),
            vm.listState.value,
        )
    }

    @Test
    fun 登録した支払日が今日より前の行だけ繰越表示する() {
        val repo = InMemorySubscriptionRepository()
        val past = repo.add(SubscriptionInput("過去", 500, BillingCycle.MONTHLY, SimpleDate(2026, 12, 17)))
        repo.add(SubscriptionInput("当日", 500, BillingCycle.MONTHLY, SimpleDate(2026, 12, 18)))
        repo.add(SubscriptionInput("未来", 500, BillingCycle.MONTHLY, SimpleDate(2026, 12, 19)))

        val vm = newViewModel(repo)
        assertEquals(setOf(past.id), vm.listState.value.advancedPaymentDateIds)

        vm.startEdit(past.id)
        vm.requestDelete()
        assertTrue(vm.confirmDelete())
        assertTrue(vm.listState.value.advancedPaymentDateIds.isEmpty())
    }

    @Test
    fun 検索と周期で非表示になった行を繰越表示の対象から外す() {
        val repo = InMemorySubscriptionRepository()
        val past = SimpleDate(2026, 12, 17)
        val monthly = repo.add(SubscriptionInput("動画A", 500, BillingCycle.MONTHLY, past))
        val yearly = repo.add(SubscriptionInput("動画B", 500, BillingCycle.YEARLY, past))
        repo.add(SubscriptionInput("音楽", 500, BillingCycle.MONTHLY, past))
        val vm = newViewModel(repo)

        vm.onSearchQueryChange("動画")
        assertEquals(setOf(monthly.id, yearly.id), vm.listState.value.advancedPaymentDateIds)
        vm.onCycleFilterChange(BillingCycle.MONTHLY)
        assertEquals(setOf(monthly.id), vm.listState.value.advancedPaymentDateIds)
    }

    @Test
    fun 追加と編集と削除のたびに同じ条件を適用する() {
        val vm = newViewModel()
        vm.onSearchQueryChange("動画")
        vm.onCycleFilterChange(BillingCycle.MONTHLY)
        fun checkList(count: Int, names: List<String>) {
            val state = vm.listState.value
            assertEquals("動画", state.searchQuery)
            assertEquals(BillingCycle.MONTHLY, state.selectedCycle)
            assertEquals(count, state.totalCount)
            assertEquals(names, state.items.map { it.name })
            assertEquals(1200L * names.size, state.monthlyTotalYen)
        }

        vm.startAdd()
        vm.fillValidForm()
        assertTrue(vm.save())
        checkList(1, listOf("動画配信"))
        vm.startEdit(vm.listState.value.items.single().id)
        vm.onNameChange("音楽")
        assertTrue(vm.save())
        checkList(1, emptyList())
        vm.startAdd()
        vm.fillValidForm("動画A")
        assertTrue(vm.save())
        checkList(2, listOf("動画A"))
        vm.startEdit(vm.listState.value.items.single().id)
        vm.requestDelete()
        assertTrue(vm.confirmDelete())
        checkList(1, emptyList())
    }

    @Test
    fun 一覧の変更は再起動後も残る() {
        val store = InMemoryKeyValueStore()
        fun restart() = newViewModel(PersistentSubscriptionRepository(store))
        val vm = restart()
        vm.startAdd()
        vm.fillValidForm()
        assertTrue(vm.save())
        val item = vm.listState.value.items.single()

        val editor = restart()
        assertEquals(listOf(item), editor.listState.value.items)
        editor.startEdit(item.id)
        editor.onNameChange("音楽")
        assertTrue(editor.save())

        val deleter = restart()
        assertEquals(listOf(item.copy(name = "音楽")), deleter.listState.value.items)
        deleter.startEdit(item.id)
        deleter.requestDelete()
        assertTrue(deleter.confirmDelete())
        assertTrue(restart().listState.value.items.isEmpty())
    }

    @Test
    fun 第2位置引数で指定した日付を支払日の繰り上げに使う() {
        val repo = InMemorySubscriptionRepository()
        repo.add(SubscriptionInput("動画", 1200, BillingCycle.MONTHLY, SimpleDate(2026, 12, 17)))

        val vm = SubscriptionViewModel(repo, { SimpleDate(2026, 12, 18) })

        assertEquals(SimpleDate(2027, 1, 17), vm.listState.value.items.single().nextPaymentDate)
    }

    private fun newViewModel(
        repository: SubscriptionRepository = InMemorySubscriptionRepository(),
        draftStore: SubscriptionDraftStore = InMemorySubscriptionDraftStore(),
    ) = SubscriptionViewModel(
        repository = repository,
        todayProvider = { SimpleDate(2026, 12, 18) },
        draftStore = draftStore,
    )

    private fun SubscriptionViewModel.formScreen(): SubscriptionScreen.Form =
        assertIs<SubscriptionScreen.Form>(screen.value)

    private fun SubscriptionViewModel.fillValidForm(name: String = "動画配信", amount: String = "1200") {
        onNameChange(name)
        onAmountChange(amount)
        onCycleChange(BillingCycle.MONTHLY)
        onNextPaymentDateChange("2026-12-25")
    }

    @Test
    fun 支払い方法を指定して追加すると一覧に反映され編集で変更できる() {
        val vm = newViewModel()
        vm.startAdd()
        vm.fillValidForm()
        vm.onPaymentMethodChange(" 口座振替 ")
        assertTrue(vm.save())
        val item = vm.listState.value.items.single()
        assertEquals("口座振替", item.paymentMethod)

        vm.startEdit(item.id)
        assertEquals("口座振替", vm.formScreen().form.paymentMethod)
        vm.onPaymentMethodChange("クレジットカード")
        assertTrue(vm.save())
        assertEquals("クレジットカード", vm.listState.value.items.single().paymentMethod)
    }

    @Test
    fun 支払い方法が長すぎると保存できず修正するとエラーが消える() {
        val vm = newViewModel()
        vm.startAdd()
        vm.fillValidForm()
        vm.onPaymentMethodChange("あ".repeat(51))
        assertFalse(vm.save())
        assertTrue(vm.listState.value.items.isEmpty())
        assertEquals(SubscriptionFormValidator.ERROR_PAYMENT_METHOD_TOO_LONG, vm.formScreen().errors.paymentMethod)

        vm.onPaymentMethodChange("口座振替")
        assertNull(vm.formScreen().errors.paymentMethod)
        assertTrue(vm.save())
    }

    @Test
    fun 支払い方法の変更をキャンセルすると元の値が残る() {
        val vm = newViewModel()
        vm.startAdd()
        vm.fillValidForm()
        vm.onPaymentMethodChange("口座振替")
        assertTrue(vm.save())

        val id = vm.listState.value.items.single().id
        vm.startEdit(id)
        vm.onPaymentMethodChange("")
        vm.cancel()
        vm.startEdit(id)
        assertEquals("口座振替", vm.formScreen().form.paymentMethod)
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
        assertEquals("", vm.listState.value.items.single().paymentMethod)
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
    fun 過去の支払日は一覧だけで進めて保存値と編集初期値は変えない() {
        val repo = InMemorySubscriptionRepository()
        val stored = repo.add(SubscriptionInput("動画", 1200, BillingCycle.MONTHLY, SimpleDate(2026, 11, 10)))

        val vm = newViewModel(repo)

        assertEquals(SimpleDate(2027, 1, 10), vm.listState.value.items.single().nextPaymentDate)
        assertEquals(1200, vm.listState.value.monthlyTotalYen)
        assertEquals(stored, repo.findById(stored.id))
        assertTrue(vm.listState.value.isPaymentDateAdvanced(stored.id))
        vm.startEdit(stored.id)
        assertEquals("2026-11-10", vm.formScreen().form.nextPaymentDate)

        vm.onNextPaymentDateChange("2027-01-10")
        assertTrue(vm.save())
        assertFalse(vm.listState.value.isPaymentDateAdvanced(stored.id))
    }

    @Test
    fun 同日の復帰では一覧を再取得せず保存と削除は反映する() {
        val storage = InMemorySubscriptionRepository()
        var reads = 0
        val repo = object : SubscriptionRepository by storage {
            override fun getAll(): List<Subscription> {
                reads++
                return storage.getAll()
            }
        }
        val vm = newViewModel(repo)
        val item = repo.add(SubscriptionInput("動画", 1200, BillingCycle.MONTHLY, SimpleDate(2026, 12, 18)))
        val state = vm.listState.value
        assertEquals(listOf(item), state.items)
        repeat(2) { vm.refreshToday() }
        assertEquals(0, reads)
        assertEquals(state, vm.listState.value)
        repo.delete(item.id)
        assertTrue(vm.listState.value.items.isEmpty())
    }

    @Test
    fun 日付が変わったら保存値を変えずに表示日と並び順を更新する() {
        var today = SimpleDate(2026, 12, 18)
        val repo = InMemorySubscriptionRepository()
        val video = repo.add(SubscriptionInput("動画", 1200, BillingCycle.MONTHLY, today))
        val music = repo.add(SubscriptionInput("音楽", 800, BillingCycle.MONTHLY, SimpleDate(2026, 12, 25)))
        val stored = repo.getAll().toList()
        val vm = SubscriptionViewModel(repo, todayProvider = { today })
        assertEquals(listOf(video, music), vm.listState.value.items)

        today = SimpleDate(2026, 12, 19)
        vm.refreshToday()

        val advanced = video.copy(nextPaymentDate = SimpleDate(2027, 1, 18))
        assertEquals(listOf(music, advanced), vm.listState.value.items)
        assertEquals(2000L, vm.listState.value.monthlyTotalYen)

        val refreshed = vm.listState.value
        vm.refreshToday()
        assertEquals(refreshed, vm.listState.value)

        today = SimpleDate(2027, 2, 20)
        vm.refreshToday()
        assertEquals(
            listOf(
                music.copy(nextPaymentDate = SimpleDate(2027, 2, 25)),
                video.copy(nextPaymentDate = SimpleDate(2027, 3, 18)),
            ),
            vm.listState.value.items,
        )
        assertEquals(stored, repo.getAll())
        vm.startEdit(video.id)
        assertEquals("2026-12-18", vm.formScreen().form.nextPaymentDate)

        assertEquals(setOf(video.id, music.id), vm.listState.value.advancedPaymentDateIds)
        today = SimpleDate(2026, 12, 17)
        vm.refreshToday()
        assertTrue(vm.listState.value.advancedPaymentDateIds.isEmpty())
        assertEquals(listOf(video, music), vm.listState.value.items)
        assertEquals(stored, repo.getAll())
        assertEquals("2026-12-18", vm.formScreen().form.nextPaymentDate)
    }

    @Test
    fun 未来の支払日は変えず表示日とidの順に並べる() {
        val past = Subscription(3, "動画", 1200, BillingCycle.MONTHLY, SimpleDate(2026, 11, 10))
        val future = past.copy(id = 2, nextPaymentDate = SimpleDate(2026, 12, 25))
        val january = past.copy(id = 1, nextPaymentDate = SimpleDate(2027, 1, 10))
        val vm = newViewModel(InMemorySubscriptionRepository(listOf(past, future, january)))

        assertEquals(
            listOf(future, january, past.copy(nextPaymentDate = january.nextPaymentDate)),
            vm.listState.value.items,
        )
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

    private fun InMemorySubscriptionRepository.addVideo() =
        add(SubscriptionInput("動画配信", 1200, BillingCycle.MONTHLY, SimpleDate(2026, 12, 25)))

    @Test
    fun 編集中に削除を確定すると一覧に戻り対象だけが消えて合計が更新される() {
        val repo = InMemorySubscriptionRepository()
        val video = repo.addVideo()
        val music = repo.add(SubscriptionInput("音楽", 600, BillingCycle.MONTHLY, SimpleDate(2026, 12, 20)))
        val vm = newViewModel(repo)
        assertEquals(1800, vm.listState.value.monthlyTotalYen)

        vm.startEdit(video.id)
        vm.requestDelete()
        assertTrue(vm.formScreen().isDeleteConfirmVisible)
        assertTrue(vm.confirmDelete())

        assertEquals(SubscriptionScreen.List, vm.screen.value)
        assertEquals(listOf(music), vm.listState.value.items)
        assertEquals(600, vm.listState.value.monthlyTotalYen)
    }

    @Test
    fun 削除をキャンセルすると下書きを残して編集画面に戻る() {
        val repo = InMemorySubscriptionRepository()
        val video = repo.addVideo()
        val vm = newViewModel(repo)
        vm.startEdit(video.id)
        vm.onNameChange("変更中")
        val before = vm.formScreen()
        assertEquals(video.name, before.originalName)

        vm.requestDelete()
        assertTrue(vm.formScreen().isDeleteConfirmVisible)
        vm.dismissDelete()

        assertEquals(before, vm.formScreen())
        assertFalse(vm.confirmDelete())
        assertEquals(listOf(video), repo.getAll())
    }

    @Test
    fun 削除確認中に保存しても変更は反映されず確認が開いたままになる() {
        val repo = InMemorySubscriptionRepository()
        val video = repo.addVideo()
        val vm = newViewModel(repo)
        vm.startEdit(video.id)
        vm.onNameChange("変更中")
        vm.requestDelete()
        val before = vm.formScreen()
        assertTrue(before.isDeleteConfirmVisible)

        assertFalse(vm.save())

        assertEquals(before, vm.formScreen())
        assertEquals(listOf(video), repo.getAll())
    }

    @Test
    fun 削除確認中に戻ると下書きを残して確認だけ閉じる() {
        val repo = InMemorySubscriptionRepository()
        val video = repo.addVideo()
        val vm = newViewModel(repo)
        vm.startEdit(video.id)
        vm.onNameChange("変更中")
        val before = vm.formScreen()
        vm.requestDelete()
        assertTrue(vm.formScreen().isDeleteConfirmVisible)

        vm.back()

        assertEquals(before, vm.formScreen())
        assertEquals(listOf(video), repo.getAll())
    }

    @Test
    fun 削除確認が開いていないときに戻ると一覧へ戻る() {
        val vm = newViewModel()
        vm.startAdd()

        vm.back()

        assertEquals(SubscriptionScreen.List, vm.screen.value)
    }

    @Test
    fun 新規追加中は削除確認が開かず削除もできない() {
        val repo = InMemorySubscriptionRepository()
        val video = repo.addVideo()
        val vm = newViewModel(repo)
        vm.startAdd()

        vm.requestDelete()

        assertFalse(vm.formScreen().isDeleteConfirmVisible)
        assertFalse(vm.confirmDelete())
        assertEquals(listOf(video), repo.getAll())
    }

    @Test
    fun 編集中でも確認を開く前は削除できない() {
        val repo = InMemorySubscriptionRepository()
        val video = repo.addVideo()
        val vm = newViewModel(repo)
        vm.startEdit(video.id)

        assertFalse(vm.confirmDelete())
        assertEquals(video.id, vm.formScreen().editingId)
        assertEquals(listOf(video), repo.getAll())
    }

    @Test
    fun 確認中に対象が消えたら確認を閉じてエラーを表示する() {
        val repo = InMemorySubscriptionRepository()
        val video = repo.addVideo()
        val vm = newViewModel(repo)
        vm.startEdit(video.id)
        vm.requestDelete()
        repo.delete(video.id)

        assertFalse(vm.confirmDelete())
        assertFalse(vm.formScreen().isDeleteConfirmVisible)
        assertEquals("削除対象のサブスクが見つかりませんでした", vm.formScreen().generalError)
    }

    @Test
    fun 検証失敗後も別のViewModelで下書きを復元でき保存成功で消える() {
        val store = InMemoryKeyValueStore()
        fun restart() = newViewModel(draftStore = PersistentSubscriptionDraftStore(store))
        val vm = restart()
        vm.startAdd()
        vm.onNameChange("音楽")
        vm.onAmountChange("12")
        vm.onCycleChange(BillingCycle.YEARLY)
        vm.onNextPaymentDateChange("2026-")
        vm.onPaymentMethodChange("カード")
        assertFalse(vm.save())

        val restored = restart()
        restored.startAdd()
        assertEquals(vm.formScreen().form, restored.formScreen().form)
        restored.onNextPaymentDateChange("2026-12-25")
        assertTrue(restored.save())
        assertNull(store.getString(SUBSCRIPTION_ADD_DRAFT_KEY))
    }

    @Test
    fun キャンセルと戻る操作と全入力の消去で下書きが消える() {
        val drafts = InMemorySubscriptionDraftStore()
        val vm = newViewModel(draftStore = drafts)
        vm.startAdd()
        vm.onNameChange("動画")
        assertNotNull(drafts.load())
        vm.onNameChange("")
        assertNull(drafts.load())
        vm.onAmountChange("1")
        assertNotNull(drafts.load())
        vm.cancel()
        assertNull(drafts.load())
        vm.startAdd()
        vm.onCycleChange(BillingCycle.YEARLY)
        assertNotNull(drafts.load())
        vm.back()
        assertNull(drafts.load())
    }

    @Test
    fun 編集の入力と保存とキャンセルと削除は新規下書きに影響しない() {
        val repo = InMemorySubscriptionRepository()
        val item = repo.add(SubscriptionInput("動画", 500, BillingCycle.MONTHLY, SimpleDate(2026, 12, 25)))
        val drafts = InMemorySubscriptionDraftStore()
        val draft = SubscriptionForm(name = "音楽")
        drafts.save(draft)
        val vm = newViewModel(repo, drafts)
        vm.startEdit(item.id)
        vm.fillValidForm()
        assertEquals(draft, drafts.load())
        assertTrue(vm.save())
        assertEquals(draft, drafts.load())
        vm.startEdit(item.id)
        vm.onPaymentMethodChange("カード")
        vm.cancel()
        assertEquals(draft, drafts.load())
        vm.startEdit(item.id)
        vm.requestDelete()
        assertTrue(vm.confirmDelete())
        assertEquals(draft, drafts.load())
    }
}
