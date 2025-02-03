package cc.polarastrum.chesed.module.ui

import cc.polarastrum.chesed.ChesedSettings
import cc.polarastrum.chesed.api.ChesedAPI
import cc.polarastrum.chesed.api.event.ItemPlaceEvent
import cc.polarastrum.chesed.core.data.AnalyzedResult
import cc.polarastrum.chesed.core.data.Separation
import cc.polarastrum.chesed.core.gem.Gem
import cc.polarastrum.chesed.library.parrotx.MenuComponent
import cc.polarastrum.chesed.library.parrotx.config.MenuConfiguration
import cc.polarastrum.chesed.library.parrotx.feature.util.MenuFunctionBuilder
import cc.polarastrum.chesed.library.parrotx.function.singleton
import cc.polarastrum.chesed.library.parrotx.function.variable
import cc.polarastrum.chesed.library.parrotx.function.variables
import cc.polarastrum.chesed.util.*
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import taboolib.common.LifeCycle
import taboolib.common.io.newFolder
import taboolib.common.platform.Awake
import taboolib.common.platform.function.adaptPlayer
import taboolib.common.platform.function.getDataFolder
import taboolib.common.platform.function.submitAsync
import taboolib.common.util.replaceWithOrder
import taboolib.common.util.t
import taboolib.module.chat.colored
import taboolib.module.configuration.Configuration
import taboolib.module.lang.getLocale
import taboolib.module.ui.openMenu
import taboolib.module.ui.type.PageableChest
import taboolib.module.ui.type.impl.ChestImpl
import taboolib.module.ui.type.impl.PageableChestImpl
import taboolib.module.ui.virtual.VirtualInventory
import taboolib.module.ui.virtual.inject
import taboolib.module.ui.virtual.openVirtualInventory
import taboolib.platform.util.giveItem
import taboolib.platform.util.modifyLore
import java.util.concurrent.ConcurrentHashMap

/**
 * Chesed
 * com.mcstarrysky.chesed.module.ui.SeparatorMenu
 *
 * @author mical
 * @since 2024/8/9 20:50
 */
@MenuComponent("separator")
object SeparatorMenu {

    val config = ConcurrentHashMap<String, MenuConfiguration>()

    @Awake(LifeCycle.ENABLE)
    fun init() {
        newFolder(getDataFolder(), "ui/separator").listFiles { file -> file.extension == "yml" }?.forEach { file ->
            val source = Configuration.loadFromFile(file)
            source.onReload {
                config += file.nameWithoutExtension.lowercase() to MenuConfiguration(source)
            }
            config += file.nameWithoutExtension.lowercase() to MenuConfiguration(source)
        }
    }

