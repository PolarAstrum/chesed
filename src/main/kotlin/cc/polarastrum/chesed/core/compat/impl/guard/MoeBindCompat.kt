package cc.polarastrum.chesed.core.compat.impl.guard

import cc.polarastrum.chesed.api.event.EnchantSeparateFinishEvent
import cc.polarastrum.chesed.core.compat.ItemGuardCompat
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake
import taboolib.common.platform.event.SubscribeEvent
import zimoe.moebind.api.BindAPI

/**
 * Chesed
 * com.mcstarrysky.chesed.core.compat.impl.guard.UltraBindCompat
 *
 * @author mical
 * @since 2024/11/11 23:38
 */
object MoeBindCompat : ItemGuardCompat {

    var isLoaded: Boolean = false

    @SubscribeEvent
    fun e(e: EnchantSeparateFinishEvent) {
        if (!isLoaded) return
        val item = e.resultItem
        if (BindAPI.getBindID(item) != null && BindAPI.hasBeenFound(item)) {
            BindAPI.freshItemData(item, true)
        }
    }

    override fun checkIsGuardItem(itemStack: ItemStack, player: Player?): Boolean {
        // 物品没有被绑定时
        if (BindAPI.getBindID(itemStack) == null) {
            return false
        }
        if (!BindAPI.hasBeenFound(itemStack)) {
            return false
        }
        return BindAPI.isOwner(itemStack, player?.uniqueId)
    }

    @Awake(LifeCycle.INIT)
    fun init() {
        if (runCatching {
                Class.forName("zimoe.moebind.api.BindAPI")
            }.isSuccess) {
            isLoaded = true
            ItemGuardCompat.registeredIntegrations += this
        }
    }
}