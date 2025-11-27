package com.example.appreader.presentation.viewmodel

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.appreader.di.ServiceLocator
import com.example.appreader.domain.model.Leitura

class MainViewModel(context: Context) : ViewModel() {

    private val processUseCase = ServiceLocator.provideProcessImageUseCase(context)
    private val historyUseCases = ServiceLocator.provideHistoryUseCases(context)

    private val _resultText = MutableLiveData<String>()
    val resultText: LiveData<String> = _resultText

    private val _history = MutableLiveData<List<Leitura>>(historyUseCases.get.execute())
    val history: LiveData<List<Leitura>> = _history

    fun processImage(bitmap: Bitmap) {
        processUseCase.execute(bitmap) { texto ->
            _resultText.postValue(texto)

            if (!texto.isNullOrBlank()) {
                val leitura = Leitura(texto)
                historyUseCases.save.execute(leitura)
                _history.postValue(historyUseCases.get.execute())
            }
        }
    }

    fun clearHistory() {
        historyUseCases.clear.execute()
        _history.postValue(historyUseCases.get.execute())
    }
}
