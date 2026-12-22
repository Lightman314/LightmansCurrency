package io.github.lightman314.lightmanscurrency.network.message.menus;

import io.github.lightman314.lightmanscurrency.api.world.menu.provider.FancyMenuProvider;
import io.github.lightman314.lightmanscurrency.features.ejection.EjectionManagerMenu;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerMenu;
import io.github.lightman314.lightmanscurrency.network.packet.ClientToServerPacket;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class CPacketOpenEjectionManagement extends ClientToServerPacket {

    public static final Type<CPacketOpenEjectionManagement> TYPE = cType("open_ejection_management");
    private static final CPacketOpenEjectionManagement INSTANCE = new CPacketOpenEjectionManagement();
    public static final StreamCodec<ByteBuf,CPacketOpenEjectionManagement> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    private CPacketOpenEjectionManagement() { super(TYPE); }

    public static void sendToServer() { INSTANCE.send(); }

    @Override
    protected void handle(IPayloadContext context,Player player) {
        if(player.containerMenu == player.inventoryMenu)
            player.openMenu(new FancyMenuProvider((id,inv,p) -> new EjectionManagerMenu(id,player),EjectionManagerMenu.NAME));
    }

}