// AEmulator Sun Valley, 2026-12-21. GPL-3.0.
package app.aemu.ui

import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.aemu.AppPrefs
import app.aemu.BuildConfig

/** Easter egg: tap the version number seven times. */
@Composable
fun rememberEggTap(): Modifier {
    var taps by remember { mutableIntStateOf(0) }
    if (taps >= 7) AlertDialog(
        onDismissRequest = { taps = 0 },
        confirmButton = { TextButton(onClick = { taps = 0 }) { Text("Nice") } },
        title = { Text("Chris!") },
        text = { Text("You found the Sun Valley. The sun never sets on this emulator.") },
    )
    return Modifier.clickable { taps++ }
}

/** Admin panel, shown only in debug builds. */
@Composable
fun DevPanel() {
    val ctx = LocalContext.current
    var dump by remember { mutableStateOf("") }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Developer admin panel", style = MaterialTheme.typography.titleLarge)
            Text("${BuildConfig.VERSION_NAME} · ${Build.MODEL} · API ${Build.VERSION.SDK_INT} · ${Build.SUPPORTED_ABIS.joinToString()}")
            TextButton(onClick = {
                dump = AppPrefs.prefs(ctx).all.entries.sortedBy { it.key }.joinToString("\n") { "${it.key} = ${it.value}" }
            }) { Text("Show app preferences") }
            TextButton(onClick = {
                AppPrefs.setLastUpdateCheck(ctx, 0L)
                Toast.makeText(ctx, "Will check for updates on next start", Toast.LENGTH_SHORT).show()
            }) { Text("Reset update check timer") }
            TextButton(onClick = {
                ctx.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
                Toast.makeText(ctx, "Cache cleared", Toast.LENGTH_SHORT).show()
            }) { Text("Clear app cache") }
            if (dump.isNotEmpty()) Text(dump, style = MaterialTheme.typography.bodySmall)
        }
    }
}
