package com.example.shouzhang.update

import java.io.File

class UpdateRepository(private val updatesDir: File) {

    @Throws(UpdateException::class)
    fun fetchLatestRelease(http: UpdateHttp): ReleaseInfo {
        val text = try {
            http.getText(UPDATE_API_URL)
        } catch (e: UpdateException) {
            throw e
        } catch (e: Exception) {
            throw UpdateException(UpdateFailure(UpdateFailureKind.NETWORK), e)
        }
        return parseRelease(text)
            ?: throw UpdateException(UpdateFailure(UpdateFailureKind.INVALID_RESPONSE))
    }

    @Throws(UpdateException::class)
    fun resolveTarget(release: ReleaseInfo): UpdateTarget {
        val apkAsset = selectApkAsset(release)
            ?: throw UpdateException(UpdateFailure(UpdateFailureKind.NO_APK_ASSET))
        val shaAsset = selectSha256Asset(release, apkAsset)
            ?: throw UpdateException(UpdateFailure(UpdateFailureKind.NO_SHA256_ASSET))
        if (!isAllowedUpdateUrl(apkAsset.downloadUrl) ||
            !isAllowedUpdateUrl(shaAsset.downloadUrl)
        ) {
            throw UpdateException(UpdateFailure(UpdateFailureKind.UNSAFE_URL))
        }
        return UpdateTarget(
            versionTag = release.tagName,
            apkAsset = apkAsset,
            sha256Asset = shaAsset
        )
    }

    @Throws(UpdateException::class)
    fun downloadAndVerify(http: UpdateHttp, target: UpdateTarget): File {
        if (!isAllowedUpdateUrl(target.apkAsset.downloadUrl) ||
            !isAllowedUpdateUrl(target.sha256Asset.downloadUrl)
        ) {
            throw UpdateException(UpdateFailure(UpdateFailureKind.UNSAFE_URL))
        }
        if (!updatesDir.exists() && !updatesDir.mkdirs()) {
            throw UpdateException(UpdateFailure(UpdateFailureKind.IO, "无法创建更新目录"))
        }
        updatesDir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".part") }
            ?.forEach { it.delete() }

        val fileName = safeApkFileName(target.apkAsset.name, target.versionTag)
        val part = File(updatesDir, "$fileName.part")
        val finalFile = File(updatesDir, fileName)
        try {
            val shaText = http.getText(target.sha256Asset.downloadUrl)
            val expected = parseSha256(shaText)
                ?: throw UpdateException(UpdateFailure(UpdateFailureKind.CHECKSUM_INVALID))
            http.download(target.apkAsset.downloadUrl, part)
            if (!part.exists() || part.length() == 0L) {
                throw UpdateException(UpdateFailure(UpdateFailureKind.IO, "下载的安装包为空"))
            }
            val actual = sha256Of(part)
            if (!actual.equals(expected, ignoreCase = true)) {
                throw UpdateException(UpdateFailure(UpdateFailureKind.CHECKSUM_MISMATCH))
            }
            if (finalFile.exists()) finalFile.delete()
            if (!part.renameTo(finalFile)) {
                throw UpdateException(UpdateFailure(UpdateFailureKind.IO, "无法保存安装包"))
            }
            return finalFile
        } catch (e: UpdateException) {
            part.delete()
            throw e
        } catch (e: Exception) {
            part.delete()
            throw UpdateException(UpdateFailure(UpdateFailureKind.IO), e)
        }
    }
}
