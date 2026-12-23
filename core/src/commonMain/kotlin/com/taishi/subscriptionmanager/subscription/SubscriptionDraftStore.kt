package com.taishi.subscriptionmanager.subscription

const val SUBSCRIPTION_ADD_DRAFT_KEY = "subscription_manager.add_draft"

interface SubscriptionDraftStore {
    fun load(): SubscriptionForm?
    fun save(form: SubscriptionForm)
    fun clear()
}

class InMemorySubscriptionDraftStore : SubscriptionDraftStore {
    private var draft: SubscriptionForm? = null

    override fun load(): SubscriptionForm? = draft

    override fun save(form: SubscriptionForm) {
        draft = form.takeUnless { it == SubscriptionForm() }
    }

    override fun clear() {
        draft = null
    }
}

/** 入力途中の金額や日付も文字列のまま、1 行の TSV に保存する。 */
object SubscriptionDraftCodec {
    fun encode(form: SubscriptionForm): String = listOf(
        "v1",
        SubscriptionCodec.escape(form.name),
        SubscriptionCodec.escape(form.amount),
        form.cycle.name,
        SubscriptionCodec.escape(form.nextPaymentDate),
        SubscriptionCodec.escape(form.paymentMethod),
    ).joinToString("\t")

    fun decodeOrNull(text: String?): SubscriptionForm? {
        if (text.isNullOrEmpty() || '\r' in text || '\n' in text) return null
        val fields = text.split('\t')
        if (fields.size != 6 || fields[0] != "v1") return null
        return SubscriptionForm(
            name = SubscriptionCodec.unescape(fields[1]) ?: return null,
            amount = SubscriptionCodec.unescape(fields[2]) ?: return null,
            cycle = BillingCycle.entries.firstOrNull { it.name == fields[3] } ?: return null,
            nextPaymentDate = SubscriptionCodec.unescape(fields[4]) ?: return null,
            paymentMethod = SubscriptionCodec.unescape(fields[5]) ?: return null,
        )
    }
}

class PersistentSubscriptionDraftStore(
    private val store: KeyValueStore,
    private val key: String = SUBSCRIPTION_ADD_DRAFT_KEY,
) : SubscriptionDraftStore {
    private var pendingClear = false

    override fun load(): SubscriptionForm? {
        // 削除に失敗した下書きは復元せず、削除を再試行する。
        if (pendingClear) {
            clear()
            return null
        }
        return SubscriptionDraftCodec.decodeOrNull(runCatching { store.getString(key) }.getOrNull())
    }

    override fun save(form: SubscriptionForm) {
        if (form == SubscriptionForm()) return clear()
        if (runCatching { store.putString(key, SubscriptionDraftCodec.encode(form)) }.isSuccess) {
            pendingClear = false
        }
    }

    override fun clear() {
        pendingClear = runCatching { store.remove(key) }.isFailure
    }
}
