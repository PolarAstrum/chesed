package cc.polarastrum.chesed.library.parrotx.registry

import cc.polarastrum.chesed.library.parrotx.container.SimpleRegistry
import cc.polarastrum.chesed.library.parrotx.MenuFeature
import cc.polarastrum.chesed.library.parrotx.feature.CloseFeature
import cc.polarastrum.chesed.library.parrotx.feature.CommandFeature
import cc.polarastrum.chesed.library.parrotx.feature.FunctionalFeature
import cc.polarastrum.chesed.library.parrotx.feature.HeadFeature
import cc.polarastrum.chesed.library.parrotx.feature.KetherFeature
import java.util.*

object MenuFeatures : SimpleRegistry<String, MenuFeature>(TreeMap(String.CASE_INSENSITIVE_ORDER)) {
    override fun getKey(value: MenuFeature): String = value.name

    private var initialized = false

    init {
        if (!initialized) {
            // 注册内置 Features
            register(CloseFeature)
            register(CommandFeature)
            register(FunctionalFeature)
            register(HeadFeature)
            register(KetherFeature)
        }
    }
}