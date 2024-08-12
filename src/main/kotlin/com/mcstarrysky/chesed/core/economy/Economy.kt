package com.mcstarrysky.chesed.core.economy

import com.mcstarrysky.chesed.ChesedSettings
import com.mcstarrysky.chesed.core.data.AnalyzedResult
import com.mcstarrysky.chesed.util.calculate
import com.mcstarrysky.chesed.util.asLang
import org.bukkit.entity.Player
import java.util.LinkedList
import kotlin.math.max

/**
 * Chesed
 * com.mcstarrysky.chesed.core.economy.Economy
 *
 * @author mical
 * @since 2024/8/9 14:38
 */
interface Economy {

    /**
     * 经济系统的 ID, 用以在配置文件中配置
     */
    val id: String

    /**
     * 是否开启
     */
    val enable: Boolean
        get() = ChesedSettings.config.getBoolean("Settings.deenchant.price.$id.enable")

    /**
     * 具体花费公式
     */
    val cost: String
        get() = ChesedSettings.config.getString("Settings.deenchant.price.$id.cost")!!

    /**
     * 向玩家展示的经济系统名称
     */
    fun display(player: Player): String {
        return player.asLang("economy-$id")
    }

    /**
     * 消费
     */
    fun withdrawBalance(player: Player, amount: Double)

    /**
     * 获取余额
     */
    fun getBalance(player: Player): Double

    /**
     * 计算花销
     */
    fun calculateCost(data: AnalyzedResult): Double {
        var baseCost =
            cost.calculate(data.level to "level", data.enchantment.maxLevel to "maxLevel", data.order to "order")
        for (gem in data.separation.gems) {
            baseCost = gem.discount.calculate(baseCost to "value")
        }
        for ((permission, expr) in ChesedSettings.Privilege.discount) {
            if (data.separation.player.hasPermission(permission)) {
                if (!data.separation.usingDiscountPrivilege) data.separation.usingDiscountPrivilege = true
                baseCost = expr.calculate(baseCost to "value")
            }
        }
        // 修正花费
        return max(0.0, baseCost)
    }

    companion object {

        private val economy = LinkedList<Economy>()

        val registeredEconomy: List<Economy>
            get() = economy.filter { it.enable }

        fun register(econ: Economy) {
            economy += econ
        }
    }
}