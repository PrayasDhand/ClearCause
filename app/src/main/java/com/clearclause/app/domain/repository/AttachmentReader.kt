package com.clearclause.app.domain.repository

import com.clearclause.app.domain.model.AttachmentPayload

interface AttachmentReader {
    suspend fun readFromUri(uriString: String, mimeHint: String?): AttachmentPayload?
    suspend fun encodeCameraImage(jpegBytes: ByteArray): AttachmentPayload
}
