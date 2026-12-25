@file:OptIn(ExperimentalMaterial3Api::class)

package com.taishi.subscriptionmanager.subscription

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * サブスク管理のルート。ViewModel の画面状態に応じて一覧とフォームを切り替える。
 * ViewModel は ViewModelStoreOwner（Android では Activity）に保持されるので、画面回転でも残る。
 */
@Composable
fun SubscriptionApp(
    viewModel: SubscriptionViewModel = subscriptionViewModel(),
) {
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val listState by viewModel.listState.collectAsStateWithLifecycle()

    when (val current = screen) {
        SubscriptionScreen.List -> {
            val lifecycle = LocalLifecycleOwner.current.lifecycle
            DisposableEffect(viewModel, lifecycle) {
                val registration = lifecycle.observeListResume(viewModel::refreshToday)
                onDispose { registration.remove() }
            }
            SubscriptionListScreen(
                state = listState,
                onAddClick = viewModel::startAdd,
                onItemClick = viewModel::startEdit,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onCycleFilterChange = viewModel::onCycleFilterChange,
                onClearFilters = viewModel::clearFilters,
            )
        }

        is SubscriptionScreen.Form -> {
            // フォーム画面での「戻る」は一覧に戻す（アプリを閉じない）
            PlatformBackHandler(enabled = true, onBack = viewModel::back)
            SubscriptionFormScreen(
                state = current,
                onNameChange = viewModel::onNameChange,
                onAmountChange = viewModel::onAmountChange,
                onCycleChange = viewModel::onCycleChange,
                onNextPaymentDateChange = viewModel::onNextPaymentDateChange,
                onPaymentMethodChange = viewModel::onPaymentMethodChange,
                onSave = { viewModel.save() },
                onDeleteClick = viewModel::requestDelete,
                onDeleteConfirm = { viewModel.confirmDelete() },
                onDeleteDismiss = viewModel::dismissDelete,
                onCancel = viewModel::cancel,
            )
        }
    }
}

