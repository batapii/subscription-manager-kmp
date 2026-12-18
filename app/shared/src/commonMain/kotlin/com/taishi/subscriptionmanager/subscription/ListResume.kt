package com.taishi.subscriptionmanager.subscription

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

/**
 * Android・iOS では RESUMED 到達時（登録時に RESUMED なら即時）に [refresh] を呼ぶ。
 * Web では登録時と、ページの再表示・フォーカス取得・BFCache からの復帰時に呼ぶ。
 * 一度の復帰で複数回呼ばれることがある。戻り値の remove() で監視を終了する。
 */
internal expect fun Lifecycle.observeListResume(refresh: () -> Unit): ListenerRegistration

internal fun Lifecycle.observeResume(refresh: () -> Unit): ListenerRegistration {
    // 登録時にすでに RESUMED なら ON_RESUME が同期的に届く。
    val observer = LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_RESUME) refresh()
    }
    addObserver(observer)
    return ListenerRegistration { removeObserver(observer) }
}
