package com.taishi.subscriptionmanager.subscription

interface KeyValueStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
    fun remove(key: String)
}

class InMemoryKeyValueStore : KeyValueStore {
    private val values = mutableMapOf<String, String>()

    override fun getString(key: String): String? = values[key]

    override fun putString(key: String, value: String) {
        values[key] = value
    }

    override fun remove(key: String) {
        values.remove(key)
    }
}

const val SUBSCRIPTIONS_KEY = "subscription_manager.subscriptions"

/** メインスレッド用。読み込み例外時はこのインスタンスをメモリ専用にする。 */
class PersistentSubscriptionRepository(
    store: KeyValueStore,
    key: String = SUBSCRIPTIONS_KEY,
) : SubscriptionRepository by openRepository(store, key)

private fun openRepository(store: KeyValueStore, key: String): SubscriptionRepository {
    val raw = runCatching { store.getString(key) }.getOrElse {
        return InMemorySubscriptionRepository()
    }
    val initial = SubscriptionCodec.decodeOrNull(raw)
    var pendingBackup = if (initial == null) raw else null
    return InMemorySubscriptionRepository(initial ?: SubscriptionSnapshot()) { snapshot ->
        // 退避に失敗した場合は上書きせず、次の変更時に退避から再試行する。
        runCatching {
            pendingBackup?.let {
                store.putString("$key.backup", it)
                pendingBackup = null
            }
            store.putString(key, SubscriptionCodec.encode(snapshot))
        }.getOrDefault(Unit)
    }
}
