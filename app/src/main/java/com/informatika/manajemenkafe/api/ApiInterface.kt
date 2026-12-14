package com.informatika.manajemenkafe.api

import com.informatika.manajemenkafe.model.ApiResponse
import com.informatika.manajemenkafe.model.Mahasiswa
import retrofit2.Response
import retrofit2.http.GET

interface ApiInterface {

    @GET("mahasiswa.php")
    suspend fun getDaftarMahasiswa(): Response<ApiResponse<List<Mahasiswa>>>

}
