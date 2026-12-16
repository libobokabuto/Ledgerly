package com.example.shouzhang.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateRulesTest {
    private val apkUrl =
        "https://github.com/libobokabuto/Ledgerly/releases/download/0.12/shouzhang-0.12.apk"
    private val shaUrl = "$apkUrl.sha256"

    @Test
    fun comparesVersionsNumericallyAndIgnoresLeadingV() {
        assertTrue(compareVersions("0.12", "0.11") > 0)
        assertTrue(compareVersions("0.9", "0.11") < 0)
        assertTrue(compareVersions("1.0", "0.99") > 0)
        assertTrue(compareVersions("0.12.1", "0.12") > 0)
        assertEquals(0, compareVersions("0.12", "0.12.0"))
        assertEquals(0, compareVersions("v0.12", "0.12"))
    }

    @Test
    fun decideUpdateHandlesNoUpdateSkipAndHigherVersion() {
        assertEquals(
            UpdateDecision.NO_UPDATE,
            decideUpdate("0.11", "0.11", null)
        )
        assertEquals(
            UpdateDecision.NO_UPDATE,
            decideUpdate("0.11", "0.10", null)
        )
        assertEquals(
            UpdateDecision.PROMPT,
            decideUpdate("0.11", "0.12", null)
        )
        assertEquals(
            UpdateDecision.SKIPPED,
            decideUpdate("0.11", "0.12", "0.12")
        )
        assertEquals(
            UpdateDecision.SKIPPED,
            decideUpdate("0.11", "0.12", "v0.12")
        )
        assertEquals(
            UpdateDecision.PROMPT,
            decideUpdate("0.11", "0.12", "0.11")
        )
        assertEquals(
            UpdateDecision.PROMPT,
            decideUpdate("0.11", "0.13", "0.12")
        )
        assertEquals(
            UpdateDecision.SKIPPED,
            decideUpdate("0.11", "0.12", "0.13")
        )
    }

    @Test
    fun parsesStableGitHubRelease() {
        val json = """
            {
              "tag_name": "0.12",
              "draft": false,
              "prerelease": false,
              "assets": [
                {"name": "shouzhang-0.12.apk", "browser_download_url": "$apkUrl", "size": 123},
                {"name": "shouzhang-0.12.apk.sha256", "browser_download_url": "$shaUrl", "size": 64}
              ]
            }
        """.trimIndent()
        val release = parseRelease(json)
        assertNotNull(release)
        assertEquals("0.12", release!!.tagName)
        assertEquals(2, release.assets.size)
        assertEquals("shouzhang-0.12.apk", release.assets[0].name)
        assertEquals(123L, release.assets[0].size)
        assertEquals(shaUrl, release.assets[1].downloadUrl)
    }

    @Test
    fun rejectsDraftPrereleaseAndMalformedRelease() {
        assertNull(parseRelease("""{"tag_name":"0.12","draft":true,"assets":[]}"""))
        assertNull(parseRelease("""{"tag_name":"0.12","prerelease":true,"assets":[]}"""))
        assertNull(parseRelease("""{"tag_name":"","assets":[]}"""))
        assertNull(parseRelease("""{"message":"Not Found"}"""))
        assertNull(parseRelease("<html>not json</html>"))
    }

    @Test
    fun selectsExpectedApkAssetOrSingleFallback() {
        val exact = ReleaseInfo(
            tagName = "0.12",
            assets = listOf(
                ReleaseAsset("other.apk", "https://github.com/x/y/releases/download/0.12/other.apk"),
                ReleaseAsset("shouzhang-0.12.apk", apkUrl),
                ReleaseAsset("shouzhang-0.12.apk.sha256", shaUrl)
            )
        )
        assertEquals("shouzhang-0.12.apk", selectApkAsset(exact)?.name)

        val fallback = ReleaseInfo(
            tagName = "0.12",
            assets = listOf(ReleaseAsset("app-release.apk", apkUrl))
        )
        assertEquals("app-release.apk", selectApkAsset(fallback)?.name)

        val ambiguous = ReleaseInfo(
            tagName = "0.12",
            assets = listOf(
                ReleaseAsset("a.apk", apkUrl),
                ReleaseAsset("b.apk", apkUrl)
            )
        )
        assertNull(selectApkAsset(ambiguous))
        assertNull(selectApkAsset(ReleaseInfo("0.12", emptyList())))
    }

    @Test
    fun selectsChecksumAssetForTheSelectedApkOnly() {
        val apk = ReleaseAsset("shouzhang-0.12.apk", apkUrl)
        val release = ReleaseInfo(
            tagName = "0.12",
            assets = listOf(
                apk,
                ReleaseAsset("shouzhang-0.13.apk.sha256", shaUrl)
            )
        )
        assertNull(selectSha256Asset(release, apk))

        val withSha = ReleaseInfo(
            tagName = "0.12",
            assets = listOf(apk, ReleaseAsset("shouzhang-0.12.apk.sha256", shaUrl))
        )
        assertEquals(
            "shouzhang-0.12.apk.sha256",
            selectSha256Asset(withSha, apk)?.name
        )
    }

    @Test
    fun parsesSha256Files() {
        val hash = "A".repeat(64)
        assertEquals(
            "a".repeat(64),
            parseSha256("$hash  shouzhang-0.12.apk\n")
        )
        assertEquals(
            "b".repeat(64),
            parseSha256("${"b".repeat(64)}\n")
        )
        assertEquals("0".repeat(64), parseSha256("0".repeat(64)))
        assertNull(parseSha256("abc"))
        assertNull(parseSha256("z".repeat(64)))
        assertNull(parseSha256(""))
        assertNull(parseSha256("a".repeat(65)))
    }

    @Test
    fun onlyAllowsHttpsGitHubApiAndReleaseUrls() {
        assertTrue(isAllowedUpdateUrl(UPDATE_API_URL))
        assertTrue(isAllowedUpdateUrl(apkUrl))
        assertTrue(isAllowedUpdateUrl(shaUrl))
        assertTrue(
            isAllowedUpdateUrl(
                "https://objects.githubusercontent.com/github-production-release-asset/abc"
            )
        )
        assertFalse(isAllowedUpdateUrl(apkUrl.replace("https://", "http://")))
        assertFalse(isAllowedUpdateUrl("https://evil.example/shouzhang-0.12.apk"))
        assertFalse(
            isAllowedUpdateUrl(
                "https://github.com/other/repo/releases/download/0.12/shouzhang-0.12.apk"
            )
        )
        assertFalse(
            isAllowedUpdateUrl(
                "https://api.github.com/repos/libobokabuto/Ledgerly/releases/tags/0.12"
            )
        )
        assertFalse(isAllowedUpdateUrl("not a url"))
    }

    @Test
    fun sanitizesDownloadedApkFileName() {
        assertEquals("shouzhang-0.12.apk", safeApkFileName("shouzhang-0.12.apk", "0.12"))
        assertEquals("shouzhang_0.12.apk", safeApkFileName("shouzhang 0.12.apk", "0.12"))
        assertEquals(
            "shouzhang-0.12.apk",
            safeApkFileName("not-an-apk.bin", "0.12")
        )
    }

    @Test
    fun failureMessagesExplainRefusalAndChecksumErrors() {
        assertTrue(
            UpdateFailure(UpdateFailureKind.NO_SHA256_ASSET).userMessage().contains(".sha256")
        )
        assertTrue(
            UpdateFailure(UpdateFailureKind.CHECKSUM_MISMATCH).userMessage().contains("不一致")
        )
        assertTrue(
            UpdateFailure(UpdateFailureKind.CHECKSUM_INVALID).userMessage().contains("拒绝安装")
        )
    }
}
