package com.mcstarrysky.chesed.module.listener

import com.mcstarrysky.chesed.ChesedSettings
import com.mcstarrysky.chesed.core.gem.Gem
import org.bukkit.event.inventory.PrepareAnvilEvent
import taboolib.common.platform.event.EventPriority
import taboolib.common.platform.event.SubscribeEvent

/**
 * Chesed
 * com.mcstarrysky.chesed.module.listener.ListenerAnvil
 *
 * @author mical
 * @since 2024/8/9 22:58
 */
object ListenerAnvil {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun e(e: PrepareAnvilEvent) {
        val gem = Gem.getGem(e.inventory.getItem(0))
        if (gem != null && !ChesedSettings.Gem.modifiable) {
            e.result = null
            e.inventory.setItem(2, null)
        }
    }
}