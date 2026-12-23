package com.taishi.subscriptionmanager.subscription

import androidx.lifecycle.Lifecycle

internal actual fun Lifecycle.observeListResume(refresh: () -> Unit): ListenerRegistration =
    observeResume(refresh)
