package com.taishi.subscriptionmanager.subscription

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class InMemorySubscriptionRepositoryTest {

    private fun input(name: String) =
        SubscriptionInput(name, 1000, BillingCycle.MONTHLY, SimpleDate(2026, 12, 25))

    @Test
    fun 追加と更新で支払い方法が保持される() {
        val repo = InMemorySubscriptionRepository()
        val item = repo.add(input("動画配信").copy(paymentMethod = "口座振替"))
        assertEquals("口座振替", repo.findById(item.id)?.paymentMethod)

        assertTrue(repo.update(item.copy(paymentMethod = "クレジットカード")))
        assertEquals("クレジットカード", repo.findById(item.id)?.paymentMethod)
    }

    @Test
    fun addは1から順に採番する() {
        val repo = InMemorySubscriptionRepository()
        val a = repo.add(input("A"))
        val b = repo.add(input("B"))
        assertEquals(1, a.id)
        assertEquals(2, b.id)
        assertEquals(listOf(a, b), repo.getAll())
        assertEquals(b, repo.findById(2))
    }

    @Test
    fun 初期データがあればその最大idの次から採番する() {
        val repo = InMemorySubscriptionRepository(listOf(input("既存").toSubscription(10)))
        assertEquals(11, repo.add(input("新規")).id)
    }

    @Test
    fun updateは既存idを置き換える() {
        val repo = InMemorySubscriptionRepository()
        val a = repo.add(input("A"))
        val b = repo.add(input("B"))
        val edited = a.copy(name = "A改", amountYen = 2000, cycle = BillingCycle.YEARLY)

        assertTrue(repo.update(edited))
        assertEquals(listOf(edited, b), repo.getAll()) // 順序は変わらない
    }

    @Test
    fun updateは存在しないidならfalseで何も変えない() {
        val repo = InMemorySubscriptionRepository()
        val a = repo.add(input("A"))
        var notified = 0
        repo.observe { notified++ }

        assertFalse(repo.update(a.copy(id = 99, name = "存在しない")))
        assertEquals(listOf(a), repo.getAll())
        assertNull(repo.findById(99))
        assertEquals(1, notified) // 登録時の 1 回のみ
    }

    @Test
    fun observeは登録時と変更時に通知し解除後は通知しない() {
        val repo = InMemorySubscriptionRepository()
        val received = mutableListOf<List<Subscription>>()
        val registration = repo.observe { received += it }

        val a = repo.add(input("A"))
        repo.update(a.copy(name = "A改"))
        registration.remove()
        repo.add(input("B"))

        assertEquals(3, received.size)
        assertEquals(emptyList(), received[0])
        assertEquals(listOf(a), received[1])
        assertEquals("A改", received[2].single().name)
    }

    @Test
    fun deleteは対象だけを削除し残りの順序を保つ() {
        val repo = InMemorySubscriptionRepository()
        val a = repo.add(input("A"))
        val b = repo.add(input("B"))
        val c = repo.add(input("C"))

        assertTrue(repo.delete(b.id))
        assertNull(repo.findById(b.id))
        assertEquals(listOf(a, c), repo.getAll())
    }

    @Test
    fun deleteは存在しないidならfalseで一覧を変えず通知もしない() {
        val repo = InMemorySubscriptionRepository()
        val a = repo.add(input("A"))
        var notified = 0
        repo.observe { notified++ }

        assertFalse(repo.delete(99))
        assertEquals(listOf(a), repo.getAll())
        assertEquals(1, notified) // 登録時の 1 回のみ
    }

    @Test
    fun deleteは削除後の一覧を通知する() {
        val repo = InMemorySubscriptionRepository()
        val a = repo.add(input("A"))
        val received = mutableListOf<List<Subscription>>()
        repo.observe { received += it }

        repo.delete(a.id)

        assertEquals(listOf(listOf(a), emptyList()), received)
    }

    @Test
    fun 削除後に追加してもidを再利用しない() {
        val repo = InMemorySubscriptionRepository()
        val a = repo.add(input("A"))
        assertTrue(repo.delete(a.id))

        assertEquals(a.id + 1, repo.add(input("B")).id)
    }
}
