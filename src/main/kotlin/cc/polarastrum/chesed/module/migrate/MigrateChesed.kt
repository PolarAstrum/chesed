package cc.polarastrum.chesed.module.migrate

import cc.polarastrum.chesed.ChesedSettings
import cc.polarastrum.chesed.util.sendLang
import org.bukkit.command.CommandSender
import taboolib.common.io.newFile
import taboolib.common.io.newFolder
import taboolib.common.platform.function.getDataFolder
import taboolib.module.configuration.Configuration
import java.io.File

/**
 * Chesed
 * com.mcstarrysky.chesed.module.migrate.MigrateChesed
 *
 * @author mical
 * @since 2025/2/1 15:35
 */
/**
 * 从 1.2.6 及以前版本迁移
 * 迁移内容:
 * - 语言文件
 * - 宝石文件的分离
 * - 默认语言设置
 */
internal fun migrateFromChesed12(sender: CommandSender) {
    val time = System.currentTimeMillis()

    // 语言文件
    val oldGem = File(getDataFolder(), "ui/gem.yml")
    if (oldGem.exists()) {
        oldGem.copyTo(File(getDataFolder(), "ui/gem/zh_CN.yml"))
        oldGem.renameTo(File(getDataFolder(), "ui/gem_backup.yml"))
    } else {
        sender.sendLang("plugin-migrate-missing", "ui/gem.yml")
    }
    val oldSeparator = File(getDataFolder(), "ui/separator.yml")
    if (oldSeparator.exists()) {
        oldSeparator.copyTo(File(getDataFolder(), "ui/separator/zh_CN.yml"))
        oldSeparator.renameTo(File(getDataFolder(), "ui/separator_backup.yml"))
    } else {
        sender.sendLang("plugin-migrate-missing", "ui/separator.yml")
    }

    // 宝石文件的分离
    val oldGemFile = File(getDataFolder(), "gems.yml")
    if (oldGemFile.exists()) {
        val gems = Configuration.loadFromFile(oldGemFile)
        val folder = newFolder(getDataFolder(), "gem")
        folder.listFiles()?.forEach { it.deleteRecursively() }

        gems.getKeys(false).forEach { key ->
            val newConfig = Configuration.empty()
            newConfig["name"] = key
            gems["$key.item.material"]?.let { newConfig["item.material"] = it }
            gems["$key.item.name"]?.let { newConfig["item.name"] = it }
            gems["$key.item.lore"]?.let { newConfig["item.lore"] = it }
            gems["$key.item.custom-model-data"]?.let { newConfig["item.custom-model-data"] = it }
            gems["$key.extra"]?.let { newConfig["extra"] = it }
            gems["$key.full"]?.let { newConfig["full"] = it }
            gems["$key.discount"]?.let { newConfig["discount"] = it.toString() }
            newConfig.saveToFile(newFile(folder, "$key.yml"))
        }

        oldGemFile.renameTo(File(getDataFolder(), "gems_backup.yml"))
    } else {
        sender.sendLang("plugin-migrate-missing", "gems.yml")
    }

    // 默认语言设置
    ChesedSettings.config["Settings.default-language"] = "zh_CN"
    ChesedSettings.config.setComments("Settings.default-language", listOf(
        "Default language, defaults to Chinese",
        "默认语言, 默认为中文"
    ))
    ChesedSettings.config.saveToFile()

    sender.sendLang("plugin-migrate-old", 12, System.currentTimeMillis() - time)
}