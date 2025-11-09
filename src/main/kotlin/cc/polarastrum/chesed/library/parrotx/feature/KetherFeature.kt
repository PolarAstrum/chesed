package cc.polarastrum.chesed.library.parrotx.feature

import cc.polarastrum.chesed.library.parrotx.MenuFeature
import cc.polarastrum.chesed.library.parrotx.data.ActionContext
import cc.polarastrum.chesed.library.parrotx.function.asList
import taboolib.common.platform.function.adaptPlayer
import taboolib.module.kether.KetherShell
import taboolib.module.kether.ScriptOptions
import taboolib.module.kether.runKether

@Suppress("unused")
object KetherFeature : MenuFeature() {

    override val name: String = "Kether"

    override fun handle(context: ActionContext) {
        val (_, extra, _, event, _) = context
        val scripts = extra.asList<String>("scripts") ?: return
        runKether {
            KetherShell.eval(scripts, ScriptOptions.new {
                sender(adaptPlayer(event.clicker))
            })
        }
    }

}