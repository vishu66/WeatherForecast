package com.proapp.weatherforecast.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.proapp.weatherforecast.model.HourlyForecast
import com.proapp.weatherforecast.network.ResponseWrapper
import com.proapp.weatherforecast.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.time.format.DateTimeFormatter

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    fun callApi(){
        mainViewModel.forecast(
            latitude = 52.52,
            longitude = 13.41,
            hourly = "temperature_2m,weathercode,relative_humidity_2m,wind_speed_10m"
        )
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            callApi()
            val state by mainViewModel.forecastLive.collectAsState()
            MaterialTheme {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Text("Berlin Weather")
                            }
                        )
                    }
                ) { paddingValues ->
                    when (state) {
                        is ResponseWrapper.Loading ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(paddingValues),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = Color.Black,
                                    modifier = Modifier.size(48.dp),
                                    strokeWidth = 4.dp
                                )
                            }


                        is ResponseWrapper.Success ->
                            MainContent (
                                modifier = Modifier.padding(paddingValues),
                                list = (state as ResponseWrapper.Success).value as List<HourlyForecast>
                            )

                        is ResponseWrapper.Error ->
                            ErrorView(
                                message =  (state as ResponseWrapper.Error).value as String
                            ) { callApi()}
                    }
                }
            }
        }
    }
}

@Composable
fun MainContent(modifier: Modifier = Modifier, list: List<HourlyForecast>) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        if(list.size>0) {
            CurrentWeather(list[0])

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Next 24 Hours",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            HourlyForecastList(list)
        }else{
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No record found",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun CurrentWeather(hourlyForecast: HourlyForecast) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector =  getWeatherIcon(hourlyForecast.weathercode),
                contentDescription = "",
                tint = Color(0xFFFFC107),
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = String.format("${hourlyForecast.temperature2m.toString()}°C"),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = getWeatherText(hourlyForecast.weathercode),
                    color = Color.Gray
                )
            }
        }

        Divider(
            color = Color.Gray.copy(alpha = 0.5f),
            thickness = 1.dp
        )
    }
}


@Composable
fun HourlyForecastList(list: List<HourlyForecast>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),

        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(list) { item ->
            ForecastItem(item)
        }
    }
}

@Composable
fun ForecastItem(
    item: HourlyForecast
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val outputFormatter = DateTimeFormatter.ofPattern("HH:mm")

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.time?.format(outputFormatter) ?: "",
                modifier = Modifier.width(56.dp),
                textAlign = TextAlign.Center
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = getWeatherIcon(item.weathercode),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = String.format("${item.temperature2m.toString()} °C"),
                modifier = Modifier.width(56.dp),
                textAlign = TextAlign.Center
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = String.format("Wind: ${item.windSpeed10m.toString()} Km/h"),
                modifier = Modifier.width(56.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ErrorView(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}


fun getWeatherText(weatherCode: Int?):String{
    return when (weatherCode) {
        0 -> "Clear sky"

        1, 2, 3 -> "Mainly clear, partly cloudy, and overcast"

        45, 48 -> "Fog and depositing rime fog"

        51, 53, 55 -> "Drizzle: Light, moderate, and dense intensity"

        56, 57 -> "Freezing drizzle: Light and dense intensity"

        61, 63, 65 -> "Rain: Slight, moderate and heavy intensity"

        66, 67 -> "Freezing rain: Light and heavy intensity"

        71, 73, 75 -> "Snow fall: Slight, moderate, and heavy intensity"

        77 -> "Snow grains"

        80, 81, 82 -> "Rain showers: Slight, moderate, and violent"

        85, 86 -> "Snow showers: Slight and heavy"

        95 -> "Thunderstorm: Slight or moderate"

        96, 99 -> "Thunderstorm with slight and heavy hail"

        else -> "Unknown weather condition"
    }

}

fun getWeatherIcon(weatherCode: Int?): ImageVector {
    return when (weatherCode) {
        0 -> Icons.Default.WbSunny

        1, 2, 3 ->Icons.Default.Cloud

        45, 48 -> Icons.Default.Cloud

        51, 53, 55 -> Icons.Default.Umbrella

        56, 57 -> Icons.Default.Umbrella

        61, 63, 65 ->Icons.Default.Umbrella

        66, 67 -> Icons.Default.Umbrella

        71, 73, 75 -> Icons.Default.Umbrella

        77 -> Icons.Default.Umbrella

        80, 81, 82 ->Icons.Default.Umbrella

        85, 86 -> Icons.Default.Umbrella

        95 -> Icons.Default.Umbrella

        96, 99 -> Icons.Default.Umbrella

        else -> Icons.Default.WbSunny
    }

}


