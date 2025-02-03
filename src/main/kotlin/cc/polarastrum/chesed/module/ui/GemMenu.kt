package cc.polarastrum.chesed.module.ui

import cc.polarastrum.chesed.ChesedSettings
import cc.polarastrum.chesed.core.gem.Gem
import cc.polarastrum.chesed.library.parrotx.MenuComponent
import cc.polarastrum.chesed.library.parrotx.config.MenuConfiguration
import cc.polarastrum.chesed.library.parrotx.feature.util.MenuFunctionBuilder
import cc.polarastrum.chesed.util.EMPTY_ITEM
import cc.polarastrum.chesed.util.buildToLegacyText
import org.bukkit.entity.Player
import taboolib.common.LifeCycle
import taboolib.common.io.newFolder
import taboolib.common.platform.Awake
import taboolib.common.platform.function.adaptPlayer
import taboolib.common.platform.function.getDataFolder
import taboolib.common.util.t
import taboolib.module.configuration.Configuration
import taboolib.module.lang.getLocale
import taboolib.module.ui.openMenu
import taboolib.module.ui.type.PageableChest
import taboolib.platform.util.giveItem
import java.util.concurrent.ConcurrentHashMap

/**
 * Chesed
 * com.mcstarrysky.chesed.module.ui.GemMenu
 *
 * @author mical
 * @since 2024/8/9 22:46
 */
@MenuComponent("gem")
object GemMenu {

    val config = ConcurrentHashMap<String, MenuConfiguration>()

    @Awake(LifeCycle.ENABLE)
    fun init() {
        newFolder(getDataFolder(), "ui/gem").listFiles { file -> file.extension == "yml" }?.forEach { file ->
            val source = Configuration.loadFromFile(file)
            source.onReload {
                config += file.nameWithoutExtension.lowercase() to MenuConfiguration(source)
            }
            config += file.nameWithoutExtension.lowercase() to MenuConfiguration(source)
        }
    }

    fun openMenu(player: Player) {
        val config = config[adaptPlayer(player).getLocale().lowercase()]
            ?: config[ChesedSettings.defaultLanguage.lowercase()]
            ?: config.values.firstOrNull()
            ?: error("""
                未检测到语言文件。
                No language detected.
            """.t())

        player.openMenu<PageableChest<Gem>>(config.title().buildToLegacyText()) {
            if (ChesedSettings.Menu.virtualize) {
                virtualize()
            }

            val (shape, templates) = config
            rows(shape.rows)
            val slots = shape["gem:gem"].toList()
            slots(slots)

            elements { Gem.registeredGems.values.toList() }

            onBuild(async = true) { _, inventory ->
                shape.all("gem:gem", "Previous", "Next", "NoPrevious", "NoNext") { slot, index, item, _ ->
                    inventory.setItem(slot, item(slot, index))
                }
            }

            val template = templates.require("gem:gem")

            onGenerate(async = true) { _, gem, index, slot ->
                template(slot, index) {
                    this += "player" to player
                    this += "gem" to gem
                }
            }

            onClick { event, gem ->
                template.handle(this, event) {
                    this += "gem" to gem
                }
            }

            shape["Previous"].forEach { slot ->
                setPreviousPage(slot) { it, hasPreviousPage ->
                    if (hasPreviousPage) {
                        templates("Previous", slot, it)
                    } else {
                        templates("NoPrevious", slot, it)
                    }
                }
            }

            shape["Next"].forEach { slot ->
                setNextPage(slot) { it, hasNextPage ->
                    if (hasNextPage) {
                        templates("Next", slot, it)
                    } else {
                        templates("NoNext", slot, it)
                    }
                }
            }

            onClick { event ->
                event.isCancelled = true
                if (event.rawSlot in shape && event.rawSlot !in slots) {
                    templates[event.rawSlot]?.handle(this, event)
                }
            }
        }
    }

    @MenuComponent
    private val gem = MenuFunctionBuilder {
        onBuild { (_, extra, _, _, _, args) ->
            val player = args["player"] as? Player ?: return@onBuild EMPTY_ITEM
            val gem = args["gem"] as? Gem ?: return@onBuild EMPTY_ITEM
            gem.generateIcon(player, extra, player.hasPermission("chesed.get-gem"))
        }
        onClick { (_, _, _, event, args) ->
            if (event.clicker.hasPermission("chesed.get-gem")) {
                val gem = args["gem"] as? Gem ?: return@onClick
                event.clicker.giveItem(gem.item.clone())
            }
        }
    }
}