package cc.polarastrum.chesed.api.nms

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake
import taboolib.common.util.unsafeLazy
import taboolib.module.nms.nmsProxy

/**
 * Chesed
 * com.mcstarrysky.chesed.api.nms.NMS
 *
 * @author mical
 * @since 2025/2/1 17:57
 */
abstract class NMS {

    abstract fun adaptMerchantRecipe(merchantRecipeList: Any, player: Player)

    abstract fun asBukkitCopy(nmsItem: Any): ItemStack

    abstract fun asNMSCopy(bkItem: ItemStack): Any

    abstract fun getCursorItem(player: Player): Any?

    companion object {

        val instance by unsafeLazy { nmsProxy<NMS>() }

        @Awake(LifeCycle.ENABLE)
        private fun init() {
            // 预热
            instance
        }
    }
}