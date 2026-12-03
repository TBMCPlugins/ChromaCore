package buttondevteam.lib.chat

import buttondevteam.core.component.channel.Channel
import buttondevteam.lib.player.ChromaGamerBase
import net.kyori.adventure.text.TextComponent

open class Command2MCSender(val sender: ChromaGamerBase, val channel: Channel, val permCheck: ChromaGamerBase) : Command2Sender {
    // TODO: Remove this class and only use the user classes.
    // TODO: The command context should be stored separately.
    override fun sendMessage(message: String) {
        sender.sendMessage(message)
    }

    override fun sendMessage(message: Array<String>) {
        sender.sendMessage(message)
    }

    override fun sendMessage(message: TextComponent) {
        sender.sendMessage(message)
    }

    override val name: String get() = sender.name
}