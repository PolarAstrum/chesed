package cc.polarastrum.chesed.api.event

import cc.polarastrum.chesed.core.economy.Economy
import cc.polarastrum.chesed.core.gem.Gem
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import taboolib.platform.type.BukkitProxyEvent

/**
 * Chesed
 * cc.polarastrum.chesed.api.event.EnchantSeparateFinishEvent
 *
 * @author mical
 * @since 2026/8/20 20:58
 */
class EnchantSeparateFinishEvent(val player: Player, val resultItem: ItemStack, val resultBook: ItemStack, val enchant: Enchantment, val beforeLevel: Int, val afterLevel: Int, val cost: Map<Economy, Double>, val gems: List<Gem>) : BukkitProxyEvent() {

    override val allowCancelled: Boolean
        get() = false
}