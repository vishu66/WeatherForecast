package com.proapp.weatherforecast.network


import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

@Module
@InstallIn(SingletonComponent::class)
object RetrofitBuilder {

    @Provides
    fun provideHttpClient(): OkHttpClient =
        OkHttpClient().newBuilder().followRedirects(false).followSslRedirects(false).apply {
            connectTimeout(7, TimeUnit.MINUTES)
            readTimeout(7, TimeUnit.MINUTES)
        }.build()

    @Provides
    fun provideGsonConverter(): GsonConverterFactory = GsonConverterFactory.create()

    @Provides
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        @ApplicationContext context: Context
    ): ApiInterface {
        return Retrofit.Builder().apply {
            baseUrl(Endpoints.BASE_URL)
            addConverterFactory(gsonConverterFactory)
            client(okHttpClient)
        }.build().create(ApiInterface::class.java)
    }
}