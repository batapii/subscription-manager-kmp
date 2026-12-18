package com.taishi.subscriptionmanager.subscription

import android.os.Build
import java.time.LocalDate
import java.util.Calendar
import java.util.GregorianCalendar

internal actual fun currentLocalDate(): SimpleDate =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        LocalDate.now().let { SimpleDate(it.year, it.monthValue, it.dayOfMonth) }
    } else {
        GregorianCalendar().run {
            SimpleDate(get(Calendar.YEAR), get(Calendar.MONTH) + 1, get(Calendar.DAY_OF_MONTH))
        }
    }
