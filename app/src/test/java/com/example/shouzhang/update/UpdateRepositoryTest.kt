package com.example.shouzhang.update

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.security.MessageDigest

class UpdateRepositoryTest {
    @get:Rule
    val temp = TemporaryFolder()

    private val apkUrl =
        "https://github.com/libobokabuto/Ledgerly/releases/download/0.12/shouzhang-0.12.apk"
    private val shaUrl = "$apkUrl.sha256"

    private class FakeHttp(
        var onText: (String) -> String = { error("unexpected text request: $it") },
        var onDownload: (String, File) -> Unit = { url, _ ->
            error("unexpected download request: $url")
        }
    ) : UpdateHttp {
        override fun getText(url: String): String = onText(url)
        override fun download(url: String, destination: File) = onDownload(url, destination)
    }

    private fun releaseJson(
        tag: String = "0.12",
        assets: List<Pair<String, String>>
    ): String {
        val assetsJson = assets.joinToString(",") { (name, url) ->
            """{"name":"$name","browser_download_url":"$url","size":10}"""
        }
        return """{"tag_name":"$tag","draft":false,"prerelease":false,"assets":[$assetsJson]}"""
    }

    private fun validJson(): String = releaseJson(
        assets = listOf(
            "shouzhang-0.12.apk" to apkUrl,
            "shouzhang-0.12.apk.sha256" to shaUrl
        )
    )

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }

    private fun updatesDir(): File = File(temp.root, "updates")

    private fun repository(): UpdateRepository = UpdateRepository(updatesDir())

    private fun failureOf(block: () -> Unit): UpdateFailure {
        val exception = assertThrows(UpdateException::class.java) { block() }
        return exception.failure
    }

    @Test
    fun downloadsAndVerifiesMatchingApk() {
        val apkBytes = "debug apk bytes".toByteArray()
        val hash = sha256(apkBytes)
        val http = FakeHttp(
            onText = { url ->
                when (url) {
                    UPDATE_API_URL -> validJson()
                    shaUrl -> "$hash  shouzhang-0.12.apk\n"
                    else -> error("unexpected text request: $url")
                }
            },
            onDownload = { url, destination ->
                assertEquals(apkUrl, url)
                destination.writeBytes(apkBytes)
            }
        )
        val repo = repository()
        val release = repo.fetchLatestRelease(http)
        assertEquals("0.12", release.tagName)
        val target = repo.resolveTarget(release)
        val file = repo.downloadAndVerify(http, target)

        assertEquals("shouzhang-0.12.apk", file.name)
        assertArrayEquals(apkBytes, file.readBytes())
        assertFalse(File(file.parentFile, "${file.name}.part").exists())
    }

    @Test
    fun checksumMismatchRefusesAndDeletesDownloadedApk() {
        val apkBytes = "tampered apk".toByteArray()
        val http = FakeHttp(
            onText = { url ->
                when (url) {
                    UPDATE_API_URL -> validJson()
                    shaUrl -> "0".repeat(64)
                    else -> error("unexpected text request: $url")
                }
            },
            onDownload = { _, destination -> destination.writeBytes(apkBytes) }
        )
        val repo = repository()
        val target = repo.resolveTarget(repo.fetchLatestRelease(http))

        assertEquals(
            UpdateFailureKind.CHECKSUM_MISMATCH,
            failureOf { repo.downloadAndVerify(http, target) }.kind
        )
        assertTrue(updatesDir().listFiles().isNullOrEmpty())
    }

    @Test
    fun missingSha256AssetIsRejectedBeforeDownload() {
        val http = FakeHttp(
            onText = {
                releaseJson(assets = listOf("shouzhang-0.12.apk" to apkUrl))
            }
        )
        val repo = repository()
        val release = repo.fetchLatestRelease(http)
        assertEquals(
            UpdateFailureKind.NO_SHA256_ASSET,
            failureOf { repo.resolveTarget(release) }.kind
        )
    }

    @Test
    fun missingApkAssetIsRejected() {
        val http = FakeHttp(
            onText = {
                releaseJson(
                    assets = listOf(
                        "shouzhang-0.12.apk.sha256" to shaUrl,
                        "notes.txt" to apkUrl
                    )
                )
            }
        )
        val repo = repository()
        val release = repo.fetchLatestRelease(http)
        assertEquals(
            UpdateFailureKind.NO_APK_ASSET,
            failureOf { repo.resolveTarget(release) }.kind
        )
    }

    @Test
    fun malformedReleaseJsonIsRejected() {
        val http = FakeHttp(onText = { "<html>not json</html>" })
        assertEquals(
            UpdateFailureKind.INVALID_RESPONSE,
            failureOf { repository().fetchLatestRelease(http) }.kind
        )
    }

    @Test
    fun networkFailurePropagates() {
        val http = FakeHttp(
            onText = { throw UpdateException(UpdateFailure(UpdateFailureKind.NETWORK)) }
        )
        assertEquals(
            UpdateFailureKind.NETWORK,
            failureOf { repository().fetchLatestRelease(http) }.kind
        )
    }

    @Test
    fun invalidShaContentIsRejectedWithoutDownloading() {
        var downloadCalled = false
        val http = FakeHttp(
            onText = { url ->
                when (url) {
                    UPDATE_API_URL -> validJson()
                    shaUrl -> "not-a-sha"
                    else -> error("unexpected text request: $url")
                }
            },
            onDownload = { _, _ -> downloadCalled = true }
        )
        val repo = repository()
        val target = repo.resolveTarget(repo.fetchLatestRelease(http))

        assertEquals(
            UpdateFailureKind.CHECKSUM_INVALID,
            failureOf { repo.downloadAndVerify(http, target) }.kind
        )
        assertFalse(downloadCalled)
        assertTrue(updatesDir().listFiles().isNullOrEmpty())
    }

    @Test
    fun downloadFailureCleansPartFile() {
        val http = FakeHttp(
            onText = { url ->
                when (url) {
                    UPDATE_API_URL -> validJson()
                    shaUrl -> "a".repeat(64)
                    else -> error("unexpected text request: $url")
                }
            },
            onDownload = { _, destination ->
                destination.writeBytes("partial".toByteArray())
                throw UpdateException(UpdateFailure(UpdateFailureKind.TIMEOUT))
            }
        )
        val repo = repository()
        val target = repo.resolveTarget(repo.fetchLatestRelease(http))

        assertEquals(
            UpdateFailureKind.TIMEOUT,
            failureOf { repo.downloadAndVerify(http, target) }.kind
        )
        assertTrue(updatesDir().listFiles().isNullOrEmpty())
    }

    @Test
    fun nonGitHubAssetUrlIsRejected() {
        val unsafeApk = "https://evil.example/shouzhang-0.12.apk"
        val http = FakeHttp(
            onText = {
                releaseJson(
                    assets = listOf(
                        "shouzhang-0.12.apk" to unsafeApk,
                        "shouzhang-0.12.apk.sha256" to shaUrl
                    )
                )
            }
        )
        val repo = repository()
        val release = repo.fetchLatestRelease(http)
        assertEquals(
            UpdateFailureKind.UNSAFE_URL,
            failureOf { repo.resolveTarget(release) }.kind
        )
    }
}
