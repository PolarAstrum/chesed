package com.mcstarrysky.chesed.module.command.subcommand

import com.mcstarrysky.chesed.core.gem.Gem
import com.mcstarrysky.chesed.util.sendLang
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import taboolib.common.platform.command.*
import taboolib.platform.util.giveItem

/**
 * Chesed
 * com.mcstarrysky.chesed.module.command.subcommand.Give
 *
 * @author mical
 * @date 2024/8/25 18:12
 */
val giveSubCommand = subCommand {
    dynamic("id") {
        suggest { Gem.registeredGems.map { it.id } }
        dynamic("amount", optional = true) {
            suggest { listOf("1", "2", "3", "4", "5", "6", "7", "8", "9") }
            dynamic("player", optional = true) {
                suggestPlayers()
                execute<CommandSender> { sender, ctx, _ ->
                    val id = ctx["id"]
                    val player = ctx.player("player").cast<Player>()
                    val amount = ctx.int("amount")
                    val gem = Gem.registeredGems.first { it.id == id }
                    player.giveItem(gem.item.clone(), amount)
                    sender.sendLang("command-give-other", player.name, amount, id)
                    player.sendLang("command-give-receive", amount, id)
                }
            }
            execute<Player> { player, ctx, _ ->
                val id = ctx["id"]
                val amount = ctx.int("amount")
                val gem = Gem.registeredGems.first { it.id == id }
                player.giveItem(gem.item.clone(), amount)
                player.sendLang("command-give-self", amount, id)
            }
        }
        execute<Player> { player, ctx, _ ->
            val id = ctx["id"]
            val gem = Gem.registeredGems.first { it.id == id }
            player.giveItem(gem.item.clone())
            player.sendLang("command-give-self", 1, id)
        }
    }
}