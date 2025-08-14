package com.example.qrkod_reader.data.entity

data class KayitBilgi(
    val tarih: String,
    val isGTINCorrect: Boolean,
    val isSerialCorrect: Boolean,
    val isBatchCorrect: Boolean,
    val isSKTCorrect: Boolean
)
