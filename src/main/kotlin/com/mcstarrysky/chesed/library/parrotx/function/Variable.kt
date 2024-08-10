@file:Suppress("unused")

package com.mcstarrysky.chesed.library.parrotx.function

import taboolib.common.util.VariableReader
import java.util.*

object VariableReaders {
    val BRACES by lazy { VariableReader("{", "}") }
    val DOUBLE_BRACES by lazy { VariableReader("{{", "}}") }
    val PERCENT by lazy { VariableReader("%", "%") }

    internal val AREA_START by lazy { "^#area (?<area>.+)$".toRegex() }
    internal val AREA_END by lazy { "^#end(?: (?<area>.+))?$".toRegex() }
}

fun interface VariableFunction {
    fun transfer(name: String): Collection<String>?
}

fun interface SingleVariableFunction : VariableFunction {
    fun replace(name: String): String?

    override fun transfer(name: String): Collection<String>? = replace(name)?.let(::listOf)
}

@Suppress("MemberVisibilityCanBePrivate")
class VariableTransformerBuilder(builder: VariableTransformerBuilder.() -> Unit) : VariableFunction {

    private val registered: MutableMap<String, VariableFunction> = mutableMapOf()
    private var def: VariableFunction = VariableFunction { null }

    init {
        builder()
    }

    fun default(func: VariableFunction) {
        this.def = func
    }

    infix fun String.multiple(func: VariableFunction) {
        registered[this] = func
    }

    infix fun String.multiple(value: Collection<String>?) = this multiple { value }

    infix fun String.single(func: SingleVariableFunction) = this multiple func

    infix fun String.single(value: String?) = this single { value }

    infix fun Enum<*>.multiple(func: VariableFunction) = this.name.lowercase() multiple func

    infix fun Enum<*>.multiple(value: Collection<String>?) = this multiple { value }

    infix fun Enum<*>.single(func: SingleVariableFunction) = this multiple func

    infix fun Enum<*>.single(value: String?) = this single { value }

    override fun transfer(name: String): Collection<String>? = registered[name]?.transfer(name) ?: def.transfer(name)

}

fun Collection<String>.variables(reader: VariableReader = VariableReaders.BRACES, func: VariableFunction): List<String> {
    return flatMap { context ->
        val result = ArrayList<String>()
        val queued = HashMap<String, Queue<String>>()
        reader.replaceNested(context) scan@{
            queued[this] = LinkedList(func.transfer(this) ?: return@scan this)
            this
        }
        if (queued.isEmpty()) {
            return@flatMap listOf(context)
        }

        while (queued.any { (_, queue) -> queue.isNotEmpty() }) {
            result += reader.replaceNested(context) {
                if (this in queued) {
                    queued[this]!!.poll() ?: ""
                } else {
                    this
                }
            }
        }
        result
    }
}

fun Collection<String>.variable(key: String, value: Collection<String>, reader: VariableReader = VariableReaders.BRACES): List<String> {
    return variables(reader) { if (it == key) value else null }
}

fun Collection<String>.singletons(reader: VariableReader = VariableReaders.BRACES, func: SingleVariableFunction): List<String> {
    return variables(reader, func)
}

fun Collection<String>.singleton(key: String, value: String, reader: VariableReader = VariableReaders.BRACES): List<String> {
    return singletons(reader) { if (it == key) value else null }
}