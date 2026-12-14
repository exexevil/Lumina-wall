package com.example.blur

import android.graphics.Bitmap
import kotlin.math.abs

/**
 * High-performance O(1)-per-pixel separable StackBlur algorithm.
 * Never modifies the input bitmap; writes into a dedicated ARGB_8888 output bitmap.
 */
object StackBlurProcessor {
  fun blur(source: Bitmap, radius: Int): Bitmap {
    if (radius <= 0) {
      return source.copy(Bitmap.Config.ARGB_8888, false)
    }

    val safeRadius = radius.coerceIn(1, 120)
    val bitmap =
      if (source.config == Bitmap.Config.ARGB_8888 && source.isMutable) {
        source.copy(Bitmap.Config.ARGB_8888, true)
      } else {
        source.copy(Bitmap.Config.ARGB_8888, true)
      }

    val w = bitmap.width
    val h = bitmap.height
    if (w <= 1 || h <= 1) return bitmap

    val pix = IntArray(w * h)
    bitmap.getPixels(pix, 0, w, 0, 0, w, h)

    val wm = w - 1
    val hm = h - 1
    val wh = w * h
    val div = safeRadius + safeRadius + 1

    val r = IntArray(wh)
    val g = IntArray(wh)
    val b = IntArray(wh)

    var rsum: Int
    var gsum: Int
    var bsum: Int
    var x: Int
    var y: Int
    var i: Int
    var p: Int
    var yp: Int
    var yi = 0
    var yw = 0

    val vmin = IntArray(maxOf(w, h))

    var divsum = (div + 1) shr 1
    divsum *= divsum
    val dv = IntArray(256 * divsum)
    i = 0
    while (i < 256 * divsum) {
      dv[i] = i / divsum
      i++
    }

    val stack = Array(div) { IntArray(3) }
    var stackpointer: Int
    var stackstart: Int
    var sir: IntArray
    var rbs: Int
    val r1 = safeRadius + 1
    var routsum: Int
    var goutsum: Int
    var boutsum: Int
    var rinsum: Int
    var ginsum: Int
    var binsum: Int

    y = 0
    while (y < h) {
      bsum = 0
      gsum = 0
      rsum = 0
      boutsum = 0
      goutsum = 0
      routsum = 0
      binsum = 0
      ginsum = 0
      rinsum = 0
      i = -safeRadius
      while (i <= safeRadius) {
        p = pix[yi + minOf(wm, maxOf(i, 0))]
        sir = stack[i + safeRadius]
        sir[0] = (p and 0xff0000) shr 16
        sir[1] = (p and 0x00ff00) shr 8
        sir[2] = p and 0x0000ff
        rbs = r1 - abs(i)
        rsum += sir[0] * rbs
        gsum += sir[1] * rbs
        bsum += sir[2] * rbs
        if (i > 0) {
          rinsum += sir[0]
          ginsum += sir[1]
          binsum += sir[2]
        } else {
          routsum += sir[0]
          goutsum += sir[1]
          boutsum += sir[2]
        }
        i++
      }
      stackpointer = safeRadius

      x = 0
      while (x < w) {
        r[yi] = dv[rsum]
        g[yi] = dv[gsum]
        b[yi] = dv[bsum]

        rsum -= routsum
        gsum -= goutsum
        bsum -= boutsum

        stackstart = stackpointer - safeRadius + div
        sir = stack[stackstart % div]

        routsum -= sir[0]
        goutsum -= sir[1]
        boutsum -= sir[2]

        if (y == 0) {
          vmin[x] = minOf(x + safeRadius + 1, wm)
        }
        p = pix[yw + vmin[x]]

        sir[0] = (p and 0xff0000) shr 16
        sir[1] = (p and 0x00ff00) shr 8
        sir[2] = p and 0x0000ff

        rinsum += sir[0]
        ginsum += sir[1]
        binsum += sir[2]

        rsum += rinsum
        gsum += ginsum
        bsum += binsum

        stackpointer = (stackpointer + 1) % div
        sir = stack[stackpointer % div]

        routsum += sir[0]
        goutsum += sir[1]
        boutsum += sir[2]

        rinsum -= sir[0]
        ginsum -= sir[1]
        binsum -= sir[2]

        yi++
        x++
      }
      yw += w
      y++
    }

    x = 0
    while (x < w) {
      bsum = 0
      gsum = 0
      rsum = 0
      boutsum = 0
      goutsum = 0
      routsum = 0
      binsum = 0
      ginsum = 0
      rinsum = 0
      yp = -safeRadius * w
      i = -safeRadius
      while (i <= safeRadius) {
        yi = maxOf(0, yp) + x
        sir = stack[i + safeRadius]
        sir[0] = r[yi]
        sir[1] = g[yi]
        sir[2] = b[yi]
        rbs = r1 - abs(i)
        rsum += r[yi] * rbs
        gsum += g[yi] * rbs
        bsum += b[yi] * rbs
        if (i > 0) {
          rinsum += sir[0]
          ginsum += sir[1]
          binsum += sir[2]
        } else {
          routsum += sir[0]
          goutsum += sir[1]
          boutsum += sir[2]
        }
        if (i < hm) {
          yp += w
        }
        i++
      }
      yi = x
      stackpointer = safeRadius
      y = 0
      while (y < h) {
        pix[yi] =
          (0xff000000.toInt() and pix[yi]) or
            (dv[rsum] shl 16) or
            (dv[gsum] shl 8) or
            dv[bsum]

        rsum -= routsum
        gsum -= goutsum
        bsum -= boutsum

        stackstart = stackpointer - safeRadius + div
        sir = stack[stackstart % div]

        routsum -= sir[0]
        goutsum -= sir[1]
        boutsum -= sir[2]

        if (x == 0) {
          vmin[y] = minOf(y + r1, hm) * w
        }
        p = x + vmin[y]

        sir[0] = r[p]
        sir[1] = g[p]
        sir[2] = b[p]

        rinsum += sir[0]
        ginsum += sir[1]
        binsum += sir[2]

        rsum += rinsum
        gsum += ginsum
        bsum += binsum

        stackpointer = (stackpointer + 1) % div
        sir = stack[stackpointer]

        routsum += sir[0]
        goutsum += sir[1]
        boutsum += sir[2]

        rinsum -= sir[0]
        ginsum -= sir[1]
        binsum -= sir[2]

        yi += w
        y++
      }
      x++
    }

    bitmap.setPixels(pix, 0, w, 0, 0, w, h)
    return bitmap
  }
}
