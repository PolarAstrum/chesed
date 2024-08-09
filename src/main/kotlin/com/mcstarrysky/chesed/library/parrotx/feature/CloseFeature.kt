package com.mcstarrysky.chesed.library.parrotx.feature

import com.mcstarrysky.chesed.library.parrotx.MenuFeature
import com.mcstarrysky.chesed.library.parrotx.data.ActionContext
import taboolib.common.platform.function.submit

@Suppress("unused")
object CloseFeature : MenuFeature() {

    override val name: String = "Close"

    override fun handle(context: ActionContext) {
        submit {
            context.event.clicker.closeInventory()
        }
    }

}