package com.mcstarrysky.chesed.api.nms

import com.mcstarrysky.chesed.core.gem.Gem
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import taboolib.library.reflex.Reflex.Companion.getProperty
import taboolib.library.reflex.Reflex.Companion.invokeConstructor
import taboolib.library.reflex.Reflex.Companion.invokeMethod
import taboolib.library.reflex.Reflex.Companion.setProperty
import taboolib.module.nms.MinecraftVersion
import java.util.Optional

/**
 * Chesed
 * com.mcstarrysky.chesed.api.nms.NMSImpl
 *
 * @author mical
 * @since 2025/2/1 17:58
 */
class NMSImpl : NMS() {

    override fun adaptMerchantRecipe(merchantRecipeList: Any, player: Player): Any {

        fun adapt(item: Any, player: Player): Any {
            return asNMSCopy(Gem.toDisplayMode(asBukkitCopy(item), player))
        }

        return when {
            MinecraftVersion.versionId >= 12005 -> {
                val previous = merchantRecipeList as NMSMerchantRecipeList
                val adapt = NMSMerchantRecipeList()
                for (i in 0 until previous.size) {
                    val recipe = previous[i]!! as Any
                    // 懒得分包了, 滚去反射吧
                    val baseCostA = recipe.getProperty<Any>("baseCostA")!!
                        .also { it.setProperty("itemStack", adapt(it.getProperty<Any>("itemStack")!!, player)) }
                    val costB = Optional.ofNullable(
                        recipe.getProperty<Any>("costB")!!.invokeMethod<Any>("orElse", null)
                            ?.also { it.setProperty("itemStack", adapt(it.getProperty<Any>("itemStack")!!, player)) })
                    recipe as NMSMerchantRecipe
                    adapt += NMSMerchantRecipe::class.java.invokeConstructor(
                        baseCostA,
                        costB,
                        adapt(recipe.result, player) as NMSItemStack,
                        recipe.uses,
                        recipe.maxUses,
                        recipe.xp,
                        recipe.priceMultiplier,
                        recipe.demand
                    )
                }
                adapt
            }

            MinecraftVersion.isUniversal -> {
                val previous = merchantRecipeList as NMSMerchantRecipeList
                val adapt = NMSMerchantRecipeList()
                for (i in 0 until previous.size) {
                    val recipe = previous[i]!!
                    adapt += NMSMerchantRecipe(
                        adapt(recipe.baseCostA, player) as NMSItemStack,
                        adapt(recipe.costB, player) as NMSItemStack,
                        adapt(recipe.result, player) as NMSItemStack,
                        recipe.uses,
                        recipe.maxUses,
                        recipe.xp,
                        recipe.priceMultiplier,
                        recipe.demand
                    )
                }
                adapt
            }

            else -> {
                val previous = merchantRecipeList as NMS16MerchantRecipeList
                val adapt = NMS16MerchantRecipeList()
                for (i in 0 until previous.size) {
                    val recipe = previous[i]!!
                    adapt += NMS16MerchantRecipe(
                        adapt(recipe.buyingItem1, player) as NMS16ItemStack,
                        adapt(recipe.buyingItem2, player) as NMS16ItemStack,
                        adapt(recipe.sellingItem, player) as NMS16ItemStack,
                        recipe.uses,
                        recipe.maxUses,
                        recipe.xp,
                        recipe.priceMultiplier,
                        recipe.demand
                    )
                }
                adapt
            }
        }
    }

    override fun asBukkitCopy(nmsItem: Any): ItemStack {
        return CraftItemStack16.asBukkitCopy(nmsItem as NMS16ItemStack)
    }

    override fun asNMSCopy(bkItem: ItemStack): Any {
        return CraftItemStack16.asNMSCopy(bkItem)
    }
}