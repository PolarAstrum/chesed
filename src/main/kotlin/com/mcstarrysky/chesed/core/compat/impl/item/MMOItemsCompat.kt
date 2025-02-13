package com.mcstarrysky.chesed.core.compat.impl.item

import com.mcstarrysky.chesed.core.compat.ItemLibraryCompat
import io.lumine.mythic.lib.api.item.NBTItem
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake

/**
 * Chesed
 * com.mcstarrysky.chesed.core.compat.impl.library.MMOItemsCompat
 *
 * @author mical
 * @since 2025/2/11 00:07
 */
object MMOItemsCompat : ItemLibraryCompat {

    private const val MMOITEMS_ENCHANTS_TAG = "MMOITEMS_ENCHANTS"
    private const val MMOITEMS_HISTORY_ENCHANTS_TAG = "HSTRY_ENCHANTS"

    override fun fixItemEnchantments(itemStack: ItemStack, removeEnchantment: Enchantment): ItemStack {
        val nbtItem = NBTItem.get(itemStack)
        // 这样可能有点暴力, 不确定会不会引起武器升级的一些问题
        nbtItem.removeTag(MMOITEMS_ENCHANTS_TAG)
        nbtItem.removeTag(MMOITEMS_HISTORY_ENCHANTS_TAG)
        return nbtItem.toItem()
    }

    @Awake(LifeCycle.INIT)
    fun init() {
        if (kotlin.runCatching {
                Class.forName("net.Indyuce.mmoitems.api.item.mmoitem.LiveMMOItem")
            }.isSuccess) {
            ItemLibraryCompat.registeredIntegrations += this
        }
    }
}