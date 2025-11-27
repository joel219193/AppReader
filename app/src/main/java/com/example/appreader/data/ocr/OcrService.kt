package com.example.appreader.data.ocr

import android.graphics.Bitmap

interface OcrService {
    suspend fun recognizeText(bitmap: Bitmap): String
}
