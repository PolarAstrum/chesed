package com.mcstarrysky.chesed.core.compat.impl.guard

import com.mcstarrysky.chesed.core.compat.ItemGuardCompat
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.fastmcmirror.ultrabind.api.UltraBindAPI
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake

/**
 * Chesed
 * com.mcstarrysky.chesed.core.compat.impl.guard.UltraBindCompat
 *
 * @author mical
 * @since 2024/11/11 23:38
 */
object UltraBindCompat : ItemGuardCompat {

    override fun checkIsGuardItem(itemStack: ItemStack, player: Player?): Boolean {
        // 物品没有被绑定时
        if (!UltraBindAPI.api.has(itemStack)) {
            return false
        }
        val uuid = UltraBindAPI.api.getItemId(itemStack) ?: return false
        val data = UltraBindAPI.api.getData(uuid) ?: return false
        val owner = data::class.java.getDeclaredMethod("getOwner").apply { isAccessible = true }.invoke(data) as? OfflinePlayer ?: return false
        return owner.uniqueId != player?.uniqueId
    }

    @Awake(LifeCycle.INIT)
    fun init() {
        if (kotlin.runCatching {
                Class.forName("org.fastmcmirror.ultrabind.api.UltraBindAPI")
            }.isSuccess) {
            ItemGuardCompat.registeredIntegrations += this
        }
    }
}