package com.example.sistemmanajemenkafe.api

import com.example.sistemmanajemenkafe.model.MahasiswaResponse
import retrofit2.Response
import retrofit2.http.GET

interface ApiInterface {

    @GET("mahasiswa.php")
    suspend fun getDaftarMahasiswa(): Response<MahasiswaResponse>

}
