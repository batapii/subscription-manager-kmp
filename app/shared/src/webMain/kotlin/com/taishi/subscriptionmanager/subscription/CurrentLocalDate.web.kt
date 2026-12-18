package com.taishi.subscriptionmanager.subscription

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private external class Date : JsAny {
    fun getFullYear(): Int
    fun getMonth(): Int
    fun getDate(): Int
}

internal actual fun currentLocalDate(): SimpleDate {
    val now = Date()
    return SimpleDate(now.getFullYear(), now.getMonth() + 1, now.getDate())
}
