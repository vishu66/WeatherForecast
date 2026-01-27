package com.proapp.weatherforecast.viewmodel

import com.google.gson.Gson
import com.proapp.weatherforecast.model.ForecastResponse
import com.proapp.weatherforecast.network.ResponseWrapper
import com.proapp.weatherforecast.repository.MainRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import retrofit2.Response

@ExperimentalCoroutinesApi
class MainViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Mock
    private lateinit var repository: MainRepository
    private lateinit var mainViewModel: MainViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        repository = mockk()
        mainViewModel = MainViewModel(repository,dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    fun readJson(fileName: String): String {
        return ClassLoader.getSystemResource(fileName)
            ?.readText()
            ?: throw IllegalArgumentException("File not found: $fileName")
    }

    @Test
    fun `loading state`() {
        assert(mainViewModel.forecastLive.value is ResponseWrapper.Loading)
    }

    @Test
    fun `forecast returns Success`() = runTest {
        val json = readJson("success.json")
        val forecastResponse = Gson().fromJson(json, ForecastResponse::class.java)
        val retrofitResponse = Response.success(forecastResponse)

        coEvery {
            repository.forecast(any(), any(), any())
        } returns ResponseWrapper.Success(retrofitResponse)

        mainViewModel.forecast(
            latitude = 52.52,
            longitude = 13.41,
            hourly = "temperature_2m,weathercode,relative_humidity_2m,wind_speed_10m"
        )

        advanceUntilIdle()

        val result = mainViewModel.forecastLive.value
        assert(result is ResponseWrapper.Success)

    }

    @Test
    fun `Error when response body is null`() = runTest {
        val retrofitResponse = Response.success<ForecastResponse>(null)

        coEvery {
            repository.forecast(any(), any(), any())
        } returns ResponseWrapper.Success(retrofitResponse)

        mainViewModel.forecast(
            latitude = 52.52,
            longitude = 13.41,
            hourly = "temperature_2m,weathercode,relative_humidity_2m,wind_speed_10m"
        )

        advanceUntilIdle()

        val result = mainViewModel.forecastLive.value
        assert(result is ResponseWrapper.Error)
        assert((result as ResponseWrapper.Error).value == "Something went wrong")
    }

    @Test
    fun `Error when repository returns Error`() = runTest {
        val error = ResponseWrapper.Error("API failed")

        coEvery {
            repository.forecast(any(), any(), any())
        } returns error

        mainViewModel.forecast(
            latitude = 52.52,
            longitude = 13.41,
            hourly = "temperature_2m,weathercode,relative_humidity_2m,wind_speed_10m"
        )
        advanceUntilIdle()

        val result = mainViewModel.forecastLive.value
        assert(result is ResponseWrapper.Error)
        assert((result as ResponseWrapper.Error).value == "API failed")
    }
}