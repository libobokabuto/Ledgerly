package com.example.shouzhang.update

import android.content.Context
import java.io.File

/**
 * Debug-only local mock: pretends a Release exists, copies this debug APK as the
 * download and (optionally) returns a wrong SHA-256. No GitHub Release or tag is
 * created and no network request is made.
 */
class DebugUpdateMockProvider(context: Context) : UpdateMockProvider {
    private val context = context.applicationContext

    override fun create(tag: String, failChecksum: Boolean): UpdateMockSpec? {
        val normalized = normalizeTag(tag)
        if (normalized.isBlank()) return null
        val apkName = "shouzhang-$normalized.apk"
        val baseUrl =
            "https://github.com/$UPDATE_REPO_OWNER/$UPDATE_REPO_NAME/releases/download/$normalized"
        val apkAsset = ReleaseAsset(name = apkName, downloadUrl = "$baseUrl/$apkName")
        val shaAsset = ReleaseAsset(
            name = "$apkName.sha256",
            downloadUrl = "$baseUrl/$apkName.sha256"
        )
        val target = UpdateTarget(
            versionTag = normalized,
            apkAsset = apkAsset,
            sha256Asset = shaAsset
        )
        return UpdateMockSpec(
            tagName = normalized,
            target = target,
            http = MockHttp(context, failChecksum)
        )
    }

    private class MockHttp(
        private val context: Context,
        private val failChecksum: Boolean
    ) : UpdateHttp {
        override fun getText(url: String): String {
            if (!isAllowedUpdateUrl(url)) {
                throw UpdateException(UpdateFailure(UpdateFailureKind.UNSAFE_URL))
            }
            if (!url.endsWith(".sha256")) {
                throw UpdateException(UpdateFailure(UpdateFailureKind.INVALID_RESPONSE))
            }
            val sourceApk = File(context.applicationInfo.sourceDir)
            return if (failChecksum) "0".repeat(64) else sha256Of(sourceApk)
        }

        override fun download(url: String, destination: File) {
            if (!isAllowedUpdateUrl(url)) {
                throw UpdateException(UpdateFailure(UpdateFailureKind.UNSAFE_URL))
            }
            val sourceApk = File(context.applicationInfo.sourceDir)
            destination.parentFile?.mkdirs()
            sourceApk.copyTo(destination, overwrite = true)
        }
    }
}