/** 一覧画面。 */
@Composable
fun SubscriptionListScreen(
    state: SubscriptionListState,
    onAddClick: () -> Unit,
    onItemClick: (Long) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCycleFilterChange: (BillingCycle?) -> Unit,
    onClearFilters: () -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("サブスク一覧") }) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                modifier = Modifier.semantics { contentDescription = "サブスクを追加" },
            ) {
                Text("＋", style = MaterialTheme.typography.headlineSmall)
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(),
            // FAB に最後の行が隠れないよう下に余白を取る
            contentPadding = PaddingValues(bottom = 88.dp),
            verticalArrangement = if (state.items.isEmpty()) CenterEmptyState else Arrangement.Top,
        ) {
            item(key = "monthlyTotal") {
                MonthlyTotalCard(
                    totalYen = state.monthlyTotalYen,
                    title = if (state.isFiltered) {
                        "絞り込み月額合計（${state.items.size} / ${state.totalCount}件）"
                    } else {
                        "月額合計（${state.items.size}件）"
                    },
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                )
            }
            if (state.totalCount > 0 || state.isFiltered) {
                item(key = "filters") {
                    SubscriptionFilters(state, onSearchQueryChange, onCycleFilterChange)
                }
            }
            if (state.totalCount == 0) {
                item(key = "empty") {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "まだサブスクが登録されていません。\n右下の「＋」から追加してください。",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else if (state.items.isEmpty()) {
                item(key = "noMatches") {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("条件に一致するサブスクがありません。")
                        TextButton(onClick = onClearFilters) { Text("絞り込みを解除") }
                    }
                }
            } else {
                items(state.items, key = { it.id }) { item ->
                    SubscriptionRow(
                        item = item,
                        isPaymentDateAdvanced = state.isPaymentDateAdvanced(item.id),
                        onClick = { onItemClick(item.id) },
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

/** 全項目が収まるときだけ、末尾の空状態をヘッダー下の空き領域の中央に置く。 */
private object CenterEmptyState : Arrangement.Vertical {
    override fun Density.arrange(totalSize: Int, sizes: IntArray, outPositions: IntArray) {
        var top = 0
        for (index in sizes.indices) {
            outPositions[index] = top
            top += sizes[index]
        }
        if (sizes.isNotEmpty()) {
            outPositions[sizes.lastIndex] += (totalSize - top).coerceAtLeast(0) / 2
        }
    }
}

@Composable
private fun SubscriptionFilters(
    state: SubscriptionListState,
    onSearchQueryChange: (String) -> Unit,
    onCycleFilterChange: (BillingCycle?) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("名前・支払い方法で検索") },
            trailingIcon = if (state.searchQuery.isNotEmpty()) {
                { TextButton(onClick = { onSearchQueryChange("") }) { Text("クリア") } }
            } else {
                null
            },
        )
        val cycles = listOf(null, BillingCycle.MONTHLY, BillingCycle.YEARLY, BillingCycle.WEEKLY)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            cycles.forEachIndexed { index, cycle ->
                SegmentedButton(
                    selected = state.selectedCycle == cycle,
                    onClick = { onCycleFilterChange(cycle) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = cycles.size),
                ) {
                    Text(cycle?.label ?: "すべて")
                }
            }
        }
    }
}

@Composable
private fun MonthlyTotalCard(totalYen: Long, title: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(formatYen(totalYen), style = MaterialTheme.typography.headlineMedium)
            Text(
                "年額は÷12、週額は×52÷12 で月額に換算しています",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun SubscriptionRow(
    item: Subscription,
    isPaymentDateAdvanced: Boolean,
    onClick: () -> Unit,
) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        supportingContent = {
            Column {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("次回支払日: ${item.nextPaymentDate}")
                    if (isPaymentDateAdvanced) {
                        Surface(
                            modifier = Modifier.clearAndSetSemantics {
                                contentDescription = "登録した支払日を過ぎたため次回支払日を進めて表示"
                            },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ) {
                            Text(
                                "繰越表示",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
                if (item.paymentMethod.isNotBlank()) {
                    Text("支払い方法: ${item.paymentMethod}")
                }
            }
        },
        trailingContent = {
            Column(horizontalAlignment = Alignment.End) {
                Text("${item.cycle.label} ${formatYen(item.amountYen)}", style = MaterialTheme.typography.bodyLarge)
                if (item.cycle != BillingCycle.MONTHLY) {
                    Text(
                        "月あたり 約" + formatYen(item.monthlyEquivalentYen()),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
    ) {
        Text(item.name)
    }
}

/** 追加・編集フォーム画面（共通）。 */
@Composable
fun SubscriptionFormScreen(
    state: SubscriptionScreen.Form,
    onNameChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onCycleChange: (BillingCycle) -> Unit,
    onNextPaymentDateChange: (String) -> Unit,
    onPaymentMethodChange: (String) -> Unit,
    onSave: () -> Unit,
    onDeleteClick: () -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit,
    onCancel: () -> Unit,
) {
    val form = state.form
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    if (showDatePicker) {
        val initialDate = remember { SimpleDate.parse(form.nextPaymentDate.trim()) ?: currentLocalDate() }
        val picker = rememberDatePickerState(
            initialSelectedDateMillis = initialDate.toEpochMillisUtc(),
            yearRange = SimpleDate.MIN_YEAR..SimpleDate.MAX_YEAR,
        )
        val selectedMillis = picker.selectedDateMillis
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    enabled = selectedMillis != null,
                    onClick = {
                        if (selectedMillis != null) {
                            onNextPaymentDateChange(SimpleDate.fromEpochMillisUtc(selectedMillis).toString())
                            showDatePicker = false
                        }
                    },
                ) { Text("決定") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("キャンセル") }
            },
        ) {
            DatePicker(state = picker)
        }
    }
    if (state.isDeleteConfirmVisible) {
        AlertDialog(
            onDismissRequest = onDeleteDismiss,
            title = { Text("サブスクを削除") },
            text = { Text("「${state.originalName}」を削除しますか？この操作は取り消せません。") },
            confirmButton = {
                TextButton(onClick = onDeleteConfirm) {
                    Text("削除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = onDeleteDismiss) { Text("キャンセル") }
            },
        )
    }

    val errors = state.errors
    Scaffold(
        topBar = { TopAppBar(title = { Text(if (state.isEditing) "サブスクを編集" else "サブスクを追加") }) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = form.name,
                onValueChange = onNameChange,
                label = { Text("名前") },
                singleLine = true,
                isError = errors.name != null,
                supportingText = errors.name?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = form.amount,
                onValueChange = onAmountChange,
                label = { Text("金額（円）") },
                singleLine = true,
                isError = errors.amount != null,
                supportingText = errors.amount?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            Text("支払い周期", style = MaterialTheme.typography.labelLarge)
            val cycles = BillingCycle.entries
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                cycles.forEachIndexed { index, cycle ->
                    SegmentedButton(
                        selected = form.cycle == cycle,
                        onClick = { onCycleChange(cycle) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = cycles.size),
                        label = { Text(cycle.label) },
                    )
                }
            }
            OutlinedTextField(
                value = form.nextPaymentDate,
                onValueChange = onNextPaymentDateChange,
                label = { Text("次回支払日") },
                trailingIcon = {
                    TextButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.semantics { contentDescription = "次回支払日をカレンダーから選択" },
                    ) { Text("選択") }
                },
                placeholder = { Text("例: 2026-12-31") },
                singleLine = true,
                isError = errors.nextPaymentDate != null,
                supportingText = { Text(errors.nextPaymentDate ?: "yyyy-MM-dd 形式で入力") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = form.paymentMethod,
                onValueChange = onPaymentMethodChange,
                label = { Text("支払い方法（任意）") },
                placeholder = { Text("例: クレジットカード / 口座振替") },
                singleLine = true,
                isError = errors.paymentMethod != null,
                supportingText = { Text(errors.paymentMethod ?: "未入力でも保存できます") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )
            state.generalError?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
            ) {
                OutlinedButton(onClick = onCancel) { Text("キャンセル") }
                Button(onClick = onSave) { Text("保存") }
            }
            if (state.isEditing) {
                TextButton(onClick = onDeleteClick) {
                    Text("削除", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
