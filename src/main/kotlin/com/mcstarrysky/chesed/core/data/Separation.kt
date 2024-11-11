package com.mcstarrysky.chesed.core.data

import com.mcstarrysky.chesed.ChesedSettings
import com.mcstarrysky.chesed.core.gem.Gem
import com.mcstarrysky.chesed.core.compat.EnchantCompat
import com.mcstarrysky.chesed.util.Maths.calculate
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import taboolib.platform.util.giveItem
import java.util.LinkedList

/**
 * Chesed
 * com.mcstarrysky.chesed.core.data.Separation
 *
 * @author mical
 * @since 2024/8/9 00:10
 */
class Separation(
    val originItem: ItemStack,
    val gems: List<Gem>,
    val player: Player
) {

    var usingKeepLevelPrivilege = false
    var usingSuccessRatePrivilege = false
    var usingDiscountPrivilege = false
    var usingAnalyzeAmount = false

    var analyzedAmount: Int = 0

    fun analyze(): List<AnalyzedResult> {
        // 不可以对附魔书进行分离
        if (originItem.type == Material.ENCHANTED_BOOK) {
            return emptyList()
        }
        // 首先获取所有的附魔
        val ench = (originItem.itemMeta?.enchants ?: return emptyList())
        // 获取不在黑名单的附魔并进行排序
        val enchants = LinkedList(EnchantCompat.sortEnchants(ench.filterNot { it.key in ChesedSettings.DeEnchant.blacklist }).toList())
        // 获取黑名单附魔
        val black = ench.filter {
            val level = ChesedSettings.DeEnchant.blacklist[it.key]
            level != null && (level == -1 || level == it.value)
        }
        // 获取要解析多少个附魔
        var amount = gems.sumOf { it.extra } + ChesedSettings.Rule.amount
        // 特权
        for ((permission, expr) in ChesedSettings.Privilege.analyzeAmount) {
            if (player.hasPermission(permission)) {
                if (!usingAnalyzeAmount) usingAnalyzeAmount = true
                amount = expr.calculate("value" to amount).toInt()
            }
        }
        analyzedAmount = amount
        // 被分析的附魔
        val analyzed = enchants.toList().take(amount).mapIndexed { index, pair ->
            AnalyzedResult(this, index + 1, pair.first, pair.second, true, false)
        }
        // 没有被分析的附魔
        val notAnalyzed = enchants.toList().drop(amount).mapIndexed { index, pair ->
            AnalyzedResult(this, index + 1, pair.first, pair.second, false, false)
        }
        // 黑名单附魔
        val blacklist = black.toList().mapIndexed { index, pair ->
            AnalyzedResult(this, index + 1, pair.first, pair.second, true, true)
        }
        // 菜单排序时, 已解析附魔在前, 未解析附魔在中, 黑名单在后
        return analyzed + notAnalyzed + blacklist
    }

    fun onClose() {
        // 回退物品
        player.giveItem(originItem)
        player.giveItem(gems.map { it.item.clone() })
    }
}