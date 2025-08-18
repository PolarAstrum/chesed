package cc.polarastrum.chesed

import cc.polarastrum.chesed.api.ChesedAPI
import cc.polarastrum.chesed.core.economy.Economy
import cc.polarastrum.chesed.util.Maths.preheatExpression
import org.bukkit.NamespacedKey
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake
import taboolib.common.platform.DelayTo
import taboolib.common.util.ResettableLazy
import taboolib.common.util.resettableLazy
import taboolib.module.chat.colored
import taboolib.module.chat.uncolored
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

    @DelayTo(LifeCycle.ENABLE)
    object DeEnchant {

        val blockPdcChecker by resettableLazy { PdcChecker(config.getStringList("Settings.deenchant.block-pdc")) }

        val itemNameChecker by resettableLazy { ItemNameChecker(config.getStringList("Settings.deenchant.block-item-name")) }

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

        class PdcChecker(private val blockPdc: List<String>) {

            // 缓存解析后的检查规则，避免重复字符串操作
            private val compiledRules = blockPdc.map { pdc ->
                when {
                    pdc.startsWith("(namespace)") -> {
                        val namespace = pdc.substring(pdc.indexOf(')') + 1)
                        NamespaceRule(namespace)
                    }

                    pdc.startsWith("(key)") -> {
                        val key = pdc.substring(pdc.indexOf(')') + 1)
                        KeyRule(key)
                    }

                    else -> {
                        FullRule(pdc)
                    }
                }
            }

            /**
             * 判断物品是否能够通过 PDC 检查
             * 如果含有违禁 PDC 信息则不允许卸魔, 同时返回 false
             */
            fun checkPdc(item: ItemStack): Boolean {
                val pdcContainer = item.itemMeta?.persistentDataContainer ?: return false
                val keys = pdcContainer.keys

                // 使用 any 短路求值，找到第一个匹配就返回
                return compiledRules.any { rule ->
                    keys.any { namespacedKey -> rule.matches(namespacedKey) }
                }
            }

            // 密封类定义不同的检查规则
            private sealed class PdcRule {
                abstract fun matches(namespacedKey: NamespacedKey): Boolean
            }

            private class NamespaceRule(private val namespace: String) : PdcRule() {
                override fun matches(namespacedKey: NamespacedKey): Boolean =
                    namespacedKey.namespace == namespace
            }

            private class KeyRule(private val key: String) : PdcRule() {
                override fun matches(namespacedKey: NamespacedKey): Boolean =
                    namespacedKey.key == key
            }

            private class FullRule(private val fullKey: String) : PdcRule() {
                override fun matches(namespacedKey: NamespacedKey): Boolean =
                    namespacedKey.toString() == fullKey
            }
        }

        class ItemNameChecker(private val checkNames: List<String>) {

            private val compiledRules = checkNames.map { name ->
                if (name.startsWith("(uncolored)")) {
                    UncoloredRule(name.substring(name.indexOf(')') + 1))
                }
                ColoredRule(name)
            }

            /**
             * 判断物品名称是否能够通过名称检查
             * 如果含有违禁名称信息则不允许卸魔, 同时返回 false
             */
            fun checkName(item: ItemStack): Boolean {
                // 使用 any 短路求值，找到第一个匹配就返回
                return compiledRules.any { rule ->
                    rule.matches(item.itemMeta?.displayName)
                }
            }

            // 密封类定义不同的检查规则
            private sealed class NameRule {
                abstract fun matches(displayName: String?): Boolean
            }

            private class UncoloredRule(private val name: String) : NameRule() {
                override fun matches(displayName: String?): Boolean =
                    displayName?.uncolored()?.contains(name) ?: false
            }

            private class ColoredRule(private val name: String) : NameRule() {
                override fun matches(displayName: String?): Boolean =
                    displayName?.contains(name.colored()) ?: false
            }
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