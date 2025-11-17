package com.finalprojectgroupae.immunization

import android.app.Application
import coil.ImageLoader
import coil.decode.SvgDecoder
import coil.util.CoilUtils
import okhttp3.OkHttpClient

class ImmunizationPlannerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val okHttpClient = OkHttpClient.Builder()
            .cache(CoilUtils.createDefaultCache(this))
            .build()
        ImageLoader.Builder(this)
            .okHttpClient(okHttpClient)
            .components {
                add(SvgDecoder.Factory())
            }
            .build()
    }
}

