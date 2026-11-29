package buttondevteam.lib.player

import buttondevteam.core.MainPlugin
import buttondevteam.core.component.channel.Channel
import buttondevteam.lib.TBMCCoreAPI
import net.kyori.adventure.text.TextComponent
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import java.util.*

@AbstractUserClass(foldername = "minecraft", prototype = TBMCPlayer::class)
abstract class TBMCPlayerBase : ChromaGamerBase() {
    val uniqueId: UUID by lazy { UUID.fromString(fileName) }
    val player by lazy { Bukkit.getPlayer(uniqueId) }
    val offlinePlayer by lazy { Bukkit.getOfflinePlayer(uniqueId) }

    /**
     * If the player is the console
     */
    val isConsole by lazy { uniqueId == UUID(0, 0) }

    var playerName by super.config.getData("PlayerName", "")
    public override fun initConfig() {
        super.initConfig()
        val pluginName = if (javaClass.isAnnotationPresent(PlayerClass::class.java))
            javaClass.getAnnotation(PlayerClass::class.java).pluginname
        else
            throw RuntimeException("Class not defined as player class! Use @PlayerClass")
        val playerData = commonUserData.playerData
        val section = playerData.getConfigurationSection(pluginName) ?: playerData.createSection(pluginName)
        config.reload(section)
    }

    /**
     * If the player is online, we don't uncache, it will be uncached when they log out
     */
    override fun scheduleUncache() {
        val p = Bukkit.getPlayer(uniqueId)
        if (p == null || !p.isOnline) super.scheduleUncache()
    }

    override fun save() {
        val keys = commonUserData.playerData.getKeys(false)
        if (keys.size > 1) // PlayerName is always saved, but we don't need a file for just that
            super.save()
    }

    override fun sendMessage(message: String) {
        if (isConsole) Bukkit.getConsoleSender().sendMessage(message)
        else player?.sendMessage(message) ?: TBMCCoreAPI.SendException("Couldn't deliver message to player $uniqueId!", Exception("No online player found with this ID"), MainPlugin.instance)
    }

    override fun sendMessage(message: Array<String>) {
        if (isConsole) Bukkit.getConsoleSender().sendMessage(*message)
        else player?.sendMessage(*message) ?: TBMCCoreAPI.SendException("Couldn't deliver message to player $uniqueId!", Exception("No online player found with this ID"), MainPlugin.instance)
    }

    override fun sendMessage(message: TextComponent) {
        if (isConsole) Bukkit.getConsoleSender().sendMessage(message)
        else player?.sendMessage(message) ?: TBMCCoreAPI.SendException("Couldn't deliver message to player $uniqueId!", Exception("No online player found with this ID"), MainPlugin.instance)
    }

    override val name get(): String = player?.displayName ?: playerName

    override fun checkChannelInGroup(group: String?): Channel.RecipientTestResult {
        return Channel.noScoreResult(
            { s ->
                s is TBMCPlayerBase && (s.isConsole || s.offlinePlayer.isOp || s.player != null && group?.let { pg ->
                    MainPlugin.permission.playerInGroup(s.player, pg)
                } ?: false)
            },
            "You need to be a(n) ${group ?: "OP"} to use this channel.",
            this
        )
    }

    companion object {
        /**
         * Get player as a plugin player.
         *
         * @param uuid The UUID of the player to get
         * @param cl   The type of the player
         * @return The requested player object
         */
        @JvmStatic
        fun <T : TBMCPlayerBase> getPlayer(uuid: UUID, cl: Class<T>): T {
            val player = getUser(uuid.toString(), cl)
            check(player.uniqueId == uuid) { "Player UUID differs after converting from and to string..." }
            return player
        }

        /**
         * This method returns a TBMC player from their name. See [Bukkit.getOfflinePlayer].
         *
         * @param name The player's name
         * @return The [TBMCPlayer] object for the player
         */
        @JvmStatic
        fun <T : TBMCPlayerBase> getFromName(name: String, cl: Class<T>): T {
            val p = Bukkit.getOfflinePlayer(name)
            return getPlayer(p.uniqueId, cl)
        }

        fun <T : TBMCPlayerBase> getConsole(cl: Class<T>): T {
            val player = getPlayer(UUID(0, 0), cl)
            if (player.playerName.isEmpty()) player.playerName = Bukkit.getConsoleSender().name
            return player
        }

        fun getConsole(): TBMCPlayerBase {
            return getConsole(TBMCPlayerBase::class.java)
        }

        fun Player.asTBMC(): TBMCPlayerBase {
            return getPlayer(uniqueId, TBMCPlayerBase::class.java)
        }
    }
}