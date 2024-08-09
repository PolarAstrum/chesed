package com.mcstarrysky.chesed.core.compat.impl

import com.mcstarrysky.chesed.core.compat.Compat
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
object VanillaCompat : Compat {

    @Awake(LifeCycle.ENABLE)
    private fun init() {
        if (Compat.inst == null) {
            Compat.register(this)
        }
    }

    override fun sortEnchants(enchants: Map<Enchantment, Int>): Map<Enchantment, Int> {
        // TODO: 原版有自己的排序方式吗?
        return enchants
    }

    override fun getDisplayName(enchant: Enchantment, player: Player): String {
        return enchant.getI18nName(player)
    }
}