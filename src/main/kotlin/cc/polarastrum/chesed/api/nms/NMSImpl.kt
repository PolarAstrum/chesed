package cc.polarastrum.chesed.api.nms

import cc.polarastrum.chesed.core.gem.Gem
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import taboolib.library.reflex.Reflex.Companion.getProperty
import taboolib.library.reflex.Reflex.Companion.invokeMethod
import taboolib.library.reflex.Reflex.Companion.setProperty
import taboolib.module.nms.MinecraftVersion
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

/**
 * Chesed
 * com.mcstarrysky.chesed.api.nms.NMSImpl
 *
 * @author mical
 * @since 2025/2/1 17:58
 */
class NMSImpl : NMS() {

    override fun adaptMerchantRecipe(merchantRecipeList: Any, player: Player) {

        fun adapt(item: Any, player: Player): Any {
            return asNMSCopy(Gem.toDisplayMode(asBukkitCopy(item), player))
        }

        return when {
            MinecraftVersion.versionId >= 12005 -> {
                val previous = merchantRecipeList as NMSMerchantRecipeList
                for (i in 0 until previous.size) {
                    val recipe = previous[i]!! as Any
                    // 懒得分包了, 滚去反射吧
                    val baseCostA = recipe.getProperty<Any>("baseCostA")!!
                        .also { it.setProperty("itemStack", adapt(it.getProperty<Any>("itemStack")!!, player)) }
                    val costB = Optional.ofNullable(
                        recipe.getProperty<Any>("costB")!!.invokeMethod<Any>("orElse", null)
                            ?.also { it.setProperty("itemStack", adapt(it.getProperty<Any>("itemStack")!!, player)) })
                    with(recipe as NMSMerchantRecipe) {
                        setProperty("baseCostA", baseCostA)
                        setProperty("costB", Optional.ofNullable(costB.getOrNull()))
                        setProperty("result", adapt(result, player) as NMSItemStack)
                    }
                }
            }

            MinecraftVersion.isUniversal -> {
                val previous = merchantRecipeList as NMSMerchantRecipeList
                for (i in 0 until previous.size) {
                    with(previous[i]!!) {
                        setProperty("baseCostA", adapt(baseCostA, player) as cc.polarastrum.aiyatsbus.impl.nms.NMSItemStack)
                        setProperty("costB", adapt(costB, player) as cc.polarastrum.aiyatsbus.impl.nms.NMSItemStack)
                        setProperty("result", adapt(result, player) as cc.polarastrum.aiyatsbus.impl.nms.NMSItemStack)
                    }
                }
            }

            else -> {
                val previous = merchantRecipeList as NMS16MerchantRecipeList
                for (i in 0 until previous.size) {
                    with (previous[i]!!) {
                        setProperty("buyingItem1", adapt(buyingItem1, player))
                        setProperty("buyingItem2", adapt(buyingItem2, player))
                        setProperty("sellingItem", adapt(sellingItem, player))
                    }
                }
            }
        }
    }

    override fun asBukkitCopy(nmsItem: Any): ItemStack {
        return CraftItemStack16.asBukkitCopy(nmsItem as NMS16ItemStack)
    }

    override fun asNMSCopy(bkItem: ItemStack): Any {
        return CraftItemStack16.asNMSCopy(bkItem)
    }

    override fun getCursorItem(player: Player): Any? {
        return (player as CraftPlayer21).handle.containerMenu
    }
}