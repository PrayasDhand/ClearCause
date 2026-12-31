package com.clearclause.app.di

import android.content.Context
import androidx.room.Room
import com.clearclause.app.core.constants.EngineConstants
import com.clearclause.app.core.constants.StorageConstants
import com.clearclause.app.data.local.AuditDao
import com.clearclause.app.data.local.ClearClauseDatabase
import com.clearclause.app.data.media.AndroidAttachmentReader
import com.clearclause.app.data.remote.GeminiApiService
import com.clearclause.app.data.repository.AuditRepositoryImpl
import com.clearclause.app.domain.repository.AttachmentReader
import com.clearclause.app.domain.repository.AuditRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppProvidesModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        return OkHttpClient.Builder()
            .connectTimeout(EngineConstants.CONNECT_TIMEOUT_SEC, TimeUnit.SECONDS)
            .readTimeout(EngineConstants.READ_TIMEOUT_SEC, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideGeminiApiService(okHttpClient: OkHttpClient, json: Json): GeminiApiService {
        return Retrofit.Builder()
            .baseUrl(EngineConstants.GEMINI_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(GeminiApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ClearClauseDatabase {
        return Room.databaseBuilder(
            context,
            ClearClauseDatabase::class.java,
            StorageConstants.DATABASE_NAME
        ).build()
    }

    @Provides
    fun provideAuditDao(db: ClearClauseDatabase): AuditDao = db.auditDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AppBindsModule {

    @Binds
    @Singleton
    abstract fun bindAuditRepository(impl: AuditRepositoryImpl): AuditRepository

    @Binds
    @Singleton
    abstract fun bindAttachmentReader(impl: AndroidAttachmentReader): AttachmentReader
}
