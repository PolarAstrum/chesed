package cc.polarastrum.chesed.core.economy.impl

import cc.polarastrum.aiyatsbus.taboolib.library.reflex.Reflex.Companion.getProperty
import cc.polarastrum.chesed.core.economy.Economy
import cc.polarastrum.chesed.util.inject.Reloadable
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import su.nightexpress.coinsengine.api.CoinsEngineAPI
import su.nightexpress.coinsengine.api.currency.Currency
import su.nightexpress.excellenteconomy.api.ExcellentEconomyAPI
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake
import taboolib.platform.util.bukkitPlugin

/**
 * Chesed
 * com.mcstarrysky.chesed.core.economy.impl.EconomyCoinsEngine
 *
 * @author mical
 * @since 2024/12/10 22:03
 */
object EconomyCoinsEngine {

    data class CoinsEngine1(private val currencyId: String): Economy {

        private val currency = CoinsEngineAPI.getCurrency(currencyId)

        override val id: String
            get() = "coins-engine-$currencyId"

        override fun withdrawBalance(player: Player, amount: Double) {
            CoinsEngineAPI.removeBalance(player, currency ?: return, amount)
        }

        override fun getBalance(player: Player): Double {
            return CoinsEngineAPI.getBalance(player, currency ?: return 0.0)
        }
    }

    data class CoinsEngine2(private val currencyId: String, private val api: ExcellentEconomyAPI): Economy {

        private val currency = api.getCurrency(currencyId)

        override val id: String
            get() = "coins-engine-$currencyId"

        override fun withdrawBalance(player: Player, amount: Double) {
            api.withdraw(player, currency ?: return, amount)
        }

        override fun getBalance(player: Player): Double {
            return api.getBalance(player, currency ?: return 0.0)
        }
    }

    @Reloadable
    @Awake(LifeCycle.ENABLE)
    private fun init() {
        if (bukkitPlugin.server.pluginManager.getPlugin("nightcore") != null &&
            bukkitPlugin.server.pluginManager.getPlugin("CoinsEngine") != null
        ) {
            try {
                // 2.8.0
                Class.forName("su.nightexpress.excellenteconomy.api.ExcellentEconomyAPI")
                val api = Bukkit.getServer().servicesManager.getRegistration(ExcellentEconomyAPI::class.java)?.provider ?: error("CoinsEngineAPI has not been registered, or failed to load!")
                for (currency in api.currencies) {
                    Economy.register(CoinsEngine2(currency.id, api))
                }
            } catch (_: NoSuchMethodException) {
                // 2.7.0
                Class.forName("su.nightexpress.excellenteconomy.api.ExcellentEconomyAPI")
                val api = Bukkit.getServer().servicesManager.getRegistration(ExcellentEconomyAPI::class.java)?.provider ?: error("CoinsEngineAPI has not been registered, or failed to load!")
                // API 也下不下来，滚去反射吧
                for (currency in api.currencyManager().getProperty<Collection<Currency>>("getCurrencies")!!) {
                    Economy.register(CoinsEngine2(currency.id, api))
                }
            } catch (_: ClassNotFoundException) {
                // 滚行吗，这傻逼插件哪他妈冒出来这么多 api
                try {
                    // 2.6.0
                    for (currency in CoinsEngineAPI.getCurrencyManager().currencies) {
                        Economy.register(CoinsEngine1(currency.id))
                    }
                } catch (_: NoSuchMethodException) {
                    // 旧版本
                    // 直接使用 currencyMap.keys 而不是 currencyIds 来兼容旧上加旧版本的 CoinsEngine
                    for (currency in CoinsEngineAPI.getCurrencyManager().currencyMap.keys) {
                        Economy.register(CoinsEngine1(currency))
                    }
                }
            }
        }
    }
}