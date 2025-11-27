package com.example.appreader.data.history

import com.example.appreader.domain.model.Leitura

interface HistoryRepository {
    fun save(leitura: Leitura)
    fun getAll(): List<Leitura>
    fun clear()
}
