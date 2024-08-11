package com.mcstarrysky.chesed.util

import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.command.CommandSender
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import taboolib.module.chat.component
import taboolib.module.nms.LocaleI18n
import taboolib.module.nms.getLocaleFile
import taboolib.module.ui.ClickEvent
import taboolib.module.ui.ClickType
import taboolib.platform.util.asLangText
import taboolib.platform.util.asLangTextList
import taboolib.platform.util.asLangTextOrNull
import taboolib.platform.util.sendLang

/**
 * Chesed
 * com.mcstarrysky.chesed.util.Utils
 *
 * @author mical
 * @since 2024/8/9 13:10
 */
val EMPTY_ITEM = ItemStack(Material.AIR)

fun Location.serializeToString(): String {
    return "${world?.name}~$blockX,$blockY,$blockZ"
}

fun CommandSender.sendLang(key: String, vararg args: Any) {
    sendLang(key, *args, asLangTextOrNull("prefix") to "prefix")
}

fun CommandSender.asLang(key: String, vararg args: Any): String {
    return asLangText(key, *args, asLangTextOrNull("prefix") to "prefix")
}

fun CommandSender.asLangOrNull(key: String, vararg args: Any): String? {
    return asLangTextOrNull(key, *args, asLangTextOrNull("prefix") to "prefix")
}

fun CommandSender.asLangList(key: String, vararg args: Any): List<String> {
    return asLangTextList(key, *args, asLangTextOrNull("prefix") to "prefix")
}

fun String.buildToLegacyText(): String = component().buildColored().toLegacyText()

fun List<String>.buildToLegacyText(): List<String> = map { it.buildToLegacyText() }

/**
 * 获取附魔的译名
 */
fun Enchantment.getI18nName(player: Player? = null): String {
    val localeFile = player?.getLocaleFile() ?: LocaleI18n.getDefaultLocaleFile() ?: return "NO_LOCALE"
    val localeKey = "enchantment.minecraft.${key.key}"
    return localeFile[localeKey] ?: localeKey
}

fun ClickEvent.setPlayerBagItem(item: ItemStack?) {
    when (clickType) {
        ClickType.CLICK -> {
            clickEvent().currentItem = item
        }
        ClickType.VIRTUAL -> {
            clicker.openInventory.bottomInventory.setItem(virtualEvent().clickSlot, item)
        }
        else -> {
        }
    }
}
