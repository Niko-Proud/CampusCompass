package com.demoedu.campuscompass

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/** Starts the Android host with the shared database and persistent login store. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Reuse the application-owned stores when Android recreates this activity.
        val app = application as CampusCompassApplication
        setContent { App(app.database, app.loginSessionStore) }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {

            /*
             * Android can show the navigation strip again when this window regains focus.
             * Hide only that strip; a swipe reveals it briefly so system navigation still works.
             * https://developer.android.com/develop/ui/views/layout/immersive
             */
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
            insetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            insetsController.hide(WindowInsetsCompat.Type.navigationBars())
        }
    }
}