    fun openMenu(player: Player, separation: Separation? = null, gems: List<Gem> = emptyList(), lastMenu: ChestImpl? = null) {
        // 防止刷新页面时触发 onClose 回调导致刷物品, 这是个曲线救国的办法
        lastMenu?.isUpdateTitle = true
        lastMenu?.isSkipCloseCallbackOnUpdateTitle = true

        val config = config[adaptPlayer(player).getLocale().lowercase()]
            ?: config[ChesedSettings.defaultLanguage.lowercase()]
            ?: config.values.firstOrNull()
            ?: error("""
                未检测到语言文件。
                No language detected.
            """.t())

        val analyzed = separation?.analyze()
        player.openMenu<PageableChest<AnalyzedResult>>((config.title().buildToLegacyText())) {
            this as PageableChestImpl<AnalyzedResult>

            if (ChesedSettings.Menu.virtualize) {
                virtualize()
            }

            val (shape, templates) = config
            rows(shape.rows)
            val slots = shape["separator:enchantment"].toList()
            slots(slots)

            val playerInvRange = (shape.rows * 9)..(shape.rows * 9 + 35)

            elements { analyzed ?: emptyList() }

            onBuild(async = true) { _, inventory ->
                shape.all("separator:enchantment", "separator:gem", "Previous", "Next", "NoPrevious", "NoNext") { slot, index, item, _ ->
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

            val maximumGems = shape["separator:gem"].size

            shape["separator:gem"].forEachIndexed { index, slot ->
                val gem = gems.getOrNull(index)
                set(slot, templates("separator:gem", slot, 0) {
                    this += "gem" to gem
                    this += "separation" to separation
                    this += "gems" to gems
                    this += "player" to player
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
                } else if (event.rawSlot in playerInvRange) {
                    val item = (event.currentItem ?: return@onClick).clone().also { it.amount = 1 }
                    val gem = Gem.getGem(item)
                    if (gem != null) {
                        if (gems.size == maximumGems) return@onClick
                        event.setPlayerBagItem(event.currentItem!!.also { it.amount -= 1 })
                        val newGems = gems.toMutableList().also { it += gem }
                        val newSeparation =
                            if (separation == null) null else Separation(separation.originItem, newGems, player)
                        openMenu(player, newSeparation, newGems, this as ChestImpl)
                    } else {
                        if (item.type == Material.ENCHANTED_BOOK) return@onClick
                        if (!ItemPlaceEvent(player, item).call()) {
                            return@onClick
                        }
                        if (separation != null) return@onClick
                        event.setPlayerBagItem(event.currentItem!!.also { it.amount -= 1 })
                        val newSeparation = Separation(item, gems, player)
                        openMenu(player, newSeparation, gems, this as ChestImpl)
                    }
                }
            }

            shape["Previous"].forEach { slot ->
                setPreviousPage0(slot) { it, hasPreviousPage ->
                    if (hasPreviousPage) {
                        templates("Previous", slot, it)
                    } else {
                        templates("NoPrevious", slot, it)
                    }
                }
            }

            shape["Next"].forEach { slot ->
                setNextPage0(slot) { it, hasNextPage ->
                    if (hasNextPage) {
                        templates("Next", slot, it)
                    } else {
                        templates("NoNext", slot, it)
                    }
                }
            }

            onPageChange {
                isUpdateTitle = false
                isSkipCloseCallbackOnUpdateTitle = false
            }

            onClose {
                separation?.onClose() ?: player.giveItem(gems.map { it.item.clone() })
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    @MenuComponent
    private val item = MenuFunctionBuilder {
        onBuild { (_, extra, _, _, _, args) ->
            val separation = args["separation"] as? Separation ?: return@onBuild EMPTY_ITEM
            separation.originItem.clone().modifyLore {
                addAll((extra["lore"] as List<String>).colored())
            }
        }
        onClick { (_, _, menu, _, args) ->
            val separation = args["separation"] as? Separation ?: return@onClick
            separation.player.giveItem(separation.originItem)
            openMenu(separation.player, null, separation.gems, menu as ChestImpl)
        }
    }

    @MenuComponent
    private val enchantment = MenuFunctionBuilder {
        onBuild { (_, extra, _, _, icon, args) ->
            (args["enchant"] as AnalyzedResult).generateIcon(icon, extra)
        }
        onClick { (_, _, menu, event, args) ->
            val result = args["enchant"] as AnalyzedResult
            val permission = ChesedSettings.permission
            if (permission.isEmpty() || event.clicker.hasPermission(permission)) {
                if (result.doSeparate()) {
                    submitAsync { ChesedAPI.evalKether(ChesedSettings.Events.actionSuccess, event.clicker) }
                    openMenu(event.clicker, lastMenu = menu as ChestImpl)
                    return@onClick
                }
                submitAsync { ChesedAPI.evalKether(ChesedSettings.Events.actionFailure, event.clicker) }
            } else {
                event.clicker.sendLang("separate-permission-denied")
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    @MenuComponent
    private val gem = MenuFunctionBuilder {
        onBuild { (_, extra, _, _, _, args) ->
            val player = args["player"] as? Player ?: return@onBuild EMPTY_ITEM
            val gem = args["gem"] as? Gem ?: return@onBuild EMPTY_ITEM
            return@onBuild gem.generateIcon(player, extra)
        }
        onClick { (_, _, menu, event, args) ->
            val gem = args["gem"] as? Gem ?: return@onClick
            val gems = (args["gems"] as? List<Gem> ?: return@onClick).toMutableList()
            var separation = args["separation"] as? Separation

            val player = event.clicker
            player.giveItem(gem.item.clone())
            gems -= gem
            if (separation != null) separation = Separation(separation.originItem, gems, player)
            openMenu(player, separation, gems, menu as ChestImpl)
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
                        "header" -> (extra["header"] as List<String>).buildToLegacyText().singleton(
                            "amount", separation.analyzedAmount.toString()
                        )

                        "gems-header" -> (extra["gems-header"] as List<String>).buildToLegacyText().variable(
                            "gem",
                            separation.gems.map { gem ->
                                val type = when {
                                    gem.extra != 0 -> "extra"
                                    gem.full -> "full"
                                    gem.discount != "{value}" -> "discount"
                                    gem.successRate != "{value}" -> "success-rate"
                                    else -> "unknown"
                                }.let { extra["effect-$it"].toString() }
                                    .let { if (gem.extra != 0) it.replaceWithOrder(gem.extra to "extra") else it }
                                extra["gems"].toString().replaceWithOrder(gem.getName(separation.player) to "id", type to "effect")
                            })

                        "privilege-header" -> (extra["privilege-header"] as List<String>).buildToLegacyText().variable(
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

    private fun PageableChestImpl<*>.setNextPage0(slot: Int, callback: (page: Int, hasNextPage: Boolean) -> ItemStack) {
        // 设置物品
        set(slot) { callback(page, hasNextPage()) }
        // 点击事件
        onClick(slot) {
            if (hasNextPage()) {
                page++
                // 刷新页面
                isUpdateTitle = true
                isSkipCloseCallbackOnUpdateTitle = true
                if (virtualized) {
                    viewer.openVirtualInventory(build() as VirtualInventory).inject(this)
                } else {
                    viewer.openInventory(build())
                }
                pageChangeCallback(viewer)
            }
        }
    }

    /**
     * 设置上一页按钮
     */
    private fun PageableChestImpl<*>.setPreviousPage0(slot: Int, callback: (page: Int, hasPreviousPage: Boolean) -> ItemStack) {
        // 设置物品
        set(slot) { callback(page, hasPreviousPage()) }
        // 点击事件
        onClick(slot) {
            if (hasPreviousPage()) {
                page--
                // 刷新页面
                isUpdateTitle = true
                isSkipCloseCallbackOnUpdateTitle = true
                if (virtualized) {
                    viewer.openVirtualInventory(build() as VirtualInventory).inject(this)
                } else {
                    viewer.openInventory(build())
                }
                pageChangeCallback(viewer)
            }
        }
    }
}