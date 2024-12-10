package com.mcstarrysky.chesed.core.economy.impl

import com.mcstarrysky.chesed.core.economy.Economy
import com.mcstarrysky.chesed.util.inject.Reloadable
import org.bukkit.entity.Player
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake
import taboolib.platform.compat.getBalance
import taboolib.platform.compat.isEconomySupported
import taboolib.platform.compat.withdrawBalance

/**
 * Chesed
 * com.mcstarrysky.chesed.core.economy.impl.EconomyVault
 *
 * @author mical
 * @since 2024/8/9 14:50
 */
object EconomyVault : Economy {

    @Reloadable
    @Awake(LifeCycle.ENABLE)
    private fun init() {
        if (isEconomySupported) {
            Economy.register(this)
        }
    }

    override val id: String
        get() = "vault"

    override fun withdrawBalance(player: Player, amount: Double) {
        player.withdrawBalance(amount)
    }

    override fun getBalance(player: Player): Double {
        return player.getBalance()
    }
}