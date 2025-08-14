package com.example.qrkod_reader.ui.view

import android.app.DatePickerDialog
import android.util.Log
import android.widget.DatePicker
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.qrkod_reader.R
import com.example.qrkod_reader.data.entity.KayitBilgi
import com.example.qrkod_reader.ui.viewmodel.HistoryViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun History(navController: NavController, historyViewModel: HistoryViewModel) {
    val filtrelenmisKayitlar by historyViewModel.filteredKayitListesi.collectAsState()


    LaunchedEffect(Unit) {
        historyViewModel.kayitlariYukle()
    }



    val scope = rememberCoroutineScope()
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetOpen = remember { mutableStateOf(false) }
    val secilenDogruTipi = remember { mutableStateOf("Tümü") }
    val secilenTarih = remember { mutableStateOf<LocalDate?>(null) }
    val datePickerShown = remember { mutableStateOf(false) }
    val context = LocalContext.current

    if (datePickerShown.value) {
        val today = LocalDate.now()
        DatePickerDialog(
            context,
            { _: DatePicker, year: Int, month: Int, day: Int ->
                secilenTarih.value = LocalDate.of(year, month + 1, day)
                datePickerShown.value = false
            },
            today.year,
            today.monthValue - 1,
            today.dayOfMonth
        ).show()
    }

    LaunchedEffect(secilenDogruTipi.value, secilenTarih.value) {
        historyViewModel.kayitlariFiltrele(secilenDogruTipi.value, secilenTarih.value)
    }



    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Geçmiş Kayıtlar", color = Color.Yellow) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF6200EE))
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(Color(0xFF6200EE)),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    navController.navigate("mainpage") {
                        popUpTo(0)
                        launchSingleTop = true
                    }
                }) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.baseline_home_24),
                        contentDescription = "Ana Sayfa",
                        tint = Color.Yellow
                    )
                }
                IconButton(onClick = { sheetOpen.value = true }) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.baseline_filter_alt_24),
                        contentDescription = "Filter",
                        tint = Color.Yellow
                    )
                }
            }
        }
    ) { innerPadding ->
        if (sheetOpen.value) {
            ModalBottomSheet(
                onDismissRequest = { sheetOpen.value = false },
                sheetState = bottomSheetState
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Filtrele", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.SpaceEvenly) {
                        Button(onClick = { secilenDogruTipi.value = "Tümü" }) { Text("Tümü") }
                        Button(onClick = { secilenDogruTipi.value = "Hepsi Doğru" }) { Text("Hepsi Doğru") }
                        Button(onClick = { secilenDogruTipi.value = "Hatalı Olanlar" }) { Text("Hatalı") }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Tarih Seç (Opsiyonel)", fontWeight = FontWeight.Bold)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(onClick = { datePickerShown.value = true }) {
                            Text(text = secilenTarih.value?.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) ?: "Tarih Seç")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (secilenTarih.value != null) {
                            TextButton(onClick = { secilenTarih.value = null }) {
                                Text("Temizle")
                            }
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtrelenmisKayitlar.reversed()) { kayit ->
                val allTrue = listOf(
                    kayit.isGTINCorrect,
                    kayit.isSerialCorrect,
                    kayit.isBatchCorrect,
                    kayit.isSKTCorrect
                ).all { it }

                val backgroundColor = if (allTrue) Color(0xFFC8E6C9) else Color(0xFFFFCDD2)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = backgroundColor)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Kayıt Tarihi: ${kayit.tarih}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        KayitDurumSatiri("GTIN", kayit.isGTINCorrect)
                        KayitDurumSatiri("Seri No", kayit.isSerialCorrect)
                        KayitDurumSatiri("Parti No", kayit.isBatchCorrect)
                        KayitDurumSatiri("SKT", kayit.isSKTCorrect)
                    }
                }
            }
        }
    }
}