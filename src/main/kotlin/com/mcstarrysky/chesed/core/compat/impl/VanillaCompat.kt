package com.mcstarrysky.chesed.core.compat.impl

import com.mcstarrysky.chesed.core.compat.Compat
import org.bukkit.enchantments.Enchantment
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake
import taboolib.platform.util.bukkitPlugin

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
        return enchants
    }
}