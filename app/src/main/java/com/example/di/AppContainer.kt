package com.example.di

import android.content.Context
import com.example.data.ai.AiRepository
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.AppDatabase
import com.example.data.local.LocalReaderRepository
import com.example.data.local.SettingsDataStore
import com.example.data.remote.YouTubeApiService
import com.example.service.LiveReaderController
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database: AppDatabase by lazy {
        AppDatabase.getInstance(appContext)
    }

    val settingsDataStore: SettingsDataStore by lazy {
        SettingsDataStore(appContext)
    }

    val localRepository: LocalReaderRepository by lazy {
        LocalReaderRepository(
            commentDao = database.commentDao(),
            blockedRuleDao = database.blockedRuleDao(),
            savedStreamDao = database.savedStreamDao()
        )
    }

    val aiRepository: AiRepository by lazy {
        PlaceholderAiRepository()
    }

    private val youTubeApiService: YouTubeApiService by lazy {
        val logger = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val okHttp = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(logger)
            .build()
        val moshi = Moshi.Builder().build()

        Retrofit.Builder()
            .baseUrl("https://www.googleapis.com/youtube/v3/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(YouTubeApiService::class.java)
    }

    val liveReaderController: LiveReaderController by lazy {
        LiveReaderController(
            appContext = appContext,
            youTubeApi = youTubeApiService,
            aiRepository = aiRepository,
            localRepository = localRepository,
            settingsDataStore = settingsDataStore
        )
    }
}
