package com.example.appreader.domain.usecase

import android.graphics.Bitmap
import com.example.appreader.data.ocr.OcrService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ProcessImageUseCase(
    private val ocrService: OcrService
) {
    fun execute(bitmap: Bitmap, callback: (String) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val texto = ocrService.recognizeText(bitmap)
                callback(texto)
            } catch (e: Exception) {
                callback("")
            }
        }
    }
}
