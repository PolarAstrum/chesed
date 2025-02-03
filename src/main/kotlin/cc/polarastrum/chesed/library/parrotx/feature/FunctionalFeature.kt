package cc.polarastrum.chesed.library.parrotx.feature

import org.bukkit.inventory.ItemStack
import cc.polarastrum.chesed.library.parrotx.MenuFeature
import cc.polarastrum.chesed.library.parrotx.data.ActionContext
import cc.polarastrum.chesed.library.parrotx.data.BuildContext
import cc.polarastrum.chesed.library.parrotx.function.value
import cc.polarastrum.chesed.library.parrotx.registry.MenuFunctions

object FunctionalFeature : MenuFeature() {

    override val name: String = "Functional"

    override fun build(context: BuildContext): ItemStack = MenuFunctions[keyword(context.extra)]?.build(context) ?: context.icon

    override fun handle(context: ActionContext) {
        MenuFunctions[keyword(context.extra)]?.handle(context)
    }

    fun keyword(extra: Map<*, *>): String = extra.value("keyword")

}