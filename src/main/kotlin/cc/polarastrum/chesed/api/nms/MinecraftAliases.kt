/*
 *  Copyright (C) 2022-2024 SummerIceBearStudio
 *
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package cc.polarastrum.chesed.api.nms

/**
 * Aiyatsbus
 * com.mcstarrysky.aiyatsbus.impl.nms.MinecraftAliases
 *
 * @author mical
 * @since 2024/2/18 00:22
 */
// 1.16
typealias NMS16ItemStack = net.minecraft.server.v1_16_R3.ItemStack
typealias NMS16MerchantRecipe = net.minecraft.server.v1_16_R3.MerchantRecipe
typealias NMS16MerchantRecipeList = net.minecraft.server.v1_16_R3.MerchantRecipeList
typealias CraftItemStack16 = org.bukkit.craftbukkit.v1_16_R3.inventory.CraftItemStack

// Universal
typealias NMSItemStack = net.minecraft.world.item.ItemStack
typealias NMSMerchantRecipe = net.minecraft.world.item.trading.MerchantRecipe
typealias NMSMerchantRecipeList = net.minecraft.world.item.trading.MerchantRecipeList
typealias CraftPlayer21 = org.bukkit.craftbukkit.v1_21_R4.entity.CraftPlayer