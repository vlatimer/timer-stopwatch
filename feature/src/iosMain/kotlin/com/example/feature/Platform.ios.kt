package com.example.feature

import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970

/**
 * iOS реализация
 */
actual fun getCurrentTimeMillis(): Long {
    return (NSDate().timeIntervalSince1970 * 1000).toLong()
}
