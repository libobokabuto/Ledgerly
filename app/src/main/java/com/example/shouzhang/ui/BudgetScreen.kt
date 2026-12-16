package com.example.shouzhang.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.ShouzhangNumeric
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Surface
import java.util.Locale

@Composable
fun BudgetScreen(
    onBack: () -> Unit,
    onToast: (String) -> Unit,
    viewModel: BudgetViewModel = viewModel()
) {
    val budget by viewModel.budget.collectAsStateWithLifecycle()
    var amount by remember { mutableStateOf("") }

    LaunchedEffect(budget?.id, budget?.amountMinor) {
        if (amount.isBlank()) {
            amount = budget?.let {
                String.format(Locale.CHINA, "%.2f", it.amountMinor / 100.0)
            } ?: ""
        }
    }

    BackHandler(onBack = onBack)

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .imePadding()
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
                Text("每月预算", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text(
                    "${viewModel.month.year}年${viewModel.month.monthValue}月",
                    fontSize = 10.5.sp,
                    color = Faint
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Surface)
                .border(1.dp, Line, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Text("这个月打算花多少", fontSize = 12.sp, color = Muted)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text("¥", fontSize = 26.sp, fontWeight = FontWeight.SemiBold, color = Muted)
                Spacer(Modifier.width(4.dp))
                BasicTextField(
                    value = amount,
                    onValueChange = { text ->
                        amount = text.filter { it.isDigit() || it == '.' }.take(10)
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = ShouzhangNumeric,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    cursorBrush = SolidColor(Ink),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (amount.isEmpty()) {
                            Text(
                                "0.00",
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = ShouzhangNumeric,
                                color = Faint.copy(alpha = 0.6f)
                            )
                        }
                        inner()
                    }
                )
            }
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xFFE9E9EC))
                    .clickable {
                        val minor = parseMoneyToMinor(amount) ?: 0L
                        if (minor > 0) {
                            viewModel.save(minor)
                            onToast("预算已保存")
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "保存预算",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF151517)
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            "预算只影响概览和报告的进度，不会限制你记账。",
            fontSize = 10.5.sp,
            color = Faint,
            lineHeight = 16.sp
        )
    }
}
