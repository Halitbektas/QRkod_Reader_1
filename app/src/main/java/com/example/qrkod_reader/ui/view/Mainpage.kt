package com.example.qrkod_reader.ui.view

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.qrkod_reader.R
import com.example.qrkod_reader.ui.viewmodel.MainpageViewModel
import com.ornekproje.ui.InfoCard
import org.w3c.dom.Text

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Mainpage (navController: NavController, mainpageViewModel: MainpageViewModel) {






    val kayitSay by mainpageViewModel.kayitSay.collectAsState()
    val positiveKayitSay by mainpageViewModel.positiveKayitSay.collectAsState()
    val negativekayitSay by mainpageViewModel.negativeKayitSay.collectAsState()

    LaunchedEffect(Unit) {
        mainpageViewModel.kayitlariYukle()
    }



    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Anasayfa", color = Color.Yellow) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF6200EE) // Mor gibi bir renk örneği
            )

        )
    }) { paddingValues -> Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(paddingValues),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top // Dikeyde tepeye hizalı
    ) {
        // InfoCard'lar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp), // info kartlar üstten boşluk
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            InfoCard(title = "Toplam Kayıt", value = kayitSay)
            InfoCard(title = "Başarılı Kayıt", value = positiveKayitSay)
            InfoCard(title = "Başarısız Kayıt", value = negativekayitSay)
        }

        Spacer(modifier = Modifier.height(100.dp)) // InfoCard ile butonlar arası boşluk

        // Butonlar
        Button(
            modifier = Modifier.size(250.dp, 50.dp),
            onClick = {navController.navigate("qrpage")},
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF6200EE),
                contentColor = Color.Yellow
            )
        ) {
            Text("İlaç Karşılaştır")
        }

        Spacer(modifier = Modifier.height(16.dp)) // Butonlar arası boşluk

        Button(
            modifier = Modifier.size(250.dp, 50.dp),
            onClick = {navController.navigate("history")},
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF6200EE),
                contentColor = Color.Yellow
            )
        ) {
            Text("Geçmiş Kayıtlar")
        }

        Spacer(modifier = Modifier.height(80.dp))

        Image(
            painter = painterResource(id = R.drawable.logo), // dosya adın logo.png ise
            contentDescription = "Logo",
            modifier = Modifier.size(240.dp) // boyut isteğe bağlı
        )
    }





    }

    }

