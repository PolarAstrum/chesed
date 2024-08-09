package com.mcstarrysky.chesed.library.parrotx.feature.util

import com.mcstarrysky.chesed.library.parrotx.data.ActionContext

interface VariableProvider {

    val name: String

    fun produce(context: ActionContext): String

    operator fun invoke(context: ActionContext): String = produce(context)

}

@Suppress("unused")
class VariableProviderBuilder(name: String? = null, builder: VariableProviderBuilder.() -> Unit) : VariableProvider {

    override var name: String = name ?: ""
        internal set

    private var producer: (ActionContext) -> String = { "%${name}%" }

    init {
        builder()
    }

    fun onProduce(block: (ActionContext) -> String) {
        producer = block
    }

    override fun produce(context: ActionContext): String = producer(context)

}