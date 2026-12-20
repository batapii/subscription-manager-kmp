package com.taishi.subscriptionmanager.subscription

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SubscriptionPersistenceTest {
    private val input = SubscriptionInput("動画", 500, BillingCycle.MONTHLY, SimpleDate(2028, 2, 29))
    private val row = "4\t動画\t500\tMONTHLY\t2028-02-29\t"

    private fun seeded(raw: String) = InMemoryKeyValueStore().apply {
        putString(SUBSCRIPTIONS_KEY, raw)
    }

    @Test
    fun roundTrip() {
        val special = "日本語🍣\t\n\r\\n\\\\\u0001"
        val items = listOf(input.toSubscription(4), input.copy(name = special, paymentMethod = special).toSubscription(7))
        for (snapshot in listOf(SubscriptionSnapshot(), SubscriptionSnapshot(items, 99))) {
            assertEquals(snapshot, SubscriptionCodec.decode(SubscriptionCodec.encode(snapshot)))
        }
        assertEquals(1L, SubscriptionCodec.decode("v1\t-2").nextId)
        assertEquals(5L, PersistentSubscriptionRepository(seeded("v1\t2\n$row")).add(input).id)
    }

    @Test
    fun rejectsEntireCorruptSnapshot() {
        val invalid = listOf(
            "", "v2\t9\n$row", "v1\tx", "v1\t9\n$row\n$row", "v1\t9\n$row\nbad",
            "v1\t9\n4\t動画", "v1\t9\n$row\t", "v1\t9\n$row\\q", "v1\t9\n$row\\",
        ) + listOf(
            row.replace("02-29", "02-30"), row.replace("MONTHLY", "BAD"),
            row.replace("500", "-1"), row.replace("500", "0"), row.replace("500", "x"),
            row.replace("4", "0"), row.replace("4", "x"),
        ).map { "v1\t9\n$it" }
        for (text in invalid) assertEquals(SubscriptionSnapshot(), SubscriptionCodec.decode(text), text)
    }

    @Test
    fun restoresChangesAndDoesNotReuseDeletedId() {
        val store = InMemoryKeyValueStore()
        fun open() = PersistentSubscriptionRepository(store)
        val item = open().add(input)
        assertEquals(item, open().findById(item.id))
        val edited = item.copy(paymentMethod = "カード")
        assertTrue(open().update(edited))
        assertEquals(listOf(edited), open().getAll())
        assertTrue(open().delete(item.id))
        assertTrue(open().getAll().isEmpty())
        assertEquals(item.id + 1, open().add(input).id)
    }

    @Test
    fun storeFailuresDoNotInterruptNotifications() {
        val raw = "v1\t9\n$row"
        val store = seeded(raw)
        val repository = PersistentSubscriptionRepository(object : KeyValueStore by store {
            override fun getString(key: String): String = error("read")
        })
        val events = mutableListOf<List<Subscription>>()
        val listener = repository.observe { events.add(it) }
        val item = repository.add(input)
        val edited = item.copy(name = "音楽")
        assertTrue(repository.update(edited))
        assertTrue(repository.delete(item.id))
        assertFalse(repository.delete(item.id))
        assertFalse(repository.update(item))
        listener.remove()
        repository.add(input)
        assertEquals(listOf(emptyList(), listOf(item), listOf(edited), emptyList()), events)

        assertEquals(raw, store.getString(SUBSCRIPTIONS_KEY))
    }

    @Test
    fun backsUpUnreadableDataOnceBeforeSaving() {
        val backup = "$SUBSCRIPTIONS_KEY.backup"
        for (raw in listOf("v2\t9\n$row", "v1\t9\n$row\nbad")) {
            val store = seeded(raw)
            val writes = mutableListOf<String>()
            val repo = PersistentSubscriptionRepository(object : KeyValueStore by store {
                override fun putString(key: String, value: String) {
                    writes += key
                    store.putString(key, value)
                }
            })
            assertTrue(repo.getAll().isEmpty())
            assertTrue(writes.isEmpty())
            val items = listOf(repo.add(input), repo.add(input))
            assertEquals(listOf(backup, SUBSCRIPTIONS_KEY, SUBSCRIPTIONS_KEY), writes)
            assertEquals(raw, store.getString(backup))
            assertEquals(items, PersistentSubscriptionRepository(store).getAll())
        }
    }

    @Test
    fun retriesBackupAndSavesAllChangesAfterWriteFailure() {
        val store = seeded("bad")
        var failingKey = "$SUBSCRIPTIONS_KEY.backup"
        val repo = PersistentSubscriptionRepository(object : KeyValueStore by store {
            override fun putString(key: String, value: String) {
                if (key == failingKey) error("write")
                store.putString(key, value)
            }
        })
        val first = repo.add(input)
        assertEquals("bad", store.getString(SUBSCRIPTIONS_KEY))
        failingKey = SUBSCRIPTIONS_KEY
        val second = repo.add(input)
        assertEquals("bad", store.getString("$SUBSCRIPTIONS_KEY.backup"))
        assertEquals("bad", store.getString(SUBSCRIPTIONS_KEY))
        failingKey = ""
        val third = repo.add(input)
        assertEquals(listOf(first, second, third), PersistentSubscriptionRepository(store).getAll())
    }

    @Test
    fun restoresExhaustedIdsWithoutOverflow() {
        val last = Long.MAX_VALUE - 1
        val store = seeded("v1\t$last\n$row")
        val created = PersistentSubscriptionRepository(store).add(input)
        assertEquals(last, created.id)
        val saved = store.getString(SUBSCRIPTIONS_KEY)
        assertEquals(Long.MAX_VALUE, SubscriptionCodec.decode(saved).nextId)
        val restored = PersistentSubscriptionRepository(store)
        assertFailsWith<IllegalStateException> { restored.add(input) }
        assertEquals(listOf(input.toSubscription(4), created), restored.getAll())
        assertEquals(saved, store.getString(SUBSCRIPTIONS_KEY))
        val maxItem = input.toSubscription(Long.MAX_VALUE)
        val snapshot = SubscriptionSnapshot(listOf(maxItem), Long.MAX_VALUE)
        assertEquals(snapshot, SubscriptionCodec.decodeOrNull(SubscriptionCodec.encode(snapshot)))
    }

    @Test
    fun controlEscapes() {
        val special = "\u0000\u0001\u000b\u001f\u007f\u0085\\u0000"
        val item = input.copy(name = special, paymentMethod = special).toSubscription(4)
        val snapshot = SubscriptionSnapshot(listOf(item), 5)
        val encoded = SubscriptionCodec.encode(snapshot)
        assertFalse(encoded.any { it.isISOControl() && it != '\t' && it != '\n' })
        assertEquals(snapshot, SubscriptionCodec.decodeOrNull(encoded))
        for (suffix in listOf("\\u", "\\u001", "\\u00xz", "\\u+123")) {
            assertNull(SubscriptionCodec.decodeOrNull("v1\t9\n$row$suffix"))
        }
        assertEquals(SubscriptionSnapshot(), SubscriptionCodec.decodeOrNull(null))
        assertEquals(SubscriptionSnapshot(), SubscriptionCodec.decodeOrNull(""))
    }
}
