package com.mcstarrysky.chesed.core.compat.impl

import com.mcstarrysky.chesed.ChesedSettings
import com.mcstarrysky.chesed.core.compat.Compat
import com.willfp.ecoenchants.EcoEnchantsPlugin
import com.willfp.ecoenchants.display.getFormattedName
import com.willfp.ecoenchants.enchant.EcoEnchants
import com.willfp.ecoenchants.enchant.wrap
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake
import taboolib.library.reflex.Reflex.Companion.getProperty
import taboolib.platform.util.bukkitPlugin

/**
 * Chesed
 * com.mcstarrysky.chesed.core.compat.impl.EcoEnchantsCompat
 *
 * @author mical
 * @since 2024/8/9 20:02
 */
object EcoEnchantsCompat : Compat {

    private lateinit var plugin: EcoEnchantsPlugin

    @Awake(LifeCycle.ENABLE)
    private fun init() {
        if (bukkitPlugin.server.pluginManager.getPlugin("EcoEnchants") != null
            && bukkitPlugin.server.pluginManager.getPlugin("eco") != null) {
            // 我百思不得其解 WillFP 你为啥要把 plugin 标成 internal
            // 其实还可以获得 RaritySorter 里的 rarities, 但是这玩意也是 private
            plugin = Class.forName("com.willfp.ecoenchants.EcoEnchantsPluginKt").getProperty<EcoEnchantsPlugin>("plugin", isStatic = true)!!
            Compat.register(this)
        }
    }

    override fun sortEnchants(enchants: Map<Enchantment, Int>): Map<Enchantment, Int> {
        // 如果 raritySort 为 false，直接返回原始顺序的 LinkedHashMap
        if (!ChesedSettings.Rule.enableRarity) {
            return LinkedHashMap(enchants)
        }

        // 根据稀有度和可选的等级对附魔进行排序
        val sortedEnchants = enchants.keys
            .sortedWith(compareBy { enchant ->
                // 计算基于附魔稀有度的稀有度索引
                val rarity = EcoEnchants.getByID(enchant.key.key)!!.enchantmentRarity.id
                val rarityIndex = plugin.configYml.getStrings("display.sort.rarity-order").indexOf(rarity) * 100000

                // 如果启用了等级排序，计算相应的等级值
                val levelValue = if (ChesedSettings.Rule.enableLevel) {
                    if (ChesedSettings.Rule.levelFromLow) enchants[enchant] ?: 0 else -(enchants[enchant] ?: 0)
                } else {
                    0
                }

                // 将稀有度索引和等级值结合以便排序
                rarityIndex + levelValue
            })

        // 将排序后的附魔和它们的等级映射到一个新的 LinkedHashMap 中并返回
        return sortedEnchants.associateWithTo(LinkedHashMap()) { enchants[it] ?: 0 }
    }

    override fun getDisplayName(enchant: Enchantment, player: Player): String {
        return enchant.wrap().getFormattedName(0)
    }
}