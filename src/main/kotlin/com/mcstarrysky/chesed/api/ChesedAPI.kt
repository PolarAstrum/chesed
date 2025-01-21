package com.mcstarrysky.chesed.api

import org.bukkit.entity.Player
import taboolib.common.platform.function.adaptPlayer
import taboolib.module.kether.KetherShell
import taboolib.module.kether.ScriptOptions
import taboolib.module.kether.parseKetherScript
import taboolib.module.kether.runKether
import java.util.concurrent.CompletableFuture

/**
 * Chesed
 * com.mcstarrysky.chesed.api.ChesedAPI
 *
 * @author mical
 * @since 2025/1/20 20:06
 */
object ChesedAPI {

    fun evalKether(source: String, player: Player): CompletableFuture<Any?>? {
        return runKether(detailError = true) {
            KetherShell.eval(
                source,
                ScriptOptions.builder().namespace(listOf("chesed")).sender(adaptPlayer(player)).build()
            )
        }
    }

    fun preheatKether(source: String) {
        val s = if (source.startsWith("def ")) source else "def main = { $source }"
        KetherShell.mainCache.scriptMap[s] = s.parseKetherScript(listOf("chesed"))
    }
}