package com.mcstarrysky.chesed.core.compat.impl

import com.mcstarrysky.chesed.ChesedSettings
import com.mcstarrysky.chesed.core.compat.Compat
import com.mcstarrysky.chesed.util.getI18nName
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake

/**
 * Chesed
 * com.mcstarrysky.chesed.core.compat.impl.VanillaCompat
 *
 * @author mical
 * @since 2024/8/9 19:02
 */
object VanillaCompat : Compat {

    @Awake(LifeCycle.ENABLE)
    private fun init() {
        if (Compat.inst == null) {
            Compat.register(this)
        }
    }

    override fun sortEnchants(enchants: Map<Enchantment, Int>): Map<Enchantment, Int> {
        return if (ChesedSettings.Rule.enableLevel) {
            if (ChesedSettings.Rule.levelFromLow) enchants.toList().sortedBy { it.second }.toMap()
            else enchants.toList().sortedByDescending { it.second }.toMap()
        } else enchants
    }

    override fun getDisplayName(enchant: Enchantment, player: Player): String {
        return enchant.getI18nName(player)
    }
}