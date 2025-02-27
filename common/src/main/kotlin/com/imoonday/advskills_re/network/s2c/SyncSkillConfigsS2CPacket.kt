package com.imoonday.advskills_re.network.s2c

import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.network.*
import com.imoonday.advskills_re.skill.config.*
import dev.architectury.networking.*
import net.fabricmc.api.*
import net.minecraft.network.*

data class SyncSkillConfigsS2CPacket(
    val configs: List<SkillConfig>
) : NetworkPacket {

    constructor(buf: PacketByteBuf) : this(buf.readList { SkillConfig.fromNbt(it.readNbt()!!)!! })

    override fun encode(buf: PacketByteBuf) {
        buf.writeCollection(configs) { buf1, config -> buf1.writeNbt(config.toNbt()) }
    }

    override fun apply(context: NetworkManager.PacketContext) {
        if (context.env != EnvType.CLIENT) return
        Skills.updateConfigs(configs)
    }
}