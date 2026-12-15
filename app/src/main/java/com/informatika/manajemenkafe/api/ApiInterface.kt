package com.informatika.manajemenkafe.api

import com.informatika.manajemenkafe.model.ApiResponse
import com.informatika.manajemenkafe.model.Menu
import com.informatika.manajemenkafe.model.PostId
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface ApiInterface {

    @GET("menu.php")
    suspend fun getDaftarMenu(): Response<ApiResponse<List<Menu>>>

    @GET("menu.php")
    suspend fun searchMenu(
        @Query("search") keyword: String
    ): Response<ApiResponse<List<Menu>>>

    @GET("menu.php")
    suspend fun getDetailMenu(
        @Query("id") id: String
    ): Response<ApiResponse<Menu>>

    @POST("menu.php")
    suspend fun addMenu(
        @Body body: Map<String, String>
    ): Response<ApiResponse<PostId>>

    @PUT("menu.php")
    suspend fun updateMenu(
        @Query("id") id: String,
        @Body body: Map<String, String>
    ): Response<ApiResponse<PostId>>

    @DELETE("menu.php")
    suspend fun deleteMenu(
        @Query("id") id: String
    ): Response<ApiResponse<PostId>>
}