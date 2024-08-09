package com.mcstarrysky.chesed.core.economy.impl

import com.mcstarrysky.chesed.core.economy.Economy
import org.bukkit.entity.Player
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake

/**
 * Chesed
 * com.mcstarrysky.chesed.core.economy.impl.EconomyExperience
 *
 * @author mical
 * @since 2024/8/9 14:51
 */
object EconomyExperience : Economy {

    @Awake(LifeCycle.ENABLE)
    private fun init() {
        Economy.registeredEconomy += this
    }

    override val id: String
        get() = "exp-level"

    override fun withdrawBalance(player: Player, amount: Double) {
        player.level = (player.level - amount).toInt()
    }

    override fun getBalance(player: Player): Double {
        return player.level.toDouble()
    }
}