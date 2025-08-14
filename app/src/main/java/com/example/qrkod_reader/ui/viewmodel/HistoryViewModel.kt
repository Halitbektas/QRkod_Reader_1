package com.example.qrkod_reader.ui.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.qrkod_reader.data.entity.KayitBilgi
import com.example.qrkod_reader.data.repo.QRRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class HistoryViewModel : ViewModel() {

    private val qrrepo = QRRepository()

    private var tumKayitlar: List<KayitBilgi> = emptyList()

    private val _filteredKayitListesi = MutableStateFlow<List<KayitBilgi>>(emptyList())
    val filteredKayitListesi: StateFlow<List<KayitBilgi>> = _filteredKayitListesi

    fun kayitlariYukle() {
        CoroutineScope(Dispatchers.Main).launch {
            tumKayitlar = qrrepo.kayitlariYukle()
            _filteredKayitListesi.value = tumKayitlar
        }
    }

    fun kayitlariFiltrele(secilenDogruTipi: String, secilenTarih: LocalDate?) {
        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

        val filtrelenmisListe = tumKayitlar.filter { kayit ->
            val dogrulukUygun = when (secilenDogruTipi) {
                "Hepsi Doğru" -> listOf(
                    kayit.isGTINCorrect,
                    kayit.isSerialCorrect,
                    kayit.isBatchCorrect,
                    kayit.isSKTCorrect
                ).all { it }
                "Hatalı Olanlar" -> listOf(
                    kayit.isGTINCorrect,
                    kayit.isSerialCorrect,
                    kayit.isBatchCorrect,
                    kayit.isSKTCorrect
                ).any { !it }
                else -> true
            }

            val tarihUygun = secilenTarih == null || kayit.tarih == secilenTarih.format(formatter)
            dogrulukUygun && tarihUygun
        }

        _filteredKayitListesi.value = filtrelenmisListe
    }
}