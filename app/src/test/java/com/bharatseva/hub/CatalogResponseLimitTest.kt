package com.bharatseva.hub

import com.bharatseva.hub.data.CatalogResponseLimit
import java.io.IOException
import java.io.ByteArrayOutputStream
import java.net.ServerSocket
import java.util.zip.GZIPOutputStream
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.ResponseBody.Companion.asResponseBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CatalogResponseLimitTest {
    @Test fun allowsAResponseAtTheLimit() {
        val body = Buffer().writeUtf8("12345").asResponseBody(null, -1)
        assertEquals("12345", CatalogResponseLimit.apply(body, 5).string())
    }

    @Test fun rejectsAnOversizedStreamWithoutDeclaredLength() {
        val body = Buffer().writeUtf8("123456").asResponseBody(null, -1)
        assertThrows(IOException::class.java) { CatalogResponseLimit.apply(body, 5).string() }
    }

    @Test fun rejectsAnOversizedDeclaredLength() {
        val body = Buffer().writeUtf8("123456").asResponseBody(null, 6)
        assertThrows(IOException::class.java) { CatalogResponseLimit.apply(body, 5) }
    }

    @Test fun limitAppliesAfterOkHttpDecompressesGzip() {
        val compressed = ByteArrayOutputStream().also { output ->
            GZIPOutputStream(output).use { it.write("123456".toByteArray()) }
        }.toByteArray()
        ServerSocket(0).use { server ->
            val responder = Thread {
                server.accept().use { socket ->
                    val input = socket.getInputStream().bufferedReader()
                    while (!input.readLine().isNullOrEmpty()) { /* Consume request headers. */ }
                    val output = socket.getOutputStream()
                    output.write("HTTP/1.1 200 OK\r\nContent-Encoding: gzip\r\nContent-Length: ${compressed.size}\r\nConnection: close\r\n\r\n".toByteArray())
                    output.write(compressed)
                    output.flush()
                }
            }
            responder.start()
            val client = OkHttpClient.Builder().addInterceptor { chain ->
                val response = chain.proceed(chain.request())
                response.newBuilder().body(CatalogResponseLimit.apply(response.body!!, 5)).build()
            }.build()
            try {
                val request = Request.Builder().url("http://127.0.0.1:${server.localPort}/").build()
                client.newCall(request).execute().use { response ->
                    assertThrows(IOException::class.java) { response.body!!.string() }
                }
            } finally {
                responder.join(5_000)
                client.dispatcher.executorService.shutdown()
                client.connectionPool.evictAll()
            }
        }
    }
}
