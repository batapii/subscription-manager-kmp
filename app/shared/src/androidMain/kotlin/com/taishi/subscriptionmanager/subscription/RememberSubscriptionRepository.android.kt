package com.taishi.subscriptionmanager.subscription

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun rememberKeyValueStore(): KeyValueStore {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        PreferencesStore(context)
    }
}

private class PreferencesStore(context: Context) : KeyValueStore {
    private val preferences: SharedPreferences by lazy {
        context.getSharedPreferences("subscription_manager", Context.MODE_PRIVATE)
    }

    override fun getString(key: String): String? = preferences.getString(key, null)

    override fun putString(key: String, value: String) {
        preferences.edit().putString(key, value).apply()
    }

    override fun remove(key: String) {
        preferences.edit().remove(key).apply()
    }
}
