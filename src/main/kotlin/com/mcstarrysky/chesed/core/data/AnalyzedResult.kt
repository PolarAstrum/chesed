package com.mcstarrysky.chesed.core.data

import com.mcstarrysky.chesed.ChesedSettings
import com.mcstarrysky.chesed.core.economy.Economy
import com.mcstarrysky.chesed.util.calculate
import com.mcstarrysky.chesed.util.sendLang
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import taboolib.library.xseries.XMaterial
import taboolib.platform.util.buildItem
import taboolib.platform.util.giveItem
import taboolib.platform.util.modifyMeta

/**
 * Chesed
 * com.mcstarrysky.chesed.core.data.Result
 *
 * @author mical
 * @since 2024/8/9 13:58
 */
class AnalyzedResult(
    val separation: Separation,
    val order: Int,
    val enchantment: Enchantment,
    val level: Int,
    private val analyzed: Boolean
) {

    private var successfulRate: Double = 0.0
    private var cost: Map<Economy, Double>
    private var keepLevel: Boolean = false
    private var resultLevel: Int = 0
    private var resultItem: ItemStack
    private var resultBook: ItemStack

    init {
        // 计算成功率
        successfulRate = ChesedSettings.DeEnchant.successRate.calculate(order to "order")
        // 暂时没有成功率加成道具
        for ((permission, expr) in ChesedSettings.Privilege.successRate) {
            if (separation.player.hasPermission(permission)) {
                if (!separation.usingSuccessRatePrivilege) separation.usingSuccessRatePrivilege = true
                successfulRate = expr.calculate(successfulRate to "value")
            }
        }
        // 计算花费
        cost = Economy.registeredEconomy.map { it to it.calculateCost(this) }.toMap()
        // 计算卸魔后等级
        val keepLevelPrivilege = separation.player.hasPermission(ChesedSettings.Privilege.keepLevel)
        if (!separation.usingKeepLevelPrivilege && keepLevelPrivilege) separation.usingKeepLevelPrivilege = true
        keepLevel = separation.gems.any { it.full } || keepLevelPrivilege
        resultLevel = if (keepLevel) level else ChesedSettings.DeEnchant.level.calculate(level to "level").toInt()
        // 提前计算卸魔后的装备结果和卸魔出来的附魔书
        resultItem = separation.originItem.clone().modifyMeta<ItemMeta> {
            removeEnchant(enchantment)
        }
        resultBook = buildItem(XMaterial.ENCHANTED_BOOK) {
            enchants += enchantment to resultLevel
        }
    }

    /**
     * true 即成功, 需要清空界面
     * false 即失败, 无需任何操作
     */
    fun doSeparate() {
        if (!analyzed) {
            separation.player.sendLang("separate-not-analyzed")
        }
        var successFlag = true
        cost.filter { it.key.getBalance(separation.player) < it.value }.forEach { (economy, value) ->
            if (successFlag) successFlag = false
            separation.player.sendLang(
                "separate-cost-not-enough",
                economy.display(separation.player) to "economy",
                value to "cost",
                economy.getBalance(separation.player) to "balance"
            )
        }
        if (!successFlag) return
        cost.forEach { (economy, cost) ->
            economy.withdrawBalance(separation.player, cost)
        }
        separation.player.giveItem(resultItem)
        separation.player.giveItem(resultBook)
        // TODO: 清空页面
    }
}
