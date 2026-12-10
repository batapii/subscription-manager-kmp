package com.taishi.subscriptionmanager

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
