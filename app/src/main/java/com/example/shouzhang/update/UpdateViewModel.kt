package com.example.shouzhang.update

import android.app.Application
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class UpdateUiState(
    val checking: Boolean = false,
    val dialogVisible: Boolean = false,
    val availableTag: String? = null,
    val manualMessage: String? = null,
    val manualError: Boolean = false,
    val downloading: Boolean = false,
    val dialogStatus: String? = null,
    val dialogError: String? = null,
    val lastCheckAt: Long = 0L
)

fun appVersionName(context: Context): String {
    val name = runCatching {
        val pm = context.packageManager
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, 0)
        }
        info.versionName
    }.getOrNull()
    return name?.takeIf { it.isNotBlank() } ?: "0.11"
}

class UpdateViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application
    private val prefs = UpdatePreferences(app)
    private val repository = UpdateRepository(File(app.filesDir, "updates"))
    private val realHttp: UpdateHttp = HttpUrlConnectionUpdateHttp()
    private val mockProvider: UpdateMockProvider? = UpdateDebugHooks.provider(app)

    private val _uiState = MutableStateFlow(
        UpdateUiState(lastCheckAt = prefs.lastCheckAt())
    )
    val uiState: StateFlow<UpdateUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val currentVersion: String = appVersionName(app)

    private var activeHttp: UpdateHttp = realHttp
    private var activeTarget: UpdateTarget? = null
    private var pendingInstallFile: File? = null
    private var startupChecked = false
    private var checkRunning = false

    /** Called once on app start; failures stay silent and never block the home screen. */
    fun checkOnStartup() {
        if (startupChecked) return
        startupChecked = true
        runCheck(manual = false)
    }

    fun checkManually() {
        runCheck(manual = true)
    }

    private fun runCheck(manual: Boolean) {
        if (checkRunning || _uiState.value.downloading) return
        checkRunning = true
        _uiState.update {
            it.copy(
                checking = true,
                manualMessage = if (manual) null else it.manualMessage,
                manualError = if (manual) false else it.manualError
            )
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val release = repository.fetchLatestRelease(realHttp)
                    if (compareVersions(release.tagName, currentVersion) <= 0) {
                        CheckOutcome.UpToDate
                    } else {
                        CheckOutcome.Available(
                            tagName = release.tagName,
                            target = repository.resolveTarget(release)
                        )
                    }
                }
            }
            checkRunning = false
            prefs.setLastCheckAt(System.currentTimeMillis())
            val lastCheckAt = prefs.lastCheckAt()
            result.onSuccess { outcome ->
                when (outcome) {
                    CheckOutcome.UpToDate -> {
                        _uiState.update {
                            it.copy(
                                checking = false,
                                lastCheckAt = lastCheckAt,
                                manualMessage = if (manual) "已是最新版本" else it.manualMessage,
                                manualError = false
                            )
                        }
                        if (manual) _events.tryEmit("已是最新版本")
                    }
                    is CheckOutcome.Available -> {
                        activeHttp = realHttp
                        activeTarget = outcome.target
                        val decision = decideUpdate(
                            currentVersion = currentVersion,
                            latestTag = outcome.tagName,
                            skippedVersion = prefs.skippedVersion()
                        )
                        _uiState.update {
                            it.copy(
                                checking = false,
                                lastCheckAt = lastCheckAt,
                                availableTag = outcome.tagName,
                                dialogVisible = manual || decision == UpdateDecision.PROMPT,
                                manualMessage = if (manual) "发现新版本 ${outcome.tagName}"
                                else it.manualMessage,
                                manualError = false,
                                dialogError = null,
                                dialogStatus = null
                            )
                        }
                    }
                }
            }.onFailure { error ->
                val message = (error as? UpdateException)?.failure?.userMessage()
                    ?: UpdateFailure(UpdateFailureKind.NETWORK).userMessage()
                _uiState.update {
                    it.copy(
                        checking = false,
                        lastCheckAt = lastCheckAt,
                        manualMessage = if (manual) message else it.manualMessage,
                        manualError = manual
                    )
                }
                if (manual) _events.tryEmit(message)
            }
        }
    }

    fun dismissDialog() {
        if (_uiState.value.downloading) return
        _uiState.update {
            it.copy(dialogVisible = false, dialogStatus = null, dialogError = null)
        }
    }

    fun skipAvailableVersion() {
        if (_uiState.value.downloading) return
        val tag = _uiState.value.availableTag ?: return
        prefs.setSkippedVersion(tag)
        _uiState.update {
            it.copy(
                dialogVisible = false,
                dialogStatus = null,
                dialogError = null,
                manualMessage = "已跳过 $tag"
            )
        }
        _events.tryEmit("已跳过 $tag，不再主动提示")
    }

    fun downloadAndInstall() {
        val target = activeTarget ?: return
        if (_uiState.value.downloading) return
        _uiState.update {
            it.copy(
                downloading = true,
                dialogVisible = true,
                dialogError = null,
                dialogStatus = "正在下载并校验安装包…"
            )
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { repository.downloadAndVerify(activeHttp, target) }
            }
            _uiState.update { it.copy(downloading = false) }
            result.onSuccess { file ->
                _uiState.update {
                    it.copy(dialogStatus = "下载校验通过，准备打开系统安装器…")
                }
                installOrRequestPermission(file)
            }.onFailure { error ->
                val message = (error as? UpdateException)?.failure?.userMessage()
                    ?: UpdateFailure(UpdateFailureKind.IO).userMessage()
                _uiState.update {
                    it.copy(
                        dialogVisible = true,
                        dialogError = message,
                        dialogStatus = null
                    )
                }
                _events.tryEmit(message)
            }
        }
    }

    private fun installOrRequestPermission(file: File) {
        if (!canRequestPackageInstalls()) {
            pendingInstallFile = file
            _uiState.update {
                it.copy(
                    dialogVisible = true,
                    dialogError = null,
                    dialogStatus = "下载校验通过。请允许“安装未知应用”，授权后返回会自动继续安装。"
                )
            }
            if (!openUnknownSourcesSettings()) {
                pendingInstallFile = null
                val message = UpdateFailure(
                    UpdateFailureKind.INSTALL_FAILED,
                    "无法打开系统设置"
                ).userMessage()
                _uiState.update {
                    it.copy(dialogError = message, dialogStatus = null)
                }
                _events.tryEmit(message)
            }
            return
        }
        launchInstaller(file)
    }

    /** Called when returning to the app, e.g. from the "install unknown apps" settings. */
    fun onAppResume() {
        val pending = pendingInstallFile ?: return
        if (canRequestPackageInstalls()) {
            pendingInstallFile = null
            launchInstaller(pending)
        } else {
            _uiState.update {
                it.copy(
                    dialogStatus = "尚未授权安装未知应用；授权后返回会自动继续安装。"
                )
            }
        }
    }

    private fun launchInstaller(file: File) {
        if (!file.exists()) {
            pendingInstallFile = null
            val message = UpdateFailure(UpdateFailureKind.IO, "安装包不存在").userMessage()
            _uiState.update { it.copy(dialogVisible = true, dialogError = message, dialogStatus = null) }
            _events.tryEmit(message)
            return
        }
        val launched = runCatching {
            val uri = FileProvider.getUriForFile(
                app,
                "${app.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                clipData = ClipData.newRawUri("apk", uri)
            }
            app.startActivity(intent)
        }.isSuccess
        if (launched) {
            pendingInstallFile = null
            _uiState.update {
                it.copy(dialogVisible = false, dialogStatus = null, dialogError = null)
            }
            _events.tryEmit("已打开系统安装器，请在系统界面确认覆盖安装")
        } else {
            pendingInstallFile = null
            val message = UpdateFailure(UpdateFailureKind.INSTALL_FAILED).userMessage()
            _uiState.update {
                it.copy(dialogVisible = true, dialogError = message, dialogStatus = null)
            }
            _events.tryEmit(message)
        }
    }

    private fun canRequestPackageInstalls(): Boolean =
        app.packageManager.canRequestPackageInstalls()

    private fun openUnknownSourcesSettings(): Boolean {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${app.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { app.startActivity(intent) }.isSuccess
    }

    /** Debug-only entry: same decision logic as startup, backed by the local mock. */
    fun debugSimulateStartupCheck(tag: String, failChecksum: Boolean = false) {
        val spec = mockProvider?.create(tag, failChecksum) ?: return
        when (decideUpdate(currentVersion, spec.tagName, prefs.skippedVersion())) {
            UpdateDecision.NO_UPDATE -> _events.tryEmit("调试：当前已是最新版本")
            UpdateDecision.SKIPPED -> _events.tryEmit("${spec.tagName} 已跳过，不再主动提示")
            UpdateDecision.PROMPT -> {
                activeHttp = spec.http
                activeTarget = spec.target
                _uiState.update {
                    it.copy(
                        dialogVisible = true,
                        availableTag = spec.tagName,
                        dialogError = null,
                        dialogStatus = null
                    )
                }
            }
        }
    }

    private sealed interface CheckOutcome {
        data object UpToDate : CheckOutcome
        data class Available(val tagName: String, val target: UpdateTarget) : CheckOutcome
    }
}
