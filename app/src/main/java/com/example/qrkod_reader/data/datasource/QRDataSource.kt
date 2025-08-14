package com.example.qrkod_reader.data.datasource

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import com.example.qrkod_reader.data.entity.KayitBilgi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object QRDataSource {
    private val _kayitListesi = mutableStateListOf<KayitBilgi>()
    val kayitListesi: List<KayitBilgi> get() = _kayitListesi

    suspend fun kayitlariYukle(): List<KayitBilgi> = withContext(Dispatchers.IO) {
        if (_kayitListesi.isEmpty()) {
            _kayitListesi.addAll(
                listOf(
                    KayitBilgi("21.07.2025", true, true, true, true),
                    KayitBilgi("21.07.2025", true, true, true, true),
                    KayitBilgi("21.07.2025", true, true, true, true),
                    KayitBilgi("19.07.2025", false, false, false, false),
                    KayitBilgi("20.07.2025", true, false, true, true)
                )
            )
        }
        return@withContext _kayitListesi
    }

    suspend fun kayitEkle(yeniKayit: KayitBilgi) = withContext(Dispatchers.IO) {
        _kayitListesi.add(yeniKayit)
        Log.e("kayitEkleme", "Kayıt eklendi: $yeniKayit")
    }
}
