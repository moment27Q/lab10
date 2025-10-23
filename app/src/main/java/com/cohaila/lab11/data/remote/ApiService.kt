package com.cohaila.lab11.data.remote

import com.cohaila.lab11.data.model.User
import retrofit2.http.GET

interface ApiService {

    @GET("/users")
    suspend fun getUsers(): List<User>
}
