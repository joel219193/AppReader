package com.example.appreader.domain.model

data class Leitura(
    val texto: String,
    val timestamp: Long = System.currentTimeMillis()
)
