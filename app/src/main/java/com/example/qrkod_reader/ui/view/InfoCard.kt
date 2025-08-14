// InfoCard.kt
package com.ornekproje.ui // kendi paket adını yaz

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun InfoCard(
    title: String,
    value: Int,
    modifier: Modifier = Modifier
) {
    val purple = Color(0xFF6200EE)
    val yellow = Color.Yellow

    val numberTextStyle = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = Color.Black
    )

    Box(
        modifier = modifier
            .size(110.dp)
            .border(2.dp, purple, RoundedCornerShape(10.dp)) // border mor
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Başlık kısmı
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp) // sabit yükseklik = eşit mor alan
                    .background(purple),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = yellow,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .fillMaxWidth()
                )
            }

            // Sayı kısmı
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$value",
                    style = numberTextStyle,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
