package com.mcstarrysky.chesed.util

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.command.CommandSender
import taboolib.platform.util.asLangText
import taboolib.platform.util.asLangTextOrNull
import taboolib.platform.util.sendLang

/**
 * Chesed
 * com.mcstarrysky.chesed.util.Utils
 *
 * @author mical
 * @since 2024/8/9 13:10
 */
fun Location.serializeToString(): String {
    return "${world?.name}~$x,$y,$z"
}

fun String.deserializeToLocation(): Location {
    val (world, pos) = split("~")
    val (x, y, z) = pos.split(",").map { it.toDouble() }
    return Location(Bukkit.getWorld(world), x, y, z)
}

fun CommandSender.sendLang(key: String, vararg args: Any) {
    sendLang(key, *args, asLangTextOrNull("prefix") to "prefix")
}

fun CommandSender.getLang(key: String, vararg args: Any): String {
    return asLangText(key, *args, asLangTextOrNull("prefix") to "prefix")
}