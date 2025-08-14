package com.example.qrkod_reader.ui.view

import android.app.Activity
import android.content.Intent
import android.provider.MediaStore
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.qrkod_reader.R
import com.example.qrkod_reader.data.entity.UrunBilgi
import com.example.qrkod_reader.ui.viewmodel.HistoryViewModel
import com.example.qrkod_reader.ui.viewmodel.MainpageViewModel
import com.example.qrkod_reader.ui.viewmodel.QrPageViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import androidx.compose.runtime.getValue


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrPage (navController: NavController, qrPageViewModel: QrPageViewModel, mainpageViewModel: MainpageViewModel,historyViewModel: HistoryViewModel) {
    /*
    val qr_GTIN = remember { mutableStateOf("") }
    val qr_serialNum = remember { mutableStateOf("") }
    val qr_batchNo = remember { mutableStateOf("") }
    val qr_SKT = remember { mutableStateOf("") }
    val box_GTIN = remember { mutableStateOf("") }
    val box_serialNum = remember { mutableStateOf("") }
    val box_batchNo = remember { mutableStateOf("") }
    val box_SKT = remember { mutableStateOf("") }
     */

    val qrUrunValue = qrPageViewModel.qrUrunBilgi.value
    val ocrUrunValue = qrPageViewModel.ocrUrunBilgi.value

    LaunchedEffect(qrUrunValue, ocrUrunValue) {
        if (qrUrunValue != null && ocrUrunValue != null) {
            qrPageViewModel.karsilastir(qrUrunValue, ocrUrunValue)
        }
    }



    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()






    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("İlaç Karşılaştır", color = Color.Yellow) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF6200EE)
                )
            )
        },
        bottomBar = {
            // Basit Alt Bar: Sadece 3 buton, her biri ikon içeriyor
            Row (
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(Color(0xFF6200EE)),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.navigate("mainpage") {
                    popUpTo(0) // tüm backstack silinir
                    launchSingleTop = true
                } }) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.baseline_home_24),
                        contentDescription = "Ana Sayfa",
                        tint = Color.Yellow
                    )
                }

                IconButton(onClick = {
                    navController.navigate("ocrscanner")
                }) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.baseline_qr_code_scanner_24),
                        contentDescription = "QR Kod",
                        tint = Color.Yellow
                    )
                }


            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Row (modifier = Modifier
                .fillMaxWidth()
                .padding(top = 15.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.Top){
                Text(
                    text = "QR Değerleri",
                    fontSize = 20.sp, // Daha büyük
                    fontWeight = FontWeight.Bold, // Kalın
                    color = Color(0xFF6200EE)
                )
                Text(
                    text = "OCR Değerleri",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6200EE)

                )
            }
            Row (modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top){

                DataCard(
                    qrUrunValue?.GTIN.orEmpty(),
                    qrUrunValue?.serialNumber.orEmpty(),
                    qrUrunValue?.batchNo.orEmpty(),
                    qrUrunValue?.SKT.orEmpty(),
                    qrPageViewModel.isGTINCorrect.value,
                    qrPageViewModel.isSMCorrect.value,
                    qrPageViewModel.isBatchCorrect.value,
                    qrPageViewModel.isSKTCorrect.value
                )
                DataCard(
                    ocrUrunValue?.GTIN.orEmpty(),
                    ocrUrunValue?.serialNumber.orEmpty(),
                    ocrUrunValue?.batchNo.orEmpty(),
                    ocrUrunValue?.SKT.orEmpty(),
                    qrPageViewModel.isGTINCorrect.value,
                    qrPageViewModel.isSMCorrect.value,
                    qrPageViewModel.isBatchCorrect.value,
                    qrPageViewModel.isSKTCorrect.value
                )
            }
            Button(
                onClick = {
                    Log.e("BUTON", "Kaydet butonuna tıklandı")

                    if (qrPageViewModel.isGTINCorrect.value != null &&
                        qrPageViewModel.isSMCorrect.value != null &&
                        qrPageViewModel.isBatchCorrect.value != null &&
                        qrPageViewModel.isSKTCorrect.value != null
                        ){

                        val simdikiZaman = LocalDateTime.now()
                        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
                        val formatliTarih = simdikiZaman.format(formatter)

                        qrPageViewModel.kayitEkle(qrPageViewModel.isGTINCorrect.value,
                            qrPageViewModel.isSMCorrect.value,
                            qrPageViewModel.isBatchCorrect.value,
                            qrPageViewModel.isSKTCorrect.value,
                            formatliTarih
                        )
                        mainpageViewModel.kayitlariYukle()
                        historyViewModel.kayitlariYukle()
                        scope.launch {
                            snackbarHostState.showSnackbar("Başarılı bir şekilde Kayıt edildi.")
                        }
                    }
                    else {
                        scope.launch{
                            snackbarHostState.showSnackbar("Lütfen tüm karşılaştırmaları yapın.")
                        }
                    }


                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6200EE), // Mor arka plan
                    contentColor = Color.Yellow         // Sarı yazı (Text rengi)
                )
            ) {
                Text(text = "Kaydet")
            }
        }
    }

}