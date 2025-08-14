package com.example.qrkod_reader.data.entity

data class UrunBilgi(
    val GTIN: String = "",
    val serialNumber: String = "",
    val batchNo: String = "",
    val SKT: String = ""
){
    fun isValid(): Boolean {
        return GTIN.isNotBlank() && serialNumber.isNotBlank() && batchNo.isNotBlank() && SKT.isNotBlank()
    }

}

