package com.example.appreader.domain.usecase

import com.example.appreader.data.history.HistoryRepository
import com.example.appreader.domain.model.Leitura

class SaveHistoryUseCase(private val repo: HistoryRepository) {
    fun execute(leitura: Leitura) = repo.save(leitura)
}

class GetHistoryUseCase(private val repo: HistoryRepository) {
    fun execute(): List<Leitura> = repo.getAll()
}

class ClearHistoryUseCase(private val repo: HistoryRepository) {
    fun execute() = repo.clear()
}

// Classe agregadora dos três use cases
class HistoryUseCases(
    val save: SaveHistoryUseCase,
    val get: GetHistoryUseCase,
    val clear: ClearHistoryUseCase
)
