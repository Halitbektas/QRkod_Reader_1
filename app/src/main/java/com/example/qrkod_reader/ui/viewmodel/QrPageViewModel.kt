package com.example.qrkod_reader.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.qrkod_reader.data.entity.KayitBilgi
import com.example.qrkod_reader.data.entity.UrunBilgi
import com.example.qrkod_reader.data.repo.QRRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class QrPageViewModel : ViewModel() {
    val qrrepo = QRRepository()

    val isGTINCorrect = mutableStateOf<Boolean?>(null)
    val isSMCorrect = mutableStateOf<Boolean?>(null)
    val isBatchCorrect = mutableStateOf<Boolean?>(null)
    val isSKTCorrect = mutableStateOf<Boolean?>(null)

    fun karsilastir(qr: UrunBilgi, ocr: UrunBilgi) {
        if (qr.isValid() && ocr.isValid()) {
            isGTINCorrect.value = qr.GTIN == ocr.GTIN
            isSMCorrect.value = qr.serialNumber == ocr.serialNumber
            isBatchCorrect.value = qr.batchNo == ocr.batchNo
            isSKTCorrect.value = qr.SKT == ocr.SKT
        }
    }

    fun kayitEkle(
        isGTINCorrect: Boolean?,
        isSMCorrect: Boolean?,
        isBatchCorrect: Boolean?,
        isSKTCorrect: Boolean?,
        tarih: String
    ) {
        Log.e("QrPageViewModel", "kayitEkle fonksiyonu çağrıldı")

        val kayit = KayitBilgi(
            tarih = tarih,
            isGTINCorrect = isGTINCorrect ?: false,
            isSerialCorrect = isSMCorrect ?: false,
            isBatchCorrect = isBatchCorrect ?: false,
            isSKTCorrect = isSKTCorrect ?: false
        )
        CoroutineScope(Dispatchers.Main).launch {
            qrrepo.kayitEkle(kayit)
        }
    }

    val qrUrunBilgi = mutableStateOf<UrunBilgi?>(null)

    fun setQRVerisi(rawBarcode: String) {
        val gtinMatch = Regex("""01(\d{14})""").find(rawBarcode)
        val gtin = gtinMatch?.groupValues?.get(1) ?: ""

        val sktRaw = Regex("""17(\d{6})""").find(rawBarcode)?.groupValues?.get(1) ?: ""
        val skt = if (sktRaw.length == 6) {
            val year = "20" + sktRaw.substring(0, 2)
            val month = sktRaw.substring(2, 4)
            val day = sktRaw.substring(4, 6)
            "$month.$year"
        } else ""

        // GTIN kısmı çıkarılmış barkod verisi
        val rawWithoutGTIN = gtinMatch?.let { rawBarcode.removeRange(it.range) } ?: rawBarcode

        // 17 hemen öncesinde değilse 21 al
        val seri = Regex("""(?<!17)21([A-Z0-9]+)""").find(rawWithoutGTIN)?.groupValues?.get(1) ?: ""

        val parti = Regex("""(?:3010|3110)([A-Z0-9]+)""").find(rawBarcode)?.groupValues?.get(1) ?: ""

        val parsed = UrunBilgi(
            GTIN = gtin,
            serialNumber = seri,
            batchNo = parti,
            SKT = skt
        )

        qrUrunBilgi.value = parsed
    }

    val ocrUrunBilgi = mutableStateOf<UrunBilgi?>(null)

    fun setOCRVerisi(ocr: UrunBilgi) {
        ocrUrunBilgi.value = ocr
    }

}
