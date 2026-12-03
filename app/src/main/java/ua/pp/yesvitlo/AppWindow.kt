package ua.pp.yesvitlo

import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat

internal fun ComponentActivity.prepareAppWindow() {
    // Android 15+ enforces edge-to-edge for this target SDK.
    if (Build.VERSION.SDK_INT < 35) enableEdgeToEdge()
}

internal fun ComponentActivity.applySystemBarTheme(dark: Boolean) {
    WindowCompat.getInsetsController(window, window.decorView).apply {
        isAppearanceLightStatusBars = !dark
        isAppearanceLightNavigationBars = !dark
    }
}
