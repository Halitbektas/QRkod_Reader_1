package com.example.qrkod_reader.ui.view

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.qrkod_reader.ui.viewmodel.HistoryViewModel
import com.example.qrkod_reader.ui.viewmodel.MainpageViewModel
import com.example.qrkod_reader.ui.viewmodel.QrPageViewModel

@Composable
fun PageTransforms (
    mainpageViewModel: MainpageViewModel,
    qrPageViewModel: QrPageViewModel,
    historyViewModel: HistoryViewModel
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "mainpage"){
        composable("mainpage"){
            Mainpage(navController,mainpageViewModel)
        }
        composable("qrpage"){
            QrPage(navController, qrPageViewModel, mainpageViewModel,historyViewModel)
        }
        composable("history"){
            History(navController, historyViewModel)
        }
        composable("ocrscanner") {
            OCRCameraScreen(navController, qrPageViewModel)
        }

    }
}