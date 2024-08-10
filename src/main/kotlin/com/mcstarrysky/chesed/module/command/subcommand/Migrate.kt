package com.mcstarrysky.chesed.module.command.subcommand

import com.mcstarrysky.chesed.ChesedSettings
import com.mcstarrysky.chesed.util.sendLang
import hamsteryds.nereusopus.utils.EnchantmentUtils
import org.bukkit.command.CommandSender
import taboolib.common.io.newFile
import taboolib.common.platform.command.subCommand
import taboolib.common.platform.function.getDataFolder
import taboolib.module.configuration.Configuration

/**
 * Chesed
 * com.mcstarrysky.chesed.module.command.subcommand.Migrate
 *
 * @author mical
 * @since 2024/8/11 00:26
 */
val migrateSubCommand = subCommand {
    execute<CommandSender> { sender, _, _ ->
        val time = System.currentTimeMillis()

        val configFile = newFile(getDataFolder(), "../EnchantSeparator/config.yml", create = false)
        if (configFile.exists()) {
            val config = Configuration.loadFromFile(configFile)
            if (config.getBoolean("enable", false)) {
                ChesedSettings.config["Settings.permission"] = ""
            } else {
                ChesedSettings.config["Settings.permission"] = "enchantseparator.deenchant"
            }
            ChesedSettings.config["Settings.gem.nbt"] = "deenchant_assist"
            ChesedSettings.config["Settings.rule.amount"] = config.getInt("analyze.amount", 2)
            ChesedSettings.config["Settings.rule.level.enable"] = config.getBoolean("analyze.rule.level.enable", true)
            ChesedSettings.config["Settings.rule.level.from-low"] = config.getBoolean("analyze.rule.level.from-low", true)
            ChesedSettings.config["Settings.rule.rarity.enable"] = config.getBoolean("analyze.rule.rarity.enable", false)
            ChesedSettings.config["Settings.separators"] = config.getStringList("separators").map {
                val (world, pos) = it.split(":")
                val (x, y, z) = pos.split(";")
                "$world~$x,$y,$z"
            }
            ChesedSettings.config["Settings.deenchant.mechanisms.success-rate"] = config.getString("deenchant.mechanisms.successful-rate", "100-10*(order)")!!
                .replace("order", "{order}")
            ChesedSettings.config["Settings.deenchant.mechanisms.level"] = config.getString("deenchant.mechanisms.level", "level-1")!!
                .replace("level", "{level}")
            try {
                ChesedSettings.config["Settings.deenchant.blacklist"] = config.getStringList("deenchant.blacklist").mapNotNull {
                    if (':' in it) {
                        val (name, level) = it.split(":")
                        val enchant = EnchantmentUtils.fromDisplayName(name) ?: return@mapNotNull null
                        enchant.key.key to level
                    } else {
                        val enchant = EnchantmentUtils.fromDisplayName(it) ?: return@mapNotNull null
                        enchant.key.key
                    }
                }
            } catch (_: Throwable) {
                sender.sendLang("plugin-migrate-exception")
            }
            ChesedSettings.config["Settings.deenchant.price.exp-level.enable"] = config.getBoolean("deenchant.price.exp-level.enable", false)
            ChesedSettings.config["Settings.deenchant.price.exp-level.cost"] = config.getString("deenchant.price.exp-level.cost", "30*(level/maxlevel)*order")!!
                .replace("level", "{level}").replace("maxlevel", "{maxLevel}").replace("order", "{order}")
            ChesedSettings.config["Settings.deenchant.price.vault.enable"] = config.getBoolean("deenchant.price.vault.enable", true)
            ChesedSettings.config["Settings.deenchant.price.vault.cost"] = config.getString("deenchant.price.vault.cost", "3000*(level/maxlevel)*order")!!
                .replace("level", "{level}").replace("maxlevel", "{maxLevel}").replace("order", "{order}")
            ChesedSettings.config["Settings.deenchant.price.playerpoints.enable"] = config.getBoolean("deenchant.price.playerpoints.enable", false)
            ChesedSettings.config["Settings.deenchant.price.playerpoints.cost"] = config.getString("deenchant.price.playerpoints.cost", "3000*(level/maxlevel)*order")!!
                .replace("level", "{level}").replace("maxlevel", "{maxLevel}").replace("order", "{order}")

            ChesedSettings.config["Settings.deenchant.privilege.keep-level"] = config.getString("deenchant.privilege.level", "enchantseparator.level.full")!!
            ChesedSettings.config["Settings.deenchant.privilege.success-rate"] = config.getStringList("deenchant.privilege.successful-rate").map {
                val (perm, expr) = it.split(':')
                "$perm:{value}$expr"
            }
            ChesedSettings.config["Settings.deenchant.privilege.discount"] = config.getStringList("deenchant.privilege.discount").map {
                val (perm, expr) = it.split(':')
                "$perm:{value}$expr"
            }
            ChesedSettings.config["Settings.deenchant.privilege.analyze-amount"] = config.getStringList("deenchant.privilege.analyze-amount").map {
                val (perm, expr) = it.split(':')
                "$perm:{value}$expr"
            }

            ChesedSettings.config.saveToFile()
        } else {
            sender.sendLang("plugin-migrate-missing", "config.yml")
        }

        val savedItemsFile = newFile(getDataFolder(), "../EnchantSeparator/saved_items.yml", create = false)
        if (savedItemsFile.exists()) {
            val savedItems = Configuration.loadFromFile(savedItemsFile)
            val newConfig = Configuration.empty()
            savedItems.getKeys(false).forEach { key ->
                savedItems["$key.type"]?.let { newConfig["$key.item.material"] = it }
                savedItems["$key.name"]?.let { newConfig["$key.item.name"] = it }
                savedItems["$key.lore"]?.let { newConfig["$key.item.lore"] = it }
                savedItems["$key.custommodeldata"]?.let { newConfig["$key.item.custom-model-data"] = it }
                savedItems["$key.effect.extra"]?.let { newConfig["$key.extra"] = it }
                savedItems["$key.effect.full"]?.let { newConfig["$key.full"] = it }
                savedItems["$key.effect.discount"]?.let { newConfig["$key.discount"] = it.toString().replace("value", "{value}") }
            }
            newConfig.saveToFile(newFile(getDataFolder(), "gems.yml"))
        } else {
            sender.sendLang("plugin-migrate-missing", "saved_items.yml")
        }

        sender.sendLang("plugin-migrate", System.currentTimeMillis() - time)
    }
}