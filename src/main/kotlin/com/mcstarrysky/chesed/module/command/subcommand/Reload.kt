package com.mcstarrysky.chesed.module.command.subcommand

import com.mcstarrysky.chesed.ChesedSettings
import com.mcstarrysky.chesed.core.economy.Economy
import com.mcstarrysky.chesed.core.gem.Gem
import com.mcstarrysky.chesed.module.ui.GemMenu
import com.mcstarrysky.chesed.module.ui.SeparatorMenu
import com.mcstarrysky.chesed.util.sendLang
import org.bukkit.command.CommandSender
import taboolib.common.platform.command.subCommand
import taboolib.common.util.ResettableLazy
import taboolib.module.lang.Language

/**
 * Chesed
 * com.mcstarrysky.chesed.module.command.subcommand.Reload
 *
 * @author mical
 * @since 2024/8/10 11:32
 */
val reloadSubCommand = subCommand {
    execute<CommandSender>() { sender, _, _ ->
        val time = System.currentTimeMillis()
        Language.reload()
        ChesedSettings.config.reload()
        ResettableLazy.reset()
        Economy.onReload()
        Gem.config.reload()
        SeparatorMenu.source.reload()
        GemMenu.source.reload()
        sender.sendLang("plugin-reload", System.currentTimeMillis() - time)
    }
}