package com.taishi.subscriptionmanager.subscription

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.updateAndGet

/** 一覧画面に表示する内容。 */
data class SubscriptionListState(
    /** 一覧用に次回支払日を今日以降に進めたコピー。表示日、id の昇順。 */
    val items: List<Subscription> = emptyList(),
    /** 表示中のサブスクの月額換算の合計（円）。 */
    val monthlyTotalYen: Long = 0,
    /** 絞り込み前の全登録件数。 */
    val totalCount: Int = items.size,
    val searchQuery: String = "",
    /** null ならすべての周期を表示する。 */
    val selectedCycle: BillingCycle? = null,
    val advancedPaymentDateIds: Set<Long> = emptySet(),
) {
    val isFiltered: Boolean get() = searchQuery.isNotBlank() || selectedCycle != null

    fun isPaymentDateAdvanced(id: Long): Boolean = id in advancedPaymentDateIds
}

/** 今表示している画面。ナビゲーションライブラリは使わず、この状態で切り替える。 */
sealed interface SubscriptionScreen {
    /** 一覧画面。 */
    data object List : SubscriptionScreen

    /**
     * 追加・編集フォーム画面。編集中の下書きもここに持つ。
     * @param editingId 編集対象の id。null なら新規追加。
     */
    data class Form(
        val editingId: Long?,
        val form: SubscriptionForm,
        val errors: SubscriptionFormErrors = SubscriptionFormErrors(),
        /** 項目に紐づかないエラー（保存対象が見つからない等）。 */
        val generalError: String? = null,
        /** 削除の確認ダイアログを表示中か。画面回転でも残るよう ViewModel 側に持つ。 */
        val isDeleteConfirmVisible: Boolean = false,
        /** 削除確認に表示する編集開始時の名前。 */
        val originalName: String = form.name,
    ) : SubscriptionScreen {
        val isEditing: Boolean get() = editingId != null
    }
}

/**
 * サブスク一覧と編集中の下書き、今いる画面を保持する ViewModel。
 * Android では Activity が作り直されても（画面回転など）この ViewModel は残るため、
 * 下書きと画面の状態は消えない。
 *
 * 処理はすべて同期的に行うので viewModelScope（Dispatchers.Main）は使っていない。
 */
