package com.example.video

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.model.PromoSlideDraft
import com.example.model.PromoVideoTheme
import com.example.model.SlideTransition
import kotlin.math.sin

object PromoSlideCanvasPainter {

  fun drawSlideFrame(
    canvas: Canvas,
    width: Int,
    height: Int,
    slide: PromoSlideDraft,
    slideBitmap: Bitmap?,
    theme: PromoVideoTheme,
    badgeText: String,
    ctaText: String,
    slideIndex: Int,
    totalSlides: Int,
    slideProgress: Float,
  ) {
    val w = width.toFloat()
    val h = height.toFloat()
    val clampedProgress = slideProgress.coerceIn(0f, 1f)

    // 1. Background gradient
    val bgPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader =
          LinearGradient(
            0f,
            0f,
            w,
            h,
            theme.bgStartArgb,
            theme.bgEndArgb,
            Shader.TileMode.CLAMP,
          )
      }
    canvas.drawRect(0f, 0f, w, h, bgPaint)

    // Subtle decorative accent glow
    val glowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = theme.accentArgb
        alpha = 46
      }
    canvas.drawCircle(w * 0.85f, h * 0.16f, minOf(w, h) * 0.34f, glowPaint)
    glowPaint.color = theme.badgeBgArgb
    glowPaint.alpha = 32
    canvas.drawCircle(w * 0.15f, h * 0.82f, minOf(w, h) * 0.30f, glowPaint)

    // 2. Slide image (with Ken Burns / transition motion)
    val enterProgress = (clampedProgress / 0.22f).coerceIn(0f, 1f)
    val alphaFactor =
      if (slide.transition == SlideTransition.FADE) {
        (enterProgress * 255).toInt().coerceIn(60, 255)
      } else {
        255
      }

    if (slideBitmap != null) {
      val mediaMarginX = w * 0.07f
      val mediaTop = h * 0.14f
      val mediaBottom = if (w > h) h * 0.66f else h * 0.56f
      val mediaRect = RectF(mediaMarginX, mediaTop, w - mediaMarginX, mediaBottom)
      val cornerRadius = minOf(w, h) * 0.045f

      canvas.save()
      val clipPath =
        android.graphics.Path().apply {
          addRoundRect(mediaRect, cornerRadius, cornerRadius, android.graphics.Path.Direction.CW)
        }
      canvas.clipPath(clipPath)

      val scaleBoost =
        when (slide.transition) {
          SlideTransition.ZOOM_IN -> 1.0f + 0.09f * clampedProgress
          SlideTransition.SLIDE_UP -> 1.04f
          SlideTransition.FADE -> 1.02f + 0.04f * clampedProgress
        }

      val srcW = slideBitmap.width.toFloat()
      val srcH = slideBitmap.height.toFloat()
      val dstW = mediaRect.width()
      val dstH = mediaRect.height()
      val baseScale = maxOf(dstW / srcW, dstH / srcH) * scaleBoost
      val drawW = srcW * baseScale
      val drawH = srcH * baseScale
      val left = mediaRect.centerX() - drawW / 2f
      val top = mediaRect.centerY() - drawH / 2f
      val dstRect = RectF(left, top, left + drawW, top + drawH)

      val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        alpha = alphaFactor
      }
      canvas.drawBitmap(slideBitmap, Rect(0, 0, slideBitmap.width, slideBitmap.height), dstRect, imgPaint)
      canvas.restore()

      // Card border around product photo
      val borderPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = maxOf(2f, minOf(w, h) * 0.005f)
          color = theme.accentArgb
          alpha = 180
        }
      canvas.drawRoundRect(mediaRect, cornerRadius, cornerRadius, borderPaint)
    } else {
      // Stylish geometric product stage placeholder when no image attached
      val stageRect = RectF(w * 0.10f, h * 0.16f, w * 0.90f, if (w > h) h * 0.56f else h * 0.48f)
      val stagePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = theme.accentArgb
          alpha = 28
        }
      val r = minOf(w, h) * 0.05f
      canvas.drawRoundRect(stageRect, r, r, stagePaint)
      val stroke =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = maxOf(2f, minOf(w, h) * 0.004f)
          color = theme.badgeBgArgb
          alpha = 110
        }
      canvas.drawRoundRect(stageRect, r, r, stroke)
    }

    // 3. Top Story Progress Segments
    val segPadding = w * 0.06f
    val segGap = w * 0.015f
    val segCount = totalSlides.coerceAtLeast(1)
    val totalBarW = w - segPadding * 2f - segGap * (segCount - 1)
    val segW = totalBarW / segCount
    val segH = maxOf(4f, h * 0.006f)
    val segY = h * 0.045f
    val segPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    for (i in 0 until segCount) {
      val sx = segPadding + i * (segW + segGap)
      segPaint.color = theme.textArgb
      segPaint.alpha = 55
      canvas.drawRoundRect(RectF(sx, segY, sx + segW, segY + segH), segH / 2f, segH / 2f, segPaint)

      val fillRatio =
        when {
          i < slideIndex -> 1f
          i == slideIndex -> clampedProgress
          else -> 0f
        }
      if (fillRatio > 0f) {
        segPaint.color = theme.accentArgb
        segPaint.alpha = 255
        canvas.drawRoundRect(
          RectF(sx, segY, sx + segW * fillRatio, segY + segH),
          segH / 2f,
          segH / 2f,
          segPaint,
        )
      }
    }

    // 4. Top Promo Badge
    if (badgeText.isNotBlank()) {
      val badgeTextSize = minOf(w, h) * 0.036f
      val badgePaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          color = if (theme == PromoVideoTheme.CLEAN_MINIMAL) 0xFFFFFFFF.toInt() else 0xFF0D0C14.toInt()
          textSize = badgeTextSize
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
      val measured = badgePaint.measureText(badgeText.uppercase())
      val padX = badgeTextSize * 0.9f
      val padY = badgeTextSize * 0.45f
      val pillW = minOf(measured + padX * 2f, w * 0.84f)
      val pillH = badgeTextSize + padY * 2f
      val pillLeft = (w - pillW) / 2f
      val pillTop = h * 0.075f
      val pillPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = theme.badgeBgArgb
        }
      canvas.drawRoundRect(
        RectF(pillLeft, pillTop, pillLeft + pillW, pillTop + pillH),
        pillH / 2f,
        pillH / 2f,
        pillPaint,
      )
      val textX = pillLeft + (pillW - minOf(measured, pillW - padX)) / 2f
      val textY = pillTop + padY + badgeTextSize * 0.84f
      canvas.drawText(badgeText.uppercase(), textX, textY, badgePaint)
    }

    // 5. Animated Headline & Subtitle
    val textTopBase =
      when {
        slideBitmap != null && w > h -> h * 0.69f
        slideBitmap != null -> h * 0.60f
        else -> h * 0.54f
      }
    val slideUpOffset =
      if (slide.transition == SlideTransition.SLIDE_UP) (1f - enterProgress) * (h * 0.045f)
      else 0f

    val textAreaWidth = (w * 0.86f).toInt().coerceAtLeast(100)
    val headlineSize = minOf(w, h) * (if (w > h) 0.062f else 0.066f)
    val headlinePaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = theme.textArgb
        alpha = alphaFactor
        textSize = headlineSize
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        setShadowLayer(8f, 0f, 3f, 0x88000000.toInt())
      }

    val headlineLayout =
      StaticLayout.Builder
        .obtain(slide.headline, 0, slide.headline.length, headlinePaint, textAreaWidth)
        .setAlignment(Layout.Alignment.ALIGN_CENTER)
        .setLineSpacing(0f, 1.08f)
        .setMaxLines(3)
        .build()

    canvas.save()
    canvas.translate((w - textAreaWidth) / 2f, textTopBase + slideUpOffset)
    headlineLayout.draw(canvas)
    canvas.restore()

    if (slide.subtitle.isNotBlank()) {
      val subSize = minOf(w, h) * (if (w > h) 0.036f else 0.039f)
      val subPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          color = theme.textArgb
          alpha = (alphaFactor * 0.88f).toInt().coerceIn(0, 255)
          textSize = subSize
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
      val subLayout =
        StaticLayout.Builder
          .obtain(slide.subtitle, 0, slide.subtitle.length, subPaint, textAreaWidth)
          .setAlignment(Layout.Alignment.ALIGN_CENTER)
          .setLineSpacing(0f, 1.15f)
          .setMaxLines(3)
          .build()
      canvas.save()
      canvas.translate(
        (w - textAreaWidth) / 2f,
        textTopBase + slideUpOffset + headlineLayout.height + h * 0.018f,
      )
      subLayout.draw(canvas)
      canvas.restore()
    }

    // 6. Bottom CTA Pill with subtle pulse
    if (ctaText.isNotBlank()) {
      val pulse = 1.0f + 0.025f * sin(clampedProgress * Math.PI.toFloat() * 4f)
      val ctaSize = minOf(w, h) * 0.038f
      val ctaTextPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          color = 0xFFFFFFFF.toInt()
          textSize = ctaSize
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
      val ctaWidth = minOf(w * 0.84f, ctaTextPaint.measureText(ctaText) + ctaSize * 2.2f) * pulse
      val ctaHeight = (ctaSize * 2.1f) * pulse
      val ctaLeft = (w - ctaWidth) / 2f
      val ctaBottom = h * 0.935f
      val ctaTop = ctaBottom - ctaHeight
      val ctaBgPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = theme.accentArgb
        }
      canvas.drawRoundRect(
        RectF(ctaLeft, ctaTop, ctaLeft + ctaWidth, ctaBottom),
        ctaHeight / 2f,
        ctaHeight / 2f,
        ctaBgPaint,
      )
      val textW = ctaTextPaint.measureText(ctaText)
      canvas.drawText(
        ctaText,
        (w - minOf(textW, ctaWidth - ctaSize * 0.8f)) / 2f,
        ctaTop + ctaHeight * 0.64f,
        ctaTextPaint,
      )
    }
  }
}
