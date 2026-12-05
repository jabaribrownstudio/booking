package com.jabaribrownstudio.admin

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import java.io.ByteArrayOutputStream

/** Round profile picture, or the person's initials when they haven't set one. */
@Composable
fun Avatar(avatar: String, name: String, size: Dp, modifier: Modifier = Modifier) {
    val bmp = remember(avatar) {
        try {
            if (avatar.isBlank()) null else {
                val bytes = Base64.decode(avatar.substringAfter("base64,"), Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }
        } catch (e: Exception) { null }
    }
    Box(modifier.size(size).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
        if (bmp != null) Image(bmp, null, Modifier.size(size), contentScale = ContentScale.Crop)
        else Text(
            name.trim().split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "?" },
            fontWeight = FontWeight.ExtraBold, fontSize = (size.value * 0.36f).sp, color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/** Reads the chosen picture, crops it to a centred square, shrinks it and returns base64 JPEG (small enough to store). Null if unreadable. */
fun prepareAvatar(ctx: android.content.Context, uri: Uri): String? = try {
    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
    var sample = 1
    while (opts.outWidth / sample > 1024 || opts.outHeight / sample > 1024) sample *= 2
    val src = ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) }
    if (src == null) null else {
        val side = minOf(src.width, src.height)
        val sq = Bitmap.createBitmap(src, (src.width - side) / 2, (src.height - side) / 2, side, side)
        var px = 256; var q = 82; var out: String
        while (true) {
            val scaled = Bitmap.createScaledBitmap(sq, px, px, true)
            val bo = ByteArrayOutputStream(); scaled.compress(Bitmap.CompressFormat.JPEG, q, bo)
            out = Base64.encodeToString(bo.toByteArray(), Base64.NO_WRAP)
            if (out.length < 36000 || px <= 96) break
            if (q > 60) q -= 10 else px -= 32
        }
        out
    }
} catch (e: Exception) { null }
