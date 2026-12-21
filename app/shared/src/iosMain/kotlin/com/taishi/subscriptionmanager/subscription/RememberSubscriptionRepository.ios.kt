package com.taishi.subscriptionmanager.subscription

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSUserDefaults

@Composable
internal actual fun rememberKeyValueStore(): KeyValueStore =
    remember { UserDefaultsStore() }

private class UserDefaultsStore : KeyValueStore {
    override fun getString(key: String): String? = NSUserDefaults.standardUserDefaults.stringForKey(key)

    override fun putString(key: String, value: String) {
        NSUserDefaults.standardUserDefaults.setObject(value, forKey = key)
    }

    override fun remove(key: String) {
        NSUserDefaults.standardUserDefaults.removeObjectForKey(key)
    }
}
