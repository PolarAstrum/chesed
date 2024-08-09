package com.mcstarrysky.chesed.library.parrotx.registry

import com.mcstarrysky.chesed.library.parrotx.container.SimpleRegistry
import com.mcstarrysky.chesed.library.parrotx.MenuFeature
import java.util.*

object MenuFeatures : SimpleRegistry<String, MenuFeature>(TreeMap(String.CASE_INSENSITIVE_ORDER)) {
    override fun getKey(value: MenuFeature): String = value.name
}