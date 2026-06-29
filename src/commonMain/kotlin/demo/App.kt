package demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// The two UTC-midnight instants Material3 actually feeds its text formatter:
//   2026-07-01T00:00:00Z — the displayed month's first-of-month (drives the dropdown label)
//   2026-07-15T00:00:00Z — a selected day (drives the headline)
// A month boundary (the 1st) is chosen on purpose: a sub-day host-zone offset then crosses into the
// previous month, so the bug shows up as an unmistakable wrong MONTH, not a subtle wrong day.
const val JULY_1_2026_UTC = 1782864000000L
const val JULY_15_2026_UTC = 1784073600000L

private val Pass = Color(0xFF66BB6A)
private val Fail = Color(0xFFEF5350)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoApp() {
    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier.padding(20.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    "Compose Multiplatform — DatePicker timezone divergence",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    "Platform: $platformName        Host timezone: ${hostZoneId()}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    "Compose 1.11.1 · material3 1.11.0-alpha07 (CMP-10038)",
                    style = MaterialTheme.typography.bodySmall,
                )

                HorizontalDivider()

                Text("Seed (indisputable, expressed in UTC):", fontWeight = FontWeight.Bold)
                Text("- displayed month = 2026-07  ->  the dropdown MUST read \"July 2026\"")
                Text("- selected day    = 2026-07-15  ->  the headline MUST read \"Jul 15, 2026\"")

                // Self-judged check that mirrors the SAME platform primitive the DatePicker uses
                // internally (see Platform.*.kt). Desktop pins UTC (as material3 1.11.0-alpha07 now
                // does) and passes; web calls toLocaleDateString without a timeZone and fails.
                val produced = platformFormatMonthYear(JULY_1_2026_UTC)
                val pass = produced == "July 2026"
                Card {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Platform formatter check  (the same primitive the picker formats with)",
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "format(2026-07-01T00:00:00Z, \"MMMM yyyy\")  =  \"$produced\"",
                            fontFamily = FontFamily.Monospace,
                        )
                        Text(
                            if (pass) "PASS — formatter pinned to UTC" else "FAIL — formatter used the host zone (one month early)",
                            color = if (pass) Pass else Fail,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                HorizontalDivider()

                Text(
                    "The real Material3 DatePicker below — compare the month dropdown to the grid:",
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Bug looks like: dropdown \"June 2026\" over a July grid, headline \"Jul 14, 2026\".",
                    style = MaterialTheme.typography.bodySmall,
                )

                val state = rememberDatePickerState(
                    initialSelectedDateMillis = JULY_15_2026_UTC,
                    initialDisplayedMonthMillis = JULY_1_2026_UTC,
                )
                DatePicker(state = state)
            }
        }
    }
}
