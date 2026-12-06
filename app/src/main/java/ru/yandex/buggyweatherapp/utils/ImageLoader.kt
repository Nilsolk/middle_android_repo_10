package ru.yandex.buggyweatherapp.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.URL

/** Loads and caches images. */
object ImageLoader {
    private val imageCache = object : LruCache<String, Bitmap>(4 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    /** Loads an image from a URL. */
    suspend fun loadImage(url: String): Bitmap? {
        imageCache.get(url)?.let { return it }

        return withContext(Dispatchers.IO) {
            try {
                val connection = URL(url).openConnection().apply {
                    connectTimeout = 5000
                    readTimeout = 5000
                }
                connection.getInputStream().use { BitmapFactory.decodeStream(it) }
                    ?.also { imageCache.put(url, it) }
            } catch (_: IOException) {
                null
            }
        }
    }
}
