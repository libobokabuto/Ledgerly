package com.example.shouzhang.update

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException

interface UpdateHttp {
    @Throws(UpdateException::class)
    fun getText(url: String): String

    @Throws(UpdateException::class)
    fun download(url: String, destination: File)
}

/**
 * Minimal GitHub-only HTTPS client built on [HttpURLConnection]. No token is
 * attached and no non-GitHub URL is opened.
 */
class HttpUrlConnectionUpdateHttp(
    private val connectTimeoutMs: Int = 8_000,
    private val readTimeoutMs: Int = 15_000,
    private val downloadReadTimeoutMs: Int = 60_000
) : UpdateHttp {
    override fun getText(url: String): String {
        var connection: HttpURLConnection? = null
        try {
            connection = openConnection(url, readTimeoutMs)
            checkResponse(connection, connection.responseCode)
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (e: UpdateException) {
            throw e
        } catch (e: SocketTimeoutException) {
            throw UpdateException(UpdateFailure(UpdateFailureKind.TIMEOUT), e)
        } catch (e: UnknownHostException) {
            throw UpdateException(UpdateFailure(UpdateFailureKind.NETWORK), e)
        } catch (e: IOException) {
            throw UpdateException(UpdateFailure(UpdateFailureKind.NETWORK), e)
        } finally {
            connection?.let { runCatching { it.disconnect() } }
        }
    }

    override fun download(url: String, destination: File) {
        var connection: HttpURLConnection? = null
        try {
            connection = openConnection(url, downloadReadTimeoutMs)
            checkResponse(connection, connection.responseCode)
            destination.parentFile?.mkdirs()
            connection.inputStream.use { input ->
                FileOutputStream(destination).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var total = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        total += read
                        if (total > MAX_APK_BYTES) {
                            throw UpdateException(
                                UpdateFailure(UpdateFailureKind.IO, "安装包超过大小限制")
                            )
                        }
                        output.write(buffer, 0, read)
                    }
                }
            }
        } catch (e: UpdateException) {
            throw e
        } catch (e: SocketTimeoutException) {
            throw UpdateException(UpdateFailure(UpdateFailureKind.TIMEOUT), e)
        } catch (e: UnknownHostException) {
            throw UpdateException(UpdateFailure(UpdateFailureKind.NETWORK), e)
        } catch (e: IOException) {
            throw UpdateException(UpdateFailure(UpdateFailureKind.NETWORK), e)
        } finally {
            connection?.let { runCatching { it.disconnect() } }
        }
    }

    private fun openConnection(url: String, timeoutMs: Int): HttpURLConnection {
        var current = url
        repeat(MAX_REDIRECTS + 1) {
            if (!isAllowedUpdateUrl(current)) {
                throw UpdateException(UpdateFailure(UpdateFailureKind.UNSAFE_URL))
            }
            val connection = URL(current).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = connectTimeoutMs
            connection.readTimeout = timeoutMs
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("User-Agent", USER_AGENT)
            connection.setRequestProperty(
                "Accept",
                "application/vnd.github+json, application/octet-stream"
            )
            val code = connection.responseCode
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                val location = connection.getHeaderField("Location")
                connection.disconnect()
                if (location.isNullOrBlank()) {
                    throw UpdateException(UpdateFailure(UpdateFailureKind.HTTP, "重定向缺少地址"))
                }
                current = URL(URL(current), location).toString()
            } else {
                return connection
            }
        }
        throw UpdateException(UpdateFailure(UpdateFailureKind.HTTP, "重定向次数过多"))
    }

    private fun checkResponse(connection: HttpURLConnection, code: Int) {
        if (code == 403 || code == 429) {
            throw UpdateException(UpdateFailure(UpdateFailureKind.RATE_LIMITED))
        }
        if (code !in 200..299) {
            throw UpdateException(UpdateFailure(UpdateFailureKind.HTTP, "HTTP $code"))
        }
    }

    private companion object {
        const val MAX_REDIRECTS = 5
        const val MAX_APK_BYTES = 200L * 1024 * 1024
        const val USER_AGENT = "Shouzhang-Android-UpdateCheck"
    }
}
