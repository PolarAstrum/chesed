package com.mcstarrysky.chesed.util

import taboolib.common.util.replaceWithOrder
import java.math.BigDecimal
import java.util.*

/**
 * Aiyatsbus
 * com.mcstarrysky.aiyatsbus.core.util.MathUtils
 *
 * @author mical
 * @since 2024/2/17 23:15
 */
fun String.calculate(vararg args: Any): Double {
    return MathUtils.calculateWithArgs(this, *args)
}

object MathUtils {

    /**
     * 计算数字
     */
    private fun calculateToDouble(a1: BigDecimal, a2: BigDecimal, operator: Char): Double {
        return when (operator) {
            '+' -> a1 + a2
            '-' -> a1 - a2
            '*' -> a1 * a2
            '/' -> a1 / a2
            else -> throw IllegalArgumentException("Unknown operator: $operator")
        }.toDouble()
    }

    /**
     * 获取优先级
     * 小学问题, 先乘除后加减, 我弟都会
     */
    private fun getPriority(symbol: String?): Int {
        return when (symbol) {
            null -> 0
            "(" -> 1
            "+", "-" -> 2
            "*", "/" -> 3
            else -> throw IllegalArgumentException("Unknown symbol: $symbol")
        }
    }

    /**
     * 将中缀表达式转化为后缀表达式(逆波兰表达式)
     */
    private fun toRpnExpr(expr: String): String {
        val buffer = StringBuffer()
        val operator = Stack<String>()
        operator.push(null)

        val pattern = "(?<!\\d)-?\\d+(\\.\\d+)?|[+\\-*/()]".toPattern()
        val matcher = pattern.matcher(expr)

        while (matcher.find()) {
            val symbol = matcher.group()
            if (symbol.matches("[+\\-*/()]".toRegex())) {
                if (symbol.equals("(")) {
                    operator.push(symbol)
                } else if (symbol.equals(")")) {
                    while (operator.peek() != "(") {
                        buffer.append(operator.pop()).append(" ")
                    }
                    operator.pop()
                } else {
                    while (getPriority(operator.peek()) >= getPriority(symbol)) {
                        buffer.append(operator.pop()).append(" ")
                    }
                    operator.push(symbol)
                }
            } else {
                buffer.append(symbol).append(" ")
            }
        }

        while (operator.peek() != null) {
            buffer.append(operator.pop()).append(" ")
        }
        return buffer.toString()
    }

    /**
     * 计算表达式
     */
    fun calculate(expr: String): Double {
        val rpnExpr = toRpnExpr(expr)
        val pattern = "-?\\d+(\\.\\d+)?|[+\\-*/]".toPattern()
        val matcher = pattern.matcher(rpnExpr)
        val stack = Stack<Double>()

        while (matcher.find()) {
            val symbol = matcher.group()
            if (symbol.matches("[+\\-*/]".toRegex())) {
                val a2 = stack.pop()
                val a1 = stack.pop()
                stack.push(calculateToDouble(a1.toBigDecimal(), a2.toBigDecimal(), symbol[0]))
            } else {
                stack.push(symbol.toDouble())
            }
        }
        return stack.pop()
    }

    fun calculateWithArgs(expr: String, vararg args: Any): Double {
        return calculate(expr.replaceWithOrder(*args))
    }
}