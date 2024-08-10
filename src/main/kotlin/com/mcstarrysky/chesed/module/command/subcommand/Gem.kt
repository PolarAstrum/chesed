package com.mcstarrysky.chesed.module.command.subcommand

import com.mcstarrysky.chesed.module.ui.GemMenu
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import taboolib.common.platform.command.subCommand
import taboolib.common.platform.command.suggestPlayers

/**
 * Chesed
 * com.mcstarrysky.chesed.module.command.subcommand.Gem
 *
 * @author mical
 * @since 2024/8/10 11:31
 */
val gemSubCommand = subCommand {
    execute<Player> { sender, _, _ -> GemMenu.openMenu(sender) }
    dynamic("player", optional = true, permission = "chesed.command.gem.other") {
        suggestPlayers()
        execute<CommandSender> { _, _, argument ->
            val player = Bukkit.getPlayerExact(argument) ?: return@execute
            GemMenu.openMenu(player)
        }
    }
}