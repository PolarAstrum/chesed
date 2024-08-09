package com.mcstarrysky.chesed.library.parrotx

import org.bukkit.inventory.ItemStack
import com.mcstarrysky.chesed.library.parrotx.data.ActionContext
import com.mcstarrysky.chesed.library.parrotx.data.BuildContext

abstract class MenuFeature {

    abstract val name: String

    open fun build(context: BuildContext): ItemStack = context.icon

    open fun handle(context: ActionContext) {}

}