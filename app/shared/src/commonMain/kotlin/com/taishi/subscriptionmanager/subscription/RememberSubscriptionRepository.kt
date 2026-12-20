package com.taishi.subscriptionmanager.subscription

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
internal expect fun rememberSubscriptionRepository(): SubscriptionRepository

@Composable
internal fun subscriptionViewModel(): SubscriptionViewModel {
    val repository = rememberSubscriptionRepository()
    return viewModel { SubscriptionViewModel(repository) }
}
