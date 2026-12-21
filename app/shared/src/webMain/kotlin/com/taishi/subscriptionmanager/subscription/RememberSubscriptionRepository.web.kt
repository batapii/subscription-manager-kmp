package com.taishi.subscriptionmanager.subscription

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.browser.window

@Composable
internal actual fun rememberKeyValueStore(): KeyValueStore =
    remember { LocalStorageSubscriptionStore() }

internal class LocalStorageSubscriptionStore : KeyValueStore {
    override fun getString(key: String): String? = window.localStorage.getItem(key)

    override fun putString(key: String, value: String) {
        window.localStorage.setItem(key, value)
    }

    override fun remove(key: String) {
        window.localStorage.removeItem(key)
    }
}
