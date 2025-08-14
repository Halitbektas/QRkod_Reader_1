package com.example.qrkod_reader.ui.view

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Rect
import android.os.Bundle
import android.util.Log
import android.util.Size
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.OptIn
import androidx.camera.core.*
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.qrkod_reader.data.entity.UrunBilgi
import com.example.qrkod_reader.ui.viewmodel.QrPageViewModel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode

@OptIn(ExperimentalGetImage::class)
@Composable
fun OCRCameraScreen(navController: NavController, qrPageViewModel: QrPageViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = rememberUpdatedState(context as ComponentActivity)

    val roiWidthRatio = 0.8f
    val roiHeightRatio = 0.3f

    var textResult by remember { mutableStateOf("") }
    var barcodeValue by remember { mutableStateOf("") }
    var lastProcessedTime by remember { mutableStateOf(0L) }

    // Son tespit edilen boundingBox'lar (etiketli)
    val detectedBoxes = remember { mutableStateListOf<Triple<Rect, String, String>>() }

    // OCR istikrar listeleri
    val gtinList = remember { mutableStateListOf<Pair<String, Int>>() }
    val seriList = remember { mutableStateListOf<Pair<String, Int>>() }
    val partiList = remember { mutableStateListOf<Pair<String, Int>>() }
    val sktList = remember { mutableStateListOf<Pair<String, Int>>() }

    // ML Kit nesneleri
    val recognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    val barcodeScanner = remember { BarcodeScanning.getClient() }

    val isGTINReady = remember { derivedStateOf { gtinList.maxOfOrNull { it.second } ?: 0 >= 3 } }
    val isSeriReady = remember { derivedStateOf { seriList.maxOfOrNull { it.second } ?: 0 >= 3 } }
    val isPartiReady = remember { derivedStateOf { partiList.maxOfOrNull { it.second } ?: 0 >= 3 } }
    val isSKTReady = remember { derivedStateOf { sktList.maxOfOrNull { it.second } ?: 0 >= 3 } }

    var isBarcodeRead by remember { mutableStateOf(false) }
    var isNavigationTriggered by remember { mutableStateOf(false) } // navigasyon sadece 1 kere

    fun normalizeSKT(raw: String): String {
        val trimmed = raw.trim()

        return when {
            // Zaten doğru formatta: 10.2025 gibi
            Regex("""^\d{2}\.\d{4}$""").matches(trimmed) -> trimmed

            // Boşluk varsa: 10 2025 → 10.2025
            Regex("""^(\d{2})\s+(\d{4})$""").matches(trimmed) ->
                trimmed.replace(Regex("""\s+"""), ".")  // boşluğu noktaya çevir

            // Hiç ayraç yoksa: 102025 → 10.2025
            Regex("""^(\d{2})(\d{4})$""").matches(trimmed) ->
                "${trimmed.substring(0, 2)}.${trimmed.substring(2)}"

            else -> trimmed // diğer durumlarda dokunma
        }
    }



    LaunchedEffect(
        isGTINReady.value,
        isSeriReady.value,
        isPartiReady.value,
        isSKTReady.value,
        isBarcodeRead
    ) {
        if (
            isGTINReady.value &&
            isSeriReady.value &&
            isPartiReady.value &&
            isSKTReady.value &&
            isBarcodeRead &&
            !isNavigationTriggered
        ) {
            isNavigationTriggered = true



            // 🔙 Sayfadan çık
            val urun = UrunBilgi(
                GTIN = gtinList.maxByOrNull { it.second }?.first ?: "",
                serialNumber = seriList.maxByOrNull { it.second }?.first ?: "",
                batchNo = partiList.maxByOrNull { it.second }?.first ?: "",
                SKT = normalizeSKT(sktList.maxByOrNull { it.second }?.first ?: "")
            )

            qrPageViewModel.setOCRVerisi(urun)
            qrPageViewModel.setQRVerisi(barcodeValue)

            // 🔄 Tüm listeleri sıfırla
            gtinList.clear()
            seriList.clear()
            partiList.clear()
            sktList.clear()
            detectedBoxes.clear()
            textResult = ""
            barcodeValue = ""

            navController.popBackStack()
        }
    }



    Box(modifier = Modifier.fillMaxSize()) {

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    val analyzer = ImageAnalysis.Builder()
                        .setTargetResolution(Size(1280, 720))
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()

                    analyzer.setAnalyzer(ContextCompat.getMainExecutor(ctx)) { imageProxy ->
                        val currentTime = System.currentTimeMillis()
                        if (currentTime - lastProcessedTime < 750) {
                            imageProxy.close()
                            return@setAnalyzer
                        }
                        lastProcessedTime = currentTime

                        val mediaImage = imageProxy.image
                        if (mediaImage != null) {
                            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

                            recognizer.process(image)
                                .addOnSuccessListener { result ->
                                    val imageWidth = image.width
                                    val imageHeight = image.height
                                    val roiWidth = imageWidth * roiWidthRatio
                                    val roiHeight = imageHeight * roiHeightRatio
                                    val roiLeft = (imageWidth - roiWidth) / 2
                                    val roiTop = (imageHeight - roiHeight) / 2
                                    val roiRect = Rect(
                                        roiLeft.toInt(), roiTop.toInt(),
                                        (roiLeft + roiWidth).toInt(), (roiTop + roiHeight).toInt()
                                    )

                                    val roiLines = result.textBlocks
                                        .flatMap { it.lines }
                                        .filter { it.boundingBox != null && roiRect.contains(it.boundingBox!!) }

                                    val lines = roiLines.map { it.text.uppercase() }

                                    // Regex tanımları
                                    val gtinRegexList = listOf(
                                        Regex("""\(01\)\s*(\d{14})"""),
                                        Regex("""GTIN\s*(\d{14})"""),
                                        Regex("""CIP\s*(\d{14})""")
                                    )
                                    val seriRegexList = listOf(
                                        Regex("""\(21\)\s*([A-Z0-9]{14})"""),
                                        Regex("""SN\s*([A-Z0-9]{13,14})""")
                                    )
                                    val partiRegexList = listOf(
                                        Regex("""\(10\)\s*([A-Z0-9]{8})"""),
                                        Regex("""\b([A-Z0-9]{8})\b""")
                                    )
                                    val sktRegexList = listOf(
                                        Regex("""\(17\).*?S\.?K\.?T\.?\s*[:\-]?\s*(\d{2}[./]\d{4})"""),
                                        Regex("""\b(\d{2}[./ ]\d{4})\b""")
                                    )

                                    fun updateList(list: SnapshotStateList<Pair<String, Int>>, value: String?) {
                                        if (value == null) return
                                        val index = list.indexOfFirst { it.first == value }
                                        if (index >= 0) {
                                            list[index] = list[index].copy(second = list[index].second + 1)
                                        } else {
                                            list.add(value to 1)
                                        }
                                    }

                                    fun mostFrequent(list: SnapshotStateList<Pair<String, Int>>) =
                                        list.maxByOrNull { it.second }?.first

                                    // Temizle
                                    detectedBoxes.clear()

                                    // GTIN
                                    val gtin = lines.firstNotNullOfOrNull {
                                        gtinRegexList.firstNotNullOfOrNull { r -> r.find(it)?.groupValues?.getOrNull(1) }
                                    }
                                    updateList(gtinList, gtin)
                                    if (gtin != null) {
                                        roiLines.find { it.text.contains(gtin.takeLast(6)) }?.boundingBox?.let {
                                            detectedBoxes.add(Triple(it, "GTIN", gtin))
                                        }
                                    }

                                    // SERI
                                    val seri = lines.firstNotNullOfOrNull {
                                        seriRegexList.firstNotNullOfOrNull { r -> r.find(it)?.groupValues?.getOrNull(1) }
                                    }
                                    updateList(seriList, seri)
                                    if (seri != null) {
                                        roiLines.find { it.text.contains(seri.takeLast(5)) }?.boundingBox?.let {
                                            detectedBoxes.add(Triple(it, "Seri No", seri))
                                        }
                                    }

                                    // PARTI
                                    val partiRaw = lines
                                        .asSequence()
                                        .flatMap { line ->
                                            partiRegexList.mapNotNull { regex -> regex.find(line)?.groupValues?.getOrNull(1) }
                                        }
                                        .map { it.replace('O', '0') }
                                        .firstOrNull { Regex("""^[A-Z09]{3}\d{5}$""").matches(it) }
                                    updateList(partiList, partiRaw)
                                    if (partiRaw != null) {
                                        roiLines.find { it.text.contains(partiRaw.takeLast(4)) }?.boundingBox?.let {
                                            detectedBoxes.add(Triple(it, "Parti No", partiRaw))
                                        }
                                    }

                                    // SKT
                                    val skt = lines.firstNotNullOfOrNull {
                                        sktRegexList.firstNotNullOfOrNull { r -> r.find(it)?.groupValues?.getOrNull(1) }
                                    }
                                    updateList(sktList, skt)
                                    if (skt != null) {
                                        roiLines.find { it.text.contains(skt.takeLast(4)) }?.boundingBox?.let {
                                            detectedBoxes.add(Triple(it, "SKT", skt))
                                        }
                                    }

                                    val newText = listOfNotNull(
                                        mostFrequent(gtinList)?.let { "GTIN: $it" },
                                        mostFrequent(seriList)?.let { "Seri No: $it" },
                                        mostFrequent(partiList)?.let { "Parti No: $it" },
                                        mostFrequent(sktList)?.let { "SKT: $it" }
                                    ).joinToString("\n")
                                    textResult = newText.ifBlank { "Veri bulunamadı" }
                                }
                                .addOnFailureListener {
                                    textResult = "Hata: ${it.message}"
                                }

                            // 📦 Barkod işle
                            barcodeScanner.process(image)
                                .addOnSuccessListener { barcodes ->
                                    if (!isBarcodeRead) {
                                        val found = barcodes.firstOrNull { it.format == Barcode.FORMAT_DATA_MATRIX }
                                        if (found?.rawValue != null) {
                                            barcodeValue = found.rawValue!!
                                            isBarcodeRead = true
                                        }
                                    }
                                }
                                .addOnFailureListener {
                                    barcodeValue = "Barkod okunamadı"
                                }
                                .addOnCompleteListener {
                                    imageProxy.close()
                                }
                        } else {
                            imageProxy.close()
                        }
                    }

                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner.value, cameraSelector, preview, analyzer
                    )
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            }
        )

        //  ROI Çizimi + Detected Box'lar
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val roiWidth = canvasWidth * roiWidthRatio
            val roiHeight = canvasHeight * roiHeightRatio
            val roiLeft = (canvasWidth - roiWidth) / 2f
            val roiTop = (canvasHeight - roiHeight) / 2f

            drawRect(
                color = Color.Black.copy(alpha = 0.5f),
                size = size
            )
            drawRect(
                color = Color.Transparent,
                topLeft = androidx.compose.ui.geometry.Offset(roiLeft, roiTop),
                size = androidx.compose.ui.geometry.Size(roiWidth, roiHeight),
                blendMode = androidx.compose.ui.graphics.BlendMode.Clear
            )
            drawRect(
                color = Color.White,
                topLeft = androidx.compose.ui.geometry.Offset(roiLeft, roiTop),
                size = androidx.compose.ui.geometry.Size(roiWidth, roiHeight),
                style = Stroke(width = 4f)
            )

            // 🔍 Tespit edilen kutular
            for ((box, label, value) in detectedBoxes) {
                drawRect(
                    color = Color.Green,
                    topLeft = androidx.compose.ui.geometry.Offset(box.left.toFloat(), box.top.toFloat()),
                    size = androidx.compose.ui.geometry.Size(box.width().toFloat(), box.height().toFloat()),
                    style = Stroke(width = 3f)
                )
                drawContext.canvas.nativeCanvas.drawText(
                    "$label",
                    box.left.toFloat(),
                    box.top.toFloat() - 10,
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.GREEN
                        textSize = 40f
                        isFakeBoldText = true
                    }
                )
            }
        }

        // Alt kısım metinler
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .background(Color.Black.copy(alpha = 0.6f))
                .fillMaxWidth()
        ) {
            Text(text = textResult, color = Color.White)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Barkod: ${barcodeValue ?: "Bilinmiyor"}", color = Color.Yellow)
        }
    }
}