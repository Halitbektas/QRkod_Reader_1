package com.example.qrkod_reader.data.repo

import com.example.qrkod_reader.data.datasource.QRDataSource
import com.example.qrkod_reader.data.entity.KayitBilgi

class QRRepository {
    suspend fun kayitlariYukle() = QRDataSource.kayitlariYukle()
    suspend fun kayitEkle(kayit: KayitBilgi) = QRDataSource.kayitEkle(kayit)
}
