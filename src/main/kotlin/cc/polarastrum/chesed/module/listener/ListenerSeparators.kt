package cc.polarastrum.chesed.module.listener

import cc.polarastrum.chesed.ChesedSettings
import cc.polarastrum.chesed.module.ui.SeparatorMenu
import cc.polarastrum.chesed.util.serializeToString
import org.bukkit.event.player.PlayerInteractEvent
import taboolib.common.platform.event.SubscribeEvent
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
        if (e.clickedBlock!!.location.serializeToString() in ChesedSettings.separators) {
            e.isCancelled = true
            SeparatorMenu.openMenu(e.player)
        }
    }
}