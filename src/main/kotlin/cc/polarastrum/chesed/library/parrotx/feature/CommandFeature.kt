package cc.polarastrum.chesed.library.parrotx.feature

import cc.polarastrum.chesed.library.parrotx.MenuFeature
import cc.polarastrum.chesed.library.parrotx.data.ActionContext
import cc.polarastrum.chesed.library.parrotx.registry.VariableProviders
import cc.polarastrum.chesed.library.parrotx.function.VariableReaders
import cc.polarastrum.chesed.library.parrotx.function.asList

@Suppress("unused")
object CommandFeature : MenuFeature() {

    override val name: String = "Command"

    override fun handle(context: ActionContext) {
        val (_, extra, _, event, _) = context
        val commands = extra.asList<String>("commands") ?: return
        val user = event.clicker
        commands.map {
            VariableReaders.BRACES.replaceNested(it) {
                VariableProviders[this]?.produce(context) ?: ""
            }
        }.forEach(user::performCommand)
    }

}