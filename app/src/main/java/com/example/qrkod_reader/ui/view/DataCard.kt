package com.example.qrkod_reader.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataCard(
    GTIN: String,
    serialNumber: String,
    batchNo: String,
    SKT: String,
    isGTINCorrect: Boolean?,
    isSMCorrect: Boolean?,
    isBatchNoCorrect: Boolean?,
    isSKTCorrect: Boolean?,
) {
    val fieldModifier = Modifier
        .fillMaxWidth()
        .height(70.dp)
        .padding(horizontal = 8.dp, vertical = 4.dp)

    // Renk kararları
    val borderGTINColor = when (isGTINCorrect) {
        true -> Color(0xFFC8E6C9)  // pastel yeşil
        false -> Color(0xFFFFCDD2) // pastel kırmızı
        null -> Color.White  // gri
    }
    val borderSMColor = when (isSMCorrect) {
        true -> Color(0xFFC8E6C9)  // pastel yeşil
        false -> Color(0xFFFFCDD2) // pastel kırmızı
        null -> Color.White  // gri
    }
    val borderBatchNoColor = when (isBatchNoCorrect) {
        true -> Color(0xFFC8E6C9)  // pastel yeşil
        false -> Color(0xFFFFCDD2) // pastel kırmızı
        null -> Color.White  // gri
    }
    val borderSKTColor = when (isSKTCorrect) {
        true -> Color(0xFFC8E6C9)  // pastel yeşil
        false -> Color(0xFFFFCDD2) // pastel kırmızı
        null -> Color.White  // gri
    }

    Column(
        modifier = Modifier.size(180.dp, 500.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        // GTIN
        TextField(
            value = GTIN,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
            label = {
                Text(
                    "GTIN",
                    color = Color(0xFF6200EE),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            colors = TextFieldDefaults.textFieldColors(
                containerColor = borderGTINColor,
                focusedIndicatorColor = borderGTINColor,
                unfocusedIndicatorColor = borderGTINColor,
                disabledIndicatorColor = borderGTINColor,
                focusedTextColor = Color.Black,
                cursorColor = Color.Transparent
            ),
            modifier = fieldModifier
        )

        // Seri Numarası
        TextField(
            value = serialNumber,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
            label = {
                Text(
                    "Seri Numarası",
                    color = Color(0xFF6200EE),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            colors = TextFieldDefaults.textFieldColors(
                containerColor = borderSMColor,
                focusedIndicatorColor = borderSMColor,
                unfocusedIndicatorColor = borderSMColor,
                disabledIndicatorColor = borderSMColor,
                focusedTextColor = Color.Black,
                cursorColor = Color.Transparent
            ),
            modifier = fieldModifier
        )

        // Parti No
        TextField(
            value = batchNo,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
            label = {
                Text(
                    "Parti No",
                    color = Color(0xFF6200EE),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            colors = TextFieldDefaults.textFieldColors(
                containerColor = borderBatchNoColor,
                focusedIndicatorColor = borderBatchNoColor,
                unfocusedIndicatorColor = borderBatchNoColor,
                disabledIndicatorColor = borderBatchNoColor,
                focusedTextColor = Color.Black,
                cursorColor = Color.Transparent
            ),
            modifier = fieldModifier
        )

        // SKT
        TextField(
            value = SKT,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
            label = {
                Text(
                    "Son Kullanım",
                    color = Color(0xFF6200EE),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            colors = TextFieldDefaults.textFieldColors(
                containerColor = borderSKTColor,
                focusedIndicatorColor = borderSKTColor,
                unfocusedIndicatorColor = borderSKTColor,
                disabledIndicatorColor = borderSKTColor,
                focusedTextColor = Color.Black,
                cursorColor = Color.Transparent
            ),
            modifier = fieldModifier
        )
    }
}
