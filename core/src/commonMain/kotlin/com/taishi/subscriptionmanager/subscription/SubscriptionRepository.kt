package com.taishi.subscriptionmanager.subscription

/** 変更通知の登録解除用ハンドル。 */
fun interface ListenerRegistration {
    fun remove()
}

/**
 * サブスクの保存先。
 *
 * :core には kotlinx-coroutines の依存が無いため、StateFlow ではなくコールバックで変更を通知する。
 * StateFlow への変換は UI 側（:app:shared の ViewModel）で行う。
 */
interface SubscriptionRepository {
    /** 現在の一覧（追加順）。 */
    fun getAll(): List<Subscription>

    /** id で 1 件取得する。無ければ null。 */
    fun findById(id: Long): Subscription?

    /** 新しい id を採番して追加し、追加したサブスクを返す。 */
    fun add(input: SubscriptionInput): Subscription

    /** 既存の id のサブスクを置き換える。該当 id が無ければ何もせず false を返す。 */
    fun update(subscription: Subscription): Boolean

    /** 該当 id のサブスクを削除して true を返す。無ければ何もせず false を返す。 */
    fun delete(id: Long): Boolean

    /**
     * 一覧の変更を購読する。登録直後に現在の一覧で 1 回呼ばれ、以後は変更のたびに呼ばれる。
     */
    fun observe(listener: (List<Subscription>) -> Unit): ListenerRegistration
}

/**
 * メモリ上だけに保持する実装。アプリを終了すると消える。
 * スレッドセーフではないので、メインスレッドからのみ使うこと。
 */
class InMemorySubscriptionRepository internal constructor(
    initial: SubscriptionSnapshot,
    private val onChange: (SubscriptionSnapshot) -> Unit,
) : SubscriptionRepository {
    constructor(initial: List<Subscription> = emptyList()) : this(
        SubscriptionSnapshot(initial, nextIdAfter(initial.maxOfOrNull { it.id } ?: 0L)),
        {},
    )

    private var items = initial.items
    private var nextId = initial.nextId
    private val listeners = mutableListOf<(List<Subscription>) -> Unit>()

    override fun getAll(): List<Subscription> = items

    override fun findById(id: Long): Subscription? = items.firstOrNull { it.id == id }

    override fun add(input: SubscriptionInput): Subscription {
        check(nextId < Long.MAX_VALUE) { "Subscription IDs exhausted" }
        val created = input.toSubscription(nextId++)
        items = items + created
        notifyListeners()
        return created
    }

    override fun update(subscription: Subscription): Boolean {
        val index = items.indexOfFirst { it.id == subscription.id }
        if (index < 0) return false
        items = items.toMutableList().also { it[index] = subscription }
        notifyListeners()
        return true
    }

    override fun delete(id: Long): Boolean {
        val index = items.indexOfFirst { it.id == id }
        if (index < 0) return false
        items = items.toMutableList().also { it.removeAt(index) }
        notifyListeners()
        return true
    }

    override fun observe(listener: (List<Subscription>) -> Unit): ListenerRegistration {
        listeners += listener
        listener(items)
        return ListenerRegistration { listeners -= listener }
    }

    private fun notifyListeners() {
        onChange(SubscriptionSnapshot(items, nextId))
        // 通知中に登録解除されても問題ないようにコピーしてから回す
        listeners.toList().forEach { it(items) }
    }
}

internal fun nextIdAfter(id: Long): Long = if (id == Long.MAX_VALUE) id else id + 1
