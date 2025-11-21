package com.fronttsanta.network

import com.fronttsanta.model.Employee
import retrofit2.Call
import retrofit2.http.*

interface ApiService {
    @GET("employes")
    fun getEmployees(): Call<List<Employee>>

    @POST("employes")
    fun createEmployee(@Body employee: Employee): Call<Employee>

    @PUT("employes/{id}")
    fun updateEmployee(@Path("id") id: Int, @Body employee: Employee): Call<Employee>

    @DELETE("employes/{id}")
    fun deleteEmployee(@Path("id") id: Int): Call<Void>
}

