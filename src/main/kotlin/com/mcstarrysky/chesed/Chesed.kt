/*
 *  Copyright (C) 2024 Mical
 *
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.mcstarrysky.chesed

import com.mcstarrysky.chesed.core.compat.EnchantCompat
import taboolib.common.LifeCycle
import taboolib.common.io.runningResourcesInJar
import taboolib.common.platform.Awake
import taboolib.common.platform.Platform
import taboolib.common.platform.Plugin
import taboolib.common.platform.function.getDataFolder
import taboolib.common.platform.function.pluginVersion
import taboolib.common.platform.function.releaseResourceFile
import taboolib.module.lang.Language
import taboolib.module.metrics.Metrics
import taboolib.module.metrics.charts.SimplePie
import taboolib.module.ui.virtual.InventoryHandler

/**
 * Chesed
 * com.mcstarrysky.chesed.Chesed
 *
 * @author mical
 * @since 2024/8/8 17:04
 */
object Chesed : Plugin() {

    /**
     * 必须在 INIT 生命周期内运行
     */
    @Awake(LifeCycle.INIT)
    fun init() {
        if (!getDataFolder().exists()) {
            runningResourcesInJar.keys.filter {
                it.startsWith("gem") || it.startsWith("ui")
            }.forEach(::releaseResourceFile)
        }
    }

    override fun onEnable() {
        Language.default = ChesedSettings.defaultLanguage
        Language.enableFileWatcher = true
        Language.enableSimpleComponent = true
        if (ChesedSettings.Menu.virtualize) {
            InventoryHandler.instance
        }
        Metrics(22964, pluginVersion, Platform.BUKKIT).apply {
            addCustomChart(SimplePie("enchantment_plugin") { EnchantCompat.inst1().name })
        }
    }
}