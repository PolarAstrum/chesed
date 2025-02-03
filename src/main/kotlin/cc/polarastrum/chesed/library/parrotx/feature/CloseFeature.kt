package cc.polarastrum.chesed.library.parrotx.feature

import cc.polarastrum.chesed.library.parrotx.MenuFeature
import cc.polarastrum.chesed.library.parrotx.data.ActionContext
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