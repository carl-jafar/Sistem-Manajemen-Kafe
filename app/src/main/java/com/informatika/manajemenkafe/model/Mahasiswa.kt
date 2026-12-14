package com.informatika.manajemenkafe.model

import com.google.gson.annotations.SerializedName

data class Mahasiswa(
    @SerializedName("id")
    val id: String?,

    @SerializedName("nama")
    val nama: String?,

    @SerializedName("nim")
    val nim: String?,

    @SerializedName("kelas")
    val kelas: String?,

    @SerializedName("jurusan")
    val jurusan: String?
)
