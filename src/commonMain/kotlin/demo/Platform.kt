package demo

/** A short label for the running target, e.g. "Desktop (JVM)" or "Web (Wasm)". */
expect val platformName: String

/** The host/browser IANA timezone id (e.g. "America/Chicago") — what makes the bug visible. */
expect fun hostZoneId(): String

/**
 * Format a UTC-anchored instant as "month-long year" using the SAME platform primitive Material3's
 * `PlatformDateFormat.<target>` uses internally. This is what makes the demo's PASS/FAIL line track
 * the real DatePicker's behavior:
 *   - JVM mirrors material3 1.11.0-alpha07's desktop formatter, which pins UTC  → "July 2026".
 *   - Wasm mirrors material3's web formatter, which calls toLocaleDateString WITHOUT a timeZone
 *     option, so it renders in the host zone → "June 2026" for a host behind UTC.
 */
expect fun platformFormatMonthYear(utcMillis: Long): String
