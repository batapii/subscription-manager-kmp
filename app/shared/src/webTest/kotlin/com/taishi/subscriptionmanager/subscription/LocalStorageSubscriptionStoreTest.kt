package com.taishi.subscriptionmanager.subscription

import kotlinx.browser.window
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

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
}
