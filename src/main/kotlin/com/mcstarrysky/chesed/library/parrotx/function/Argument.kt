@file:Suppress("unused")

package com.mcstarrysky.chesed.library.parrotx.function

import taboolib.common.util.t

inline fun <reified T> Map<*, *>.valueOrNull(node: String): T? {
    val value = this[node] ?: return null
    return requireNotNull(value as? T) {
        """
            配置项 $node 类型不正确 (要求: ${T::class.java.simpleName}, 实际: ${value::class.java.simpleName})
            The configuration item $node type is incorrect (require: ${T::class.java.simpleName}, actual: ${value::class.java.simpleName})
        """.t()
    }
}

inline fun <reified T> Map<*, *>.value(node: String): T = requireNotNull(valueOrNull(node)) { """
    缺少配置项 $node
    Missing configuration item $node
""".t() }