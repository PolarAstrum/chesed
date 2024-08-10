package com.mcstarrysky.chesed

import org.bukkit.NamespacedKey
import org.bukkit.enchantments.Enchantment
import taboolib.module.configuration.Config
import taboolib.module.configuration.ConfigNode
import taboolib.module.configuration.Configuration
import taboolib.module.configuration.conversion

/**
 * Chesed
 * com.mcstarrysky.chesed.ChesedSettings
 *
 * @author mical
 * @since 2024/8/9 10:47
 */
object ChesedSettings {

    @Config(autoReload = true)
    lateinit var config: Configuration
        private set

    @ConfigNode("Settings.permission")
    var permission = "chesed.use"

    @ConfigNode("Settings.separators")
    val separators = listOf<String>()

    object Menu {

        @ConfigNode("Settings.menu.virtualize")
        var virtualize = false
    }

    object Gem {

        @ConfigNode("Settings.gem.modifiable")
        var modifiable = false

        @ConfigNode("Settings.gem.nbt")
        var nbt = "chesed_gem"
    }

    object Rule {

        @ConfigNode("Settings.rule.amount")
        var amount = 2

        @ConfigNode("Settings.rule.level.enable")
        var enableLevel = true

        @ConfigNode("Settings.rule.level.from-low")
        var levelFromLow = true

        @ConfigNode("Settings.rule.rarity.enable")
        var enableRarity = false
    }

    object DeEnchant {

        @ConfigNode("Settings.deenchant.mechanisms.success-rate")
        var successRate = "100-10*{order}"

        @ConfigNode("Settings.deenchant.mechanisms.level")
        var level = "{level}-1"

        @delegate:ConfigNode("Settings.deenchant.blacklist")
        val blacklist by conversion<List<String>, Map<Enchantment, Int>> {
            mapNotNull {
                if (':' !in it) {
                    val ench = Enchantment.getByKey(NamespacedKey.minecraft(it)) ?: return@mapNotNull null
                    ench to -1
                } else {
                    val (name, level) = it.split(':')
                    val ench = Enchantment.getByKey(NamespacedKey.minecraft(name)) ?: return@mapNotNull null
                    ench to (level.toIntOrNull() ?: -1)
                }
            }.toMap()
        }
    }

    object Privilege {

        @ConfigNode("Settings.deenchant.privilege.keep-level")
        var keepLevel = "chesed.keep-level"

        @delegate:ConfigNode("Settings.deenchant.privilege.success-rate")
        val successRate by conversion<List<String>, Map<String, String>> {
            map { it.split(':')[0] to it.split(':')[1] }.toMap()
        }

        @delegate:ConfigNode("Settings.deenchant.privilege.discount")
        val discount by conversion<List<String>, Map<String, String>> {
            map { it.split(':')[0] to it.split(':')[1] }.toMap()
        }

        @delegate:ConfigNode("Settings.deenchant.privilege.analyze-amount")
        val analyzeAmount by conversion<List<String>, Map<String, String>> {
            map { it.split(':')[0] to it.split(':')[1] }.toMap()
        }
    }
}