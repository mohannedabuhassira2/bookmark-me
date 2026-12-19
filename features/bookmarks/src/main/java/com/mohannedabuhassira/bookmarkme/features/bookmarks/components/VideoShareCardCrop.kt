package com.mohannedabuhassira.bookmarkme.features.bookmarks.components

import android.graphics.Bitmap
import coil.size.Size
import coil.transform.Transformation
import kotlin.math.roundToInt

/**
 * Crops a TikTok video share card to the vertical video in its middle.
 *
 * TikTok's og:image for a video is a "video-share-card": the 9:16 video centred on a square or
 * wide canvas of blurred side bars. Cropping to a 9:16 strip of the full height leaves just the
 * video (and the play button drawn on it).
 */
class VideoShareCardCrop : Transformation {

    override val cacheKey: String = "VideoShareCardCrop"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap {
        val width = (input.height * VIDEO_ASPECT_RATIO).roundToInt()
        if (width >= input.width) return input
        return Bitmap.createBitmap(input, (input.width - width) / 2, 0, width, input.height)
    }

    companion object {
        private const val VIDEO_ASPECT_RATIO = 9f / 16f

        fun appliesTo(imageUrl: String): Boolean = "video-share-card" in imageUrl
    }
}
