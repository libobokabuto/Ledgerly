package com.example.shouzhang.update

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URI
import java.security.MessageDigest

const val UPDATE_REPO_OWNER = "libobokabuto"
const val UPDATE_REPO_NAME = "Ledgerly"
const val UPDATE_API_URL =
    "https://api.github.com/repos/$UPDATE_REPO_OWNER/$UPDATE_REPO_NAME/releases/latest"

enum class UpdateDecision { NO_UPDATE, SKIPPED, PROMPT }

private val VERSION_SPLIT = Regex("[^0-9]+")
private val SHA256_REGEX = Regex("(?i)(?<![0-9a-f])[0-9a-f]{64}(?![0-9a-f])")
private val SAFE_FILE_REGEX = Regex("[^A-Za-z0-9._-]")

fun normalizeTag(tag: String): String = tag.trim().removePrefix("v").removePrefix("V")

fun versionParts(version: String): List<Int> =
    normalizeTag(version)
        .split(VERSION_SPLIT)
        .filter { it.isNotEmpty() }
        .mapNotNull { it.toIntOrNull() }

/** Numeric segment comparison: 0.9 < 0.11, 0.12 == 0.12.0, 0.12.1 > 0.12. */
fun compareVersions(a: String, b: String): Int {
    val left = versionParts(a)
    val right = versionParts(b)
    val size = maxOf(left.size, right.size)
    for (index in 0 until size) {
        val l = left.getOrElse(index) { 0 }
        val r = right.getOrElse(index) { 0 }
        if (l != r) return l.compareTo(r)
    }
    return 0
}

/**
 * Startup / proactive prompt decision.
 * - latest not higher than current -> NO_UPDATE
 * - latest is the skipped version (or lower) -> SKIPPED
 * - a higher version than the skipped one -> PROMPT
 */
fun decideUpdate(
    currentVersion: String,
    latestTag: String,
    skippedVersion: String?
): UpdateDecision {
    if (compareVersions(latestTag, currentVersion) <= 0) return UpdateDecision.NO_UPDATE
    val skipped = skippedVersion?.takeIf { it.isNotBlank() }
    if (skipped != null && compareVersions(latestTag, skipped) <= 0) {
        return UpdateDecision.SKIPPED
    }
    return UpdateDecision.PROMPT
}

/** Parses the GitHub `releases/latest` response; drafts and prereleases are not updates. */
fun parseRelease(json: String): ReleaseInfo? {
    val root = runCatching { JSONObject(json) }.getOrNull() ?: return null
    if (root.optBoolean("draft", false) || root.optBoolean("prerelease", false)) return null
    val tag = root.optString("tag_name", "").trim()
    if (tag.isBlank()) return null
    val assetsArray = root.optJSONArray("assets") ?: JSONArray()
    val assets = buildList {
        for (index in 0 until assetsArray.length()) {
            val item = assetsArray.optJSONObject(index) ?: continue
            val name = item.optString("name", "").trim()
            val url = item.optString("browser_download_url", "").trim()
            if (name.isNotEmpty() && url.isNotEmpty()) {
                add(ReleaseAsset(name = name, downloadUrl = url, size = item.optLong("size", 0L)))
            }
        }
    }
    return ReleaseInfo(tagName = tag, assets = assets)
}

/** Prefer the documented `shouzhang-<tag>.apk`; fall back to a single APK asset. */
fun selectApkAsset(release: ReleaseInfo): ReleaseAsset? {
    val expected = "shouzhang-${normalizeTag(release.tagName)}.apk"
    release.assets.firstOrNull { it.name.equals(expected, ignoreCase = true) }?.let { return it }
    return release.assets
        .filter { it.name.endsWith(".apk", ignoreCase = true) }
        .singleOrNull()
}

/** The checksum asset must belong to the same Release and name the selected APK. */
fun selectSha256Asset(release: ReleaseInfo, apkAsset: ReleaseAsset): ReleaseAsset? {
    val expected = "${apkAsset.name}.sha256"
    return release.assets.firstOrNull { it.name.equals(expected, ignoreCase = true) }
}

/** Accepts `sha256sum`-style `<64 hex>  filename` content and returns lowercase hex. */
fun parseSha256(text: String): String? =
    SHA256_REGEX.find(text)?.value?.lowercase()

fun sha256Of(file: File): String {
    val digest = MessageDigest.getInstance("SHA-256")
    file.inputStream().use { input ->
        val buffer = ByteArray(64 * 1024)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            digest.update(buffer, 0, read)
        }
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
}

fun safeApkFileName(assetName: String, tag: String): String {
    val base = assetName.substringAfterLast('/').substringAfterLast('\\')
    val cleaned = base.replace(SAFE_FILE_REGEX, "_").trim('.')
    if (cleaned.endsWith(".apk", ignoreCase = true) && cleaned.length > 4 && !cleaned.contains("..")) {
        return cleaned
    }
    val safeTag = normalizeTag(tag).replace(SAFE_FILE_REGEX, "_")
    return "shouzhang-$safeTag.apk"
}

/**
 * Only HTTPS GitHub API / Release asset URLs are allowed. Redirects are checked
 * hop by hop before any request is issued.
 */
fun isAllowedUpdateUrl(url: String): Boolean {
    val uri = runCatching { URI(url) }.getOrNull() ?: return false
    if (!uri.scheme.equals("https", ignoreCase = true)) return false
    val host = uri.host?.lowercase() ?: return false
    val path = uri.path ?: ""
    return when {
        host == "api.github.com" ->
            path == "/repos/$UPDATE_REPO_OWNER/$UPDATE_REPO_NAME/releases/latest"
        host == "github.com" ->
            path.startsWith("/$UPDATE_REPO_OWNER/$UPDATE_REPO_NAME/releases/download/")
        host.endsWith(".githubusercontent.com") -> true
        else -> false
    }
}
