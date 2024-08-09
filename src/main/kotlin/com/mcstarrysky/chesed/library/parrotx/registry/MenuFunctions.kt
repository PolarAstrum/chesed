package com.mcstarrysky.chesed.library.parrotx.registry

import com.mcstarrysky.chesed.library.parrotx.container.SimpleRegistry
import com.mcstarrysky.chesed.library.parrotx.feature.util.MenuFunction
import java.util.*

object MenuFunctions : SimpleRegistry<String, MenuFunction>(TreeMap(String.CASE_INSENSITIVE_ORDER)) {
    override fun getKey(value: MenuFunction): String = value.name
}