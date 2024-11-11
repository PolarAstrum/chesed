package com.mcstarrysky.chesed.core.compat.impl.enchant

import com.mcstarrysky.chesed.ChesedSettings
import com.mcstarrysky.chesed.core.compat.EnchantCompat
import hamsteryds.nereusopus.utils.DisplayUtils
import hamsteryds.nereusopus.utils.EnchantmentUtils
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake
import taboolib.platform.util.bukkitPlugin

/**
 * Chesed
 * com.mcstarrysky.chesed.core.compat.impl.NereusOpusCompat
 *
 * @author mical
 * @since 2024/8/8 17:16
 */
object NereusOpusCompat : EnchantCompat {

    override val name: String = "NereusOpus"

    @Awake(LifeCycle.ENABLE)
    private fun init() {
        if (bukkitPlugin.server.pluginManager.getPlugin(name) != null) {
            EnchantCompat.register(this)
        }
    }

    override fun sortEnchants(enchants: Map<Enchantment, Int>): Map<Enchantment, Int> {
        // 如果 raritySort 为 false，直接返回原始顺序的 LinkedHashMap
        if (!ChesedSettings.Rule.enableRarity) {
            return LinkedHashMap(enchants)
        }

        // 根据稀有度和可选的等级对附魔进行排序
        val sortedEnchants = enchants.keys
            .filter { EnchantmentUtils.getRarity(it) != null } // 过滤掉稀有度未知的附魔
            .sortedWith(compareBy { enchant ->
                // 计算基于附魔稀有度的稀有度索引
                val rarity = EnchantmentUtils.getRarity(enchant)?.id() ?: 0
                val rarityIndex = DisplayUtils.rarityOrder.indexOf(rarity) * 100000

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
        return EnchantmentUtils.getDisplayName(enchant)
    }
}