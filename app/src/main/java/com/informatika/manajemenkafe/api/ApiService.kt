package com.informatika.manajemenkafe.api

import retrofit2.Response
import retrofit2.http.GET

interface ApiService {
    @GET("menu")
    suspend fun getDaftarMenu(): Response<MenuResponse>
}
