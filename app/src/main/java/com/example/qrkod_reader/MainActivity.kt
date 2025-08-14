package com.example.qrkod_reader

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.qrkod_reader.ui.theme.QRkod_ReaderTheme
import com.example.qrkod_reader.ui.view.PageTransforms
import com.example.qrkod_reader.ui.viewmodel.HistoryViewModel
import com.example.qrkod_reader.ui.viewmodel.MainpageViewModel
import com.example.qrkod_reader.ui.viewmodel.QrPageViewModel

class MainActivity : ComponentActivity() {

    private val mainpageViewModel: MainpageViewModel by viewModels()
    private val historyViewModel: HistoryViewModel by viewModels()
    private val qrPageViewModel: QrPageViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 📸 Kamera izni kontrolü
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                0
            )
        }

        setContent {
            QRkod_ReaderTheme {
                PageTransforms(
                    mainpageViewModel = mainpageViewModel,
                    qrPageViewModel = qrPageViewModel,
                    historyViewModel = historyViewModel
                )
            }
        }
    }
}
