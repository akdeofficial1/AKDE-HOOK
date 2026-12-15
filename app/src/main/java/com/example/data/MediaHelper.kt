package com.example.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private const val TAG = "MediaHelper"

object MediaHelper {

  suspend fun decodeScaledBitmapFromUri(
    context: Context,
    uri: Uri,
    maxDimension: Int = 960,
  ): Bitmap? =
    withContext(Dispatchers.IO) {
      try {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val origW = boundsOpts.outWidth
        val origH = boundsOpts.outHeight
        if (origW <= 0 || origH <= 0) return@withContext null

        var sampleSize = 1
        while (origW / sampleSize > maxDimension * 2 || origH / sampleSize > maxDimension * 2) {
          sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded =
          context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
          } ?: return@withContext null

        scaleBitmapDown(decoded, maxDimension)
      } catch (e: Exception) {
        Log.e(TAG, "Failed to decode bitmap from uri: $uri", e)
        null
      }
    }

  suspend fun decodeScaledBitmapFromPath(
    path: String,
    maxDimension: Int = 1080,
  ): Bitmap? =
    withContext(Dispatchers.IO) {
      try {
        val file = File(path)
        if (!file.exists()) return@withContext null
        val bmp = BitmapFactory.decodeFile(path) ?: return@withContext null
        scaleBitmapDown(bmp, maxDimension)
      } catch (e: Exception) {
        Log.e(TAG, "Failed to decode bitmap from path: $path", e)
        null
      }
    }

  private fun scaleBitmapDown(bitmap: Bitmap, maxDimension: Int): Bitmap {
    val w = bitmap.width
    val h = bitmap.height
    if (w <= maxDimension && h <= maxDimension) return bitmap
    val ratio = maxDimension.toFloat() / maxOf(w, h).toFloat()
    val targetW = (w * ratio).toInt().coerceAtLeast(1)
    val targetH = (h * ratio).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
  }

  suspend fun extractVideoFramesFromUri(
    context: Context,
    uri: Uri,
    frameCount: Int = 5,
    maxDimension: Int = 640,
  ): List<Bitmap> =
    withContext(Dispatchers.IO) {
      val retriever = MediaMetadataRetriever()
      val frames = mutableListOf<Bitmap>()
      try {
        retriever.setDataSource(context, uri)
        val durationMs =
          retriever
            .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            ?.toLongOrNull() ?: 10_000L
        val safeDurationUs = (durationMs.coerceAtLeast(1000L)) * 1000L
        val count = frameCount.coerceIn(1, 6)
        for (i in 0 until count) {
          val fraction = if (count == 1) 0.1f else (i.toFloat() / (count - 1).toFloat())
          val timeUs = (safeDurationUs * fraction).toLong().coerceIn(100_000L, safeDurationUs - 100_000L)
          val raw =
            retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
              ?: retriever.getFrameAtTime(timeUs)
          if (raw != null) {
            frames.add(scaleBitmapDown(raw, maxDimension))
          }
        }
      } catch (e: Exception) {
        Log.e(TAG, "Failed extracting frames from video uri: $uri", e)
      } finally {
        try {
          retriever.release()
        } catch (_: Exception) {
        }
      }
      frames
    }

  suspend fun saveBitmapToCache(
    context: Context,
    bitmap: Bitmap,
    prefix: String = "slide",
  ): String? =
    withContext(Dispatchers.IO) {
      try {
        val dir = File(context.cacheDir, "images").apply { mkdirs() }
        val outFile = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { fos ->
          bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
        }
        outFile.absolutePath
      } catch (e: Exception) {
        Log.e(TAG, "Failed saving bitmap to cache", e)
        null
      }
    }

  suspend fun saveMp4ToGallery(
    context: Context,
    mp4File: File,
    displayTitle: String,
  ): Uri? =
    withContext(Dispatchers.IO) {
      if (!mp4File.exists()) return@withContext null
      try {
        val safeName =
          displayTitle
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .take(48)
            .ifBlank { "HookFYP_Promo" } + "_${System.currentTimeMillis()}.mp4"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          val values =
            ContentValues().apply {
              put(MediaStore.Video.Media.DISPLAY_NAME, safeName)
              put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
              put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/HookFYP")
              put(MediaStore.Video.Media.IS_PENDING, 1)
            }
          val resolver = context.contentResolver
          val itemUri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
            ?: return@withContext null
          resolver.openOutputStream(itemUri)?.use { out ->
            mp4File.inputStream().use { input -> input.copyTo(out) }
          }
          values.clear()
          values.put(MediaStore.Video.Media.IS_PENDING, 0)
          resolver.update(itemUri, values, null, null)
          itemUri
        } else {
          FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", mp4File)
        }
      } catch (e: Exception) {
        Log.e(TAG, "Failed saving video to MediaStore gallery", e)
        null
      }
    }

  fun shareVideoFile(
    context: Context,
    mp4File: File,
    caption: String,
  ): Boolean {
    if (!mp4File.exists()) return false
    return try {
      val contentUri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", mp4File)
      val intent =
        Intent(Intent.ACTION_SEND).apply {
          type = "video/mp4"
          putExtra(Intent.EXTRA_STREAM, contentUri)
          if (caption.isNotBlank()) {
            putExtra(Intent.EXTRA_TEXT, caption)
          }
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
      val chooser = Intent.createChooser(intent, "Bagikan Video Promosi ke WhatsApp / Sosmed")
      chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      context.startActivity(chooser)
      true
    } catch (e: Exception) {
      Log.e(TAG, "Failed to share video file", e)
      false
    }
  }
}
