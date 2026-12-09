package com.example.shouzhang.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Red
import com.example.shouzhang.ui.theme.Surface

@Composable
fun DataScreen(
    onBack: () -> Unit,
    onReset: () -> Unit
) {
    var confirm by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 8.dp, bottom = 30.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIconButton(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "返回",
                onClick = onBack
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text("数据", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("示例数据与自己的账本", fontSize = 10.5.sp, color = Faint)
            }
        }

        Spacer(Modifier.height(16.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Surface)
                .border(1.dp, Line, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Text("清空当前账本", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Spacer(Modifier.height(6.dp))
            Text(
                "示例账本自带 6 个账户、7 笔流水、2 个订阅和 1 份预算。清空会删除所有流水、订阅和预算，并换成 4 个空白账户：现金、支付宝、微信、银行卡。7 个分类会保留，不影响你记账。",
                fontSize = 11.5.sp,
                color = Muted,
                lineHeight = 18.sp
            )
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Red.copy(alpha = 0.14f))
                    .clickable { confirm = true },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ) {
                Text(
                    "清空当前账本，重新开始",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Red
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            "清空后无法恢复；如果只是想看看示例，可以先返回。导出、导入暂未支持。",
            fontSize = 10.5.sp,
            color = Faint,
            lineHeight = 16.sp,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("清空当前账本？", color = Ink) },
            text = {
                Text(
                    "所有流水、订阅、预算都会被删除，账户会换成 4 个余额为 0 的账户。这个操作不能撤销。",
                    color = Muted
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirm = false
                        onReset()
                    }
                ) {
                    Text("清空并开始", color = Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) {
                    Text("取消", color = Muted)
                }
            },
            containerColor = Color(0xFF202023)
        )
    }
}
