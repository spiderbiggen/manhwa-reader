package com.spiderbiggen.manga.data.source.remote

import android.content.Context
import android.content.ContextWrapper
import com.spiderbiggen.manga.data.source.local.repository.SessionRepository
import com.spiderbiggen.manga.data.usecase.auth.SessionEndFlag
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import java.io.File
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class HttpClientFactoryTest {
    @get:Rule val folder = TemporaryFolder()

    @Test
    fun `given a cacheable response when a new client asks again then it is read from disk`() =
        runBlocking {
            val context = FolderContext(folder.root)
            val factory =
                HttpClientFactory(context, Json, SessionRepository(context), SessionEndFlag())

            CountingServer().use { server ->
                val bodies =
                    List(2) {
                        factory.create(server.url).use { client ->
                            client.get("series").bodyAsText()
                        }
                    }

                assertEquals(listOf("cached", "cached"), bodies)
                assertEquals(1, server.requests.get())
            }
        }
}

private class FolderContext(private val folder: File) : ContextWrapper(null) {
    override fun getApplicationContext(): Context = this

    override fun getCacheDir(): File = folder.resolve("cache")

    override fun getFilesDir(): File = folder.resolve("files")
}

private val RESPONSE =
    listOf(
            "HTTP/1.1 200 OK",
            "Cache-Control: max-age=60",
            "Content-Length: 6",
            "Connection: close",
            "",
            "cached",
        )
        .joinToString("\r\n")

/** Answers every request with a response that may be cached for a minute. */
private class CountingServer : AutoCloseable {
    private val socket = ServerSocket(0, 0, InetAddress.getLoopbackAddress())
    val url = "http://${socket.inetAddress.hostAddress}:${socket.localPort}/"
    val requests = AtomicInteger()

    init {
        val _ = thread(isDaemon = true) { while (!socket.isClosed) runCatching { answer() } }
    }

    private fun answer() {
        socket.accept().use { connection ->
            val reader = connection.getInputStream().bufferedReader()
            while (!reader.readLine().isNullOrEmpty()) Unit
            val _ = requests.incrementAndGet()
            connection.getOutputStream().write(RESPONSE.toByteArray())
        }
    }

    override fun close() = socket.close()
}
