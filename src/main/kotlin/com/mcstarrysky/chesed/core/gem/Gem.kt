package com.mcstarrysky.chesed.core.gem

import org.bukkit.inventory.ItemStack
import taboolib.library.configuration.ConfigurationSection
import taboolib.library.xseries.getItemStack
import taboolib.module.chat.component
import taboolib.platform.util.buildItem

/**
 * Chesed
 * com.mcstarrysky.chesed.core.gem.Gem
 *
 * @author mical
 * @since 2024/8/8 23:08
 */
data class Gem(
    private val root: ConfigurationSection,
    private val item: ItemStack = buildItem(root.getItemStack("item") ?: error("Item is not configured")) {
        name = (name ?: "").component().buildColored().toLegacyText()
        val formattedLore = lore.map { it.component().buildColored().toLegacyText() }
        lore.clear()
        lore += formattedLore
        colored()
    },
    val extra: Int = root.getInt("extra", 0),
    val full: Boolean = root.getBoolean("full", false),
    val discount: String = root.getString("discount", "{value}")!!
)
