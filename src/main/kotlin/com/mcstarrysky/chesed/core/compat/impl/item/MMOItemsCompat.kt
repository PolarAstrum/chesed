package com.mcstarrysky.chesed.core.compat.impl.item

import com.mcstarrysky.chesed.core.compat.ItemLibraryCompat
import io.lumine.mythic.lib.api.item.ItemTag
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

        // 先获取这两个数据
        // NOTICE 不清楚 hstry 数据和 enchants 格式和内容是否一致
        val dataEnchants = nbtItem.getString(MMOITEMS_ENCHANTS_TAG)
        val dataHistory = nbtItem.getString(MMOITEMS_HISTORY_ENCHANTS_TAG)

        // 获取附魔的标识
        val enchantId = removeEnchantment.key.key

        // 修改并设置
        nbtItem.addTag(ItemTag(MMOITEMS_ENCHANTS_TAG, modify(dataEnchants, enchantId)))
        nbtItem.addTag(ItemTag(MMOITEMS_HISTORY_ENCHANTS_TAG, modify(dataHistory, enchantId)))

        // 保存
        return nbtItem.toItem()
    }

    private fun modify(data: String, enchantmentToRemove: String): String {
        return when {
            // 空白的不用处理直接返回
            data.isEmpty() || data.isBlank() -> return data

            // 处理列表形式的附魔数据 (如 ["sharpness 5","unbreaking 1"])
            data.startsWith('[') && data.endsWith(']') -> {
                val list = data
                    .removeSurrounding("[", "]")
                    .split(",")
                    .map { it.trim().removeSurrounding("\"") }
                    .filter { it.isNotBlank() }
                    .filterNot {
                        it.startsWith("$enchantmentToRemove ") ||
                                it.startsWith("${enchantmentToRemove}_")
                    }
                    .toList()

                if (list.isEmpty()) "[]"
                else list.joinToString(", ", "[", "]") { "\"$it\"" }
            }

            // 处理连续字符串形式的附魔数据 (如 "sharpness 5unbreaking 1")
            else -> {
                val regex = "($enchantmentToRemove(_\\w+)?\\s*\\d+)".toRegex()
                data.replace(regex, "")
            }
        }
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