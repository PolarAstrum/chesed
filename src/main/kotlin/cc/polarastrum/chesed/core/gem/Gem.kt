@file:Suppress("MemberVisibilityCanBePrivate")

package cc.polarastrum.chesed.core.gem

import cc.polarastrum.chesed.ChesedSettings
import cc.polarastrum.chesed.util.Maths.preheatExpression
import cc.polarastrum.chesed.util.buildToLegacyText
import cc.polarastrum.chesed.util.get
import cc.polarastrum.chesed.util.remove
import cc.polarastrum.chesed.util.set
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.persistence.PersistentDataType
import taboolib.common.LifeCycle
import taboolib.common.io.newFolder
import taboolib.common.platform.Awake
import taboolib.common.platform.function.adaptPlayer
import taboolib.common.platform.function.getDataFolder
import taboolib.common.util.t
import taboolib.library.xseries.getItemStack
import taboolib.module.chat.colored
import taboolib.module.configuration.Configuration
import taboolib.module.lang.getLocale
import taboolib.platform.util.buildItem
import taboolib.platform.util.modifyLore
import taboolib.platform.util.modifyMeta
import java.util.concurrent.ConcurrentHashMap

/**
 * Chesed
 * com.mcstarrysky.chesed.core.gem.Gem
 *
 * @author mical
 * @since 2024/8/8 23:08
 */
data class Gem(
    val root: Configuration,
    val id: String = root.file!!.nameWithoutExtension,
    val name: String = root.getString("name", id)!!,
    // NOTICE 给予的话必须给予这个通用物品, 显示不同语言是发包的事情
    val item: ItemStack = buildItem(root.getItemStack("item") ?: error("""
        物品没有配置。
        Item is not configured.
    """.t())) {
        this.name = (this.name ?: "").buildToLegacyText()
        val formattedLore = lore.buildToLegacyText()
        lore.clear()
        lore += formattedLore
        colored()
    }.also { it.modifyMeta<ItemMeta> { this[ChesedSettings.Gem.nbt, PersistentDataType.STRING] = id } },
    val extra: Int = root.getInt("extra", 0),
    val full: Boolean = root.getBoolean("full", false),
    val discount: String = root.getString("discount", "{value}")!!.preheatExpression(),
    val successRate: String = root.getString("success-rate", "{value}")!!.preheatExpression()
) {

    val languageItems = ConcurrentHashMap<String, ItemStack>()
    val languageNames = ConcurrentHashMap<String, String>()

    init {
        root.getConfigurationSection("language")?.getKeys(false)?.forEach { languageCode ->
            languageItems += languageCode.lowercase() to buildItem(root.getItemStack("language.$languageCode.item") ?: error("""
                物品没有配置。
                Item is not configured.
            """.t())) {
                name = (name ?: "").buildToLegacyText()
                val formattedLore = lore.buildToLegacyText()
                lore.clear()
                lore += formattedLore
                colored()
            }.also { it.modifyMeta<ItemMeta> { this[ChesedSettings.Gem.nbt, PersistentDataType.STRING] = id } }

            languageNames += languageCode.lowercase() to root.getString("language.$languageCode.name", name)!!
        }
        languageItems.putIfAbsent(ChesedSettings.defaultLanguage.lowercase(), item)
        languageNames.putIfAbsent(ChesedSettings.defaultLanguage.lowercase(), name)
    }

    fun getItem(viewer: Player): ItemStack {
        return (languageItems[adaptPlayer(viewer).getLocale().lowercase()]
            ?: languageItems[ChesedSettings.defaultLanguage.lowercase()]
            ?: languageItems.values.firstOrNull()
            ?: error("""
                未检测到语言文件。
                No language detected.
            """.t()))
            .clone()
    }

    fun getName(viewer: Player): String {
        return (languageNames[adaptPlayer(viewer).getLocale().lowercase()])
            ?: languageNames[ChesedSettings.defaultLanguage.lowercase()]
            ?: languageNames.values.firstOrNull()
            ?: error("""
                未检测到语言文件。
                No language detected.
            """.t())
    }

    /**
     * 为菜单构建图标
     */
    @Suppress("UNCHECKED_CAST")
    fun generateIcon(viewer: Player, extra: Map<String, Any?>, obtain: Boolean = true): ItemStack {
        return getItem(viewer).also {
            it.modifyMeta<ItemMeta> { remove(ChesedSettings.Gem.nbt) }
            if (obtain) it.modifyLore {
                addAll((extra["lore"] as List<String>).colored())
            }
        }
    }

    companion object {

        val registeredGems = ConcurrentHashMap<String, Gem>()

        @Awake(LifeCycle.ENABLE)
        fun init() {
            newFolder(getDataFolder(), "gem").listFiles { file -> file.extension == "yml" }?.forEach { file ->
                val config = Configuration.loadFromFile(file)
                config.onReload {
                    registeredGems += file.nameWithoutExtension to Gem(config)
                }
                registeredGems += file.nameWithoutExtension to Gem(config)
            }
        }

        fun isGem(item: ItemStack?): Boolean {
            val gemId = item?.itemMeta?.get(ChesedSettings.Gem.nbt, PersistentDataType.STRING)
            return gemId != null && registeredGems.contains(gemId)
        }

        fun getGem(item: ItemStack?): Gem? {
            val gemId = item?.itemMeta?.get(ChesedSettings.Gem.nbt, PersistentDataType.STRING) ?: return null
            return registeredGems[gemId]
        }

        fun toDisplayMode(item: ItemStack, player: Player): ItemStack {
            val gem = getGem(item) ?: return item
            return gem.getItem(player).modifyMeta<ItemMeta> {
                if (item.itemMeta?.displayName !in gem.languageItems.values.map { it.itemMeta?.displayName }) {
                    setDisplayName(item.itemMeta!!.displayName)
                    this["chesed_display_name", PersistentDataType.STRING] = item.itemMeta!!.displayName
                    this["chesed_amount", PersistentDataType.INTEGER] = item.amount
                }
            }.apply { this.amount = item.amount }
        }

        fun toRevertMode(item: ItemStack): ItemStack {
            val gem = getGem(item) ?: return item
            return gem.item.clone().modifyMeta<ItemMeta> {
                val name = item.itemMeta?.get("chesed_display_name", PersistentDataType.STRING)
                if (name != null) {
                    setDisplayName(name)
                }
            }.apply { this.amount = item.itemMeta?.get("chesed_amount", PersistentDataType.INTEGER) ?: 1 }
        }
    }
}
