package com.mcstarrysky.chesed.core.economy.impl

import com.mcstarrysky.chesed.core.economy.Economy
import com.mcstarrysky.chesed.util.inject.Reloadable
import org.bukkit.entity.Player
import su.nightexpress.coinsengine.api.CoinsEngineAPI
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake
import taboolib.platform.util.bukkitPlugin

/**
 * Chesed
 * com.mcstarrysky.chesed.core.economy.impl.EconomyCoinsEngine
 *
 * @author mical
 * @since 2024/12/10 22:03
 */
data class EconomyCoinsEngine(private val currencyId: String) : Economy {

    private val currency = CoinsEngineAPI.getCurrency(currencyId)

    override val id: String
        get() = "coins-engine-$currencyId"

    override fun withdrawBalance(player: Player, amount: Double) {
        CoinsEngineAPI.removeBalance(player, currency ?: return, amount)
    }

    override fun getBalance(player: Player): Double {
        return CoinsEngineAPI.getBalance(player, currency ?: return 0.0)
    }

    companion object {

        @Reloadable
        @Awake(LifeCycle.ENABLE)
        private fun init() {
            if (bukkitPlugin.server.pluginManager.getPlugin("nightcore") != null &&
                bukkitPlugin.server.pluginManager.getPlugin("CoinsEngine") != null
            ) {
                // 直接使用 currencyMap.keys 而不是 currencyIds 来兼容旧版本的 CoinsEngine
                for (currency in CoinsEngineAPI.getCurrencyManager().currencyMap.keys) {
                    Economy.register(EconomyCoinsEngine(currency))
                }
            }
        }
    }
}