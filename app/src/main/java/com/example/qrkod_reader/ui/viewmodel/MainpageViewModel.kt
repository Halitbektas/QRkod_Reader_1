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

class MainpageViewModel : ViewModel() {

    private val qrrepo = QRRepository()

    private val _kayitSay = MutableStateFlow(0)
    val kayitSay: StateFlow<Int> = _kayitSay

    private val _positiveKayitSay = MutableStateFlow(0)
    val positiveKayitSay: StateFlow<Int> = _positiveKayitSay

    private val _negativeKayitSay = MutableStateFlow(0)
    val negativeKayitSay: StateFlow<Int> = _negativeKayitSay

    fun kayitlariYukle() {
        CoroutineScope(Dispatchers.Main).launch {
            val kayitListesi = qrrepo.kayitlariYukle()
            _kayitSay.value = kayitListesi.size

            val dogruSayisi = kayitListesi.count {
                listOf(it.isGTINCorrect, it.isSerialCorrect, it.isBatchCorrect, it.isSKTCorrect).all { it }
            }

            _positiveKayitSay.value = dogruSayisi
            _negativeKayitSay.value = kayitListesi.size - dogruSayisi
        }
    }

    fun yeniKayitEkle(kayit: KayitBilgi) {
        CoroutineScope(Dispatchers.Main).launch {
            qrrepo.kayitEkle(kayit)
            kayitlariYukle()
        }
    }
}
