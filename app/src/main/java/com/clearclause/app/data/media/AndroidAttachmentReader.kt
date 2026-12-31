package com.clearclause.app.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.clearclause.app.core.constants.StorageConstants
import com.clearclause.app.domain.model.AttachmentPayload
import com.clearclause.app.domain.repository.AttachmentReader
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidAttachmentReader @Inject constructor(
    @ApplicationContext private val context: Context
) : AttachmentReader {

    override suspend fun readFromUri(uriString: String, mimeHint: String?): AttachmentPayload? =
        withContext(Dispatchers.IO) {
            val uri = Uri.parse(uriString)
            val resolver = context.contentResolver
            val resolvedMime = mimeHint ?: resolver.getType(uri) ?: StorageConstants.MIME_IMAGE_JPEG

            if (resolvedMime.startsWith("image/")) {
                val bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                    ?: return@withContext null
                val previewBytes = compressScaledJpeg(bitmap)
                AttachmentPayload(
                    title = "Screenshot Image",
                    base64Data = Base64.encodeToString(previewBytes, Base64.NO_WRAP),
                    mimeType = StorageConstants.MIME_IMAGE_JPEG,
                    previewBytes = previewBytes
                )
            } else {
                val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return@withContext null
                AttachmentPayload(
                    title = "PDF Statement (${bytes.size / 1024} KB)",
                    base64Data = Base64.encodeToString(bytes, Base64.NO_WRAP),
                    mimeType = StorageConstants.MIME_PDF,
                    previewBytes = null
                )
            }
        }

    override suspend fun encodeCameraImage(jpegBytes: ByteArray): AttachmentPayload =
        withContext(Dispatchers.IO) {
            val bitmap = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size)
            val scaledBytes = if (bitmap != null) compressScaledJpeg(bitmap) else jpegBytes
            AttachmentPayload(
                title = "Camera Scan",
                base64Data = Base64.encodeToString(scaledBytes, Base64.NO_WRAP),
                mimeType = StorageConstants.MIME_IMAGE_JPEG,
                previewBytes = scaledBytes
            )
        }

    private fun compressScaledJpeg(source: Bitmap): ByteArray {
        val ratio = minOf(
            StorageConstants.MAX_IMAGE_DIM_PX.toFloat() / source.width,
            StorageConstants.MAX_IMAGE_DIM_PX.toFloat() / source.height
        )
        val scaled = if (ratio < 1f) {
            Bitmap.createScaledBitmap(
                source,
                (source.width * ratio).toInt().coerceAtLeast(1),
                (source.height * ratio).toInt().coerceAtLeast(1),
                true
            )
        } else {
            source
        }
        val stream = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, StorageConstants.JPEG_QUALITY, stream)
        return stream.toByteArray()
    }
}
