package com.example.appreader.di

import android.content.Context
import com.example.appreader.data.history.SharedPrefHistoryRepository
import com.example.appreader.data.ocr.OcrService
import com.example.appreader.data.ocr.OcrServiceImpl
import com.example.appreader.data.util.FileUtil
import com.example.appreader.domain.usecase.*

object ServiceLocator {

    private fun provideFileUtil(context: Context) = FileUtil

    private fun provideHistoryRepository(context: Context) = SharedPrefHistoryRepository(context)

    fun provideHistoryUseCases(context: Context): HistoryUseCases {
        val repository = provideHistoryRepository(context)
        return HistoryUseCases(
            save = SaveHistoryUseCase(repository),
            get = GetHistoryUseCase(repository),
            clear = ClearHistoryUseCase(repository)
        )
    }

    fun provideOcrService(context: Context): OcrService = OcrServiceImpl()

    fun provideProcessImageUseCase(context: Context) = ProcessImageUseCase(
        ocrService = provideOcrService(context)
    )
}
