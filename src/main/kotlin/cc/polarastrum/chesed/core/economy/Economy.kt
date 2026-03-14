package cc.polarastrum.chesed.core.economy

import cc.polarastrum.chesed.ChesedSettings
import cc.polarastrum.chesed.core.data.AnalyzedResult
import cc.polarastrum.chesed.util.Maths.calculate
import cc.polarastrum.chesed.util.Maths.preheatExpression
import cc.polarastrum.chesed.util.asLang
import cc.polarastrum.chesed.util.ifNotEmpty
import cc.polarastrum.chesed.util.inject.Reloadables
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
        get() = ChesedSettings.config.getBoolean("Settings.deenchant.price.$id.enable", false)

    /**
     * 具体花费公式
     */
    val cost: String
        get() = (ChesedSettings.config.getString("Settings.deenchant.price.$id.cost") ?: "").ifNotEmpty { it.preheatExpression() }

    /**
     * 是否在配置中配置了该经济系统
     */
    val isConfigured: Boolean
        get() = ChesedSettings.config.contains("Settings.deenchant.price.$id.enable") && ChesedSettings.config.contains("Settings.deenchant.price.$id.cost")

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
            cost.calculate("level" to data.level, "maxLevel" to data.enchantment.maxLevel, "order" to data.order)
        for (gem in data.separation.gems) {
            baseCost = gem.discount.calculate("value" to baseCost)
        }
        for ((permission, expr) in ChesedSettings.Privilege.discount) {
            if (data.separation.player.hasPermission(permission)) {
                if (!data.separation.usingDiscountPrivilege) data.separation.usingDiscountPrivilege = true
                baseCost = expr.calculate("value" to baseCost)
            }
        }
        baseCost = baseCost.toBigDecimal()
            .setScale(ChesedSettings.variableRoundingScale, ChesedSettings.variableRoundingMode)
            .toDouble()
        // 修正花费
        return max(0.0, baseCost)
    }

    companion object {

        private val economy = LinkedList<Economy>()

        val registeredEconomy: List<Economy>
            get() = economy.filter { it.enable }

        fun register(econ: Economy) {
            if (!econ.isConfigured) return
            economy += econ
        }

        fun onReload() {
            economy.clear()
            Reloadables.execute()
        }
    }
}