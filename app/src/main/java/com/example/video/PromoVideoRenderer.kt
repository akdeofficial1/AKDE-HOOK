package com.example.video

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.util.Log
import com.example.data.MediaHelper
import com.example.model.PromoSlideDraft
import com.example.model.PromoVideoTheme
import com.example.model.VideoAspectRatio
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private const val TAG = "PromoVideoRenderer"

object PromoVideoRenderer {

  suspend fun renderPromoVideo(
    context: Context,
    title: String,
    slides: List<PromoSlideDraft>,
    aspectRatio: VideoAspectRatio,
    theme: PromoVideoTheme,
    badgeText: String,
    ctaText: String,
    onProgress: (Float) -> Unit,
  ): File =
    withContext(Dispatchers.IO) {
      require(slides.isNotEmpty()) { "Tambahkan minimal 1 slide untuk membuat video." }

      val width = aspectRatio.widthPx
      val height = aspectRatio.heightPx
      val fps = 24
      val frameDurationUs = 1_000_000L / fps

      // Preload scaled bitmaps for each slide
      val slideBitmaps: List<Bitmap?> =
        slides.map { slide ->
          when {
            !slide.generatedImagePath.isNullOrBlank() ->
              MediaHelper.decodeScaledBitmapFromPath(slide.generatedImagePath, maxDimension = 1080)
            !slide.imageUriString.isNullOrBlank() ->
              MediaHelper.decodeScaledBitmapFromUri(
                context,
                Uri.parse(slide.imageUriString),
                maxDimension = 1080,
              )
            else -> null
          }
        }

      val outputDir = File(context.cacheDir, "videos").apply { mkdirs() }
      val safePrefix =
        title.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(32).ifBlank { "promo" }
      val outputFile = File(outputDir, "${safePrefix}_${System.currentTimeMillis()}.mp4")

      val format =
        MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
          setInteger(
            MediaFormat.KEY_COLOR_FORMAT,
            MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface,
          )
          setInteger(MediaFormat.KEY_BIT_RATE, 2_400_000)
          setInteger(MediaFormat.KEY_FRAME_RATE, fps)
          setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

      var encoder: MediaCodec? = null
      var muxer: MediaMuxer? = null
      var inputSurface: android.view.Surface? = null
      var muxerStarted = false

      try {
        encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        inputSurface = encoder.createInputSurface()
        muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        encoder.start()

        val bufferInfo = MediaCodec.BufferInfo()
        var videoTrackIndex = -1
        var writtenFrames = 0L

        fun drainEncoder(endOfStream: Boolean) {
          if (endOfStream) {
            encoder.signalEndOfInputStream()
          }
          while (true) {
            val outputIndex = encoder.dequeueOutputBuffer(bufferInfo, 10_000L)
            when {
              outputIndex == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                if (!endOfStream) break
              }
              outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                if (muxerStarted) {
                  throw IllegalStateException("Output format changed twice")
                }
                videoTrackIndex = muxer.addTrack(encoder.outputFormat)
                muxer.start()
                muxerStarted = true
              }
              outputIndex >= 0 -> {
                val encodedData =
                  encoder.getOutputBuffer(outputIndex)
                    ?: throw IllegalStateException("Encoder output buffer $outputIndex was null")

                if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                  bufferInfo.size = 0
                }
                if (bufferInfo.size != 0) {
                  if (!muxerStarted) {
                    throw IllegalStateException("Muxer hasn't started")
                  }
                  encodedData.position(bufferInfo.offset)
                  encodedData.limit(bufferInfo.offset + bufferInfo.size)
                  bufferInfo.presentationTimeUs = writtenFrames * frameDurationUs
                  muxer.writeSampleData(videoTrackIndex, encodedData, bufferInfo)
                  writtenFrames++
                }
                encoder.releaseOutputBuffer(outputIndex, false)
                if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                  break
                }
              }
            }
          }
        }

        val totalFrames = slides.sumOf { it.durationSeconds.coerceIn(2, 6) * fps }
        var renderedFrames = 0

        slides.forEachIndexed { slideIndex, slide ->
          val slideFrameCount = slide.durationSeconds.coerceIn(2, 6) * fps
          val bmp = slideBitmaps[slideIndex]
          for (f in 0 until slideFrameCount) {
            val progress = f.toFloat() / maxOf(1, slideFrameCount - 1).toFloat()
            val canvas = inputSurface.lockCanvas(null)
            try {
              PromoSlideCanvasPainter.drawSlideFrame(
                canvas = canvas,
                width = width,
                height = height,
                slide = slide,
                slideBitmap = bmp,
                theme = theme,
                badgeText = badgeText,
                ctaText = ctaText,
                slideIndex = slideIndex,
                totalSlides = slides.size,
                slideProgress = progress,
              )
            } finally {
              inputSurface.unlockCanvasAndPost(canvas)
            }
            drainEncoder(endOfStream = false)
            renderedFrames++
            if (renderedFrames % 6 == 0 || renderedFrames == totalFrames) {
              onProgress(renderedFrames.toFloat() / totalFrames.toFloat())
            }
          }
        }

        drainEncoder(endOfStream = true)
        onProgress(1f)
        Log.d(TAG, "Successfully rendered MP4 (${writtenFrames} frames) at ${outputFile.absolutePath}")
        outputFile
      } finally {
        try {
          inputSurface?.release()
        } catch (_: Exception) {
        }
        try {
          encoder?.stop()
          encoder?.release()
        } catch (_: Exception) {
        }
        try {
          if (muxerStarted) {
            muxer?.stop()
          }
          muxer?.release()
        } catch (_: Exception) {
        }
      }
    }
}
