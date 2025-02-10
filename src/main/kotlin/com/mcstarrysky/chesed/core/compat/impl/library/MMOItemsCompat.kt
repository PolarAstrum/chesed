package com.mcstarrysky.chesed.core.compat.impl.library

import com.mcstarrysky.chesed.core.compat.ItemLibraryCompat
import net.Indyuce.mmoitems.api.item.mmoitem.LiveMMOItem
import net.Indyuce.mmoitems.stat.Enchants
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

    override fun fixItemEnchantments(itemStack: ItemStack): ItemStack {
        val mmoItem = try {
            LiveMMOItem(itemStack)
        } catch (ex: Throwable) {
            ex.printStackTrace()
            return itemStack
        }
        Enchants.separateEnchantments(mmoItem)
        return mmoItem.newBuilder().build() ?: itemStack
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