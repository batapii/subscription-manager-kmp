package com.taishi.subscriptionmanager.subscription

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * 戻る操作（Android の戻るボタン・ジェスチャ等）を横取りする Composable の型。
 * enabled が true の間、戻る操作で onBack を呼ぶ。
 */
typealias BackHandlerContent = @Composable (enabled: Boolean, onBack: () -> Unit) -> Unit

/**
 * プラットフォームの戻る操作ハンドラ。既定は何もしない。
 *
 * :app:shared のコンパイル時依存には Compose の BackHandler（ui-backhandler）も
 * androidx.activity も含まれないため、新しい依存を増やさないよう、
 * activity-compose を持つ :app:androidApp 側から androidx.activity.compose.BackHandler を差し込む。
 */
val LocalPlatformBackHandler = staticCompositionLocalOf<BackHandlerContent> { { _, _ -> } }

/** 現在のプラットフォームの戻る操作ハンドラを登録する。 */
@Composable
fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    LocalPlatformBackHandler.current(enabled, onBack)
}
