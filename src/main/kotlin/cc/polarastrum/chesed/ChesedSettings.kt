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
import taboolib.module.nms.getItemTag
import java.math.RoundingMode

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

    /**
     * 参数数值保留小数点后几位数字
     * 变量数值的精度设置
     * 默认值：2
     */
    @ConfigNode("Settings.variable-rounding-scale")
    var variableRoundingScale = 2

    /**
     * 参数数值的舍位模式
     * 变量数值的舍入方式设置
     * 默认值：RoundingMode.HALF_UP
     */
    val variableRoundingMode: RoundingMode by resettableLazy {
        RoundingMode.valueOf(config.getString("Settings.variable-rounding-mode", "HALF_UP")!!)
    }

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

        val blockNbtChecker by resettableLazy { NbtChecker(config.getStringList("Settings.deenchant.block-nbt")) }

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
                        return@map NamespaceRule(namespace)
                    }

                    pdc.startsWith("(key)") -> {
                        val key = pdc.substring(pdc.indexOf(')') + 1)
                        return@map KeyRule(key)
                    }

                    else -> {
                        return@map FullRule(pdc)
                    }
                }
            }

            /**
             * 判断物品是否能够通过 PDC 检查
             * 如果含有违禁 PDC 信息则不允许卸魔, 同时返回 true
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

        class NbtChecker(private val blockNbt: List<String>) {

            /**
             * 判断物品是否能够通过 NBT 检查
             * 如果含有违禁 NBT 信息则不允许卸魔, 同时返回 true
             */
            fun checkNbt(item: ItemStack): Boolean {
                val itemTag = item.getItemTag()
                return blockNbt.any { node -> itemTag.getDeep(node) != null }
            }
        }

        class ItemNameChecker(private val checkNames: List<String>) {

            private val compiledRules = checkNames.map { name ->
                if (name.startsWith("(uncolored)")) {
                    return@map UncoloredRule(name.substring(name.indexOf(')') + 1))
                }
                return@map ColoredRule(name)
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

        @ConfigNode("Settings.deenchant.whitelist")
        var whitelist = true

        @ConfigNode("Settings.deenchant.whitelist-items")
        var whitelistItems = listOf(
            "MACE", "BRUSH",
            "PLAYER_HEAD", "CARVED_PUMPKIN",
            "CREEPER_HEAD", "ZOMBIE_HEAD",
            "SKELETON_SKULL", "WITHER_SKELETON_SKULL",
            "CARROT_ON_A_STICK", "FLINT_AND_STEEL",
            "FISHING_ROD", "SHIELD",
            "SHEARS", "ELYTRA",
            "DIAMOND_BOOTS", "GOLDEN_BOOTS",
            "IRON_BOOTS", "LEATHER_BOOTS",
            "NETHERITE_BOOTS", "CHAINMAIL_BOOTS",
            "DIAMOND_LEGGINGS", "GOLDEN_LEGGINGS",
            "IRON_LEGGINGS", "LEATHER_LEGGINGS",
            "NETHERITE_LEGGINGS", "CHAINMAIL_LEGGINGS",
            "DIAMOND_CHESTPLATE", "GOLDEN_CHESTPLATE",
            "IRON_CHESTPLATE", "LEATHER_CHESTPLATE",
            "NETHERITE_CHESTPLATE", "CHAINMAIL_CHESTPLATE",
            "DIAMOND_HELMET", "GOLDEN_HELMET",
            "IRON_HELMET", "LEATHER_HELMET",
            "NETHERITE_HELMET", "CHAINMAIL_HELMET",
            "TURTLE_HELMET", "TRIDENT",
            "CROSSBOW", "BOW",
            "DIAMOND_HOE", "GOLDEN_HOE",
            "IRON_HOE", "STONE_HOE",
            "WOODEN_HOE", "NETHERITE_HOE",
            "DIAMOND_SHOVEL", "GOLDEN_SHOVEL",
            "IRON_SHOVEL", "STONE_SHOVEL",
            "WOODEN_SHOVEL", "NETHERITE_SHOVEL",
            "DIAMOND_PICKAXE", "GOLDEN_PICKAXE",
            "IRON_PICKAXE", "STONE_PICKAXE",
            "WOODEN_PICKAXE", "NETHERITE_PICKAXE",
            "DIAMOND_AXE", "GOLDEN_AXE",
            "IRON_AXE", "STONE_AXE",
            "WOODEN_AXE", "NETHERITE_AXE",
            "DIAMOND_SWORD", "GOLDEN_SWORD",
            "IRON_SWORD", "STONE_SWORD",
            "WOODEN_SWORD", "NETHERITE_SWORD",
            "COPPER_SWORD", "WOODEN_SPEAR",
            "STONE_SPEAR", "COPPER_SPEAR",
            "IRON_SPEAR", "GOLDEN_SPEAR",
            "DIAMOND_SPEAR", "NETHERITE_SPEAR",
            "COPPER_PICKAXE", "COPPER_SHOVEL",
            "COPPER_HOE", "COPPER_HELMET",
            "COPPER_CHESTPLATE", "COPPER_LEGGINGS",
            "COPPER_BOOTS"
        )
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