package com.informatika.manajemenkafe.model

import com.google.gson.annotations.SerializedName

data class Menu(
    @SerializedName("id")
    val id: String?,

    @SerializedName("nama_produk")
    val namaProduk: String?,

    @SerializedName("harga")
    val harga: String?,

    @SerializedName("gambar")
    val gambar: String?,

    @SerializedName("kategori_id")
    val kategoriId: String?,

    @SerializedName("created_at")
    val createdAt: String?,

    @SerializedName("nama_kategori")
    val namaKategori: String?
)
