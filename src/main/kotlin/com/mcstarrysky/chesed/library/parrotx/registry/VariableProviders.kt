package com.mcstarrysky.chesed.library.parrotx.registry

import com.mcstarrysky.chesed.library.parrotx.container.SimpleRegistry
import com.mcstarrysky.chesed.library.parrotx.feature.util.VariableProvider
import java.util.*

object VariableProviders : SimpleRegistry<String, VariableProvider>(TreeMap(String.CASE_INSENSITIVE_ORDER)) {
    override fun getKey(value: VariableProvider): String = value.name
}