package com.informatika.manajemenkafe.api

import com.google.gson.annotations.SerializedName

data class MenuResponse(
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("data")
    val data: List<MenuItem>? = null,
)

data class MenuItem(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("nama")
    val nama: String? = null,
    @SerializedName("harga")
    val harga: Double? = null,
    @SerializedName("kategori")
    val kategori: String? = null,
)
