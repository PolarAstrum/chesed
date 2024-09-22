package com.mcstarrysky.chesed.core.gem

import com.mcstarrysky.chesed.ChesedSettings
import com.mcstarrysky.chesed.util.Maths.preheatExpression
import com.mcstarrysky.chesed.util.buildToLegacyText
import com.mcstarrysky.chesed.util.set
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.persistence.PersistentDataType
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake
import taboolib.library.configuration.ConfigurationSection
import taboolib.library.xseries.getItemStack
import taboolib.module.chat.colored
import taboolib.module.configuration.Config
import taboolib.module.configuration.Configuration
import taboolib.platform.util.buildItem
import taboolib.platform.util.modifyLore
import taboolib.platform.util.modifyMeta
import java.util.LinkedList

/**
 * Chesed
 * com.mcstarrysky.chesed.core.gem.Gem
 *
 * @author mical
 * @since 2024/8/8 23:08
 */
data class Gem(
    private val root: ConfigurationSection,
    val id: String = root.name,
    val item: ItemStack = buildItem(root.getItemStack("item") ?: error("Item is not configured")) {
        name = (name ?: "").buildToLegacyText()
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

    /**
     * 为菜单构建图标
     */
    @Suppress("UNCHECKED_CAST")
    fun generateIcon(extra: Map<String, Any?>, obtain: Boolean = true): ItemStack {
        return item.clone().also {
            if (obtain) it.modifyLore {
                addAll((extra["lore"] as List<String>).colored())
            }
        }
    }

    companion object {

        @Config("gems.yml", autoReload = true)
        lateinit var config: Configuration
            private set

        val registeredGems = LinkedList<Gem>()

        @Awake(LifeCycle.ENABLE)
        fun load() {
            registeredGems.clear()
            registeredGems += config.getKeys(false).map { Gem(config.getConfigurationSection(it)!!) }
        }

        @Awake(LifeCycle.ENABLE)
        fun init() {
            config.onReload {
                load()
            }
        }
    }
}
