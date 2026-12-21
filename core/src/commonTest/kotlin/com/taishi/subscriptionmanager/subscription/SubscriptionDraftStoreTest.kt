package com.taishi.subscriptionmanager.subscription

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class SubscriptionDraftStoreTest {
    @Test
    fun 特殊文字を含む入力途中の値を一行で往復できる() {
        val form = SubscriptionForm("音楽\\\t", "1\n2", BillingCycle.YEARLY, "2026\r", "\u0000\u001f")
        val text = SubscriptionDraftCodec.encode(form)
        assertFalse('\n' in text || '\r' in text)
        assertEquals(6, text.split('\t').size)
        assertEquals(form, SubscriptionDraftCodec.decodeOrNull(text))
    }

    @Test
    fun 未保存や不正な下書きは復元しない() {
        val valid = "v1\t動画\t12\tMONTHLY\t2026\tカード"
        for (text in listOf(
            null, "", "破損", valid.replace("v1", "v2"), valid.replace("MONTHLY", "不明"),
            "$valid\r", "$valid\n", "$valid\t", valid.substringBeforeLast('\t'),
            "$valid\\", "$valid\\q", "$valid\\u00zz",
        )) {
            assertNull(SubscriptionDraftCodec.decodeOrNull(text), text)
        }
    }

    @Test
    fun 下書きを復元でき明示的なクリアと空フォームでキーが消える() {
        val store = InMemoryKeyValueStore()
        fun open() = PersistentSubscriptionDraftStore(store)
        val form = SubscriptionForm(name = "音楽")
        open().save(form)
        assertEquals(form, open().load())
        open().clear()
        assertNull(store.getString(SUBSCRIPTION_ADD_DRAFT_KEY))
        open().save(form)
        open().save(SubscriptionForm())
        assertNull(store.getString(SUBSCRIPTION_ADD_DRAFT_KEY))
    }

    @Test
    fun ストレージの各操作が失敗しても例外を伝播しない() {
        val store = FailingKeyValueStore().apply {
            failRead = true
            failWrite = true
            failRemove = true
        }
        val drafts = PersistentSubscriptionDraftStore(store)
        assertNull(drafts.load())
        drafts.save(SubscriptionForm(name = "動画"))
        drafts.clear()
    }

    @Test
    fun 削除失敗中は古い下書きを復元せず復旧後の読み込みで削除する() {
        val store = FailingKeyValueStore()
        val drafts = PersistentSubscriptionDraftStore(store)
        val form = SubscriptionForm(name = "動画")
        drafts.save(form)
        store.failRemove = true
        drafts.clear()

        assertNull(drafts.load())
        assertEquals(SubscriptionDraftCodec.encode(form), store.getString(SUBSCRIPTION_ADD_DRAFT_KEY))

        store.failRemove = false
        assertNull(drafts.load())
        assertNull(store.getString(SUBSCRIPTION_ADD_DRAFT_KEY))
    }

    @Test
    fun 削除保留中は新しい下書きの保存に成功したときだけ保留を解除する() {
        val store = FailingKeyValueStore()
        val drafts = PersistentSubscriptionDraftStore(store)
        drafts.save(SubscriptionForm(name = "動画"))
        store.failRemove = true
        drafts.save(SubscriptionForm())

        val form = SubscriptionForm(name = "音楽")
        store.failWrite = true
        drafts.save(form)
        assertNull(drafts.load())

        store.failWrite = false
        drafts.save(form)
        store.failRemove = false
        assertEquals(form, drafts.load())
    }

    private class FailingKeyValueStore : KeyValueStore {
        private val store = InMemoryKeyValueStore()
        var failRead = false
        var failWrite = false
        var failRemove = false

        override fun getString(key: String): String? {
            check(!failRead) { "読み込み失敗" }
            return store.getString(key)
        }

        override fun putString(key: String, value: String) {
            check(!failWrite) { "保存失敗" }
            store.putString(key, value)
        }

        override fun remove(key: String) {
            check(!failRemove) { "削除失敗" }
            store.remove(key)
        }
    }
}
