package com.proapp.weatherforecast.model


import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime

data class ForecastResponse(
    @SerializedName("elevation")
    val elevation: Double?,
    @SerializedName("generationtime_ms")
    val generationtimeMs: Double?,
    @SerializedName("hourly")
    val hourly: Hourly?,
    @SerializedName("hourly_units")
    val hourlyUnits: HourlyUnits?,
    @SerializedName("latitude")
    val latitude: Double?,
    @SerializedName("longitude")
    val longitude: Double?,
    @SerializedName("timezone")
    val timezone: String?,
    @SerializedName("timezone_abbreviation")
    val timezoneAbbreviation: String?,
    @SerializedName("utc_offset_seconds")
    val utcOffsetSeconds: Int?
)

data class Hourly(
    @SerializedName("relative_humidity_2m")
    val relativeHumidity2m: List<Int?>?,
    @SerializedName("temperature_2m")
    val temperature2m: List<Double?>?,
    @SerializedName("time")
    val time: List<String?>?,
    @SerializedName("weathercode")
    val weathercode: List<Int?>?,
    @SerializedName("wind_speed_10m")
    val windSpeed10m: List<Double?>?
)

data class HourlyUnits(
    @SerializedName("relative_humidity_2m")
    val relativeHumidity2m: String?,
    @SerializedName("temperature_2m")
    val temperature2m: String?,
    @SerializedName("time")
    val time: String?,
    @SerializedName("weathercode")
    val weathercode: String?,
    @SerializedName("wind_speed_10m")
    val windSpeed10m: String?
)

data class HourlyForecast(
    val relativeHumidity2m: Int?,
    val temperature2m: Double?,
    val time: LocalDateTime?,
    val weathercode: Int?,
    val windSpeed10m: Double?
)