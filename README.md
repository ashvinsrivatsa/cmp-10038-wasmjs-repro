# CMP-10038 — DatePicker timezone divergence repro (Wasm vs JVM)

Minimal, runnable Compose Multiplatform app that demonstrates
[CMP-10038](https://youtrack.jetbrains.com/issue/CMP-10038): on **Web (Wasm/JS)** the Material3
`DatePicker` renders its **month-switcher label** and **selection headline** in the host/browser
timezone instead of UTC, so for any user behind UTC they are **one day early — one month early at a
month boundary** — and disagree with the calendar grid below them. **Desktop (JVM) is correct** in
this version.

The same `DemoApp()` composable runs on both targets; only the platform changes.

## Versions (deliberately pinned)

- Compose Multiplatform **1.11.1**
- Material3 **1.11.0-alpha07**  ← desktop already pins UTC here; web still doesn't
- Kotlin **2.4.0**

These are the versions where the JVM half of CMP-10038 is fixed but the **web half is not**, which
is exactly what this repo shows.

## What it shows

The app seeds the picker with two UTC-midnight instants and states what a correct picker must show:

- displayed month `2026-07-01T00:00:00Z` → dropdown must read **"July 2026"**
- selected day `2026-07-15T00:00:00Z` → headline must read **"Jul 15, 2026"**

It also prints a self-judged **PASS/FAIL** line computed with the *same platform primitive the
DatePicker formats with* (`java.time` at `ZoneOffset.UTC` on JVM; `Date.toLocaleDateString` without a
`timeZone` option on Wasm — see `src/*/kotlin/demo/Platform.*.kt`).

| Target | Month dropdown | Headline | PASS/FAIL |
| --- | --- | --- | --- |
| **Web (Wasm)**, host behind UTC | "June 2026" ❌ | "Jul 14, 2026" ❌ | FAIL |
| **Desktop (JVM)** | "July 2026" ✅ | "Jul 15, 2026" ✅ | PASS |

(The calendar grid and the stored `selectedDateMillis` are correct on both — only the formatted text
is wrong on web.)

## Run

Web (serves on http://localhost:8080):

```sh
./gradlew wasmJsBrowserDevelopmentRun
```

Desktop:

```sh
./gradlew run
```

To see the bug you must be in a timezone behind UTC (e.g. `America/Chicago`). On the web target the
zone follows the browser/OS; there is no in-app override.

## Root cause

`material3` `PlatformDateFormat.web.kt` `formatWithSkeleton` / `formatWithPattern` call
`Date(utcTimeMillis).toLocaleDateString(locale, options)` without ever setting
`options.timeZone = "UTC"`, so `Intl` renders in the host zone. The fix is to set that option (the
external `Date.LocaleOptions` interface already declares the field). Desktop's
`PlatformDateFormat.desktop.kt` already formats at `ZoneOffset.UTC`, which is why JVM is correct here.
