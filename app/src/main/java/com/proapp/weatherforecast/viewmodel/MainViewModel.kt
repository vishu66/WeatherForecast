package com.proapp.weatherforecast.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proapp.weatherforecast.model.ForecastResponse
import com.proapp.weatherforecast.model.HourlyForecast
import com.proapp.weatherforecast.network.IoDispatcher
import com.proapp.weatherforecast.repository.MainRepository
import com.proapp.weatherforecast.network.ResponseWrapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Response
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlin.String

@HiltViewModel
class MainViewModel  @Inject constructor(
    private val repository: MainRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher = Dispatchers.IO
): ViewModel() {

    private val _forecast = MutableStateFlow<ResponseWrapper<Any?>>(ResponseWrapper.Loading)
    val forecastLive = _forecast.asStateFlow()

    fun forecast(latitude:Double, longitude:Double, hourly:String) {
        viewModelScope.launch(dispatcher) {
            _forecast.value = ResponseWrapper.Loading

            when (val result = repository.forecast(latitude, longitude, hourly)) {
                is ResponseWrapper.Success -> {
                    val response  = result.value as Response<ForecastResponse>
                    if(response.body()!=null){
                        _forecast.value =  ResponseWrapper.Success(
                            getNext24Hours(createList(response.body()!!))
                        )
                    }else{
                        _forecast.value = ResponseWrapper.Error("Something went wrong")
                    }
                }
                else -> {
                    _forecast.value = result
                }
            }
        }
    }

    private fun createList(
        result: ForecastResponse
    ): List<HourlyForecast> {

        val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")
        result.hourly.apply {

            return List(this?.time?.size?:0) { index ->
                val dateTime = LocalDateTime.parse(this?.time?.get(index).toString(), inputFormatter)
                HourlyForecast(
                    relativeHumidity2m = this?.relativeHumidity2m?.get(index) ,
                    temperature2m = this?.temperature2m?.get(index),
                    time = dateTime,
                    weathercode = this?.weathercode?.get(index),
                    windSpeed10m = this?.windSpeed10m?.get(index)
                )
            }
        }
    }

    fun getNext24Hours(
        hourlyList: List<HourlyForecast>
    ): List<HourlyForecast> {

        val now = LocalDateTime.now()
        val next24h = now.plusHours(24)

        return hourlyList
            .filter { it.time?.isAfter(now) == true && it.time.isBefore(next24h) }
            .take(24) // safety guard
    }
}