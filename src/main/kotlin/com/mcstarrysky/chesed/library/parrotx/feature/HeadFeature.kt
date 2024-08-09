package com.mcstarrysky.chesed.library.parrotx.feature

import org.bukkit.inventory.ItemStack
import com.mcstarrysky.chesed.library.parrotx.MenuFeature
import com.mcstarrysky.chesed.library.parrotx.data.BuildContext
import com.mcstarrysky.chesed.library.parrotx.function.textured
import com.mcstarrysky.chesed.library.parrotx.function.value
import taboolib.library.xseries.XMaterial

@Suppress("unused")
object HeadFeature : MenuFeature() {

    override val name: String = "Head"

    override fun build(context: BuildContext): ItemStack {
        val (_, extra, _, _, icon, _) = context
        if (!XMaterial.PLAYER_HEAD.isSimilar(icon)) {
            return icon
        }
        return icon textured extra.value("texture")
    }

}