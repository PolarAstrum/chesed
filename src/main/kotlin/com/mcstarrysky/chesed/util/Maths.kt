package com.mcstarrysky.chesed.util

import redempt.crunch.CompiledExpression
import redempt.crunch.Crunch
import redempt.crunch.functional.EvaluationEnvironment
import redempt.crunch.functional.Function
import taboolib.common.platform.function.warning
import taboolib.common.util.random
import taboolib.common.util.t
import taboolib.common5.format
import kotlin.math.max
import kotlin.math.min

/**
 * Aiyatsbus
 * com.mcstarrysky.aiyatsbus.core.util.MathUtils
 *
 * @author mical
 * @since 2024/2/17 23:15
 */
object Maths {

    private val min = Function("min", 2) {
        min(it[0], it[1])
    }

    private val max = Function("max", 2) {
        max(it[0], it[1])
    }

    private val rand = Function("random", 2) {
        random(it[0], it[1])
    }

    private val roundBy = Function("roundBy", 2) {
        it[0].format(digits = it[1].toInt())
    }

    private val cache = mutableMapOf<String, CompiledExpression?>()

    fun String.preheatExpression(): String {
        val expression = replaceVariable()
        val variables = extractVariableNames()

        val env = EvaluationEnvironment()
        env.setVariableNames(*variables.toTypedArray())
        env.addFunctions(rand, min, max, roundBy)
        val compiled = runCatching { Crunch.compileExpression(expression, env) }.getOrElse {
            error("""
                编译
                compiling
            """.t(), this, variables, doubleArrayOf(), it)
            null
        }

        if (compiled != null) {
            cache[expression] = compiled
        }

        return this
    }

    fun String.calculate(vararg holders: Pair<String, Any>): Double {
        val expression = replaceVariable()
        val variables = extractVariableNames()

        val pairMap = holders.toMap()
        val values = variables.map { pairMap[it] }
            .map { it.toString().toDoubleOrNull() ?: 0.0 }
            .toDoubleArray()

        val compiled = cache.getOrPut(expression) {
            val env = EvaluationEnvironment()
            env.setVariableNames(*variables.toTypedArray())
            env.addFunctions(rand, min, max, roundBy)
            runCatching { Crunch.compileExpression(expression, env) }.getOrElse {
                error("""
                    编译
                    compiling
                """.t(), this, variables, values, it)
                null
            }
        }

        return runCatching { compiled?.evaluate(*values) }.getOrElse {
            error("""
                计算
                evaluating
            """.t(), this, variables, values, it)
            0.0
        } ?: 0.0
    }

    private fun error(action: String, expression: String, variables: List<String>, values: DoubleArray, error: Throwable) {
        warning("""
            $action 数学表达式 时遇到错误！
            Error occurred while $action expression!
        """.t())
        warning("""
            |- 表达式：$expression
            |- Expression: $expression
        """.t())
        warning("""
            |- 参数：$variables
            |- Variables: $variables
        """.t())
        warning("""
            |- 参数值：${values.toList()}
            |- Values: ${values.toList()}
        """.t())
        warning("""
            |- 错误：$error
            |- Error: $error
        """.t())
    }

    private val variableRegex = "\\{([^}]+)}".toRegex()

    /**
     * 提取出公式里的变量
     */
    private fun String.extractVariableNames(): List<String> {
        return (variableRegex.findAll(this).map { it.groupValues[1] }.toList())
    }

    /**
     * 去掉变量两边的大括号
     */
    private fun String.replaceVariable(): String = replace(variableRegex, "\$1")
}