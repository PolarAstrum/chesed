package com.mcstarrysky.chesed.module.command

import com.mcstarrysky.chesed.library.parrotx.function.variable
import com.mcstarrysky.chesed.module.command.subcommand.gemSubCommand
import com.mcstarrysky.chesed.module.command.subcommand.menuSubCommand
import com.mcstarrysky.chesed.module.command.subcommand.migrateSubCommand
import com.mcstarrysky.chesed.module.command.subcommand.reloadSubCommand
import com.mcstarrysky.chesed.util.asLang
import com.mcstarrysky.chesed.util.asLangList
import com.mcstarrysky.chesed.util.asLangOrNull
import com.mcstarrysky.chesed.util.sendLang
import org.bukkit.command.CommandSender
import taboolib.common.platform.command.CommandBody
import taboolib.common.platform.command.CommandHeader
import taboolib.common.platform.command.component.CommandBase
import taboolib.common.platform.command.component.CommandComponent
import taboolib.common.platform.command.component.CommandComponentLiteral
import taboolib.common.platform.command.mainCommand
import taboolib.common.platform.function.adaptCommandSender
import taboolib.common.platform.function.pluginVersion
import taboolib.common.util.Strings
import taboolib.module.chat.component
import taboolib.module.nms.MinecraftVersion

/**
 * Chesed
 * com.mcstarrysky.chesed.module.command.ChesedCommand
 *
 * @author mical
 * @since 2024/8/10 11:03
 */
@CommandHeader(name = "chesed", permission = "chesed.command", aliases = ["es", "enchantseparator"])
object ChesedCommand {

    @CommandBody(permission = "chesed.command")
    val main = mainCommand {
        createTabooLegacyHelper()
    }

    @CommandBody(permission = "chesed.command.gem")
    val gem = gemSubCommand

    @CommandBody(permission = "chesed.command.menu")
    val menu = menuSubCommand

    @CommandBody(permission = "chesed.command.migrate")
    val migrate = migrateSubCommand

    @CommandBody(permission = "chesed.command.reload")
    val reload = reloadSubCommand
}

fun CommandComponent.createTabooLegacyHelper() {
    execute<CommandSender> { sender, _, _ ->
        val text = mutableListOf<String>()

        for (command in children.filterIsInstance<CommandComponentLiteral>()) {
            if (!sender.isOp) {
                if (!sender.hasPermission(command.permission)) continue
                else if (command.hidden) continue
            }
            val name = command.aliases[0]
            var usage = sender.asLangOrNull("command-subCommands-$name-usage") ?: ""
            if (usage.isNotEmpty()) usage += " "
            val description = sender.asLangOrNull("command-subCommands-$name-description") ?: sender.asLang("command-no-desc")
            text += sender.asLangList("command-sub", name to "name", description to "description", usage to "usage")
        }

        sender.asLangList(
            "command-helper",
            pluginVersion to "pluginVersion",
            MinecraftVersion.minecraftVersion to "minecraftVersion"
        ).variable("subCommands", text).forEach { it.component().buildColored().sendTo(adaptCommandSender(sender)) }
    }

    if (this is CommandBase) {
        incorrectCommand { s, ctx, _, state ->
            val sender = s.cast<CommandSender>()
            val input = ctx.args().first()
            val name = children.filterIsInstance<CommandComponentLiteral>()
                .firstOrNull { it.aliases.contains(input) }?.aliases?.get(0) ?: input
            var usage = sender.asLangOrNull("command-subCommands-$name-usage") ?: ""
            if (usage.isNotEmpty()) usage += " "
            val description = sender.asLangOrNull("command-subCommands-$name-description") ?: sender.asLang("command-no-desc")

            when (state) {
                // 缺参数
                1 -> {
                    sender.sendLang("command-argument-missing", name to "name", usage to "usage", description to "description")
                }

                // 参数错误
                2 -> {
                    if (ctx.args().size > 1) {
                        sender.sendLang("command-argument-wrong", name to "name", usage to "usage", description to "description")
                    } else {
                        val similar = children.filterIsInstance<CommandComponentLiteral>()
                            .filterNot { it.hidden }
                            .filter { sender.hasPermission(it.permission) }
                            .maxByOrNull { Strings.similarDegree(name, it.aliases[0]) }!!
                            .aliases[0]
                        sender.sendLang("command-argument-unknown", name to "name", similar to "similar")
                    }
                }
            }
        }

        incorrectSender { sender, ctx ->
            (sender.cast<CommandSender>()).sendLang("command-incorrect-sender", ctx.args().first() to "name")
        }
    }
}