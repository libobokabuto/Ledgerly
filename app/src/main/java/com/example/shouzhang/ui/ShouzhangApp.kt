package com.example.shouzhang.ui

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shouzhang.data.local.TransactionWithDetails
import com.example.shouzhang.update.UpdateViewModel
import com.example.shouzhang.widget.QuickRecord
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch
import com.example.shouzhang.ui.theme.Bg
import com.example.shouzhang.ui.theme.AmbientGradient
import com.example.shouzhang.ui.theme.Blue
import com.example.shouzhang.ui.theme.BlueBright
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Surface
import com.example.shouzhang.ui.theme.White10

enum class AppTab(val label: String) {
    Overview("概览"),
    Calendar("日历"),
    Report("报告"),
    Wallet("钱包")
}

@Composable
fun ShouzhangApp(
    ledgerViewModel: LedgerViewModel = viewModel(),
    updateViewModel: UpdateViewModel = viewModel()
) {
    var tab by remember { mutableStateOf(AppTab.Overview) }
    var showRecord by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<TransactionWithDetails?>(null) }
    var detailItem by remember { mutableStateOf<TransactionWithDetails?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var showSubscriptions by remember { mutableStateOf(false) }
    var showData by remember { mutableStateOf(false) }
    var showTransactions by remember { mutableStateOf(false) }
    var showAccounts by remember { mutableStateOf(false) }
    var showBookkeeping by remember { mutableStateOf(false) }
    var showBudget by remember { mutableStateOf(false) }
    var showCategories by remember { mutableStateOf(false) }
    var showTransfer by remember { mutableStateOf(false) }
    var showBillImport by remember { mutableStateOf(false) }
    var showAutoBackup by remember { mutableStateOf(false) }
    var accountDetailId by remember { mutableStateOf<Long?>(null) }
    val context = LocalContext.current
    val hazeState = remember { HazeState() }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(QuickRecord.pending) {
        if (QuickRecord.pending) {
            QuickRecord.consume()
            editingItem = null
            showRecord = true
        }
    }
    val openNewRecord: () -> Unit = {
        editingItem = null
        showRecord = true
    }

    val uiState by ledgerViewModel.uiState.collectAsStateWithLifecycle()
    val categories by ledgerViewModel.categories.collectAsStateWithLifecycle()
    val accounts by ledgerViewModel.accounts.collectAsStateWithLifecycle()
    val updateUi by updateViewModel.uiState.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) updateViewModel.onAppResume()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(Unit) {
        updateViewModel.checkOnStartup()
    }
    LaunchedEffect(Unit) {
        updateViewModel.events.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Bg)
    ) {
    AmbientGradient(Modifier.align(Alignment.TopCenter))
    if (showSubscriptions) {
        SubscriptionScreen(
            onBack = { showSubscriptions = false },
            onToast = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
        )
    } else if (showAccounts) {
        AccountScreen(
            onBack = { showAccounts = false },
            onToast = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
        )
    } else if (showSettings) {
        if (showBudget) {
            BudgetScreen(
                onBack = { showBudget = false },
                onToast = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
            )
        } else if (showCategories) {
            CategoryScreen(
                onBack = { showCategories = false },
                onToast = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
            )
        } else if (showTransfer) {
            TransferScreen(
                onBack = { showTransfer = false },
                onManageAccounts = {
                    showTransfer = false
                    showSettings = false
                    showAccounts = true
                },
                onToast = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
            )
        } else if (showBookkeeping) {
            BookkeepingScreen(
                onBack = { showBookkeeping = false },
                onBudget = { showBudget = true },
                onCategories = { showCategories = true },
                onSubscriptions = { showSubscriptions = true },
                onTransfer = { showTransfer = true }
            )
        } else if (showBillImport) {
            BillImportScreen(
                onBack = { showBillImport = false },
                onToast = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
            )
        } else if (showAutoBackup) {
            AutoBackupScreen(
                onBack = { showAutoBackup = false },
                onToast = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
            )
        } else if (showData) {
            DataScreen(
                onBack = { showData = false },
                onOpenBillImport = { showBillImport = true },
                onOpenAutoBackup = { showAutoBackup = true },
                onReset = {
                    ledgerViewModel.resetToPersonalLedger()
                    showData = false
                    showAutoBackup = false
                    showBillImport = false
                    showSubscriptions = false
                    showSettings = false
                    tab = AppTab.Overview
                    Toast.makeText(
                        context,
                        "已清空示例数据，可以开始记账了",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        } else {
            SettingsScreen(
                onBack = { showSettings = false },
                onOpenBookkeeping = {
                    showBudget = false
                    showCategories = false
                    showBookkeeping = true
                },
                onOpenData = {
                    showSubscriptions = false
                    showAutoBackup = false
                    showData = true
                },
                onToast = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() },
                updateState = updateUi,
                onCheckUpdate = updateViewModel::checkManually,
                onDebugSimulateUpdate = updateViewModel::debugSimulateStartupCheck
            )
        }
    } else {
    if (showTransactions) {
        TransactionsScreen(
            onBack = { showTransactions = false },
            onTransactionClick = { detailItem = it },
            onAdd = openNewRecord
        )
    } else if (accountDetailId != null) {
        AccountDetailScreen(
            accountId = accountDetailId!!,
            onBack = { accountDetailId = null },
            onTransactionClick = { detailItem = it }
        )
    } else {
    Box(
        Modifier
            .fillMaxSize()
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
        ) {
        when (tab) {
            AppTab.Overview -> OverviewScreen(
                uiState = uiState,
                onAdd = openNewRecord,
                onToast = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() },
                onTransactionClick = { detailItem = it },
                onSettings = {
                    showSubscriptions = false
                    showData = false
                    showSettings = true
                },
                onOpenTransactions = { showTransactions = true },
                onOpenWallet = { tab = AppTab.Wallet },
                onOpenSubscriptions = {
                    showSettings = false
                    showData = false
                    showBookkeeping = false
                    showBudget = false
                    showCategories = false
                    showSubscriptions = true
                },
                onOpenBudget = {
                    showSubscriptions = false
                    showAccounts = false
                    showData = false
                    showBookkeeping = false
                    showCategories = false
                    showTransfer = false
                    showBillImport = false
                    showAutoBackup = false
                    showBudget = true
                    showSettings = true
                }
            )

            AppTab.Calendar -> CalendarScreen(
                onAdd = openNewRecord,
                onToast = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() },
                onTransactionClick = { detailItem = it }
            )

            AppTab.Report -> ReportScreen(
                onToast = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() },
                onOpenBudget = {
                    showSubscriptions = false
                    showAccounts = false
                    showData = false
                    showBookkeeping = false
                    showCategories = false
                    showTransfer = false
                    showBillImport = false
                    showAutoBackup = false
                    showBudget = true
                    showSettings = true
                }
            )

            AppTab.Wallet -> WalletScreen(
                onAdd = openNewRecord,
                onToast = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() },
                onSettings = {
                    showSubscriptions = false
                    showData = false
                    showAccounts = false
                    showBookkeeping = false
                    showBudget = false
                    showCategories = false
                    showTransfer = false
                    showBillImport = false
                    showAutoBackup = false
                    showSettings = true
                },
                onManageAccounts = {
                    showSettings = false
                    showSubscriptions = false
                    showData = false
                    showAccounts = true
                },
                onAccountClick = { accountDetailId = it }
            )
        }

        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(150.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            Bg.copy(alpha = 0.92f),
                            Bg
                        )
                    )
                )
                .zIndex(1f)
        )
        }

        BottomDock(
            hazeState = hazeState,
            selected = tab,
            onSelect = { tab = it },
            onSearch = { showTransactions = true },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .zIndex(2f)
        )
    }
    }

    if (showRecord) {
        RecordSheet(
            categories = categories,
            accounts = accounts,
            editing = editingItem,
            onDismiss = {
                showRecord = false
                editingItem = null
            },
            onSave = { type, amountMinor, categoryId, accountId, note, merchant, occurredAt ->
                val editing = editingItem
                if (editing != null) {
                    ledgerViewModel.updateTransaction(
                        editing.transaction.id,
                        type,
                        amountMinor,
                        categoryId,
                        accountId,
                        note,
                        merchant,
                        occurredAt
                    )
                    Toast.makeText(context, "已保存修改", Toast.LENGTH_SHORT).show()
                } else {
                    ledgerViewModel.addTransaction(
                        type,
                        amountMinor,
                        categoryId,
                        accountId,
                        note,
                        merchant,
                        occurredAt
                    )
                    Toast.makeText(
                        context,
                        accounts.firstOrNull { it.id == accountId }?.let {
                            if (type == "INCOME") "已入账到 ${it.name} · ${formatMoney(amountMinor)}"
                            else "已从 ${it.name} 扣款 · ${formatMoney(amountMinor)}"
                        } ?: "已记一笔 ${formatMoney(amountMinor)}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                editingItem = null
            }
        )
    }

    detailItem?.let { item ->
        TransactionDetailSheet(
            item = item,
            onDismiss = { detailItem = null },
            onEdit = {
                detailItem = null
                editingItem = item
                showRecord = true
            },
            onDelete = {
                detailItem = null
                ledgerViewModel.deleteTransaction(item.transaction.id) { deleted ->
                    if (deleted != null) {
                        scope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = "已删除这笔流水",
                                actionLabel = "撤销",
                                withDismissAction = false,
                                duration = SnackbarDuration.Long
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                ledgerViewModel.restoreDeletedTransaction(deleted) { restored ->
                                    Toast.makeText(
                                        context,
                                        if (restored) "已撤销删除，余额已恢复" else "撤销失败",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    } else {
                        Toast.makeText(context, "删除失败", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onAddAnother = {
                detailItem = null
                editingItem = null
                showRecord = true
            }
        )
    }
    }

    val onMainTabs = !showSettings && !showSubscriptions && !showAccounts &&
        !showTransactions && accountDetailId == null
    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(
                start = 16.dp,
                end = 16.dp,
                bottom = if (onMainTabs) 92.dp else 18.dp
            )
    ) { data ->
        Snackbar(
            snackbarData = data,
            shape = RoundedCornerShape(14.dp),
            containerColor = Color(0xFF252528),
            contentColor = Ink,
            actionColor = BlueBright,
            dismissActionContentColor = Muted
        )
    }
    val updateTag = updateUi.availableTag
    if (updateUi.dialogVisible && updateTag != null) {
        UpdateDialog(
            tag = updateTag,
            currentVersion = updateViewModel.currentVersion,
            downloading = updateUi.downloading,
            statusMessage = updateUi.dialogStatus,
            errorMessage = updateUi.dialogError,
            onDownload = updateViewModel::downloadAndInstall,
            onLater = updateViewModel::dismissDialog,
            onSkip = updateViewModel::skipAvailableVersion
        )
    }
    }
}

@Composable
private fun BottomDock(
    hazeState: HazeState,
    selected: AppTab,
    onSelect: (AppTab) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(64.dp)
                .hazeEffect(hazeState) {
                    backgroundColor = Color(0x99141416)
                    blurRadius = 20.dp
                }
                .glassSurface(RoundedCornerShape(24.dp))
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.entries.forEach { tab ->
                DockItem(
                    tab = tab,
                    selected = tab == selected,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect(tab) }
                )
            }
        }

        Box(
            modifier = Modifier
                .size(62.dp)
                .hazeEffect(hazeState) {
                    backgroundColor = Color(0x99141416)
                    blurRadius = 20.dp
                }
                .glassSurface(CircleShape)
                .pressable(onClick = onSearch, role = Role.Button),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = UiIcons.Search,
                contentDescription = "搜索",
                tint = Color(0xFFEDEEF1),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun DockItem(
    tab: AppTab,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val icon = when (tab) {
        AppTab.Overview -> UiIcons.Home
        AppTab.Calendar -> UiIcons.Calendar
        AppTab.Report -> UiIcons.ChartBar
        AppTab.Wallet -> UiIcons.Wallet
    }
    val iconTint by animateColorAsState(
        targetValue = if (selected) BlueBright else Color(0xFF8B8E97),
        animationSpec = tween(160),
        label = "dockIconTint"
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) BlueBright else Color(0xFF8B8E97),
        animationSpec = tween(160),
        label = "dockLabelColor"
    )
    val selectedBackground by animateColorAsState(
        targetValue = if (selected) Color.White.copy(alpha = 0.07f) else Color.Transparent,
        animationSpec = tween(160),
        label = "dockSelectedBackground"
    )
    val selectedBorder by animateColorAsState(
        targetValue = if (selected) Color.White.copy(alpha = 0.09f) else Color.Transparent,
        animationSpec = tween(160),
        label = "dockSelectedBorder"
    )
    Column(
        modifier = modifier
            .pressable(onClick = onClick, role = Role.Tab, pressedScale = 0.94f)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(selectedBackground)
                .border(width = 1.dp, color = selectedBorder, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = tab.label,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = tab.label,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            maxLines = 1,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            color = labelColor
        )
    }
}

@Composable
private fun PlaceholderScreen(title: String, onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(18.dp))
        Text("下一步", fontSize = 11.5.sp, color = Muted)
        Spacer(Modifier.height(4.dp))
        Text(title, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(20.dp))

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Surface)
                .border(1.dp, Line, RoundedCornerShape(18.dp))
                .padding(18.dp)
        ) {
            Text(
                "这一屏下一版接入",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Ink
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "先把概览跑通，再逐页接日历、报告和钱包。",
                fontSize = 12.sp,
                color = Muted,
                lineHeight = 18.sp
            )
        }

        Spacer(Modifier.height(14.dp))
        Text(
            "回到概览",
            fontSize = 12.sp,
            color = Blue,
            modifier = Modifier.clickable(onClick = onBack)
        )
    }
}

private fun Modifier.glassSurface(shape: Shape): Modifier = this
    .clip(shape)
    .background(Color(0x99141416))
    .background(
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.09f),
                Color.Transparent,
                Color.Transparent
            )
        )
    )
    .border(1.dp, White10.copy(alpha = 0.10f), shape)
