package com.mcstarrysky.chesed.util

import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.command.CommandSender
import org.bukkit.inventory.ItemStack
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
    return "${world?.name}~$x,$y,$z"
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