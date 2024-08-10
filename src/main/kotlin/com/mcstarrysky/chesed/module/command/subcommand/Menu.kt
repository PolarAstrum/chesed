package com.mcstarrysky.chesed.module.command.subcommand

import com.mcstarrysky.chesed.module.ui.SeparatorMenu
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import taboolib.common.platform.command.subCommand
import taboolib.common.platform.command.suggestPlayers

/**
 * Chesed
 * com.mcstarrysky.chesed.module.command.subcommand.Menu
 *
 * @author mical
 * @since 2024/8/10 11:27
 */
val menuSubCommand = subCommand {
    execute<Player> { sender, _, _ -> SeparatorMenu.openMenu(sender) }
    dynamic("player", optional = true, permission = "chesed.command.menu.other") {
        suggestPlayers()
        execute<CommandSender> { _, _, argument ->
            val player = Bukkit.getPlayerExact(argument) ?: return@execute
            SeparatorMenu.openMenu(player)
        }
    }
}