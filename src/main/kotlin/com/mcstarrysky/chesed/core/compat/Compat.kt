package com.mcstarrysky.chesed.core.compat

import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player

/**
 * Chesed
 * com.mcstarrysky.chesed.core.compat.Compat
 *
 * @author mical
 * @since 2024/8/8 17:13
 */
interface Compat {

    fun sortEnchants(enchants: Map<Enchantment, Int>): Map<Enchantment, Int>

    fun getDisplayName(enchant: Enchantment, player: Player): String

    companion object {

        internal var inst: Compat? = null

        fun inst(): Compat {
            return inst ?: error("Chesed compat has not finished loading, or failed to load!")
        }

        fun register(compat: Compat) {
            inst = compat
        }
    }
}