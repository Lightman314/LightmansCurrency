package io.github.lightman314.lightmanscurrency.network.message.menus;

import io.github.lightman314.lightmanscurrency.client.features.ejection.ClientEjectionData;
import io.github.lightman314.lightmanscurrency.network.packet.ServerToClientPacket;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class SPacketSetEjectionFlag extends ServerToClientPacket {

    public static final Type<SPacketSetEjectionFlag> TYPE = sType("set_ejection_flag");
    public static final StreamCodec<ByteBuf,SPacketSetEjectionFlag> STREAM_CODEC = ByteBufCodecs.BOOL
            .map(SPacketSetEjectionFlag::new,p -> p.flag);

    public final boolean flag;
    public SPacketSetEjectionFlag(boolean flag) {
        super(TYPE);
        this.flag = flag;
    }

    @Override
    protected void handle(IPayloadContext context, Player player) {
        ClientEjectionData.handlePacket(this);
    }

}
