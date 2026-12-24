package com.mohannedabuhassira.bookmarkme.core.data.save

import android.content.Context
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.mohannedabuhassira.bookmarkme.core.model.Site
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

/**
 * Picks a site's brand color from its favicon. Runs once per site, when its first bookmark is
 * saved. The favicon is loaded through Coil's shared [coil.ImageLoader], so cards later show it
 * from the same cache.
 */
internal class SiteColorExtractor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    suspend fun brandColorHex(site: Site): Long {
        val request = ImageRequest.Builder(context)
            .data(site.faviconUrl)
            .allowHardware(false)
            .build()
        val result = context.imageLoader.execute(request) as? SuccessResult
        if (result == null) {
            Timber.d("Couldn't load %s's favicon, using the default color", site.domain)
            return Site.DEFAULT_BRAND_COLOR_HEX
        }

        return withContext(Dispatchers.Default) {
            val palette = Palette.from(result.drawable.toBitmap()).generate()
            val swatch = listOfNotNull(
                palette.vibrantSwatch,
                palette.darkVibrantSwatch,
                palette.dominantSwatch,
                palette.mutedSwatch
            ).firstOrNull { ColorUtils.calculateLuminance(it.rgb) < MAX_LUMINANCE }

            swatch?.let { it.rgb.toLong() and 0xFFFFFFFFL } ?: Site.DEFAULT_BRAND_COLOR_HEX
        }
    }

    private companion object {
        /** Lighter colors, like a white logo background, would leave cards and tabs untinted. */
        const val MAX_LUMINANCE = 0.85
    }
}
