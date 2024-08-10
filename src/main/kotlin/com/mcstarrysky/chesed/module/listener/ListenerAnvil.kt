package com.mcstarrysky.chesed.module.listener

import com.mcstarrysky.chesed.ChesedSettings
import com.mcstarrysky.chesed.core.gem.Gem
import com.mcstarrysky.chesed.util.get
import org.bukkit.event.inventory.PrepareAnvilEvent
import org.bukkit.persistence.PersistentDataType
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
        val gem = Gem.registeredGems.firstOrNull {
            it.id == e.inventory.getItem(0)?.itemMeta?.get(ChesedSettings.Gem.nbt, PersistentDataType.STRING)
        }
        if (gem != null && !ChesedSettings.Gem.modifiable) {
            e.result = null
            e.inventory.setItem(2, null)
        }
    }
}