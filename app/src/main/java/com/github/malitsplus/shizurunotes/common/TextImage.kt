package com.github.malitsplus.shizurunotes.common

import java.util.Collections

/***
 * Addresses of images that contain text (event logos). The kr and custom databases look for the Korean file first
 * and fall back to the Japanese file with the same path. Plain icons use Statics directly
 */
object TextImage {
    // Files that answered 404 since the app started, so that they are not requested again
    private val missing = Collections.synchronizedSet(HashSet<String>())

    fun urls(jpUrl: String, server: String): List<String> =
        if (server == "jp") listOf(jpUrl)
        else listOf(jpUrl.replace(Statics.IMAGE_URL, Statics.API_URL), jpUrl)

    fun markMissing(url: String) {
        missing.add(url)
    }

    fun withoutMissing(urls: List<String>): List<String> = urls.filterNot { it in missing }
}
