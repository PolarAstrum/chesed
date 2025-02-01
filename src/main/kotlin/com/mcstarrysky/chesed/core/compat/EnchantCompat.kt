package com.mcstarrysky.chesed.core.compat

import com.mcstarrysky.chesed.ChesedSettings
import com.mcstarrysky.chesed.core.compat.impl.enchant.VanillaCompat
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import taboolib.common.util.t

/**
 * Chesed
 * com.mcstarrysky.chesed.core.compat.Compat
 *
 * @author mical
 * @since 2024/8/8 17:13
 */
@Suppress("MemberVisibilityCanBePrivate")
interface EnchantCompat {

    val name: String

    fun sortEnchants(enchants: Map<Enchantment, Int>): Map<Enchantment, Int>

    fun getDisplayName(enchant: Enchantment, player: Player): String

    companion object {

        internal var inst: EnchantCompat? = null

        /**
         * getDisplayName 用
         */
        internal fun inst1(): EnchantCompat {
            return inst ?: error("""
                Chesed compat has not finished loading, or failed to load!
                Chesed 与其他附魔插件的兼容没有加载完成，或加载失败！
            """.t())
        }

        /**
         * sortEnchants 用
         */
        internal fun inst2(): EnchantCompat {
            return if (ChesedSettings.Rule.enableRarity) { inst1() } else VanillaCompat
        }

        fun sortEnchants(enchants: Map<Enchantment, Int>): Map<Enchantment, Int> {
            return inst2().sortEnchants(enchants)
        }

        fun getDisplayName(enchant: Enchantment, player: Player): String {
            return inst1().getDisplayName(enchant, player)
        }

        fun register(compat: EnchantCompat) {
            inst = compat
        }
    }
}