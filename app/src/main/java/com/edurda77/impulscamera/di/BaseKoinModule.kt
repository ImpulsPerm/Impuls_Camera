package com.edurda77.impulscamera.di

import android.annotation.SuppressLint
import androidx.annotation.OptIn
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.extractor.mp4.FragmentedMp4Extractor
import com.edurda77.data.remote.api.ApiCamera
import com.edurda77.domain.utils.BASE_URL
import com.edurda77.domain.utils.TIMEOUT_REQUEST
import com.edurda77.domain.utils.USER_PREFERENCES
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.security.SecureRandom
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.X509TrustManager

@OptIn(UnstableApi::class)
val baseModule = module {
    single<DataStore<Preferences>> {
        PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler(
                produceNewData = { emptyPreferences() }
            ),
            scope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
            produceFile = { androidContext().preferencesDataStoreFile(USER_PREFERENCES) }
        )
    }

    single<ApiCamera> {
        val trustAllCerts = TrustAllCerts()
        val client = OkHttpClient.Builder()
            .hostnameVerifier { _, _ -> true }
            .sslSocketFactory(
                trustAllCerts.sslSocketFactory,
                trustAllCerts.trustManager
            )
            .readTimeout(60, TimeUnit.SECONDS)
            .connectTimeout(60, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(ApiCamera::class.java)
    }

    single<HttpClient> {
        HttpClient(OkHttp) {
            install(HttpTimeout) {
                requestTimeoutMillis = 3000000
                connectTimeoutMillis = 600000
                socketTimeoutMillis = 3000000
            }
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                })
            }
        }
    }

    single<OkHttpClient> {
        OkHttpClient.Builder()
            .readTimeout(TIMEOUT_REQUEST, TimeUnit.SECONDS)
            //.pingInterval(10, TimeUnit.SECONDS)
            .build()
    }


    single<ExoPlayer> {
        val renderersFactory = DefaultExtractorsFactory()
            .setFragmentedMp4ExtractorFlags(
                FragmentedMp4Extractor.FLAG_WORKAROUND_IGNORE_TFDT_BOX
            )
        ExoPlayer
            .Builder(androidContext())
            .setMediaSourceFactory(
                DefaultMediaSourceFactory(
                    androidContext(),
                    renderersFactory
                )
            )
            .build()
    }
}


@SuppressLint("CustomX509TrustManager")
internal class TrustAllCerts : X509TrustManager {

    @SuppressLint("TrustAllX509TrustManager")
    override fun checkClientTrusted(
        chain: Array<out java.security.cert.X509Certificate>?,
        authType: String?
    ) {
    }

    @SuppressLint("TrustAllX509TrustManager")
    override fun checkServerTrusted(
        chain: Array<out java.security.cert.X509Certificate>?,
        authType: String?
    ) {
    }

    override fun getAcceptedIssuers(): Array<out java.security.cert.X509Certificate> = arrayOf()

    val trustManager: X509TrustManager = this
    val sslSocketFactory: SSLSocketFactory = SSLContext.getInstance("SSL")
        .also { it.init(null, arrayOf(this), SecureRandom()) }
        .socketFactory
}