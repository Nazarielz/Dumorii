package com.kelompoklima.dumorii.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // --- USERS ---
    @GET("users/")
    suspend fun getUsers(
        @Query("limit") limit: Int = 1000
    ): Response<OrdsResponse<UserItem>>

    @POST("users/")
    suspend fun insertUser(@Body userData: UserItem): Response<UserItem>

    @PUT("users/{id}")
    suspend fun updateUser(
        @Path("id") id: Int,
        @Body userData: UserItem
    ): Response<UserItem>

    // --- BABS ---
    @GET("babs/")
    suspend fun getBabs(
        @Query("limit") limit: Int = 1000
    ): Response<OrdsResponse<BabItem>>

    @POST("babs/")
    suspend fun insertBab(@Body babData: BabItem): Response<BabItem>

    @PUT("babs/{id}")
    suspend fun updateBab(
        @Path("id") id: Int,
        @Body babData: BabItem
    ): Response<BabItem>

    // --- LEVELS ---
    @GET("levels/")
    suspend fun getLevels(
        @Query("limit") limit: Int = 1000
    ): Response<OrdsResponse<LevelItem>>

    @POST("levels/")
    suspend fun insertLevel(@Body levelData: LevelItem): Response<LevelItem>

    @PUT("levels/{id}")
    suspend fun updateLevel(
        @Path("id") id: Int,
        @Body levelData: LevelItem
    ): Response<LevelItem>

    // --- QUESTIONS ---
    @GET("questions/")
    suspend fun getQuestions(
        @Query("limit") limit: Int = 1000
    ): Response<OrdsResponse<QuestionItem>>
}