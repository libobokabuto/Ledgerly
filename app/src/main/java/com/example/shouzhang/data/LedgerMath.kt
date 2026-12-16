package com.example.shouzhang.data

/**
 * 流水对账户余额的影响。收入加余额，支出减余额；未知类型不动余额。
 * 删除/撤销、手工流水/导入流水都通过同一个规则判断，方便测试和审计。
 */
object LedgerMath {
    fun appliedBalanceDelta(type: String, amountBaseMinor: Long): Long = when (type) {
        "INCOME" -> amountBaseMinor
        "EXPENSE" -> -amountBaseMinor
        else -> 0L
    }
}
