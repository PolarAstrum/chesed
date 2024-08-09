package com.mcstarrysky.chesed.core.data

import com.mcstarrysky.chesed.ChesedSettings
import com.mcstarrysky.chesed.core.gem.Gem
import com.mcstarrysky.chesed.core.compat.Compat
import com.mcstarrysky.chesed.util.calculate
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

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

    fun analyze(): List<AnalyzedResult> {
        if (originItem.type == Material.ENCHANTED_BOOK) {
            return emptyList()
        }
        val ench = Compat.sortEnchants(originItem.itemMeta?.enchants ?: return emptyList()).toList().toMutableList()
        var amount = gems.sumOf { it.extra } + ChesedSettings.Rule.amount
        for ((permission, expr) in ChesedSettings.Privilege.analyzeAmount) {
            if (player.hasPermission(permission)) {
                if (!usingAnalyzeAmount) usingAnalyzeAmount = true
                amount += expr.calculate(amount to "value").toInt()
            }
        }
        val analyzed = ench.toList().take(amount).mapIndexed { index, pair ->
            AnalyzedResult(this, index + 1, pair.first, pair.second, true)
        }
        val notAnalyzed = ench.toList().drop(amount).mapIndexed { index, pair ->
            AnalyzedResult(this, index + 1, pair.first, pair.second, false)
        }
        // TODO: black list
        return analyzed + notAnalyzed
    }
}