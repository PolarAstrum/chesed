package com.mcstarrysky.chesed.core.compat

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.*

/**
 * Aiyatsbus
 * com.mcstarrysky.aiyatsbus.core.compat.QuickShopGuardChecker
 *
 * @author mical
 * @since 2024/8/19 09:41
 */
interface ItemGuardCompat {

    fun checkIsGuardItem(itemStack: ItemStack, player: Player?): Boolean

    companion object {

        val registeredIntegrations = LinkedList<ItemGuardCompat>()

        /**
         * 检查是否为受保护的物品
         * 原本为 QuickShop 的两个分支而设计, 现在任何插件都可以来做适配
         */
        fun checkIsGuardItem(itemStack: ItemStack, player: Player?): Boolean {
            return registeredIntegrations.isNotEmpty() &&
                    registeredIntegrations.all { it.checkIsGuardItem(itemStack, player) }
        }
    }
}