package com.taishi.subscriptionmanager

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import com.taishi.subscriptionmanager.subscription.observeListResume
import kotlin.test.Test
import kotlin.test.assertEquals

class SharedLogicAndroidHostTest {
    @Test
    fun waitsForResumeWhenRegisteredWhileStarted() {
        val owner = object : LifecycleOwner {
            override val lifecycle = LifecycleRegistry.createUnsafe(this)
        }
        val lifecycle = owner.lifecycle
        lifecycle.currentState = Lifecycle.State.STARTED
        var calls = 0
        val registration = lifecycle.observeListResume { calls++ }
        assertEquals(0, calls)
        lifecycle.currentState = Lifecycle.State.RESUMED
        assertEquals(1, calls)
        registration.remove()
    }

    @Test
    fun refreshesOnEntryAndResumeUntilRemoved() {
        val owner = object : LifecycleOwner {
            override val lifecycle = LifecycleRegistry.createUnsafe(this)
        }
        val lifecycle = owner.lifecycle
        lifecycle.currentState = Lifecycle.State.RESUMED
        var calls = 0
        val registration = lifecycle.observeListResume { calls++ }
        assertEquals(1, calls)

        lifecycle.currentState = Lifecycle.State.STARTED
        assertEquals(1, calls)
        lifecycle.currentState = Lifecycle.State.RESUMED
        assertEquals(2, calls)

        registration.remove()
        lifecycle.currentState = Lifecycle.State.STARTED
        lifecycle.currentState = Lifecycle.State.RESUMED
        assertEquals(2, calls)
    }
}
