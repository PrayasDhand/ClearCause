package com.clearclause.app

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.clearclause.app.core.constants.StorageConstants
import com.clearclause.app.presentation.ClearClauseApp
import com.clearclause.app.presentation.theme.ClearClauseTheme
import com.clearclause.app.presentation.viewmodel.ClearClauseViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: ClearClauseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingShareIntent(intent)

        setContent {
            ClearClauseTheme {
                val state by viewModel.uiState.collectAsState()
                val history by viewModel.history.collectAsState()
                ClearClauseApp(
                    state = state,
                    history = history,
                    viewModel = viewModel
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingShareIntent(intent)
    }

    private fun handleIncomingShareIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        val mime = intent.type.orEmpty()
        if (mime == StorageConstants.MIME_TEXT_PLAIN) {
            intent.getStringExtra(Intent.EXTRA_TEXT)?.let { viewModel.onSharedTextReceived(it) }
        } else {
            val uri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(Intent.EXTRA_STREAM)
            }
            uri?.let { viewModel.onUriPicked(it.toString(), mime) }
        }
    }
}
