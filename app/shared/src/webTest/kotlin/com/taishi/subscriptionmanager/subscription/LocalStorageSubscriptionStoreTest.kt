package com.taishi.subscriptionmanager.subscription

import kotlinx.browser.window
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LocalStorageSubscriptionStoreTest {
    @Test
    fun restoresFromBrowserStorage() {
        val key = "test.subscriptions." + Random.nextLong()
        fun open() = PersistentSubscriptionRepository(LocalStorageSubscriptionStore(), key)
        try {
            val item = open().add(SubscriptionInput("動画🎬", 500, BillingCycle.MONTHLY, SimpleDate(2028, 2, 29)))
            assertEquals(listOf(item), open().getAll())
        } finally {
            window.localStorage.removeItem(key)
        }
    }

    @Test
    fun 指定したキーを削除できる() {
        val key = "test.remove." + Random.nextLong()
        val store = LocalStorageSubscriptionStore()
        try {
            store.putString(key, "動画")
            assertEquals("動画", store.getString(key))
            store.remove(key)
            assertNull(window.localStorage.getItem(key))
        } finally {
            window.localStorage.removeItem(key)
        }
    }

    @Test
    fun 新規下書きをブラウザから復元して削除できる() {
        val key = "test.draft." + Random.nextLong()
        fun open() = PersistentSubscriptionDraftStore(LocalStorageSubscriptionStore(), key)
        try {
            val form = SubscriptionForm(name = "音楽", nextPaymentDate = "2026-")
            open().save(form)
            assertEquals(form, open().load())
            open().clear()
            assertNull(window.localStorage.getItem(key))
        } finally {
            window.localStorage.removeItem(key)
        }
    }
}
