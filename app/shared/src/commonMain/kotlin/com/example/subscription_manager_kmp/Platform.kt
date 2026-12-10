package com.example.subscription_manager_kmp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
