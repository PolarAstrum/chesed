package com.mcstarrysky.chesed.util

import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.command.CommandSender
import org.bukkit.inventory.ItemStack
import taboolib.module.chat.component
import taboolib.module.ui.ClickEvent
import taboolib.module.ui.ClickType
import taboolib.platform.util.asLangText
import taboolib.platform.util.asLangTextList
import taboolib.platform.util.asLangTextOrNull
import taboolib.platform.util.sendLang
import java.util.concurrent.ThreadLocalRandom

/**
 * Chesed
 * com.mcstarrysky.chesed.util.Utils
 *
 * @author mical
 * @since 2024/8/9 13:10
 */
val EMPTY_ITEM = ItemStack(Material.AIR)

/**
 * 随机数判断
 *
 * @param v 0-100
 */
fun random(v: Double): Boolean {
    return ThreadLocalRandom.current().nextDouble() * 100 <= v
}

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

fun String.ifNotEmpty(action: (String) -> String): String {
    if (this.isNotEmpty()) {
        return action(this)
    }
    return this
}
