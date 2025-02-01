package com.mcstarrysky.chesed.library.parrotx.config.advance

import com.google.common.collect.HashMultimap
import com.mcstarrysky.chesed.library.parrotx.container.SimpleRegistry
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import com.mcstarrysky.chesed.library.parrotx.function.asMap
import com.mcstarrysky.chesed.library.parrotx.function.oneOf
import com.mcstarrysky.chesed.library.parrotx.MenuItem
import com.mcstarrysky.chesed.library.parrotx.config.MenuConfiguration
import com.mcstarrysky.chesed.library.parrotx.config.MenuSection
import taboolib.common.util.t
import taboolib.library.configuration.ConfigurationSection

@Suppress("MemberVisibilityCanBePrivate", "unused")
class TemplateConfiguration(val holder: MenuConfiguration) : SimpleRegistry<Char, MenuItem>(HashMap()) {

    override fun getKey(value: MenuItem): Char = value.char

    init {
        holder.source.oneOf(*MenuSection.TEMPLATE.paths, getter = ConfigurationSection::getConfigurationSection)
            ?.asMap { getConfigurationSection(it) }
            ?.forEach { (key, section) ->
                register {
                    MenuItem(holder, section)
                }.onFailure {
                    MenuSection.TEMPLATE incorrect ("""
                        加载 $key 时遇到错误。
                        Encountered an error while loading $key
                    """.t() to it)
                }
            }
        registered.putIfAbsent(' ', MenuItem(holder, ' ', HashMultimap.create(), ItemStack(Material.AIR)))
    }

    operator fun get(slot: Int): MenuItem? = get(holder.shape[slot])

    operator fun get(keyword: String): MenuItem? = get(holder.keywords[keyword])

    fun require(char: Char): MenuItem = get(char) ?: (MenuSection.TEMPLATE incorrect """
        未配置字符 $char 对应的模板。
        Template for character $char not configured.
    """.t())

    fun require(slot: Int): MenuItem = get(slot) ?: (MenuSection.TEMPLATE incorrect """
        未配置字符 ${holder.shape[slot]}@$slot 对应的模板
        The template corresponding to the character ${holder.shape[slot]}@$slot is not configured.
    """.t())

    fun require(keyword: String): MenuItem = get(keyword)!!

    operator fun invoke(
        keyword: String,
        slot: Int,
        index: Int,
        isFallback: Boolean = false,
        fallback: String = "Fallback",
        args: MutableMap<String, Any?>.() -> Unit = {}
    ): ItemStack {
        return if (isFallback) {
            get(fallback)?.invoke(slot, index, args) ?: ItemStack(Material.AIR)
        } else {
            require(keyword).invoke(slot, index, args)
        }
    }

}