package com.proapp.weatherforecast.network

import com.proapp.weatherforecast.WeatherForecastApp
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.net.ConnectException
import com.proapp.weatherforecast.R

open class BaseRepository {
    suspend fun <T> baseApiCall(
        dispatcher: CoroutineDispatcher,
        apiCall: suspend () -> T
    ): ResponseWrapper<Any?> {
        return withContext(dispatcher) {
            try {
                ResponseWrapper.Success(apiCall.invoke())
            } catch (throwable: Throwable) {
                throwable.printStackTrace()
                when (throwable) {
                    is ConnectException -> {
                        ResponseWrapper.Error(WeatherForecastApp.getInstance().getString(R.string.error_no_internet_connection))
                    }
                    is HttpException -> {
                        ResponseWrapper.Error(WeatherForecastApp.getInstance().getString(R.string.server_error))
                    }
                    else -> {
                        ResponseWrapper.Error(WeatherForecastApp.getInstance().getString(R.string.error_something_went_wrong))
                    }
                }
            }
        }
    }
}
