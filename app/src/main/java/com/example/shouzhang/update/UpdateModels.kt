package com.example.shouzhang.update

data class ReleaseAsset(
    val name: String,
    val downloadUrl: String,
    val size: Long = 0L
)

data class ReleaseInfo(
    val tagName: String,
    val assets: List<ReleaseAsset>
)

data class UpdateTarget(
    val versionTag: String,
    val apkAsset: ReleaseAsset,
    val sha256Asset: ReleaseAsset
)

enum class UpdateFailureKind {
    NETWORK,
    TIMEOUT,
    RATE_LIMITED,
    HTTP,
    INVALID_RESPONSE,
    NO_APK_ASSET,
    NO_SHA256_ASSET,
    CHECKSUM_INVALID,
    CHECKSUM_MISMATCH,
    UNSAFE_URL,
    IO,
    INSTALL_FAILED
}

data class UpdateFailure(
    val kind: UpdateFailureKind,
    val detail: String? = null
) {
    fun userMessage(): String = when (kind) {
        UpdateFailureKind.NETWORK -> "检查失败：网络不可用，请稍后重试"
        UpdateFailureKind.TIMEOUT -> "检查失败：连接 GitHub 超时，请稍后重试"
        UpdateFailureKind.RATE_LIMITED -> "检查失败：GitHub API 请求过于频繁，请稍后再试"
        UpdateFailureKind.HTTP -> "检查失败：GitHub 返回异常${detail?.let { "（$it）" } ?: ""}"
        UpdateFailureKind.INVALID_RESPONSE -> "检查失败：无法解析 GitHub Release 信息"
        UpdateFailureKind.NO_APK_ASSET -> "检查失败：该 Release 没有可用的 APK 资产"
        UpdateFailureKind.NO_SHA256_ASSET -> "校验失败：该 Release 缺少 .sha256 文件，已拒绝安装"
        UpdateFailureKind.CHECKSUM_INVALID -> "校验失败：.sha256 内容格式不正确，已拒绝安装"
        UpdateFailureKind.CHECKSUM_MISMATCH -> "校验失败：APK 与 .sha256 不一致，已拒绝安装"
        UpdateFailureKind.UNSAFE_URL -> "安全检查失败：更新地址不是 GitHub 官方 HTTPS 地址"
        UpdateFailureKind.IO -> "下载失败，请检查网络或剩余空间后重试"
        UpdateFailureKind.INSTALL_FAILED -> "无法打开系统安装器，请检查“安装未知应用”权限"
    }
}

class UpdateException(
    val failure: UpdateFailure,
    cause: Throwable? = null
) : Exception(failure.userMessage(), cause)
