package com.taishi.subscriptionmanager.subscription

import androidx.lifecycle.Lifecycle
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.events.Event
import org.w3c.dom.events.EventListener
import org.w3c.dom.events.EventTarget

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
@JsName("document")
private external object documentVisibility : JsAny {
    val hidden: Boolean
}

private external class PageTransitionEvent : Event {
    val persisted: Boolean
}

internal actual fun Lifecycle.observeListResume(refresh: () -> Unit): ListenerRegistration {
    refresh()
    return observePageEvents(document, window, { documentVisibility.hidden }, refresh)
}

// Wasm でも解除時に同じ関数を渡せるよう、登録前に一度だけ変換する。
@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun eventListener(callback: (Event) -> Unit): EventListener = js("callback")

internal fun observePageEvents(
    documentTarget: EventTarget,
    windowTarget: EventTarget,
    isHidden: () -> Boolean,
    refresh: () -> Unit,
): ListenerRegistration {
    val visibility = eventListener { if (!isHidden()) refresh() }
    val focus = eventListener { refresh() }
    val pageShow = eventListener { event ->
        if (event is PageTransitionEvent && event.persisted) refresh()
    }
    documentTarget.addEventListener("visibilitychange", visibility)
    windowTarget.addEventListener("focus", focus)
    windowTarget.addEventListener("pageshow", pageShow)
    return ListenerRegistration {
        documentTarget.removeEventListener("visibilitychange", visibility)
        windowTarget.removeEventListener("focus", focus)
        windowTarget.removeEventListener("pageshow", pageShow)
    }
}
