package com.taishi.subscriptionmanager.subscription

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** 一覧画面に表示する内容。 */
data class SubscriptionListState(
    /** 次回支払日の早い順。 */
    val items: List<Subscription> = emptyList(),
    /** 月額換算の合計（円）。 */
    val monthlyTotalYen: Long = 0,
)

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
) : ViewModel() {

    private val _listState = MutableStateFlow(SubscriptionListState())
    val listState: StateFlow<SubscriptionListState> = _listState.asStateFlow()

    private val _screen = MutableStateFlow<SubscriptionScreen>(SubscriptionScreen.List)
    val screen: StateFlow<SubscriptionScreen> = _screen.asStateFlow()

    // 登録時に現在の一覧で 1 回呼ばれるので、初期値もここで入る
    private val registration = repository.observe { items ->
        _listState.value = SubscriptionListState(
            items = items.sortedWith(compareBy({ it.nextPaymentDate }, { it.id })),
            monthlyTotalYen = monthlyTotalYen(items),
        )
    }

    /** 追加画面を開く。 */
    fun startAdd() {
        _screen.value = SubscriptionScreen.Form(editingId = null, form = SubscriptionForm())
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

    /**
     * 下書きを検証して保存する。成功したら一覧に戻り true を返す。
     * 検証エラーなどで保存できなければフォームにエラーを設定して false を返す。
     */
    fun save(): Boolean {
        val current = _screen.value as? SubscriptionScreen.Form ?: return false
        return when (val result = SubscriptionFormValidator.validate(current.form)) {
            is SubscriptionValidationResult.Invalid -> {
                _screen.value = current.copy(errors = result.errors, generalError = null)
                false
            }

            is SubscriptionValidationResult.Valid -> {
                val editingId = current.editingId
                val saved = if (editingId == null) {
                    repository.add(result.input)
                    true
                } else {
                    repository.update(result.input.toSubscription(editingId))
                }
                if (saved) {
                    _screen.value = SubscriptionScreen.List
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

    /** 保存せずに一覧へ戻る（キャンセル・戻る操作）。 */
    fun cancel() {
        _screen.value = SubscriptionScreen.List
    }

    override fun onCleared() {
        registration.remove()
    }

    private inline fun updateForm(
        transform: (SubscriptionForm, SubscriptionFormErrors) -> Pair<SubscriptionForm, SubscriptionFormErrors>,
    ) {
        _screen.update { screen ->
            if (screen !is SubscriptionScreen.Form) return@update screen
            val (form, errors) = transform(screen.form, screen.errors)
            screen.copy(form = form, errors = errors)
        }
    }
}
