package cc.polarastrum.chesed.module.listener

import cc.polarastrum.chesed.ChesedSettings
import cc.polarastrum.chesed.api.event.ItemPlaceEvent
import cc.polarastrum.chesed.core.compat.ItemGuardCompat
import taboolib.common.platform.event.EventPriority
import taboolib.common.platform.event.SubscribeEvent

/**
 * Chesed
 * com.mcstarrysky.chesed.module.listener.ListenerGuardItem
 *
 * @author mical
 * @since 2024/11/11 23:45
 */
object ListenerLimiter {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun checkIsGuardItem(e: ItemPlaceEvent) {
        if (ItemGuardCompat.checkIsGuardItem(e.item, e.player)) {
            e.isCancelled = true
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun checkBlockPdcItem(e: ItemPlaceEvent) {
        if (ChesedSettings.DeEnchant.blockPdcChecker.checkPdc(e.item)) {
            e.isCancelled = true
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun checkBlockNbtItem(e: ItemPlaceEvent) {
        if (ChesedSettings.DeEnchant.blockNbtChecker.checkNbt(e.item)) {
            e.isCancelled = true
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun checkBlockItemName(e: ItemPlaceEvent) {
        if (ChesedSettings.DeEnchant.itemNameChecker.checkName(e.item)) {
            e.isCancelled = true
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun checkWhitelist(e: ItemPlaceEvent) {
        if (ChesedSettings.DeEnchant.whitelist) {
            if (e.item.type.name !in ChesedSettings.DeEnchant.whitelistItems) {
                e.isCancelled = true
            }
        }
    }
}