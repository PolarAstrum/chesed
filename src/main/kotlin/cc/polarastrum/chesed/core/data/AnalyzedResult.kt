package cc.polarastrum.chesed.core.data

import cc.polarastrum.chesed.ChesedSettings
import cc.polarastrum.chesed.api.event.EnchantSeparateFinishEvent
import cc.polarastrum.chesed.core.compat.EnchantCompat
import cc.polarastrum.chesed.core.compat.ItemLibraryCompat
import cc.polarastrum.chesed.core.economy.Economy
import cc.polarastrum.chesed.library.parrotx.function.singletons
import cc.polarastrum.chesed.library.parrotx.function.variable
import cc.polarastrum.chesed.util.Maths.calculate
import cc.polarastrum.chesed.util.buildToLegacyText
import cc.polarastrum.chesed.util.random
import cc.polarastrum.chesed.util.sendLang
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import taboolib.common.util.replaceWithOrder
import taboolib.library.xseries.XMaterial
import taboolib.platform.util.buildItem
import taboolib.platform.util.giveItem
import taboolib.platform.util.modifyLore
import taboolib.platform.util.modifyMeta
import kotlin.math.max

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
    private val analyzed: Boolean,
    private val blacklist: Boolean
) {

    private var successfulRate: Double = 0.0
    private var cost: Map<Economy, Double>
    private var keepLevel: Boolean = false
    private var resultLevel: Int = 0
    private var resultItem: ItemStack
    private var resultBook: ItemStack

    init {
        // 计算成功率
        successfulRate = ChesedSettings.DeEnchant.successRate.calculate("order" to order)
        for (gem in separation.gems) {
            successfulRate = gem.successRate.calculate("value" to successfulRate)
        }
        for ((permission, expr) in ChesedSettings.Privilege.successRate) {
            if (separation.player.hasPermission(permission)) {
                if (!separation.usingSuccessRatePrivilege) separation.usingSuccessRatePrivilege = true
                successfulRate = expr.calculate("value" to successfulRate)
            }
        }
        // 修正成功率
        successfulRate = max(0.0, successfulRate)

        // 计算花费
        cost = Economy.registeredEconomy.associateWith { it.calculateCost(this) }

        // 计算卸魔后等级
        val keepLevelPrivilege = separation.player.hasPermission(ChesedSettings.Privilege.keepLevel)
        if (!separation.usingKeepLevelPrivilege && keepLevelPrivilege) separation.usingKeepLevelPrivilege = true
        keepLevel = separation.gems.any { it.full } || keepLevelPrivilege
        resultLevel = if (keepLevel) level else max(1, ChesedSettings.DeEnchant.level.calculate("level" to level).toInt()) // 修正等级

        // 提前计算卸魔后的装备结果和卸魔出来的附魔书
        resultItem = ItemLibraryCompat.fixItemEnchantments(
            separation.originItem.clone().modifyMeta<ItemMeta> {
                removeEnchant(enchantment)
            },
            enchantment
        )
        resultBook = buildItem(XMaterial.ENCHANTED_BOOK) {
            enchants += enchantment to resultLevel
        }
    }

    /**
     * true 即成功(或者是没达到成功率导致的失败), 需要清空界面
     * false 即失败(黑名单,没被分析等非概率问题导致的失败), 无需任何操作
     */
    fun doSeparate(): Boolean {
        if (blacklist) {
            separation.player.sendLang("separate-blacklist")
            return false
        }
        if (!analyzed) {
            separation.player.sendLang("separate-not-analyzed")
            return false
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
        if (!successFlag) return false
        cost.forEach { (economy, cost) ->
            economy.withdrawBalance(separation.player, cost)
        }
        if (!random(successfulRate)) {
            separation.player.sendLang("separate-fail")
            separation.player.giveItem(separation.originItem)
            return true
        }
        EnchantSeparateFinishEvent(separation.player, resultItem, resultBook, enchantment, level, resultLevel, cost, separation.gems).call()
        separation.player.giveItem(resultItem)
        separation.player.giveItem(resultBook)
        separation.player.sendLang("separate-cost", EnchantCompat.getDisplayName(enchantment, separation.player) to "enchant")
        return true
    }

    /**
     * 生成菜单物品
     */
    @Suppress("UNCHECKED_CAST")
    fun generateIcon(icon: ItemStack, extra: Map<String, Any?>): ItemStack {
        return icon.clone().also {
            // 不在黑名单且被分析了
            if (!blacklist && analyzed) {
                it.variable("cost", cost.map {
                    extra["cost"].toString().buildToLegacyText()
                        .replaceWithOrder(it.key.display(separation.player) to "economy", it.value to "value")
                })
            } else {
                // 在黑名单或者没被分析
                if (blacklist) {
                    it.type = Material.valueOf(extra["blacklist-material"].toString())
                } else {
                    it.type = Material.valueOf(extra["not-analyzed-material"].toString())
                }
                it.modifyLore {
                    clear()
                    if (blacklist) {
                        addAll((extra["blacklist"] as List<String>).buildToLegacyText())
                    } else {
                        addAll((extra["not-analyzed"] as List<String>).buildToLegacyText())
                    }
                }
            }
        }.singletons {
            when (it) {
                "name" -> EnchantCompat.getDisplayName(enchantment, separation.player)
                "beforeLevel" -> level.toString()
                "afterLevel" -> resultLevel.toString()
                else -> it
            }
        }
    }
}
