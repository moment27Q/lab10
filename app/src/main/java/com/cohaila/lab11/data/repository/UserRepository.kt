package com.cohaila.lab11.data.repository

import com.cohaila.lab11.data.model.User
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.cohaila.lab11.data.remote.ApiService
class UserRepository {

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://jsonplaceholder.typicode.com")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val apiService = retrofit.create(ApiService::class.java)

    suspend fun getUsers(): List<User>{
        return apiService.getUsers()
    }
}