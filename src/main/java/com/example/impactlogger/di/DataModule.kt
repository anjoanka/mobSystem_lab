package com.example.impactlogger.di

import androidx.room.Room
import com.example.impactlogger.BuildConfig
import com.example.impactlogger.data.actuator.AndroidActuatorRepository
import com.example.impactlogger.data.ble.MockBleRepository
import com.example.impactlogger.data.local.AppDatabase
import com.example.impactlogger.data.local.RoomRecordRepository
import com.example.impactlogger.data.ml.TfliteClassifierRepository
import com.example.impactlogger.data.network.AndroidNetworkRepository
import com.example.impactlogger.data.remote.CloudApi
import com.example.impactlogger.data.remote.FirebaseCloudRepository
import com.example.impactlogger.data.sensor.AndroidSensorRepository
import com.example.impactlogger.data.settings.SharedPrefsSettingsRepository
import com.example.impactlogger.domain.repository.ActuatorRepository
import com.example.impactlogger.domain.repository.BleRepository
import com.example.impactlogger.domain.repository.ClassifierRepository
import com.example.impactlogger.domain.repository.CloudRepository
import com.example.impactlogger.domain.repository.NetworkRepository
import com.example.impactlogger.domain.repository.RecordRepository
import com.example.impactlogger.domain.repository.SensorRepository
import com.example.impactlogger.domain.repository.SettingsRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

const val DEVICE_ID = "impact-logger-01"
private const val FALLBACK_URL = "https://firebase-url-is-not-set.invalid/"

val dataModule = module {

    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, AppDatabase.NAME)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
    single { get<AppDatabase>().sensorRecordDao() }

    single {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        OkHttpClient.Builder().addInterceptor(logging).build()
    }
    single {
        val url = BuildConfig.FIREBASE_URL.ifBlank { FALLBACK_URL }
        Retrofit.Builder()
            .baseUrl(if (url.endsWith("/")) url else "$url/")
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CloudApi::class.java)
    }

    single<RecordRepository> { RoomRecordRepository(get(), get()) }
    single<CloudRepository> { FirebaseCloudRepository(get(), DEVICE_ID) }
    single<SensorRepository> { AndroidSensorRepository(androidContext()) }
    single<NetworkRepository> { AndroidNetworkRepository(androidContext()) }
    single<ActuatorRepository> { AndroidActuatorRepository(androidContext(), get()) }
    single<ClassifierRepository> { TfliteClassifierRepository(androidContext(), get()) }
    single<SettingsRepository> { SharedPrefsSettingsRepository(androidContext()) }
    single<BleRepository> { MockBleRepository(get()) }
}
