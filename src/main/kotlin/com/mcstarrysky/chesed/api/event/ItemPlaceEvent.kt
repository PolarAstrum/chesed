package com.mcstarrysky.chesed.api.event

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import taboolib.platform.type.BukkitProxyEvent

/**
 * Chesed
 * com.mcstarrysky.chesed.api.event.ItemPlaceEvent
 *
 * @author mical
 * @since 2024/11/11 23:28
 */
class ItemPlaceEvent(val player: Player, val item: ItemStack) : BukkitProxyEvent() {

    override val allowCancelled: Boolean
        get() = true
}