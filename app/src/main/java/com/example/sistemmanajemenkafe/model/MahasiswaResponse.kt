package com.example.sistemmanajemenkafe.model

import com.google.gson.annotations.SerializedName

/**
 * Data Class Response Mahasiswa
 */
data class MahasiswaResponse(
    @SerializedName("status")
    val status: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: List<Mahasiswa>?
)

/**
 * Data Class Mahasiswa
 */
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
