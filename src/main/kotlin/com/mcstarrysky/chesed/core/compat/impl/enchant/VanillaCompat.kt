package com.mcstarrysky.chesed.core.compat.impl.enchant

import com.mcstarrysky.chesed.ChesedSettings
import com.mcstarrysky.chesed.core.compat.EnchantCompat
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake
import taboolib.module.nms.getI18nName

/**
 * Chesed
 * com.mcstarrysky.chesed.core.compat.impl.VanillaCompat
 *
 * @author mical
 * @since 2024/8/9 19:02
 */
object VanillaCompat : EnchantCompat {

    override val name: String = "Vanilla"

    @Awake(LifeCycle.ENABLE)
    private fun init() {
        if (EnchantCompat.inst == null) {
            EnchantCompat.register(this)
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