package com.example.shouzhang.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shouzhang.data.local.CategoryEntity
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.ShouzhangSans
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.LineSoft
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Red
import com.example.shouzhang.ui.theme.Sizes
import com.example.shouzhang.ui.theme.Surface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    onBack: () -> Unit,
    onToast: (String) -> Unit,
    viewModel: CategoryViewModel = viewModel()
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<CategoryEntity?>(null) }
    var showSheet by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 8.dp, bottom = 28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoundIconButton(
                icon = UiIcons.ArrowLeft,
                contentDescription = "返回",
                onClick = onBack
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("分类管理", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("支出和收入分类", fontSize = 10.5.sp, color = Faint)
            }
            RoundIconButton(
                icon = UiIcons.Plus,
                contentDescription = "新增分类",
                onClick = {
                    editing = null
                    showSheet = true
                },
                emphasized = true
            )
        }

        CategorySection(
            title = "支出",
            items = categories.filter { it.type == "EXPENSE" },
            onEdit = {
                editing = it
                showSheet = true
            }
        )
        Spacer(Modifier.height(18.dp))
        CategorySection(
            title = "收入",
            items = categories.filter { it.type == "INCOME" },
            onEdit = {
                editing = it
                showSheet = true
            }
        )

        Spacer(Modifier.height(14.dp))
        Text(
            "已经有流水使用的分类不能直接删除，可以改名或换颜色。",
            fontSize = 10.5.sp,
            color = Faint,
            lineHeight = 16.sp,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }

    if (showSheet) {
        CategoryEditSheet(
            category = editing,
            onDismiss = { showSheet = false },
            onSave = { name, type, color ->
                val current = editing
                if (current == null) {
                    viewModel.add(name, type, color)
                    onToast("已新增分类")
                } else {
                    viewModel.update(current.copy(name = name, type = type, colorHex = color))
                    onToast("已保存分类")
                }
                showSheet = false
            },
            onDelete = { item ->
                viewModel.delete(item) { deleted ->
                    if (deleted) {
                        onToast("已删除分类")
                    } else {
                        onToast("这个分类还有流水或周期账单，不能删除")
                    }
                }
                showSheet = false
            }
        )
    }
}

@Composable
private fun CategorySection(
    title: String,
    items: List<CategoryEntity>,
    onEdit: (CategoryEntity) -> Unit
) {
    Spacer(Modifier.height(18.dp))
    Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Muted)
    Spacer(Modifier.height(8.dp))
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Surface)
            .border(1.dp, Line, RoundedCornerShape(18.dp))
    ) {
        if (items.isEmpty()) {
            Text(
                "还没有分类",
                fontSize = 12.sp,
                color = Faint,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            items.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEdit(item) }
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tint = colorFromHex(item.colorHex)
                    AppTile(
                        icon = categoryIcon(item.name),
                        tint = tint,
                        background = tint.copy(alpha = 0.14f)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(item.name, fontSize = 13.sp, color = Ink, modifier = Modifier.weight(1f))
                    Icon(
                        imageVector = UiIcons.ChevronRight,
                        contentDescription = null,
                        tint = Faint,
                        modifier = Modifier.size(16.dp)
                    )
                }
                if (index < items.lastIndex) {
                    HorizontalDivider(color = LineSoft, thickness = 1.dp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryEditSheet(
    category: CategoryEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, type: String, colorHex: String) -> Unit,
    onDelete: (CategoryEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(category) { mutableStateOf(category?.name ?: "") }
    var type by remember(category) { mutableStateOf(category?.type ?: "EXPENSE") }
    var colorHex by remember(category) { mutableStateOf(category?.colorHex ?: "#E08060") }
    var confirmDelete by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF1B1B1E),
        scrimColor = Color.Black.copy(alpha = 0.6f),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 10.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF3A3B40))
            )
        }
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Text(
                if (category == null) "新增分类" else "编辑分类",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
            Spacer(Modifier.height(14.dp))

            Text("名称", fontSize = 10.5.sp, color = Muted)
            Spacer(Modifier.height(6.dp))
            BasicTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
        textStyle = TextStyle(fontFamily = ShouzhangSans, fontSize = 15.sp, color = Ink),
                cursorBrush = SolidColor(Ink),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                decorationBox = { inner ->
                    if (name.isEmpty()) {
                        Text("例如：宠物、话费、奖金", fontSize = 13.sp, color = Faint)
                    }
                    inner()
                }
            )

            Spacer(Modifier.height(14.dp))
            Text("类型", fontSize = 10.5.sp, color = Muted)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("EXPENSE" to "支出", "INCOME" to "收入").forEach { (value, label) ->
                    val selected = type == value
                    val background = animateColorAsState(
                        targetValue = if (selected) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.05f),
                        animationSpec = tween(140),
                        label = "categoryTypeBg"
                    ).value
                    val textColor = animateColorAsState(
                        targetValue = if (selected) Ink else Muted,
                        animationSpec = tween(140),
                        label = "categoryTypeText"
                    ).value
                    Box(
                        Modifier
                            .heightIn(min = Sizes.touchTarget)
                            .clip(RoundedCornerShape(10.dp))
                            .background(background)
                            .pressable(onClick = { type = value })
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            label,
                            fontSize = 11.5.sp,
                            color = textColor,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("颜色", fontSize = 10.5.sp, color = Muted)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("#5B8DEF", "#E08060", "#D99A5B", "#8C8F98", "#8CB4FF", "#A5A7AE").forEach { color ->
                    Box(
                        Modifier
                            .size(Sizes.touchTarget)
                            .clip(CircleShape)
                            .clickable { colorHex = color },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(colorFromHex(color))
                                .then(
                                    if (color == colorHex) Modifier.border(2.dp, Color.White, CircleShape)
                                    else Modifier
                                )
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xFFE9E9EC))
                    .clickable {
                        if (name.isNotBlank()) {
                            onSave(name, type, colorHex)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (category == null) "添加" else "保存",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF151517)
                )
            }

            if (category != null) {
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .clickable { confirmDelete = true },
                    contentAlignment = Alignment.Center
                ) {
                    Text("删除这个分类", fontSize = 12.sp, color = Red)
                }
            }
        }
    }

    if (confirmDelete && category != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("删除「${category.name}」？", color = Ink) },
            text = { Text("有流水或周期账单使用的分类不能删除。", color = Muted) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDelete(category)
                    }
                ) {
                    Text("删除", color = Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("取消", color = Muted)
                }
            },
            containerColor = Color(0xFF202023)
        )
    }
}
