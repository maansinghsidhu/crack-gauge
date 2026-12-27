package com.northfield.crackgauge

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.crackgauge.ui.CrackGaugeApp
import com.northfield.crackgauge.ui.CrackGaugeViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: CrackGaugeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) {
            handleShortcutIntent(intent)
        }

        setContent {
            CrackGaugeApp(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShortcutIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        (application as CrackGaugeApplication).entitlementRepository.reconcileOnResume()
    }

    private fun handleShortcutIntent(intent: Intent?) {
        if (intent?.action == ACTION_NEW_ROOM_DEFECT) {
            viewModel.openNewRoomDefectFlow()
        }
    }

    companion object {
        const val ACTION_NEW_ROOM_DEFECT = "com.northfield.crackgauge.ACTION_NEW_ROOM_DEFECT"
    }
}
