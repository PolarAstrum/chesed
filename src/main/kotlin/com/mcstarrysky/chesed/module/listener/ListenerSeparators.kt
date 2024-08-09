package com.mcstarrysky.chesed.module.listener

import com.mcstarrysky.chesed.ChesedSettings
import com.mcstarrysky.chesed.module.ui.SeparatorMenu
import com.mcstarrysky.chesed.util.serializeToString
import org.bukkit.event.player.PlayerInteractEvent
import taboolib.common.platform.event.SubscribeEvent
import taboolib.platform.util.isMainhand
import taboolib.platform.util.isRightClickBlock

/**
 * Chesed
 * com.mcstarrysky.chesed.module.listener.ListenerSeparators
 *
 * @author mical
 * @since 2024/8/10 00:49
 */
object ListenerSeparators {

    @SubscribeEvent
    fun e(e: PlayerInteractEvent) {
        if (!e.hasBlock()) return
        if (!e.isRightClickBlock()) return
        if (!e.isMainhand()) return
        if (e.clickedBlock!!.location.serializeToString() in ChesedSettings.separators) {
            e.isCancelled = true
            SeparatorMenu.openMenu(e.player)
        }
    }
}