package com.taishi.subscriptionmanager.subscription

import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate

internal actual fun currentLocalDate(): SimpleDate {
    val calendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)
    val parts = calendar.components(NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay, NSDate())
    return SimpleDate(parts.year.toInt(), parts.month.toInt(), parts.day.toInt())
}