class SubscriptionViewModel(
    private val repository: SubscriptionRepository,
    private val todayProvider: () -> SimpleDate = ::currentLocalDate,
    private val draftStore: SubscriptionDraftStore = InMemorySubscriptionDraftStore(),
) : ViewModel() {

    private val _listState = MutableStateFlow(SubscriptionListState())
    val listState: StateFlow<SubscriptionListState> = _listState.asStateFlow()

    private val _screen = MutableStateFlow<SubscriptionScreen>(SubscriptionScreen.List)
    val screen: StateFlow<SubscriptionScreen> = _screen.asStateFlow()

    private var lastRenderedDate: SimpleDate? = null

    private var searchQuery = ""
    private var selectedCycle: BillingCycle? = null

    // 登録時に現在の一覧で 1 回呼ばれるので、初期値もここで入る
    private val registration = repository.observe(::updateListState)

    fun onSearchQueryChange(value: String) {
        searchQuery = value
        updateListState(repository.getAll())
    }

    fun onCycleFilterChange(cycle: BillingCycle?) {
        selectedCycle = cycle
        updateListState(repository.getAll())
    }

    /** 検索語と周期の指定をまとめて解除する。 */
    fun clearFilters() {
        searchQuery = ""
        selectedCycle = null
        updateListState(repository.getAll())
    }

    fun refreshToday() {
        val today = todayProvider()
        if (today == lastRenderedDate) return
        renderList(repository.getAll(), today)
    }

    private fun updateListState(items: List<Subscription>) = renderList(items, todayProvider())

    private fun renderList(items: List<Subscription>, today: SimpleDate) {
        lastRenderedDate = today
        val advancedPaymentDateIds = mutableSetOf<Long>()
        val visibleItems = items.filterSubscriptions(searchQuery, selectedCycle).map { item ->
            val paymentDate = item.nextPaymentOnOrAfter(today)
            if (paymentDate != item.nextPaymentDate) advancedPaymentDateIds.add(item.id)
            item.copy(nextPaymentDate = paymentDate)
        }.sortedByNextPayment()
        _listState.value = SubscriptionListState(
            items = visibleItems,
            monthlyTotalYen = monthlyTotalYen(visibleItems),
            totalCount = items.size,
            searchQuery = searchQuery,
            selectedCycle = selectedCycle,
            advancedPaymentDateIds = advancedPaymentDateIds,
        )
    }

    /** 追加画面を開く。 */
    fun startAdd() {
        _screen.value = SubscriptionScreen.Form(editingId = null, form = draftStore.load() ?: SubscriptionForm())
    }

    /** 編集画面を開く。id が見つからなければ何もしない。 */
    fun startEdit(id: Long) {
        val target = repository.findById(id) ?: return
        _screen.value = SubscriptionScreen.Form(editingId = id, form = SubscriptionForm.from(target))
    }

    fun onNameChange(value: String) = updateForm { form, errors ->
        form.copy(name = value) to errors.copy(name = null)
    }

    fun onAmountChange(value: String) = updateForm { form, errors ->
        form.copy(amount = value) to errors.copy(amount = null)
    }

    fun onCycleChange(value: BillingCycle) = updateForm { form, errors ->
        form.copy(cycle = value) to errors
    }

    fun onNextPaymentDateChange(value: String) = updateForm { form, errors ->
        form.copy(nextPaymentDate = value) to errors.copy(nextPaymentDate = null)
    }

    fun onPaymentMethodChange(value: String) = updateForm { form, errors ->
        form.copy(paymentMethod = value) to errors.copy(paymentMethod = null)
    }

    /**
     * 下書きを検証して保存する。成功したら一覧に戻り true を返す。
     * 検証エラーなどで保存できなければフォームにエラーを設定して false を返す。
     */
    fun save(): Boolean {
        val current = _screen.value as? SubscriptionScreen.Form ?: return false
        if (current.isDeleteConfirmVisible) return false
        return when (val result = SubscriptionFormValidator.validate(current.form)) {
            is SubscriptionValidationResult.Invalid -> {
                _screen.value = current.copy(errors = result.errors, generalError = null)
                false
            }

            is SubscriptionValidationResult.Valid -> {
                val editingId = current.editingId
                val saved = if (editingId == null) {
                    repository.add(result.input)
                    draftStore.clear()
                    true
                } else {
                    repository.update(result.input.toSubscription(editingId))
                }
                if (saved) {
                    returnToList()
                } else {
                    _screen.value = current.copy(
                        errors = SubscriptionFormErrors(),
                        generalError = "編集対象のサブスクが見つかりませんでした",
                    )
                }
                saved
            }
        }
    }

    /** 編集中のサブスクの削除確認を開く。 */
    fun requestDelete() {
        val current = _screen.value as? SubscriptionScreen.Form ?: return
        if (!current.isEditing) return
        _screen.value = current.copy(isDeleteConfirmVisible = true)
    }

    /** 下書きを残して削除確認を閉じる。 */
    fun dismissDelete() {
        val current = _screen.value as? SubscriptionScreen.Form ?: return
        _screen.value = current.copy(isDeleteConfirmVisible = false)
    }

    /** 確認中のサブスクを削除する。成功したら一覧に戻り true を返す。 */
    fun confirmDelete(): Boolean {
        val current = _screen.value as? SubscriptionScreen.Form ?: return false
        val editingId = current.editingId ?: return false
        if (!current.isDeleteConfirmVisible) return false

        val deleted = repository.delete(editingId)
        if (deleted) {
            returnToList()
        } else {
            _screen.value = current.copy(
                isDeleteConfirmVisible = false,
                generalError = "削除対象のサブスクが見つかりませんでした",
            )
        }
        return deleted
    }

    /** 削除確認が開いていれば確認だけ閉じ、それ以外は一覧へ戻る。 */
    fun back() {
        val current = _screen.value
        if (current is SubscriptionScreen.Form && current.isDeleteConfirmVisible) {
            dismissDelete()
        } else {
            cancel()
        }
    }

    /** 保存せずに一覧へ戻る。 */
    fun cancel() {
        val current = _screen.value
        if (current is SubscriptionScreen.Form && !current.isEditing) draftStore.clear()
        returnToList()
    }

    private fun returnToList() {
        refreshToday()
        _screen.value = SubscriptionScreen.List
    }

    override fun onCleared() {
        registration.remove()
    }

    private inline fun updateForm(
        transform: (SubscriptionForm, SubscriptionFormErrors) -> Pair<SubscriptionForm, SubscriptionFormErrors>,
    ) {
        val updated = _screen.updateAndGet { screen ->
            if (screen !is SubscriptionScreen.Form) return@updateAndGet screen
            val (form, errors) = transform(screen.form, screen.errors)
            screen.copy(form = form, errors = errors)
        }
        if (updated is SubscriptionScreen.Form && !updated.isEditing) draftStore.save(updated.form)
    }
}
