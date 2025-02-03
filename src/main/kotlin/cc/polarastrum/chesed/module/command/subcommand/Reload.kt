package cc.polarastrum.chesed.module.command.subcommand

import cc.polarastrum.chesed.ChesedSettings
import cc.polarastrum.chesed.core.economy.Economy
import cc.polarastrum.chesed.core.gem.Gem
import cc.polarastrum.chesed.module.ui.GemMenu
import cc.polarastrum.chesed.module.ui.SeparatorMenu
import cc.polarastrum.chesed.util.sendLang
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
    execute<CommandSender> { sender, _, _ ->
        val time = System.currentTimeMillis()
        Language.reload()
        ChesedSettings.config.reload()
        ResettableLazy.reset()
        Economy.onReload()
        Gem.registeredGems.forEach { (_, gem) -> gem.root.reload() }
        SeparatorMenu.config.forEach { (_, config) -> config.source.reload() }
        GemMenu.config.forEach { (_, config) -> config.source.reload() }
        sender.sendLang("plugin-reload", System.currentTimeMillis() - time)
    }
}