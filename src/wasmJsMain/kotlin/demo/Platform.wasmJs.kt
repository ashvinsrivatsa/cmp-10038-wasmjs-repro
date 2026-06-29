@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package demo

import kotlin.js.definedExternally
import kotlin.js.js

actual val platformName: String = "Web (Wasm)"

actual fun hostZoneId(): String = jsResolvedTimeZone()

private fun jsResolvedTimeZone(): String = js("Intl.DateTimeFormat().resolvedOptions().timeZone")

// Mirrors material3's PlatformDateFormat.web.kt exactly: build a JS Date from the UTC millis and
// call toLocaleDateString WITHOUT setting options.timeZone, so the Intl formatter renders in the
// browser's local zone. The external Date subset below is copied (trimmed) from that same file.
actual fun platformFormatMonthYear(utcMillis: Long): String {
    val jsDate = Date(utcMillis.toDouble())
    return jsDate.toLocaleDateString(
        locales = "en-US",
        options = dateLocaleOptions {
            // NOTE: deliberately no `timeZone = "UTC"` here — that omission IS the bug.
            month = "long"
            year = "numeric"
        },
    )
}

private external class Date {
    constructor(milliseconds: Double)
    fun toLocaleDateString(locales: String, options: LocaleOptions = definedExternally): String

    interface LocaleOptions {
        var timeZone: String?
        var month: String?
        var year: String?
    }
}

private fun emptyLocaleOptions(): Date.LocaleOptions = js("new Object()")

private inline fun dateLocaleOptions(init: Date.LocaleOptions.() -> Unit): Date.LocaleOptions {
    val result = emptyLocaleOptions()
    init(result)
    return result
}
