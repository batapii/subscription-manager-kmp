package com.taishi.subscriptionmanager

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import com.taishi.subscriptionmanager.subscription.observeListResume
import com.taishi.subscriptionmanager.subscription.observePageEvents
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.events.Event
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun pageShow(persisted: Boolean): Event =
    js("new PageTransitionEvent('pageshow', { persisted: persisted })")

class SharedLogicWebTest {
    @Test
    fun refreshesOnlyOnVisibleEventsUntilRemoved() {
        val target = document.createElement("div")
        var hidden = true
        var calls = 0
        val registration = observePageEvents(target, window, { hidden }) { calls++ }
        try {
            target.dispatchEvent(Event("visibilitychange"))
            assertEquals(0, calls)
            hidden = false
            target.dispatchEvent(Event("visibilitychange"))
            assertEquals(1, calls)
        } finally {
            registration.remove()
        }
        target.dispatchEvent(Event("visibilitychange"))
        assertEquals(1, calls)
    }

    @Test
    fun refreshesOnRegistrationFocusAndPersistedPageShowUntilRemoved() {
        val owner = object : LifecycleOwner {
            override val lifecycle = LifecycleRegistry.createUnsafe(this)
        }
        var calls = 0
        val registration = owner.lifecycle.observeListResume { calls++ }
        try {
            assertEquals(1, calls)
            window.dispatchEvent(Event("focus"))
            assertEquals(2, calls)
            window.dispatchEvent(pageShow(false))
            assertEquals(2, calls)
            window.dispatchEvent(pageShow(true))
            assertEquals(3, calls)
        } finally {
            registration.remove()
        }
        window.dispatchEvent(Event("focus"))
        window.dispatchEvent(pageShow(true))
        assertEquals(3, calls)
    }
}
