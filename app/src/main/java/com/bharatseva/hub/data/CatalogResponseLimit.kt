package com.bharatseva.hub.data

import java.io.IOException
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.asResponseBody
import okio.Buffer
import okio.ForwardingSource
import okio.buffer

/** Bound the decoded response, including responses without a Content-Length header. */
object CatalogResponseLimit {
    const val MAX_BYTES: Long = 8L * 1024 * 1024

    fun apply(body: ResponseBody, maxBytes: Long = MAX_BYTES): ResponseBody {
        require(maxBytes > 0)
        if (body.contentLength() > maxBytes) {
            body.close()
            throw IOException("Catalogue response exceeds size limit")
        }
        val source = object : ForwardingSource(body.source()) {
            private var total = 0L
            override fun read(sink: Buffer, byteCount: Long): Long {
                val read = super.read(sink, minOf(byteCount, maxBytes - total + 1))
                if (read > 0) {
                    total += read
                    if (total > maxBytes) throw IOException("Catalogue response exceeds size limit")
                }
                return read
            }
        }.buffer()
        return source.asResponseBody(body.contentType(), body.contentLength())
    }
}
