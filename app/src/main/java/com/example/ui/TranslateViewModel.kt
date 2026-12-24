package com.example.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "TranslateViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

sealed interface TranslateState {
    data object Idle : TranslateState
    data object Loading : TranslateState
    data class Streaming(val text: String) : TranslateState
    data class Success(val text: String) : TranslateState
    data class Error(val message: String) : TranslateState
}

class TranslateViewModel : ViewModel() {
    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val _state = MutableStateFlow<TranslateState>(TranslateState.Idle)
    val state: StateFlow<TranslateState> = _state.asStateFlow()

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Primary model error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun translate(inputText: String, targetLang: String, imageBitmap: Bitmap? = null) {
        if (inputText.isBlank() && imageBitmap == null) {
            _state.value = TranslateState.Error("Please enter text or provide an image to translate.")
            return
        }
        viewModelScope.launch {
            _state.value = TranslateState.Loading
            try {
                val promptContent = content {
                    text("Translate the following text accurately into $targetLang. Provide only the clear, natural translation:\n\n$inputText")
                    if (imageBitmap != null) {
                        image(imageBitmap)
                        text("Extract any text visible in this image and translate it into $targetLang.")
                    }
                }

                val fullText = runWithFallback { model ->
                    val accumulated = StringBuilder()
                    model.generateContentStream(promptContent).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            _state.value = TranslateState.Streaming(accumulated.toString())
                        }
                    }
                    accumulated.toString()
                }

                if (fullText.isNotBlank()) {
                    _state.value = TranslateState.Success(fullText)
                } else {
                    _state.value = TranslateState.Error("Received empty translation response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Translation timed out", e)
                _state.value = TranslateState.Error("Translation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Translation failed", e)
                _state.value = TranslateState.Error(e.localizedMessage ?: "Translation failed.")
            }
        }
    }

    fun reset() {
        _state.value = TranslateState.Idle
    }
}
