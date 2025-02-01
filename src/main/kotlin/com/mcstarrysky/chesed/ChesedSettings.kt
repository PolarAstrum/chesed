package com.mcstarrysky.chesed

import com.mcstarrysky.chesed.api.ChesedAPI
import com.mcstarrysky.chesed.core.economy.Economy
import com.mcstarrysky.chesed.util.Maths.preheatExpression
import org.bukkit.NamespacedKey
import org.bukkit.enchantments.Enchantment
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake
import taboolib.common.util.ResettableLazy
import taboolib.common.util.resettableLazy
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

    @ConfigNode("Settings.default-language")
    var defaultLanguage = "zh_CN"

    @ConfigNode("Settings.permission")
    var permission = "chesed.use"

    @ConfigNode("Settings.separators")
    val separators = listOf<String>()

    @Awake(LifeCycle.ENABLE)
    private fun init() {
        config.onReload {
            ResettableLazy.reset()
            Economy.onReload()
        }
    }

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

        @delegate:ConfigNode("Settings.deenchant.mechanisms.success-rate")
        val successRate by conversion<String?, String> {
            (this ?: "100-10*{order}").preheatExpression()
        }

        @delegate:ConfigNode("Settings.deenchant.mechanisms.level")
        val level by conversion<String?, String> {
            (this ?: "{level}-1").preheatExpression()
        }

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

    object Events {

        // 不知道为什么用不了 conversion
        val actionSuccess by resettableLazy {
            (config.getString("Settings.deenchant.events.on-success")
                ?: "sound BLOCK_ENCHANTMENT_TABLE_USE by 1 1").also { ChesedAPI.preheatKether(it) }
        }

        val actionFailure by resettableLazy {
            (config.getString("Settings.deenchant.events.on-failure")
                ?: "sound BLOCK_ENCHANTMENT_TABLE_USE by 1 0").also { ChesedAPI.preheatKether(it) }
        }

//        @delegate:ConfigNode("Settings.deenchant.events.on-success")
//        val actionSuccess by conversion<String?, String> {
//            (this ?: "sound BLOCK_ENCHANTMENT_TABLE_USE by 1 1").also { ChesedAPI.preheatKether(it) }
//        }
//
//        @delegate:ConfigNode("Settings.deenchant.events.on-failure")
//        val actionFailure by conversion<Any?, String> {
//            (this ?: "sound BLOCK_ENCHANTMENT_TABLE_USE by 1 0").also { ChesedAPI.preheatKether(it) }
//        }
    }

    object Privilege {

        @ConfigNode("Settings.deenchant.privilege.keep-level")
        var keepLevel = "chesed.keep-level"

        @delegate:ConfigNode("Settings.deenchant.privilege.success-rate")
        val successRate by conversion<List<String>, Map<String, String>> {
            associate { it.split(':')[0] to it.split(':')[1].preheatExpression() }
        }

        @delegate:ConfigNode("Settings.deenchant.privilege.discount")
        val discount by conversion<List<String>, Map<String, String>> {
            associate { it.split(':')[0] to it.split(':')[1].preheatExpression() }
        }

        @delegate:ConfigNode("Settings.deenchant.privilege.analyze-amount")
        val analyzeAmount by conversion<List<String>, Map<String, String>> {
            associate { it.split(':')[0] to it.split(':')[1].preheatExpression() }
        }
    }
}