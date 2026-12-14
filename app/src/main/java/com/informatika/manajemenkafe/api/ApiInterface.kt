package com.informatika.manajemenkafe.api

import com.informatika.manajemenkafe.model.ApiResponse
import com.informatika.manajemenkafe.model.Menu
import retrofit2.Response
import retrofit2.http.GET

interface ApiInterface {

    @GET("menu.php")
    suspend fun getDaftarMenu(): Response<ApiResponse<List<Menu>>>

}
