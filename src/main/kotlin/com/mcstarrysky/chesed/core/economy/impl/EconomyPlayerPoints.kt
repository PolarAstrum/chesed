package com.mcstarrysky.chesed.core.economy.impl

import com.mcstarrysky.chesed.core.economy.Economy
import com.mcstarrysky.chesed.util.inject.Reloadable
import org.black_ixx.playerpoints.PlayerPoints
import org.bukkit.entity.Player
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake
import taboolib.platform.util.bukkitPlugin

/**
 * Chesed
 * com.mcstarrysky.chesed.core.economy.impl.EconomyPlayerPoints
 *
 * @author mical
 * @since 2024/8/9 18:31
 */
object EconomyPlayerPoints : Economy {

    @Reloadable
    @Awake(LifeCycle.ENABLE)
    private fun init() {
        if (bukkitPlugin.server.pluginManager.getPlugin("PlayerPoints") != null) {
            Economy.register(this)
        }
    }

    override val id: String
        get() = "player-points"

    override fun withdrawBalance(player: Player, amount: Double) {
        PlayerPoints.getInstance().api.take(player.uniqueId, amount.toInt())
    }

    override fun getBalance(player: Player): Double {
        return PlayerPoints.getInstance().api.look(player.uniqueId).toDouble()
    }
}