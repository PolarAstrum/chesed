package cc.polarastrum.chesed.api.nms

import taboolib.common.LifeCycle
import taboolib.common.platform.Awake
import taboolib.common.util.unsafeLazy
import taboolib.module.nms.MinecraftVersion.versionId
import taboolib.module.nms.PacketReceiveEvent
import taboolib.module.nms.nmsProxy
import kotlin.getValue

/**
 * Chesed
 * cc.polarastrum.chesed.api.nms.NMSPacket
 *
 * @author mical
 * @since 2025/8/18 13:09
 */
abstract class NMSPacket {

    /**
     * 处理容器点击数据包
     *
     * 当玩家点击容器（如箱子、背包等）时，
     * 处理相应的数据包事件以进行附魔相关逻辑。
     *
     * @param event 数据包接收事件
     */
    abstract fun handleContainerClick(event: PacketReceiveEvent)

    companion object {

        val instance by unsafeLazy { nmsProxy(NMSPacket::class.java, bind = "{name}Impl" + if (versionId < 12105) "1" else "2") }

        @Awake(LifeCycle.ENABLE)
        private fun init() {
            // 预热
            instance
        }
    }
}