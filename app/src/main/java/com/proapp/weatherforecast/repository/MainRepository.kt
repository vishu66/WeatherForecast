package com.proapp.weatherforecast.repository

import com.proapp.weatherforecast.network.ApiInterface
import com.proapp.weatherforecast.network.BaseRepository
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject
import com.proapp.weatherforecast.network.ResponseWrapper

class MainRepository @Inject constructor(private val apiInterface: ApiInterface) :BaseRepository() {

    suspend fun forecast(latitude:Double, longitude:Double, hourly:String): ResponseWrapper<Any?> {
        return baseApiCall(Dispatchers.IO) {
            apiInterface.forecast(latitude, longitude, hourly)
        }
    }
}