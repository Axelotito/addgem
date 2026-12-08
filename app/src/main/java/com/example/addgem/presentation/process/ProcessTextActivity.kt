package com.example.addgem.presentation.process

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.addgem.MainActivity
import com.example.addgem.ui.theme.AddgemTheme
import org.koin.androidx.viewmodel.ext.android.viewModel

class ProcessTextActivity : ComponentActivity() {

    private val viewModel: ProcessTextViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val isSendAction = intent?.action == Intent.ACTION_SEND

        val selectedText = if (isSendAction) {
            intent?.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        } else {
            intent?.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString().orEmpty()
        }

        // Desde "Compartir" Android no permite reemplazo directo, así que entra en modo copiar
        val isReadOnly = if (isSendAction) {
            true
        } else {
            intent?.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false) ?: false
        }

        if (selectedText.isBlank()) {
            finish()
            return
        }

        viewModel.initialize(text = selectedText, isReadOnly = isReadOnly)

        setContent {
            AddgemTheme {
                val uiState by viewModel.uiState.collectAsState()

                ProcessTextSheet(
                    uiState = uiState,
                    onActionClick = viewModel::onActionSelected,
                    onOptionConfirmed = { chosenText ->
                        deliverResult(chosenText, forceCopy = uiState.isReadOnly)
                    },
                    onOptionCopied = { chosenText ->
                        deliverResult(chosenText, forceCopy = true)
                    },
                    onOpenSettings = {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    },
                    onDismiss = { finish() }
                )
            }
        }
    }

    private fun deliverResult(selectedOption: String, forceCopy: Boolean) {
        if (!forceCopy) {
            // También se guarda en el portapapeles como respaldo por si la app (ej. Discord) ignora setResult
            copyToClipboard(selectedOption)
            val resultIntent = Intent().apply {
                putExtra(Intent.EXTRA_PROCESS_TEXT, selectedOption)
            }
            setResult(RESULT_OK, resultIntent)
        } else {
            copyToClipboard(selectedOption)
            Toast.makeText(this, "Copiado al portapapeles", Toast.LENGTH_SHORT).show()
        }
        finish()
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Gemini Result", text))
    }
}