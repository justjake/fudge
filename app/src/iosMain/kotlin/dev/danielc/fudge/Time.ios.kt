package dev.danielc.fudge

import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitNanosecond
import platform.Foundation.NSCalendarUnitSecond
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.NSDateComponents
import platform.Foundation.NSTimeZone
import platform.Foundation.timeIntervalSince1970
import platform.Foundation.timeZoneWithAbbreviation

actual fun Timestamp.toEpochMillis(): Long {
    val calendar = NSCalendar.currentCalendar
    calendar.timeZone = NSTimeZone.timeZoneWithAbbreviation("UTC")!!
    val components = NSDateComponents().apply {
        year = this@toEpochMillis.year.toLong()
        month = this@toEpochMillis.month.toLong()
        day = this@toEpochMillis.day.toLong()
        hour = this@toEpochMillis.hour.toLong()
        minute = this@toEpochMillis.minute.toLong()
        second = this@toEpochMillis.second.toLong()
    }
    val date = calendar.dateFromComponents(components) ?: return 0
    return (date.timeIntervalSince1970 * 1000).toLong() + centisecond * 10L
}

actual fun Timestamp.hoursSince(other: Timestamp): Double {
    return (toEpochMillis() - other.toEpochMillis()) / (1000.0 * 60 * 60)
}

actual fun Timestamp.Companion.now(): Timestamp {
    val units = NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay or
        NSCalendarUnitHour or NSCalendarUnitMinute or NSCalendarUnitSecond or NSCalendarUnitNanosecond
    val c = NSCalendar.currentCalendar.components(units, NSDate())
    return Timestamp(
        year = c.year.toInt(),
        month = c.month.toInt(),
        day = c.day.toInt(),
        hour = c.hour.toInt(),
        minute = c.minute.toInt(),
        second = c.second.toInt(),
        centisecond = (c.nanosecond / 10_000_000).toInt(),
    )
}
