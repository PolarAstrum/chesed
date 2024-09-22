package com.mcstarrysky.chesed.core.compat

import com.mcstarrysky.chesed.ChesedSettings
import com.mcstarrysky.chesed.core.compat.impl.VanillaCompat
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player

/**
 * Chesed
 * com.mcstarrysky.chesed.core.compat.Compat
 *
 * @author mical
 * @since 2024/8/8 17:13
 */
@Suppress("MemberVisibilityCanBePrivate")
interface Compat {

    val name: String

    fun sortEnchants(enchants: Map<Enchantment, Int>): Map<Enchantment, Int>

    fun getDisplayName(enchant: Enchantment, player: Player): String

    companion object {

        internal var inst: Compat? = null

        /**
         * getDisplayName 用
         */
        internal fun inst1(): Compat {
            return inst ?: error("Chesed compat has not finished loading, or failed to load!")
        }

        /**
         * sortEnchants 用
         */
        internal fun inst2(): Compat {
            return if (ChesedSettings.Rule.enableRarity) { inst1() } else VanillaCompat
        }

        fun sortEnchants(enchants: Map<Enchantment, Int>): Map<Enchantment, Int> {
            return inst2().sortEnchants(enchants)
        }

        fun getDisplayName(enchant: Enchantment, player: Player): String {
            return inst1().getDisplayName(enchant, player)
        }

        fun register(compat: Compat) {
            inst = compat
        }
    }
}