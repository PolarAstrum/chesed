package com.mcstarrysky.chesed.module.command.subcommand

import com.mcstarrysky.chesed.module.migrate.migrateFromChesed12
import com.mcstarrysky.chesed.module.migrate.migrateFromEnchantSeparator
import org.bukkit.command.CommandSender
import taboolib.common.platform.command.subCommand
import taboolib.common.platform.command.suggest

/**
 * Chesed
 * com.mcstarrysky.chesed.module.command.subcommand.Migrate
 *
 * @author mical
 * @since 2024/8/11 00:26
 */
val migrateSubCommand = subCommand {
    dynamic("plugin") {
        suggest { listOf("EnchantSeparator", "12") }
        execute<CommandSender> { sender, _, ctx ->
            when (ctx.lowercase()) {
                "EnchantSeparator" -> migrateFromEnchantSeparator(sender)
                "12" -> migrateFromChesed12(sender)
            }
        }
    }
}