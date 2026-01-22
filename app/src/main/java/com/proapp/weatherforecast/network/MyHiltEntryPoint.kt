package com.proapp.weatherforecast.network

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface MyHiltEntryPoint {
    var apiInterface: ApiInterface
}