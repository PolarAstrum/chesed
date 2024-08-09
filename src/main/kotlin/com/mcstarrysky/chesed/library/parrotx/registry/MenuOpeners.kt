package com.mcstarrysky.chesed.library.parrotx.registry

import com.mcstarrysky.chesed.library.parrotx.container.SimpleRegistry
import com.mcstarrysky.chesed.library.parrotx.feature.util.MenuOpener
import java.util.*

object MenuOpeners : SimpleRegistry<String, MenuOpener>(TreeMap(String.CASE_INSENSITIVE_ORDER)) {
    override fun getKey(value: MenuOpener): String = value.name
}