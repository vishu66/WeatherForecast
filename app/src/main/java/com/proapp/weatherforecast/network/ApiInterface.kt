package com.proapp.weatherforecast.network

import com.proapp.weatherforecast.model.ForecastResponse
import retrofit2.Response
import retrofit2.http.*

interface ApiInterface {

    @GET(Endpoints.forecast)
    suspend fun forecast(@Query("latitude") latitude:Double, @Query("longitude") longitude:Double, @Query("hourly") hourly:String): Response<ForecastResponse>

}