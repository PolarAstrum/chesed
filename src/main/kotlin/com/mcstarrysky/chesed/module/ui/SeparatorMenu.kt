package com.mcstarrysky.chesed.module.ui

import com.mcstarrysky.chesed.ChesedSettings
import com.mcstarrysky.chesed.core.data.AnalyzedResult
import com.mcstarrysky.chesed.core.data.Separation
import com.mcstarrysky.chesed.core.gem.Gem
import com.mcstarrysky.chesed.library.parrotx.MenuComponent
import com.mcstarrysky.chesed.library.parrotx.config.MenuConfiguration
import com.mcstarrysky.chesed.library.parrotx.feature.util.MenuFunctionBuilder
import com.mcstarrysky.chesed.library.parrotx.function.singleton
import com.mcstarrysky.chesed.library.parrotx.function.variable
import com.mcstarrysky.chesed.library.parrotx.function.variables
import com.mcstarrysky.chesed.util.get
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake
import taboolib.common.util.replaceWithOrder
import taboolib.module.chat.colored
import taboolib.module.chat.component
import taboolib.module.configuration.Config
import taboolib.module.configuration.Configuration
import taboolib.module.ui.openMenu
import taboolib.module.ui.type.PageableChest
import taboolib.platform.util.giveItem
import taboolib.platform.util.modifyLore

/**
 * Chesed
 * com.mcstarrysky.chesed.module.ui.SeparatorMenu
 *
 * @author mical
 * @since 2024/8/9 20:50
 */
@MenuComponent("separator")
object SeparatorMenu {

    @Config("ui/separator.yml", autoReload = true)
    lateinit var source: Configuration
        private set
    private lateinit var config: MenuConfiguration

    @Awake(LifeCycle.ENABLE)
    fun init() {
        config = MenuConfiguration(source)
        source.onReload {
            config = MenuConfiguration(source)
        }
    }

    fun openMenu(player: Player, separation: Separation? = null, gems: List<Gem> = emptyList()) {
        val analyzed = separation?.analyze()
        player.openMenu<PageableChest<AnalyzedResult>>((config.title().component().buildColored().toLegacyText())) {
            if (ChesedSettings.Menu.virtualize) {
                virtualize()
            }

            val (shape, templates) = config
            rows(shape.rows)
            val slots = shape["separator:enchantment"].toList()
            slots(slots)

            elements { analyzed ?: emptyList() }

            onBuild(async = true) { _, inventory ->
                shape.all("separator:enchantment", "separator:gem") { slot, index, item, _ ->
                    inventory.setItem(slot, item(slot, index) {
                        this += "separation" to separation
                    })
                }
            }

            val template = templates.require("separator:enchantment")

            onGenerate(async = true) { _, ench, index, slot ->
                template(slot, index) {
                    this += "enchant" to ench
                }
            }

            onClick { event, ench ->
                template.handle(this, event) {
                    this += "enchant" to ench
                }
            }

            shape["separator:gem"].forEachIndexed { index, slot ->
                val gem = gems.getOrNull(index)
                set(slot, templates("separator:gem", slot, 0) {
                    this += "gem" to gem
                    this += "separation" to separation
                    this += "gems" to gems
                })
                onClick(slot) {
                    templates[it.rawSlot]?.handle(this, it) {
                        this += "gem" to gem
                        this += "separation" to separation
                        this += "gems" to gems
                    }
                }
            }

            onClick { event ->
                event.isCancelled = true
                if (event.rawSlot in shape && event.rawSlot !in slots) {
                    templates[event.rawSlot]?.handle(this, event) {
                        this += "separation" to separation
                    }
                } else if (event.rawSlot in 54..89) {
                    val item = (event.currentItem ?: return@onClick).clone()
                    val gemId = item.itemMeta?.get("chesed_gem", PersistentDataType.STRING)
                    val gem = gemId.let { Gem.registeredGems.firstOrNull { it.id == gemId } }
                    if (gem != null) {
                        event.currentItem?.type = Material.AIR
                        val newGems = gems.toMutableList().also { it += gem }
                        val newSeparation =
                            if (separation == null) null else Separation(separation.originItem, newGems, player)
                        openMenu(player, newSeparation, newGems)
                    } else {
                        if (item.type == Material.ENCHANTED_BOOK) return@onClick
                        event.currentItem?.type = Material.AIR
                        val newSeparation = Separation(item, gems, player)
                        openMenu(player, newSeparation, gems)
                    }
                }
            }
        }
    }

    @MenuComponent
    private val enchantment = MenuFunctionBuilder {
        onBuild { (_, extra, _, _, icon, args) ->
            (args["enchant"] as AnalyzedResult).generateIcon(icon, extra)
        }
        onClick { (_, _, _, event, args) ->
            val result = args["enchant"] as AnalyzedResult
            if (result.doSeparate()) {
                openMenu(event.clicker)
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    @MenuComponent
    private val gem = MenuFunctionBuilder {
        onBuild { (_, extra, _, _, _, args) ->
            val gem = args["gem"] as? Gem ?: return@onBuild ItemStack(Material.AIR)
            return@onBuild gem.generateIcon(extra)
        }
        onClick { (_, _, _, event, args) ->
            val gem = args["gem"] as? Gem ?: return@onClick
            val gems = (args["gems"] as? List<Gem> ?: return@onClick).toMutableList()
            var separation = args["separation"] as? Separation

            val player = event.clicker
            player.giveItem(gem.item.clone())
            gems -= gem
            if (separation != null) separation = Separation(separation.originItem, gems, player)
            openMenu(player, separation, gems)
        }
    }

    @Suppress("UNCHECKED_CAST")
    @MenuComponent
    private val info = MenuFunctionBuilder {
        onBuild { (_, extra, _, _, icon, args) ->
            val separation = args["separation"] as? Separation ?: return@onBuild icon
            icon.modifyLore {
                clear()
                this += (extra["lore"] as List<String>).toMutableList().also {
                    if (separation.gems.isEmpty()) {
                        it.remove("{gems-header}")
                    }
                    if (!(separation.usingAnalyzeAmount || separation.usingDiscountPrivilege || separation.usingKeepLevelPrivilege || separation.usingSuccessRatePrivilege)) {
                        it.remove("{privilege-header}")
                    }
                }.variables {
                    when (it) {
                        "header" -> (extra["header"] as List<String>).singleton(
                            "amount", separation.analyzedAmount.toString()
                        )

                        "gems-header" -> (extra["gems-header"] as List<String>).variable(
                            "gem",
                            separation.gems.map { gem ->
                                val type = extra["effect-" + when {
                                    gem.extra != 0 -> "extra"
                                    gem.full -> "full"
                                    gem.discount != "{value}" -> "discount"
                                    gem.successRate != "{value}" -> "success-rate"
                                    else -> "unknown"
                                }].toString()
                                extra["gems"].toString().replaceWithOrder(gem.id to "id", type to "effect")
                            })

                        "privilege-header" -> (extra["privilege-header"] as List<String>).variable(
                            "privilege",
                            mutableListOf<String>().also { privileges ->
                                if (separation.usingAnalyzeAmount) {
                                    privileges += extra["privilege-extra"].toString()
                                }
                                if (separation.usingKeepLevelPrivilege) {
                                    privileges += extra["privilege-keep-level"].toString()
                                }
                                if (separation.usingDiscountPrivilege) {
                                    privileges += extra["privilege-discount"].toString()
                                }
                                if (separation.usingSuccessRatePrivilege) {
                                    privileges += extra["privilege-success-rate"].toString()
                                }
                            })

                        else -> listOf(it)
                    }
                }.colored()
            }
        }
    }
}