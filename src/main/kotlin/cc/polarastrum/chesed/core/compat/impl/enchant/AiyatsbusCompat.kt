package cc.polarastrum.chesed.core.compat.impl.enchant

import cc.polarastrum.aiyatsbus.core.Aiyatsbus
import cc.polarastrum.aiyatsbus.core.aiyatsbusEt
import cc.polarastrum.chesed.ChesedSettings
import cc.polarastrum.chesed.core.compat.EnchantCompat
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake
import taboolib.common.platform.function.warning
import taboolib.common.util.t
import taboolib.platform.util.bukkitPlugin

/**
 * Chesed
 * com.mcstarrysky.chesed.core.compat.impl.AiyatsbusCompat
 *
 * @author mical
 * @since 2024/8/8 17:14
 */
@Suppress("unused")
object AiyatsbusCompat : EnchantCompat {

    override val name: String = "Aiyatsbus"

    @Awake(LifeCycle.ENABLE)
    private fun init() {
        val plugin = bukkitPlugin.server.pluginManager.getPlugin(name)
        if (plugin != null) {
            if (plugin.description.main.startsWith("com.mcstarrysky")) {
                warning("""
                    Chesed 只能挂钩 Aiyatsbus 1.0.0-pre23 及以上版本。
                    Chesed can only be hooked to Aiyatsbus 1.0.0-pre23 and above versions.
                """.t())
                return
            }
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
            .sortedWith(compareBy { enchant ->
                // 计算基于附魔稀有度的稀有度索引
                val rarity = enchant.aiyatsbusEt.rarity.id
                val rarityIndex = Aiyatsbus.api().getDisplayManager().getSettings().rarityOrder.indexOf(rarity) * 100000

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
        return enchant.aiyatsbusEt.displayName(null, true)
    }
}