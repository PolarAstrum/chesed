package cc.polarastrum.chesed.module.listener

import cc.polarastrum.chesed.api.nms.NMS
import cc.polarastrum.chesed.core.gem.Gem
import cc.polarastrum.chesed.util.isNull
import org.bukkit.event.player.PlayerLocaleChangeEvent
import taboolib.common.platform.event.EventPriority
import taboolib.common.platform.event.SubscribeEvent
import taboolib.module.nms.MinecraftVersion
import taboolib.module.nms.MinecraftVersion.versionId
import taboolib.module.nms.PacketReceiveEvent
import taboolib.module.nms.PacketSendEvent

/**
 * Chesed
 * com.mcstarrysky.chesed.module.listener.ListenerDisplay
 *
 * @author mical
 * @since 2025/2/1 16:13
 */
object ListenerDisplay {

    @SubscribeEvent(priority = EventPriority.MONITOR)
    fun onPacketPlayOutOpenWindowMerchant(e: PacketSendEvent) {
        if (e.packet.name == "PacketPlayOutOpenWindowMerchant" || e.packet.name == "ClientboundMerchantOffersPacket") {
            try {
                // 1.16 - 1.20.4 全部版本都可以直接读 b, 1.20.5 改成 c
                NMS.instance
                    .adaptMerchantRecipe(
                        e.packet.read<Any>(if (MinecraftVersion.isUniversal) "offers" else "b")!!,
                        e.player
                    )
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun onPacketPlayInSetCreativeSlot(e: PacketReceiveEvent) {
        if (e.packet.name == "PacketPlayInSetCreativeSlot" || e.packet.name == "ServerboundSetCreativeModeSlotPacket") {
            try {
                val origin = e.packet.read<Any>("itemStack", true)!!
                val bkItem = NMS.instance.asBukkitCopy(origin)
                if (bkItem.isNull) return
                val adapted = NMS.instance.asNMSCopy(Gem.toRevertMode(bkItem))
                e.packet.write("itemStack", adapted)
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.MONITOR)
    fun onPacketPlayOutSetSlot(e: PacketSendEvent) {
        if (e.packet.name == "PacketPlayOutSetSlot" || e.packet.name == "ClientboundContainerSetSlotPacket") {
            try {
                val field = if (MinecraftVersion.isUniversal) "itemStack" else "c"
                val origin = e.packet.read<Any>(field)!!
                val bkItem = NMS.instance.asBukkitCopy(origin)
                if (bkItem.isNull) return
                val adapted = NMS.instance.asNMSCopy(Gem.toDisplayMode(bkItem, e.player))
                e.packet.write(field, adapted)
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.MONITOR)
    fun onPacketPlayOutWindowItems(e: PacketSendEvent) {
        if (e.packet.name == "PacketPlayOutWindowItems" || e.packet.name == "ClientboundContainerSetContentPacket") {
            try {
                val field = if (MinecraftVersion.isUniversal) "items" else "b"
                val slots = e.packet.read<List<Any>>(field)!!.toMutableList()
                for (i in slots.indices) {
                    val bkItem = NMS.instance.asBukkitCopy(slots[i])
                    if (bkItem.isNull) continue
                    val nmsItem = NMS.instance.asNMSCopy(Gem.toDisplayMode(bkItem, e.player))
                    slots[i] = nmsItem
                }
                e.packet.write(field, slots)

                if (MinecraftVersion.major >= 9) {
                    val cursor = e.packet.read<Any>("carriedItem")!! // carriedItem
                    val bkItem = NMS.instance.asBukkitCopy(cursor)
                    if (bkItem.isNull) return
                    val nmsItem = NMS.instance.asNMSCopy(Gem.toDisplayMode(bkItem, e.player))
                    e.packet.write("carriedItem", nmsItem)
                }
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun onClientboundSetCursorItem(e: PacketSendEvent) {
        // Spigot 与 Paper 同名
        if (e.packet.name == "ClientboundSetCursorItemPacket") {
            try {
                val origin = e.packet.read<Any>("contents")!!
                val bkItem = NMS.instance.asBukkitCopy(origin)
                if (versionId >= 12105) {
                    var nmsCursorItem: Any? = NMS.instance.getCursorItem(e.player)
                    if (nmsCursorItem == null) {
                        e.packet.write("contents", nmsCursorItem)
                        return
                    }
                    nmsCursorItem = NMS.instance.asBukkitCopy(nmsCursorItem)
                    nmsCursorItem = Gem.toDisplayMode(nmsCursorItem, e.player)
                    nmsCursorItem = NMS.instance.asNMSCopy(nmsCursorItem)
                    e.packet.write("contents", nmsCursorItem)
                } else {
                    if (bkItem.isNull) return
                    val adapted = NMS.instance.asNMSCopy(Gem.toDisplayMode(bkItem, e.player))
                    e.packet.write("contents", adapted)
                }
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun onPacketPlayInWindowClick(e: PacketSendEvent) {
        if (versionId >= 12105) return
        val name = e.packet.name
        if (name == "PacketPlayInWindowClick" || name == "ServerboundContainerClickPacket") {
            try {
                val origin = e.packet.read<Any>("carriedItem")!!
                val bkItem = NMS.instance.asBukkitCopy(origin)
                if (bkItem.isNull) return
                val adapted = NMS.instance.asNMSCopy(Gem.toRevertMode(bkItem))
                e.packet.write("carriedItem", adapted)
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
    }

    @SubscribeEvent
    fun e(e: PlayerLocaleChangeEvent) {
        e.player.updateInventory()
    }
}