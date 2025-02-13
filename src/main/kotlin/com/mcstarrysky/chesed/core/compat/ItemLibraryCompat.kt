package com.mcstarrysky.chesed.core.compat

import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import java.util.*

/**
 * Aiyatsbus
 * com.mcstarrysky.aiyatsbus.core.compat.QuickShopGuardChecker
 *
 * @author mical
 * @since 2024/8/19 09:41
 */
interface ItemLibraryCompat {

    fun fixItemEnchantments(itemStack: ItemStack, removeEnchantment: Enchantment): ItemStack

    companion object {

        val registeredIntegrations = LinkedList<ItemLibraryCompat>()

        /**
         * 有些物品源会记录物品的附魔, 卸魔后物品源插件刷新物品会导致附魔死灰复燃
         * 让每个物品库插件都检测一遍, 下掉自己的 NBT
         */
        fun fixItemEnchantments(itemStack: ItemStack, removeEnchantment: Enchantment): ItemStack {
            return registeredIntegrations.fold(itemStack) { item, integration -> integration.fixItemEnchantments(item, removeEnchantment) }
        }
    }
}