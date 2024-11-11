package com.mcstarrysky.chesed.module.listener

import com.mcstarrysky.chesed.api.event.ItemPlaceEvent
import com.mcstarrysky.chesed.core.compat.ItemGuardCompat
import taboolib.common.platform.event.EventPriority
import taboolib.common.platform.event.SubscribeEvent

/**
 * Chesed
 * com.mcstarrysky.chesed.module.listener.ListenerGuardItem
 *
 * @author mical
 * @since 2024/11/11 23:45
 */
object ListenerGuardItem {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun e(e: ItemPlaceEvent) {
        if (ItemGuardCompat.checkIsGuardItem(e.item, e.player)) {
            e.isCancelled = true
        }
    }
}