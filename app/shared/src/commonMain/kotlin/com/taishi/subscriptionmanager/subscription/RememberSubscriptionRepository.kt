package com.taishi.subscriptionmanager.subscription

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
internal expect fun rememberKeyValueStore(): KeyValueStore

@Composable
internal fun subscriptionViewModel(): SubscriptionViewModel {
    val store = rememberKeyValueStore()
    return viewModel {
        SubscriptionViewModel(
            repository = PersistentSubscriptionRepository(store),
            draftStore = PersistentSubscriptionDraftStore(store),
        )
    }
}
