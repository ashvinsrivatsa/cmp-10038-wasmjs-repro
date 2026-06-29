package demo

import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

actual val platformName: String = "Desktop (JVM)"

actual fun hostZoneId(): String = java.time.ZoneId.systemDefault().id

// Mirrors material3 1.11.0-alpha07's PlatformDateFormat.desktop.kt, which formats the UTC millis at
// ZoneOffset.UTC — the fix that landed on the JVM side (CMP-10038 reported the older SimpleDateFormat
// path that used the system zone). Result: correct regardless of host zone.
private val monthYear = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US)

actual fun platformFormatMonthYear(utcMillis: Long): String =
    monthYear.format(Instant.ofEpochMilli(utcMillis).atOffset(ZoneOffset.UTC))
